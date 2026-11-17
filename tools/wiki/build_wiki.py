"""Wayfarers Welcome in-game wiki: converts the Nytheria website source into the wiki bundle the guide reads offline.

    py -3.12 tools/wiki/build_wiki.py                       # write src/main/resources/wayfarerswelcome/wiki/
    py -3.12 tools/wiki/build_wiki.py --check               # exit 1 if a fresh build differs from the files on disk
    py -3.12 tools/wiki/build_wiki.py --source DIR          # website checkout to read (default ../Website_Nytheria)

Python 3.12 standard library plus ffmpeg on the PATH (images). The website folder is only read. Output format:
docs/wiki-format.md. Details and refresh steps: tools/wiki/README.md.

Stages: load (pages, mods, catalog, quests, links) -> parse every Markdown body into a small tree (blocks and
inline nodes) while resolving shortcodes, links and images -> check -> emit the bundle files.
"""
import argparse
import ast
import fnmatch
import hashlib
import html
import json
import re
import subprocess
import sys
import tempfile
import unicodedata
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
OUT = ROOT / "src/main/resources/wayfarerswelcome/wiki"
DEFAULT_SOURCE = Path(r"../Website_Nytheria")

IMAGE_MAX_WIDTH = 480
SMALL_LABEL = "[x]"  # placeholder, replaced when the format is known


# --------------------------------------------------------------------------- #
# Small helpers
# --------------------------------------------------------------------------- #

def slugify(text):
    """Same slugs as the website (generator/util.py)."""
    text = unicodedata.normalize("NFKD", str(text or "")).encode("ascii", "ignore").decode()
    text = text.lower().replace("&", " and ").replace("'", "")
    text = re.sub(r"[^a-z0-9]+", "-", text).strip("-")
    return text or "section"


def truncate(text, limit):
    text = (text or "").strip()
    if len(text) <= limit:
        return text
    return text[:limit].rsplit(" ", 1)[0].rstrip(",.;:-") + "\u2026"


def is_external(href):
    return bool(re.match(r"^[a-zA-Z][a-zA-Z0-9+.-]*:", href or "")) or (href or "").startswith("//")


def read_json(path, default):
    try:
        with open(path, encoding="utf-8-sig") as fh:
            return json.load(fh)
    except (OSError, ValueError):
        return default


def py_literal(path, name):
    """Value of a top-level `name = <literal>` in a Python file of the website (kept in sync with the site)."""
    tree = ast.parse(Path(path).read_text(encoding="utf-8"))
    for node in tree.body:
        targets = node.targets if isinstance(node, ast.Assign) else [node.target] if isinstance(node, ast.AnnAssign) else []
        if any(isinstance(t, ast.Name) and t.id == name for t in targets):
            return ast.literal_eval(node.value)
    raise KeyError(f"{name} not found in {path}")


def parse_scalar(value):
    if len(value) >= 2 and value[0] == value[-1] and value[0] in "\"'":
        return value[1:-1]
    low = value.lower()
    if low in ("true", "yes"):
        return True
    if low in ("false", "no"):
        return False
    if re.fullmatch(r"-?\d+", value):
        return int(value)
    if value.startswith("[") and value.endswith("]"):
        return [parse_scalar(v.strip()) for v in value[1:-1].split(",") if v.strip()]
    return value


def parse_front_matter(text):
    text = text.lstrip("\ufeff")
    if not text.startswith("---"):
        return {}, text
    match = re.match(r"^---[ \t]*\r?\n(.*?)\r?\n---[ \t]*(?:\r?\n|$)", text, re.S)
    if not match:
        return {}, text
    meta = {}
    for line in match.group(1).splitlines():
        if not line.strip() or line.lstrip().startswith("#") or ":" not in line:
            continue
        key, value = line.split(":", 1)
        meta[key.strip()] = parse_scalar(value.strip())
    return meta, text[match.end():]


def number(value, default=0):
    try:
        return float(value)
    except (TypeError, ValueError):
        return default


# --------------------------------------------------------------------------- #
# Source model (what the website generator loads, minus everything HTML)
# --------------------------------------------------------------------------- #

class Mod:
    def __init__(self, raw):
        self.slug = raw.get("slug") or slugify(raw.get("name", ""))
        self.name = raw.get("name") or self.slug
        authors = raw.get("authors") or []
        self.authors = [a for a in (x if isinstance(x, str) else str(x.get("name", "")) for x in authors) if a]
        self.type = raw.get("type") or "mod"
        self.environment = raw.get("environment") or "unknown"
        self.version = str(raw.get("version") or "")
        self.file_version = str(raw.get("file_version") or "")
        self.mod_id = raw.get("mod_id") or ""
        self.description = (raw.get("description") or "").strip()
        self.curseforge_url = raw.get("curseforge_url") or ""
        self.wiki_url = raw.get("wiki_url") or ""
        self.source_url = raw.get("source_url") or ""
        self.icon = raw.get("icon") or None
        self.custom = bool(raw.get("custom"))
        self.enabled = raw.get("enabled", True) is not False
        self.category = ""
        self.tags = []
        self.summary = ""
        self.details_md = ""
        self.pack_notes = ""
        self.key = False
        self.mentions = []  # content Pages that mention this entry
        self.details = []   # parsed blocks
        self.notes = []

    def apply_catalog(self, rec):
        name = rec.get("name")
        if isinstance(name, str) and name.strip():
            self.name = name.strip()
        self.category = rec.get("category") or self.category
        self.tags = list(rec.get("tags") or self.tags)
        self.summary = (rec.get("summary") or self.summary).strip()
        self.details_md = rec.get("details_md") or self.details_md
        self.pack_notes = rec.get("pack_notes") or self.pack_notes
        self.wiki_url = rec.get("wiki_url") or self.wiki_url
        self.key = bool(rec.get("key", self.key))

    @property
    def pid(self):
        return f"mods/{self.slug}"

    @property
    def made_for_nytheria(self):
        return self.custom or self.category == "Made for Nytheria" or "nytheria" in [t.lower() for t in self.tags]

    @property
    def blurb(self):
        return self.summary or self.description


class Page:
    def __init__(self, source, meta, body, section_map):
        stem = Path(source).stem
        self.source = Path(source).name
        self.meta = meta
        self.body = body
        self.slug = str(meta.get("slug") or stem)
        self.is_home = self.slug == "index"
        self.title = str(meta.get("title") or stem.replace("-", " ").title())
        section = str(meta.get("section") or ("Start" if self.is_home else "Mods"))
        self.section = section_map.get(section, section)
        self.order = number(meta.get("order"), 100)
        self.summary = str(meta.get("summary") or "")
        self.icon = str(meta.get("icon") or "")
        self.hero = str(meta.get("hero") or "")
        self.blocks = []
        self.heading_ids = set()

    @property
    def pid(self):
        return self.slug


class Source:
    """Loads the website source folder."""

    def __init__(self, root, warn):
        self.root = Path(root)
        self.warn = warn
        gen = self.root / "generator"
        self.categories = [(n, i, d) for n, i, d in py_literal(gen / "categories.py", "_CATEGORIES")]
        self.category_names = {n.lower(): n for n, _, _ in self.categories}
        self.category_names["uncategorized"] = "Uncategorized"
        self.default_by_type = py_literal(gen / "categories.py", "DEFAULT_BY_TYPE")
        self.section_order = py_literal(gen / "site_model.py", "SECTION_ORDER")
        self.section_icons = py_literal(gen / "site_model.py", "SECTION_ICONS")
        self.legacy_sections = py_literal(gen / "site_model.py", "LEGACY_SECTIONS")
        self.hub_heroes = py_literal(gen / "site_model.py", "HUB_HEROES")
        self.reward_labels = py_literal(gen / "components.py", "REWARD_LABELS")
        self.task_labels = py_literal(gen / "components.py", "TASK_LABELS")
        self.links = {k: (v if isinstance(v, str) else "") for k, v in read_json(self.root / "data/links.json", {}).items()}
        self.site_url = self.links.get("site_url", "").rstrip("/")
        self.hub_group_rules = read_json(self.root / "data/hub_groups.json", {})
        self.redirects = self._redirects()
        self.mods = self._load_mods()
        self.mod_by_slug = {m.slug: m for m in self.mods}
        self.quests = self._load_quests()
        self.pages = self._load_pages()
        self.page_by_slug = {p.slug: p for p in self.pages}
        self.home = self.page_by_slug.get("index")
        self.stats = self._stats()

    def _redirects(self):
        out = {}
        path = self.root / "data/redirects.txt"
        if path.is_file():
            for line in path.read_text(encoding="utf-8").splitlines():
                parts = line.split()
                if len(parts) >= 2 and parts[0].startswith("/"):
                    out[parts[0].lstrip("/").removesuffix(".html")] = parts[1].lstrip("/")
        return out

    def _load_mods(self):
        raw = read_json(self.root / "data/mods.json", [])
        if isinstance(raw, dict):
            raw = raw.get("mods") or raw.get("entries") or []
        mods, seen = [], set()
        for item in raw:
            mod = Mod(item)
            if not mod.enabled and mod.type == "mod":
                continue
            if mod.slug in seen:
                self.warn(f"[data] duplicate slug in mods.json: {mod.slug}")
                continue
            seen.add(mod.slug)
            mods.append(mod)
        by_slug = {m.slug: m for m in mods}
        for path in sorted((self.root / "data/catalog").glob("*.json")):
            if path.name.startswith("_"):
                continue
            data = read_json(path, [])
            if isinstance(data, dict):
                data = data.get("entries") or []
            for rec in data:
                if not isinstance(rec, dict) or not rec.get("slug"):
                    continue
                clean = {k: v for k, v in rec.items() if v not in (None, "", [])}
                if rec["slug"] in by_slug:
                    by_slug[rec["slug"]].apply_catalog(clean)
                else:
                    self.warn(f"[catalog] slug without entry in mods.json: {rec['slug']}")
        for mod in mods:
            if mod.category:
                known = self.category_names.get(mod.category.lower())
                if known is None:
                    self.warn(f"[catalog] unknown category '{mod.category}' for {mod.slug}")
                mod.category = known or "Uncategorized"
            else:
                mod.category = self.default_by_type.get(mod.type) or "Uncategorized"
        mods.sort(key=lambda m: (re.sub(r"^[^a-z0-9]+", "", m.name.lower()), m.name.lower()))
        return mods

    def _load_quests(self):
        data = read_json(self.root / "data/quests.json", None)
        if not data:
            return {"groups": [], "chapters": [], "quests_total": 0}
        if isinstance(data, list):
            data = {"chapters": data}
        spoilers = read_json(self.root / "data/spoilers.json", {})
        hidden = set(spoilers.get("hidden_quest_groups") or []) if isinstance(spoilers, dict) else set()
        chapters = [c for c in (data.get("chapters") or []) if isinstance(c, dict)]
        by_key = {}
        for ch in chapters:
            for k in ("id", "filename", "title"):
                if ch.get(k):
                    by_key[str(ch[k])] = ch
        groups, grouped = [], set()
        for g in data.get("groups") or data.get("chapter_groups") or []:
            if not isinstance(g, dict):
                continue
            members = []
            for ref in g.get("chapters") or []:
                ch = ref if isinstance(ref, dict) else by_key.get(str(ref))
                if ch is None:
                    continue
                members.append(ch)
                grouped.add(id(ch))
            gid = g.get("id") or ""
            groups.append({"title": g.get("title") or "Chapters", "id": gid, "hidden": gid in hidden, "chapters": members})
        for ch in chapters:
            if id(ch) in grouped:
                continue
            title = ch.get("group") or "Other"
            grp = next((g for g in groups if g["title"] == title), None)
            if grp is None:
                grp = {"title": title, "id": "", "hidden": False, "chapters": []}
                groups.append(grp)
            grp["chapters"].append(ch)
        allc = []
        for g in groups:
            g["chapters"].sort(key=lambda c: number(c.get("order_index"), 0))
            allc.extend(g["chapters"])
        groups = [g for g in groups if g["chapters"]]
        return {"groups": groups, "chapters": allc,
                "quests_total": sum(int(number(c.get("quest_count"), 0)) for c in allc)}

    def _load_pages(self):
        pages, slugs = [], set()
        for path in sorted((self.root / "content").glob("*.md")):
            if path.name.startswith("_"):
                continue
            meta, body = parse_front_matter(path.read_text(encoding="utf-8"))
            page = Page(path, meta, body, self.legacy_sections)
            if page.slug in ("mods", "assets", "404", "sitemap") or not re.fullmatch(r"[a-z0-9][a-z0-9-]*", page.slug):
                self.warn(f"[content] invalid or reserved slug '{page.slug}' in {path.name} - skipped")
                continue
            if page.slug in slugs:
                self.warn(f"[content] duplicate slug '{page.slug}' in {path.name} - skipped")
                continue
            slugs.add(page.slug)
            pages.append(page)
        return pages

    def _stats(self):
        count = lambda t: sum(1 for m in self.mods if m.type == t)  # noqa: E731
        stats = {
            "mods_total": count("mod"), "resourcepacks_total": count("resourcepack"),
            "shaders_total": count("shader"), "datapacks_total": count("datapack"),
            "entries_total": len(self.mods), "custom_total": sum(1 for m in self.mods if m.made_for_nytheria),
            "key_mods_total": sum(1 for m in self.mods if m.key),
            "categories_total": len({m.category for m in self.mods}),
            "quests_total": self.quests["quests_total"], "chapters_total": len(self.quests["chapters"]),
            "chapter_groups_total": len(self.quests["groups"]),
        }
        if self.home and self.home.meta.get("dimensions"):
            stats["dimensions_total"] = self.home.meta["dimensions"]
        return stats

    # -- navigation (same grouping the site's hub menus use) ------------------ #

    def hubs(self):
        """[(hub name, icon, [(group title, [page id, ...]), ...])] in the site's order. Page ids: content slugs and 'mods'."""
        items = {}
        for p in sorted(self.pages, key=lambda p: (p.order, p.title.lower())):
            if not p.is_home:
                items.setdefault(p.section, []).append((p.order, p.slug))
        items.setdefault("Mods", []).insert(0, (-1, "mods"))
        order = self.section_order + sorted(s for s in items if s not in self.section_order)
        cat_index = {n: i for i, (n, _, _) in enumerate(self.categories)}
        out = []
        for hub in order:
            if hub not in items:
                continue
            slugs = [s for _, s in sorted(items[hub], key=lambda x: x[0])]
            rules = self.hub_group_rules.get(hub)
            if not isinstance(rules, list) or not rules:
                groups = [("", slugs)]
            else:
                buckets = {}
                for slug in slugs:
                    for r, rule in enumerate(rules):
                        if not any(fnmatch.fnmatchcase("mods/index" if slug == "mods" else slug, pat) for pat in rule.get("match", [])):
                            continue
                        if rule.get("by") == "mod_category":
                            title = (rule.get("overrides") or {}).get(slug) or self._page_mod_category(slug) or rule.get("fallback", "More")
                            key = (r, cat_index.get(title, len(cat_index)), title)
                        else:
                            title = rule.get("title", "")
                            key = (r, 0, title)
                        break
                    else:
                        title, key = "More", (len(rules), 0, "More")
                    buckets.setdefault(key, (title, []))[1].append(slug)
                groups = [buckets[k] for k in sorted(buckets)]
            out.append((hub, self.section_icons.get(hub, ""), groups))
        return out

    def _page_mod_category(self, slug):
        name = slug[4:] if slug.startswith("mod-") else slug
        mod = self.mod_by_slug.get(name) or next((m for m in self.mods if m.slug.startswith(name + "-")), None)
        return mod.category if mod else ""

    def hero_of(self, page):
        return page.hero or self.hub_heroes.get(page.section, "")


# --------------------------------------------------------------------------- #
# Markdown -> tree
#
# Inline nodes:  ("t", text) ("b"|"i"|"s", [nodes]) ("c", text) ("br",) ("k", [keys])
#                ["a", target, [nodes]] with target ("ext", url) or ("page", page id, anchor or None)
#                ("img", image id, alt)     ("blk", block)  (a block shortcode inside a line)
# Blocks:        ("h", level, [nodes], id) ("p", [nodes]) ("list", ordered, start, [(task, [blocks])])
#                ("quote", [blocks]) ("code", lang, text) ("hr",) ("table", aligns, [cell], [[cell]])
#                ("callout", kind, [title nodes], [blocks]) ("fig", image id, alt, [caption nodes])
#                ("mods", [Mod]) ("quests", [group dict]) ("credits", [(author, [Mod])], uncredited count)
# --------------------------------------------------------------------------- #

FENCE_RE = re.compile(r"^(\s*)(`{3,}|~{3,})\s*([\w+#.-]*)[^`]*$")
CONTAINER_RE = re.compile(r"^\s*:::\s*([A-Za-z]+)\s*(.*?)\s*$")
CONTAINER_END_RE = re.compile(r"^\s*:::\s*$")
HEADING_RE = re.compile(r"^\s{0,3}(#{1,6})\s+(.*?)\s*#*\s*$")
HEADING_ID_RE = re.compile(r"\s*\{#([A-Za-z0-9_-]+)\}\s*$")
HR_RE = re.compile(r"^\s{0,3}([-*_])(?:\s*\1){2,}\s*$")
QUOTE_RE = re.compile(r"^\s{0,3}>\s?")
LIST_RE = re.compile(r"^(\s*)([-*+]|\d{1,9}[.)])(\s+|$)")
TABLE_SEP_RE = re.compile(r"^\s*\|?\s*:?-{2,}:?\s*(\|\s*:?-{2,}:?\s*)*\|?\s*$")
BLOCK_SHORTCODE_RE = re.compile(r"^\s*\{\{\s*(mods|quests)\b[^{}]*\}\}\s*$")
COMMENT_START_RE = re.compile(r"^\s*<!--")
ESCAPE_RE = re.compile(r"\\([\\`*_{}\[\]()#+\-.!|~<>:])")
SHORTCODE_RE = re.compile(r"\{\{\s*([a-z_]+)\s*(?::\s*(.*?))?\s*\}\}")
IMAGE_RE = re.compile(r"!\[([^\]]*)\]\(\s*<?([^\s)>]+)>?(?:\s+\"([^\"]*)\")?\s*\)")
LINK_RE = re.compile(r"\[((?:[^\[\]]|\x00\d+\x00)*)\]\(\s*<?([^\s)>]*)>?(?:\s+\"([^\"]*)\")?\s*\)")
AUTOLINK_RE = re.compile(r"<(https?://[^>\s]+)>")
BARE_URL_RE = re.compile(r"(?<![\w\"'=/])(https?://[^\s<]*[^\s<.,:;\"')\]])")
STRONG_RE = re.compile(r"\*\*(?=\S)(.+?)(?<=\S)\*\*|(?<!\w)__(?=\S)(.+?)(?<=\S)__(?!\w)", re.S)
EM_RE = re.compile(r"(?<![*\w])\*(?=[^\s*])(.+?)(?<=[^\s*])\*(?![*\w])|(?<!\w)_(?=[^\s_])(.+?)(?<=[^\s_])_(?!\w)", re.S)
DEL_RE = re.compile(r"~~(?=\S)(.+?)(?<=\S)~~", re.S)
PLACEHOLDER_RE = re.compile(r"\x00(\d+)\x00")
BREAK_RE = re.compile(r"(?: {2,}|\\)\n")
# private-use markers for emphasis (open, close)
SB, SE, IB, IE, DB, DE, BR = "\ue000", "\ue001", "\ue002", "\ue003", "\ue004", "\ue005", "\ue006"
MARK_RE = re.compile("[\ue000-\ue006]")

CALLOUT_TITLES = {"tip": "Tip", "note": "Note", "warning": "Warning",
                  "lore": "From the Lamplighter's Journal", "spoiler": "Spoiler"}


def backtick_run(text, k):
    j = k
    while j < len(text) and text[j] == "`":
        j += 1
    return j - k


def code_span_end(text, k):
    run = backtick_run(text, k)
    j = k + run
    while True:
        j = text.find("`", j)
        if j < 0:
            return None
        other = backtick_run(text, j)
        if other == run:
            return j + run
        j += other


def is_escaped(text, k):
    count = 0
    while k - count - 1 >= 0 and text[k - count - 1] == "\\":
        count += 1
    return count % 2 == 1


def plain_text(nodes):
    """Text of inline nodes the way the website's strip_tags sees it (a space at every tag boundary)."""
    parts = []
    for n in nodes:
        kind = n[0]
        if kind == "t":
            parts.append(n[1])
        elif kind in ("b", "i", "s"):
            parts.append(" " + plain_text(n[1]) + " ")
        elif kind == "c":
            parts.append(" " + n[1] + " ")
        elif kind == "a":
            parts.append(" " + plain_text(n[2]) + " ")
        elif kind == "k":
            parts.append(" " + " + ".join(n[1]) + " ")
        elif kind == "br":
            parts.append(" ")
    return re.sub(r"\s+", " ", "".join(parts)).strip()


def flat_text(nodes):
    """Readable text of inline nodes (for names, captions and summaries)."""
    parts = []
    for n in nodes:
        kind = n[0]
        if kind in ("t", "c"):
            parts.append(n[1])
        elif kind in ("b", "i", "s"):
            parts.append(flat_text(n[1]))
        elif kind == "a":
            parts.append(flat_text(n[2]))
        elif kind == "k":
            parts.append("+".join(n[1]))
        elif kind == "br":
            parts.append(" ")
    return re.sub(r"\s+", " ", "".join(parts)).strip()


class Markdown:
    """Parses one Markdown body (a page, a mod's details or its pack notes)."""

    def __init__(self, site, wiki, where, page=None, current=""):
        self.site, self.wiki, self.where = site, wiki, where
        self.page = page           # content Page: records {{mod:}} mentions
        self.current = current     # page id of the document (for #anchor links)
        self.ids = {}
        self.last_heading = ""

    def parse(self, text):
        lines = (text or "").replace("\r\n", "\n").replace("\r", "\n").replace("\t", "    ").split("\n")
        return self.blocks(lines)

    def warn(self, message):
        self.wiki.warn(f"[markdown] {self.where}: {message}")

    # -- blocks ---------------------------------------------------------------- #

    def blocks(self, lines):
        out = []
        i, n = 0, len(lines)
        while i < n:
            line = lines[i]
            if not line.strip():
                i += 1
                continue
            if COMMENT_START_RE.match(line):
                while i < n and "-->" not in lines[i]:
                    i += 1
                i += 1
                continue
            m = FENCE_RE.match(line)
            if m:
                i = self.fence(lines, i, m, out)
                continue
            m = CONTAINER_RE.match(line)
            if m:
                i = self.container(lines, i, m, out)
                continue
            m = HEADING_RE.match(line)
            if m:
                out.append(self.heading(len(m.group(1)), m.group(2)))
                i += 1
                continue
            if HR_RE.match(line):
                out.append(("hr",))
                i += 1
                continue
            if BLOCK_SHORTCODE_RE.match(line):
                out.extend(self.hoist(self.inline(line.strip(), block=True)))
                i += 1
                continue
            if QUOTE_RE.match(line):
                i = self.blockquote(lines, i, out)
                continue
            if self.is_table_start(lines, i):
                i = self.table(lines, i, out)
                continue
            if LIST_RE.match(line) and LIST_RE.match(line).group(2) and line.strip() not in ("-", "*", "+"):
                i = self.list(lines, i, out)
                continue
            i = self.paragraph(lines, i, out)
        return out

    def starts_block(self, lines, i):
        line = lines[i]
        return bool(
            FENCE_RE.match(line) or CONTAINER_RE.match(line) or CONTAINER_END_RE.match(line)
            or HEADING_RE.match(line) or HR_RE.match(line) or QUOTE_RE.match(line)
            or BLOCK_SHORTCODE_RE.match(line) or COMMENT_START_RE.match(line)
            or (LIST_RE.match(line) and line.strip() not in ("-", "*", "+"))
            or self.is_table_start(lines, i))

    @staticmethod
    def hoist(nodes):
        """Block shortcodes come back as ('blk', block) nodes; a line with only those is a list of blocks."""
        blocks = [n[1] for n in nodes if n[0] == "blk"]
        rest = [n for n in nodes if n[0] != "blk" and not (n[0] == "t" and not n[1].strip())]
        return blocks if blocks and not rest else [("p", nodes)]

    def fence(self, lines, i, m, out):
        indent, fence, lang = len(m.group(1)), m.group(2), m.group(3)
        code = []
        i += 1
        while i < len(lines):
            stripped = lines[i].strip()
            if stripped.startswith(fence[0] * len(fence)) and set(stripped) == {fence[0]}:
                i += 1
                break
            code.append(lines[i][indent:] if lines[i][:indent].strip() == "" else lines[i])
            i += 1
        out.append(("code", lang, "\n".join(code)))
        return i

    def container(self, lines, i, m, out):
        kind, title = m.group(1).lower(), m.group(2)
        depth, j, inner = 1, i + 1, []
        while j < len(lines):
            if CONTAINER_END_RE.match(lines[j]):
                depth -= 1
                if depth == 0:
                    break
            elif CONTAINER_RE.match(lines[j]):
                depth += 1
            inner.append(lines[j])
            j += 1
        if depth:
            self.warn(f"unclosed ':::{kind}' block")
        body = self.blocks(inner)
        if kind not in CALLOUT_TITLES:
            self.warn(f"unknown block type ':::{kind}' (rendered as note)")
            kind = "note"
        title_nodes = self.inline(title) if title else [("t", CALLOUT_TITLES[kind])]
        out.append(("callout", kind, title_nodes, body))
        return j + 1

    def heading(self, level, raw):
        custom = HEADING_ID_RE.search(raw)
        if custom:
            raw = raw[:custom.start()]
        nodes = self.inline(raw)
        plain = plain_text(nodes)
        self.last_heading = plain
        base = custom.group(1) if custom else slugify(plain)
        count = self.ids.get(base, 0)
        self.ids[base] = count + 1
        hid = base if count == 0 else f"{base}-{count + 1}"
        return ("h", level, nodes, hid)

    def blockquote(self, lines, i, out):
        inner = []
        while i < len(lines):
            line = lines[i]
            if QUOTE_RE.match(line):
                inner.append(QUOTE_RE.sub("", line, count=1))
            elif line.strip() and inner and inner[-1].strip() and not self.starts_block(lines, i):
                inner.append(line)
            else:
                break
            i += 1
        out.append(("quote", self.blocks(inner)))
        return i

    # -- tables ---------------------------------------------------------------- #

    @staticmethod
    def is_table_start(lines, i):
        return ("|" in lines[i] and i + 1 < len(lines) and "-" in lines[i + 1] and bool(TABLE_SEP_RE.match(lines[i + 1])))

    @staticmethod
    def split_row(line):
        line = line.strip()
        if line.startswith("|"):
            line = line[1:]
        if line.endswith("|") and not is_escaped(line, len(line) - 1):
            line = line[:-1]
        cells, cur = [], []
        k, n = 0, len(line)
        while k < n:
            ch = line[k]
            if ch == "\\" and k + 1 < n:
                cur.append("|" if line[k + 1] == "|" else line[k:k + 2])
                k += 2
                continue
            if ch == "{" and line.startswith("{{", k):
                m = SHORTCODE_RE.match(line, k)
                if m:
                    cur.append(m.group(0).replace("\\|", "|"))
                    k = m.end()
                    continue
            if ch == "`":
                end = code_span_end(line, k)
                if end is not None:
                    cur.append(line[k:end].replace("\\|", "|"))
                    k = end
                    continue
                run = backtick_run(line, k)
                cur.append(line[k:k + run])
                k += run
                continue
            if ch == "|":
                cells.append("".join(cur).strip())
                cur = []
            else:
                cur.append(ch)
            k += 1
        cells.append("".join(cur).strip())
        return cells

    def table(self, lines, i, out):
        header = self.split_row(lines[i])
        aligns = []
        for spec in self.split_row(lines[i + 1]):
            spec = spec.strip()
            aligns.append("center" if spec.startswith(":") and spec.endswith(":") else "right" if spec.endswith(":") else "")
        i += 2
        rows = []
        while (i < len(lines) and lines[i].strip() and "|" in lines[i]
               and not (FENCE_RE.match(lines[i]) or HEADING_RE.match(lines[i]) or CONTAINER_RE.match(lines[i]))):
            rows.append(self.split_row(lines[i]))
            i += 1
        head = [self.inline(c) for c in header]
        body = [[self.inline(r[k] if k < len(r) else "") for k in range(len(header))] for r in rows]
        out.append(("table", aligns, head, body))
        return i

    # -- lists ----------------------------------------------------------------- #

    def list(self, lines, i, out):
        first = LIST_RE.match(lines[i])
        base = len(first.group(1))
        ordered = first.group(2)[0].isdigit()
        items = []
        loose = False
        n = len(lines)

        def sibling(m, indent):
            return bool(m) and indent <= base + 1 and m.group(2)[0].isdigit() == ordered

        while i < n:
            line = lines[i]
            m = LIST_RE.match(line)
            indent = len(line) - len(line.lstrip(" "))
            if sibling(m, indent) and line.strip() not in ("-", "*", "+"):
                width = len(m.group(0)) if m.group(3) else len(m.group(0)) + 1
                items.append({"indent": width, "lines": [" " * width + line[len(m.group(0)):]]})
                i += 1
                continue
            if not items:
                break
            cur = items[-1]
            if not line.strip():
                j = i + 1
                while j < n and not lines[j].strip():
                    j += 1
                if j >= n:
                    break
                nxt = lines[j]
                nxt_indent = len(nxt) - len(nxt.lstrip(" "))
                if nxt_indent >= cur["indent"] or sibling(LIST_RE.match(nxt), nxt_indent):
                    cur["lines"].append("")
                    loose = True
                    i += 1
                    continue
                break
            if indent >= cur["indent"] or (m and indent > base):
                cur["lines"].append(line)
            elif not m and not self.starts_block(lines, i) and cur["lines"][-1].strip():
                cur["lines"].append(" " * cur["indent"] + line.strip())
            else:
                break
            i += 1

        start = int(first.group(2)[:-1]) if ordered else 1
        parsed = []
        for item in items:
            width = item["indent"]
            dedented = [ln[width:] if ln[:width].strip() == "" else ln.lstrip() for ln in item["lines"]]
            task = None
            tm = re.match(r"^\[([ xX])\]\s+", dedented[0])
            if tm:
                task = tm.group(1).lower() == "x"
                dedented[0] = dedented[0][tm.end():]
            parsed.append((task, self.blocks(dedented)))
        out.append(("list", ordered, start, parsed))
        return i

    # -- paragraphs ------------------------------------------------------------ #

    def paragraph(self, lines, i, out):
        buf = [lines[i]]
        i += 1
        while i < len(lines) and lines[i].strip() and not self.starts_block(lines, i):
            buf.append(lines[i])
            i += 1
        text = "\n".join(buf).strip()
        fig = re.fullmatch(IMAGE_RE.pattern, text)
        if fig:
            caption = self.inline(fig.group(3)) if fig.group(3) else []
            out.append(("fig", self.wiki.image(fig.group(2), self.where), fig.group(1), caption))
            return i
        out.extend(self.hoist(self.inline(text)))
        return i

    # -- inline ---------------------------------------------------------------- #

    def inline(self, text, block=False):
        store = []

        def keep(node):
            store.append(node)
            return f"\x00{len(store) - 1}\x00"

        parts = []
        k, n = 0, len(text)
        while k < n:
            ch = text[k]
            if ch == "\\":
                m = ESCAPE_RE.match(text, k)
                if m:
                    parts.append(keep(("t", m.group(1))))
                    k = m.end()
                    continue
            elif ch == "{" and text.startswith("{{", k):
                m = SHORTCODE_RE.match(text, k)
                if m:
                    arg = (m.group(2) or "").replace("\\|", "|").strip()
                    node = self.shortcode(m.group(1), arg)
                    parts.append(keep(node if node is not None else ("t", m.group(0))))
                    k = m.end()
                    continue
            elif ch == "`":
                run = backtick_run(text, k)
                end = code_span_end(text, k)
                if end is not None:
                    code = text[k + run:end - run].replace("\n", " ")
                    if code.strip():
                        code = code.strip()
                    parts.append(keep(("c", code)))
                    k = end
                    continue
                parts.append(keep(("t", text[k:k + run])))
                k += run
                continue
            parts.append(ch)
            k += 1
        text = "".join(parts)

        def img(m):
            return keep(("img", self.wiki.image(m.group(2), self.where), m.group(1)))

        text = IMAGE_RE.sub(img, text)
        text = LINK_RE.sub(lambda m: keep(self.link(self.nodes(m.group(1), store), m.group(2))), text)
        text = AUTOLINK_RE.sub(lambda m: keep(self.link([("t", m.group(1))], m.group(1))), text)
        text = BARE_URL_RE.sub(lambda m: keep(self.link([("t", m.group(1))], m.group(1))), text)
        return self.nodes(text, store)

    def nodes(self, text, store):
        """Text with placeholders -> nodes: emphasis markers first, then split on the markers and placeholders."""
        text = STRONG_RE.sub(lambda m: f"{SB}{m.group(1) or m.group(2)}{SE}", text)
        text = EM_RE.sub(lambda m: f"{IB}{m.group(1) or m.group(2)}{IE}", text)
        text = DEL_RE.sub(lambda m: f"{DB}{m.group(1)}{DE}", text)
        text = BREAK_RE.sub(BR, text)
        stack = [(None, [])]
        closers = {SE: ("b", SB), IE: ("i", IB), DE: ("s", DB)}
        pos = 0
        for m in re.finditer(r"\x00(\d+)\x00|[\ue000-\ue006]", text):
            if m.start() > pos:
                stack[-1][1].append(("t", text[pos:m.start()].replace("\n", " ")))
            pos = m.end()
            tok = m.group(0)
            if m.group(1) is not None:
                stack[-1][1].append(store[int(m.group(1))])
            elif tok in (SB, IB, DB):
                stack.append((tok, []))
            elif tok == BR:
                stack[-1][1].append(("br",))
            else:
                kind, opener = closers[tok]
                if stack[-1][0] == opener:
                    _, inner = stack.pop()
                    stack[-1][1].append((kind, inner))
        if pos < len(text):
            stack[-1][1].append(("t", text[pos:].replace("\n", " ")))
        while len(stack) > 1:
            _, inner = stack.pop()
            stack[-1][1].extend(inner)
        return merge_text(stack[0][1])

    # -- links ----------------------------------------------------------------- #

    def link(self, label, href):
        href = html.unescape(href or "")
        target = self.wiki.resolve_link(href, self.current, self.where)
        if target is None:
            return ("t", flat_text(label))
        node = ["a", target, label]
        self.wiki.link_nodes.append((self.where, node))
        return node

    # -- shortcodes ------------------------------------------------------------ #

    def shortcode(self, name, arg):
        handler = getattr(self, f"sc_{name}", None)
        if handler is None:
            self.warn(f"unknown shortcode '{{{{{name}}}}}'")
            return None
        return handler(arg)

    def mention(self, mod):
        if self.page is not None and self.page not in mod.mentions:
            mod.mentions.append(self.page)

    def sc_mod(self, arg):
        slug, _, label = arg.partition("|")
        mod = self.site.mod_by_slug.get(slug.strip())
        if mod is None:
            self.wiki.warn(f"[mod-link] unknown mod slug '{slug.strip()}' in {self.where}")
            return None
        self.mention(mod)
        node = ["a", ("page", mod.pid, None), [("t", label.strip() or mod.name)]]
        return node

    def sc_mods(self, arg):
        options = {}
        for part in arg.split(";"):
            key, _, value = part.partition("=")
            if key.strip():
                options[key.strip().lower()] = value.strip()
        mods = []
        if "slugs" in options:
            for slug in [s.strip() for s in options["slugs"].split(",") if s.strip()]:
                mod = self.site.mod_by_slug.get(slug)
                if mod is None:
                    self.wiki.warn(f"[mod-link] unknown mod slug '{slug}' in {self.where}")
                    continue
                self.mention(mod)
                mods.append(mod)
        elif "category" in options:
            wanted = [c.strip().lower() for c in options["category"].split("|")]
            for name in wanted:
                if name not in self.site.category_names:
                    self.warn(f"unknown category in {{{{mods:category={name}}}}}")
            mods = sorted((m for m in self.site.mods if m.category.lower() in wanted), key=lambda m: (not m.key, m.name.lower()))
        elif "tag" in options:
            mods = [m for m in self.site.mods if options["tag"].lower() in (t.lower() for t in m.tags)]
        elif "key" in options:
            mods = [m for m in self.site.mods if m.key]
        else:
            self.warn(f"{{{{mods:{arg}}}}} needs slugs=, category=, tag= or key")
            return None
        if options.get("limit", "").isdigit():
            mods = mods[:int(options["limit"])]
        for m in mods:
            self.wiki.mod_links.append((self.where, m))
        return ("blk", ("mods", mods))

    def sc_quests(self, arg):
        groups = self.site.quests["groups"]
        key, _, value = arg.partition("=")
        only = value.strip() if key.strip() == "group" else None
        if only is not None:
            if not any(g["title"].lower() == only.lower() for g in groups):
                self.warn(f"unknown quest group '{only}'")
                return None
            if any(g.get("hidden") and g["title"].lower() == only.lower() for g in groups):
                self.warn(f"quest group '{only}' is a spoiler (data/spoilers.json) - not shown")
        return ("blk", ("quests", self.quest_groups(groups, only)))

    def quest_groups(self, groups, only):
        out, num = [], 0
        for g in groups:
            if g.get("hidden"):
                continue  # sealed: the website shows "A hidden part" without names
            chapters = []
            for ch in g["chapters"]:
                num += 1
                chapters.append({
                    "number": num, "title": ch.get("title") or ch.get("filename") or "Chapter",
                    "subtitle": join_text(ch.get("subtitle")), "description": truncate(join_text(ch.get("description")), 260),
                    "count": int(number(ch.get("quest_count"))),
                    "tasks": chips(ch.get("task_types"), self.site.task_labels),
                    "rewards": chips(ch.get("reward_types"), self.site.reward_labels),
                    "loot": bool(ch.get("has_loot_tables")),
                })
            if only is not None and g["title"].lower() != only.lower():
                continue
            out.append({"title": g["title"], "chapters": chapters, "quests": sum(c["count"] for c in chapters)})
        return out

    def sc_credits(self, arg):
        if arg.strip():
            self.warn("{{credits}} takes no arguments")
        authors = {}
        credited = 0
        for mod in self.site.mods:
            if not mod.authors:
                continue
            credited += 1
            for name in mod.authors:
                rec = authors.setdefault(name.casefold().strip(), (name.strip(), []))
                if mod not in rec[1]:
                    rec[1].append(mod)

        def sort_key(text):
            low = text.casefold()
            return (low.lstrip("[(@_-.'\" "), low)

        rows = [(name, sorted(mods, key=lambda m: sort_key(m.name))) for name, mods in
                sorted(authors.values(), key=lambda r: sort_key(r[0]))]
        return ("blk", ("credits", rows, len(self.site.mods) - credited))

    def sc_link(self, arg):
        key, _, label = arg.partition("|")
        key = key.strip()
        if key not in self.site.links:
            self.warn(f"unknown link key '{key}' (add it to data/links.json)")
        names = {"curseforge_project": "CurseForge", "discord": "Discord", "modrinth": "Modrinth", "github": "GitHub",
                 "bisect_hosting": "BisectHosting", "site_url": "Website"}
        text = label.strip() or names.get(key) or key.replace("_", " ").title()
        url = (self.site.links.get(key) or "").strip()
        if not url:
            return ("t", f"{text} (coming soon)")
        node = self.link([("t", text)], url)
        return node

    def sc_stat(self, arg):
        value = self.site.stats.get(arg.strip())
        if value is None:
            self.warn(f"unknown stat '{arg}'")
            return None
        return ("t", str(value))

    def sc_kbd(self, arg):
        plus = arg.endswith("++") or arg.strip() == "+"
        keys = [p.strip() for p in arg.split("+") if p.strip()]
        if plus:
            keys.append("+")
        return ("k", keys)

    def sc_icon(self, arg):
        return ("t", "")


def merge_text(nodes):
    out = []
    for n in nodes:
        if n[0] == "t":
            if not n[1]:
                continue
            if out and out[-1][0] == "t":
                out[-1] = ("t", out[-1][1] + n[1])
                continue
        out.append(n)
    return out


def join_text(value):
    if isinstance(value, list):
        return " ".join(str(v) for v in value)
    return str(value or "")


def chips(counts, mapping):
    if isinstance(counts, list):
        counts = {k: 1 for k in counts}
    if not isinstance(counts, dict) or not counts:
        return []

    def num(v):
        try:
            return int(v)
        except (TypeError, ValueError):
            return 0

    def label(key):
        return mapping.get(key) or key.replace("_", " ").replace(":", " ").strip().capitalize()

    return [label(str(k)) for k, v in sorted(counts.items(), key=lambda kv: (-num(kv[1]), kv[0]))]


# --------------------------------------------------------------------------- #
# The wiki: every page parsed, links and images resolved
# --------------------------------------------------------------------------- #

class Wiki:
    def __init__(self, source_dir):
        self.warnings = []
        self._seen = set()
        self.link_nodes = []   # (where, ["a", target, label]) for the anchor check
        self.mod_links = []    # (where, mod) from {{mods:}} grids
        self.images = {}       # image id (path below static/) -> times used
        self.source_dir = Path(source_dir)
        self.site = Source(source_dir, self.warn)
        site = self.site
        self.categories = [(n, i, d) for n, i, d in site.categories if any(m.category == n for m in site.mods)]
        if any(m.category == "Uncategorized" for m in site.mods):
            self.categories.append(("Uncategorized", "note", "Entries that have not been sorted into a category yet."))
        self.category_slugs = {slugify(n): n for n, _, _ in self.categories}
        self.page_ids = {p.slug for p in site.pages} | {"mods"} | {m.pid for m in site.mods} \
            | {f"mods/category/{s}" for s in self.category_slugs}
        for page in site.pages:
            md = Markdown(site, self, page.source, page, page.slug)
            page.blocks = md.parse(page.body)
            page.heading_ids = set(md.ids)
        for mod in site.mods:
            ids = {"official-description", "mentioned-in"}
            for field, attr in (("details_md", "details"), ("pack_notes", "notes")):
                if getattr(mod, field):
                    md = Markdown(site, self, f"mods/{mod.slug}", None, mod.pid)
                    setattr(mod, attr, md.parse(getattr(mod, field)))
                    ids |= set(md.ids)
            mod.heading_ids = ids
        self.heroes = {}
        for page in site.pages:
            hero = site.hero_of(page)
            self.heroes[page.slug] = self.image(hero, page.source) if hero else None
        self.check_links()

    def warn(self, message):
        if message not in self._seen:
            self._seen.add(message)
            self.warnings.append(message)

    # -- images ---------------------------------------------------------------- #

    def image(self, src, where):
        """Image id for a path relative to static/ (or None for an external/missing image)."""
        if not src or is_external(src) or src.startswith("data:"):
            return None
        rel = src.lstrip("/")
        if rel.startswith("static/"):
            rel = rel[len("static/"):]
        if not (self.site.root / "static" / rel).is_file():
            self.warn(f"[markdown] {where}: image not found: static/{rel}")
            return None
        self.images[rel] = self.images.get(rel, 0) + 1
        return rel

    # -- links ----------------------------------------------------------------- #

    def resolve_link(self, href, current, where):
        """('ext', url) or ('page', page id, anchor); None when the target does not exist."""
        if not href:
            return ("page", current, None)
        if href.startswith("#"):
            return ("page", current, href[1:])
        if is_external(href):
            site = self.site.site_url
            if site and re.match(re.escape(site) + r"(?:[/?#]|$)", href, re.I):
                href = href[len(site):]
            else:
                return ("ext", href)
        path, _, frag = href.partition("#")
        path = path.partition("?")[0].lstrip("/")
        if path.endswith(".md"):
            path = path[:-3]
        elif path.endswith(".html"):
            path = path[:-5]
        path = path.rstrip("/")
        if path in ("", "index"):
            pid = "index"
        elif path in ("mods", "mods/index"):
            pid = "mods"
        else:
            pid = path
        if pid not in self.page_ids and pid in self.site.redirects and self.site.redirects[pid] in self.page_ids:
            self.warn(f"[redirect] {where}: '{href}' is an old address, followed to {self.site.redirects[pid]}")
            pid = self.site.redirects[pid]
        if pid not in self.page_ids:
            self.warn(f"[dead-link] {where}: '{href}' points to no page")
            return None
        return ("page", pid, frag or None)

    def anchors_of(self, pid):
        if pid in self.site.page_by_slug:
            return self.site.page_by_slug[pid].heading_ids
        mod = self.site.mod_by_slug.get(pid[5:]) if pid.startswith("mods/") else None
        return mod.heading_ids if mod else set()

    def check_links(self):
        for where, node in self.link_nodes:
            target = node[1]
            if target[0] == "page" and target[2] and target[2] not in self.anchors_of(target[1]):
                if not (target[1] == "mods" or target[1].startswith("mods/category/")):
                    self.warn(f"[dead-anchor] {where}: '{target[1]}#{target[2]}' has no such section")
                node[1] = ("page", target[1], None)


# --------------------------------------------------------------------------- #
# Images: ffmpeg, at most 480 px wide, 256-colour palette PNG (the RGB PNG when that is smaller)
# --------------------------------------------------------------------------- #

def ffmpeg_png(src, dst, vf):
    cmd = ["ffmpeg", "-y", "-loglevel", "error", "-i", str(src), "-frames:v", "1", "-vf", vf, "-c:v", "png",
           "-compression_level", "9", "-fflags", "+bitexact", "-flags:v", "+bitexact", "-map_metadata", "-1",
           "-f", "image2", str(dst)]
    subprocess.run(cmd, check=True)


def convert_image(src):
    """PNG bytes of one site image (deterministic: bit-exact flags, fixed filter settings)."""
    scale = f"scale='min({IMAGE_MAX_WIDTH},iw)':-2:flags=lanczos"
    palette = f"{scale},split[a][b];[a]palettegen=max_colors=256:stats_mode=diff[p];[b][p]paletteuse=dither=floyd_steinberg"
    with tempfile.TemporaryDirectory() as tmp:
        best = None
        for name, vf in (("pal", palette), ("rgb", scale)):
            out = Path(tmp) / f"{name}.png"
            ffmpeg_png(src, out, vf)
            data = out.read_bytes()
            if best is None or len(data) < len(best):
                best = data
        return best


def image_names(ids):
    """image id -> bundle file name (the file stem, the whole path when two images share a stem)."""
    stems = {}
    for i in sorted(ids):
        stems.setdefault(Path(i).stem, []).append(i)
    names = {}
    for stem, group in stems.items():
        for i in group:
            names[i] = (stem if len(group) == 1 else slugify(i.rsplit(".", 1)[0])) + ".png"
    return names
