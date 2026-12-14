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
import importlib.util
import json
import re
import subprocess
import sys
import tempfile
import unicodedata
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import site_html  # noqa: E402

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
OUT = ROOT / "src/main/resources/wayfarerswelcome/wiki"
DEFAULT_SOURCE = Path(r"../Website_Nytheria")

SCREENSHOT_MAX_WIDTH = 640
# Home page images (docs/wiki-format.md section 8): each at most 1.5 x its size on the site at 1920 px.
HERO_WIDTH, POSTER_WIDTH, LOCKUP_WIDTH, FOOTER_LOCKUP_WIDTH, PLATE_WIDTH, SKY_WIDTH = 1600, 960, 990, 390, 800, 960
SKY_CROP = "1920:680:0:400"  # the lower part of night_1920.webp: the footer's sky shows rows around 70 % of the picture
ICON_SIZE = 32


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
        self.file = raw.get("file") or ""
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
        self.hub_group_rules = read_json(self.root / "data/hub_groups.json", {})
        self.links = {k: (v if isinstance(v, str) else "") for k, v in read_json(self.root / "data/links.json", {}).items()}
        self.site_url = self.links.get("site_url", "").rstrip("/")
        self.redirects = self._redirects()
        # temporary direct downloads: {{dl:key}} and {{downloads}}, as generator/downloads.py does them
        self.dl = load_module(gen / "downloads.py")
        self.downloads = read_json(self.root / "data/downloads.json", {})
        for key, part in (("direct_client", "client"), ("direct_server", "server")):
            self.links[key] = (self.downloads.get(part) or {}).get("url") or ""
        self.download_cards = py_literal(gen / "components.py", "DOWNLOAD_CARDS")
        self.download_curseforge = py_literal(gen / "components.py", "DOWNLOAD_CURSEFORGE")
        self.mods = self._load_mods()
        self.mod_by_slug = {m.slug: m for m in self.mods}
        self.quests = self._load_quests()
        self.pages = self._load_pages()
        self.page_by_slug = {p.slug: p for p in self.pages}
        self.home = self.page_by_slug.get("index")
        self.stats = self._stats()

    def hub_groups(self, section, slugs):
        """The hub's pages as [(group title, [slug, ...]), ...] after data/hub_groups.json (the site's hub_groups()), or None when
        the hub has no rules (one flat list). First matching rule wins; the mod list is 'mods/index' there; pages in no rule end
        up in 'More'; 'by': 'mod_category' makes one group per mod category."""
        rules = self.hub_group_rules.get(section)
        if not isinstance(rules, list) or not rules:
            return None
        cat_index = {n: i for i, (n, _, _) in enumerate(self.categories)}
        buckets = {}
        for slug in slugs:
            site_slug = "mods/index" if slug == "mods" else slug
            for r, rule in enumerate(rules):
                if not any(fnmatch.fnmatchcase(site_slug, pat) for pat in rule.get("match", [])):
                    continue
                if rule.get("by") == "mod_category":
                    title = (rule.get("overrides") or {}).get(site_slug) or self._page_mod_category(site_slug) or rule.get("fallback", "More")
                    key = (r, cat_index.get(title, len(cat_index)), title)
                else:
                    title = rule.get("title", "")
                    key = (r, 0, title)
                break
            else:
                title, key = "More", (len(rules), 0, "More")
            buckets.setdefault(key, (title, []))[1].append(slug)
        return [buckets[k] for k in sorted(buckets)]

    def _page_mod_category(self, slug):
        """Category of the mod behind a mod-<name> page (exact slug, else a slug that starts with <name>)."""
        name = slug[4:] if slug.startswith("mod-") else slug
        mod = self.mod_by_slug.get(name) or next((m for m in self.mods if m.slug.startswith(name + "-")), None)
        return mod.category if mod else ""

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
            text = self.dl.expand(path.read_text(encoding="utf-8"), self.downloads,
                                  lambda msg: self.warn(f"[content] {path.name}: {msg}"))
            meta, body = parse_front_matter(text)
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

    def hero_of(self, page):
        return page.hero or self.hub_heroes.get(page.section, "")


def load_module(path):
    """A site generator module without imports of its own, run as it is (nothing is written next to it)."""
    spec = importlib.util.spec_from_file_location(f"site_{path.stem}", path)
    mod = importlib.util.module_from_spec(spec)
    sys.dont_write_bytecode = True
    spec.loader.exec_module(mod)
    return mod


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
BLOCK_SHORTCODE_RE = re.compile(r"^\s*\{\{\s*(mods|quests|downloads)\b[^{}]*\}\}\s*$")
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
            if g.get("hidden"):  # sealed: the website shows "A hidden part" without names
                if only is None or g["title"].lower() == only.lower():
                    out.append({"hidden": True})
                continue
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

    def sc_downloads(self, arg):
        if arg.strip():
            self.warn("{{downloads}} takes no arguments")
        values = self.site.dl.values(self.site.downloads)
        items = []
        for c in self.site.download_cards:
            url = self.site.links.get(c["key"])
            if not url:
                continue
            meta = f'v{values["version"]} · ZIP · about {values[c["part"] + ".mb"]} MB'
            items.append((None, [("p", [("b", [("t", c["title"])]), ("t", f': {c["text"]} '),
                                        self.link([("t", c["button"])], url), ("t", f" ({meta}). "),
                                        self.link([("t", c["more"])], c["more_href"])])]))
        if not items:
            return None
        blocks = [("list", False, 1, items)]
        url = self.site.links.get("curseforge_project")
        if url:
            blocks.append(("p", [("t", self.site.download_curseforge + " "),
                                 self.link([("t", "Nytheria on CurseForge")], url)]))
        return ("blk", ("downloads", blocks))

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
        if path.startswith("quests/"):  # the website's Quest Guide is not bundled: link to it online
            return ("ext", f"{self.site.site_url}/{path}.html" + (f"#{frag}" if frag else ""))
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
# Images: ffmpeg, palette PNG (the RGB PNG when that is smaller)
# --------------------------------------------------------------------------- #

def ffmpeg_png(src, dst, vf):
    cmd = ["ffmpeg", "-y", "-loglevel", "error", "-i", str(src), "-frames:v", "1", "-vf", vf, "-c:v", "png",
           "-compression_level", "9", "-fflags", "+bitexact", "-flags:v", "+bitexact", "-map_metadata", "-1",
           "-f", "image2", str(dst)]
    subprocess.run(cmd, check=True)


def convert_image(src, icon=False, width=SCREENSHOT_MAX_WIDTH, crop=None):
    """PNG bytes of one site image (deterministic: bit-exact flags, fixed filter settings).

    Screenshots: at most `width` wide (default SCREENSHOT_MAX_WIDTH, after an optional ffmpeg crop "w:h:x:y"), 256 colours,
    floyd_steinberg. Mod icons: fit into ICON_SIZE, area filter (an exact upscale of pixel art comes back as the original
    pixels), 128 colours, no dither."""
    if icon:
        scale = f"scale='min({ICON_SIZE},iw)':'min({ICON_SIZE},ih)':force_original_aspect_ratio=decrease:flags=area"
        palette = f"{scale},split[a][b];[a]palettegen=max_colors=128[p];[b][p]paletteuse=dither=none"
    else:
        scale = ("crop=" + crop + "," if crop else "") + f"scale='min({width},iw)':-2:flags=lanczos"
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


def png_size(data):
    return int.from_bytes(data[16:20], "big"), int.from_bytes(data[20:24], "big")


# --------------------------------------------------------------------------- #
# Emitter: the tree -> the bundle of docs/wiki-format.md
# --------------------------------------------------------------------------- #

EXTRA_CHARS = set("–—‘’“”•…€")
CHAR_MAP = {" ": " ", "→": "->", "ω": "w", "️": "", "‍": ""}
TYPE_LABELS = {"mod": "Mod", "resourcepack": "Resource Pack", "shader": "Shader", "datapack": "Data Pack"}
ENV_LABELS = {"client": "Client", "server": "Server", "both": "Client & Server", "unknown": "Unknown"}
SUMMARY_LIMIT = 180


def clean(text, collapse=True):
    """Only characters the guide fonts have: Latin-1, dashes, curly quotes, bullet, ellipsis, euro. Other symbols are dropped."""
    out, dropped = [], False
    for ch in text:
        if ch in CHAR_MAP:
            out.append(CHAR_MAP[ch])
            dropped = dropped or CHAR_MAP[ch] == ""
            continue
        o = ord(ch)
        if ch == "\n" or 0x20 <= o <= 0x7e or 0xa1 <= o <= 0xff or ch in EXTRA_CHARS:
            out.append(ch)
        else:
            dropped = True
    result = "".join(out)
    return re.sub(r" {2,}", " ", result) if dropped and collapse else result


def one_line(text):
    return re.sub(r"\s+", " ", clean(text)).strip()


def escape_text(text, cell=False):
    text = re.sub(r"([\\*\[\]`~])", r"\\\1", clean(text, True))
    text = re.sub(r"(https?)://", r"\1\\://", text)
    return text.replace("|", "\\|") if cell else text


def guard_line(line):
    """Escapes a first character that would start a block."""
    if re.match(r"[#>|:\-+]", line) or re.match(r"_{3,}", line):
        return "\\" + line
    m = re.match(r"(\d{1,9})([.)])\s", line)
    return line[:m.end(1)] + "\\" + line[m.end(1):] if m else line


def guard(text):
    return "\\\n".join(guard_line(part) for part in text.split("\\\n"))


class Emitter:
    def __init__(self, wiki):
        self.wiki = wiki
        self.site = wiki.site
        self.files = {}      # bundle path -> bytes
        self.images = {}     # image id -> (bundle path, w, h)
        self.todo = {}       # bundle path -> (source path, icon, width, crop)
        self.home_raw = None

    def warn(self, message):
        self.wiki.warn(message)

    # -- images ---------------------------------------------------------------- #

    def want_image(self, image_id, icon=False, out_path=None):
        """Registers an image for conversion; its (path, w, h) is known after convert_all()."""
        if image_id is None or image_id in self.images:
            return
        path = out_path if icon else re.sub(r"\.[A-Za-z0-9]+$", "", image_id) + ".png"
        self.todo[path] = (self.site.root / "static" / image_id, icon, SCREENSHOT_MAX_WIDTH, None)
        self.images[image_id] = (path, 0, 0)

    def convert_all(self):
        from concurrent.futures import ThreadPoolExecutor
        items = sorted(self.todo.items())
        with ThreadPoolExecutor(max_workers=8) as pool:
            results = list(pool.map(lambda kv: convert_image(kv[1][0], kv[1][1], kv[1][2], kv[1][3]), items))
        sizes = {}
        for (path, _), data in zip(items, results):
            self.files[path] = data
            sizes[path] = png_size(data)
        self.images = {i: (p, *sizes[p]) for i, (p, _, _) in self.images.items()}
        self.sizes = sizes

    def image_obj(self, image_id):
        path, w, h = self.images[image_id]
        return {"path": path, "w": w, "h": h}

    # -- inline ---------------------------------------------------------------- #

    def url(self, target, cell=False):
        if target[0] == "ext":
            url = target[1].replace(" ", "%20").replace("(", "%28").replace(")", "%29")
            return url.replace("|", "%7C") if cell else url
        slug, anchor = target[1], target[2]
        return f"wiki:{slug}" + (f"#{anchor}" if anchor else "")

    def inl(self, nodes, cell=False, flat=False):
        out = []
        for n in nodes:
            kind = n[0]
            if kind == "t":
                if "{{" in n[1]:
                    self.warn(f"[unresolved] text still holds a shortcode: {n[1][:60]}")
                out.append(escape_text(n[1], cell))
            elif kind in ("b", "i", "s"):
                inner = self.inl(n[1], cell, flat)
                lead = inner[:len(inner) - len(inner.lstrip())]
                trail = inner[len(inner.rstrip()):]
                core = inner.strip()
                mark = {"b": "**", "i": "*", "s": "~~"}[kind]
                out.append(f"{lead}{mark}{core}{mark}{trail}" if core else inner)
            elif kind == "c":
                code = clean(n[1], False)
                run = max([len(r) for r in re.findall(r"`+", code)] + [0]) + 1
                pad = " " if code.startswith("`") or code.endswith("`") else ""
                out.append(f"{'`' * run}{pad}{code}{pad}{'`' * run}")
            elif kind == "br":
                out.append(" " if cell or flat else "\\\n")
            elif kind == "k":
                out.append("+".join(f"[[{clean(k)}]]" for k in n[1]))
            elif kind == "a":
                label = self.inl(n[2], cell, True)
                out.append(f"[{label.strip() or escape_text(n[1][1])}]({self.url(n[1], cell)})")
            elif kind == "img":
                out.append(escape_text(n[2], cell))
            elif kind == "blk":
                self.warn("[markdown] a block shortcode sits inside a line of text")
        return "".join(out)

    # -- blocks ---------------------------------------------------------------- #

    def blocks(self, blocks, depth=0, in_callout=False):
        """List of text chunks (one per block, a list may give several); the caller joins them with blank lines."""
        out = []
        for b in blocks:
            out.extend(self.block(b, depth, in_callout))
        return out

    def block(self, b, depth, in_callout):
        kind = b[0]
        if kind == "h":
            text = self.inl(b[2], flat=True).strip()
            if in_callout:
                return [f"**{text}**"] if text else []
            level = min(4, max(2, b[1]))
            return [f"{'#' * level} {text} {{#{b[3]}}}"]
        if kind == "p":
            text = guard(self.inl(b[1]).strip())
            return [text] if text else []
        if kind == "hr":
            return ["---"]
        if kind == "code":
            code = clean(b[2], False)
            fence = "`" * max(3, max([len(r) for r in re.findall(r"^`+", code, re.M)] + [0]) + 1)
            return [f"{fence}{b[1]}\n{code}\n{fence}"]
        if kind == "quote":
            lines = []
            for x in b[1]:
                if x[0] != "p":
                    self.warn("[format] a blockquote holds more than paragraphs; shown as text")
                    x = ("p", [("t", flat_text(x[2]) if x[0] == "h" else "")])
                lines += ["> " + ln for ln in guard(self.inl(x[1]).strip()).split("\n")] + [">"]
            return ["\n".join(lines[:-1])] if lines else []
        if kind == "fig":
            info = self.images.get(b[1]) if b[1] else None
            if info is None:
                return [escape_text(b[2])] if b[2] else []
            path, w, h = info
            alt = re.sub(r"[\[\]]", "", clean(b[2]))
            cap = self.inl(b[3], flat=True).strip().replace('"', "'")
            return [f'![{alt}]({path} ={w}x{h}' + (f' "{cap}")' if cap else ")")]
        if kind == "table":
            return [self.table(b)]
        if kind == "callout":
            return [self.callout(b, depth)]
        if kind == "list":
            return self.list(b)
        if kind == "downloads":
            return self.blocks(b[1], depth, in_callout)
        if kind == "mods":
            return [self.mod_bullets(b[1])]
        if kind == "quests":
            return self.quests(b[1], in_callout)
        if kind == "credits":
            return self.credits(b)
        raise ValueError(f"unknown block {kind}")

    def table(self, b):
        aligns = [{"center": ":---:", "right": "---:", "": "---", "left": "---"}[a] for a in b[1]]

        def row(cells):
            return "| " + " | ".join(self.inl(c, cell=True).strip() for c in cells) + " |"

        return "\n".join([row(b[2]), "|" + "|".join(aligns) + "|"] + [row(r) for r in b[3]])

    def callout(self, b, depth):
        kind, title = b[1], one_line(flat_text(b[2]))
        if depth >= 2:
            self.warn("[format] a callout nested deeper than two levels")
        head = f":::{kind}" + ("" if title == CALLOUT_TITLES[kind] else f" {title}")
        body = self.blocks(b[3], depth + 1, True)
        return "\n".join([head, "\n\n".join(body), ":::"]) if body else f"{head}\n:::"

    def list(self, b):
        """Chunks: the list; a block that cannot sit inside an item ends the list and the next items start a new one."""
        ordered, number = b[1], b[2]
        chunks, lines = [], []
        for task, blocks in b[3]:
            item, extras = self.item(ordered, number, task, blocks, 0)
            lines.extend(item)
            number += 1
            if extras:
                chunks.append("\n".join(lines))
                lines = []
                chunks.extend(extras)
        if lines:
            chunks.append("\n".join(lines))
        return chunks

    def item(self, ordered, number, task, blocks, depth):
        pad = "  " * depth
        text, nested, extras = [], [], []
        for x in blocks:
            if x[0] == "p" and not nested:
                text.append(self.inl(x[1]).strip())
            elif x[0] == "list":
                nested.append(x)
            else:
                extras.extend(self.block(x, 0, False))
        mark = f"{number}. " if ordered else "- "
        box = "" if task is None else "[x] " if task else "[ ] "
        body = " ".join(text).replace("\\\n", "\\\n" + pad + "  ")
        lines = [f"{pad}{mark}{box}{body}".rstrip() if body else f"{pad}{mark}".rstrip()]
        for sub in nested:
            n = sub[2]
            for t2, bl2 in sub[3]:
                inner, ex2 = self.item(sub[1], n, t2, bl2, depth + 1)
                lines.extend(inner)
                extras.extend(ex2)
                n += 1
        return lines, extras

    # -- shortcode blocks ------------------------------------------------------ #

    def mod_bullets(self, mods):
        if not mods:
            return "*No entries yet.*"
        lines = []
        for m in mods:
            summary = one_line(truncate(m.blurb, SUMMARY_LIMIT)) or "No description available."
            lines.append(f"- [{escape_text(m.name)}](wiki:{m.pid}): {escape_text(summary)}")
        return "\n".join(lines)

    def quests(self, groups, in_callout):
        out = []
        for g in groups:
            if g.get("hidden"):
                out.append(":::note A hidden part\nIt appears in your book when you reach it.\n:::")
                continue
            title = escape_text(g["title"])
            out.append(f"**{title}**" if in_callout else f"#### {title} {{#quests-{slugify(g['title'])}}}")
            n = len(g["chapters"])
            out.append(f"*{n} chapter{'' if n == 1 else 's'}, {g['quests']} quest{'' if g['quests'] == 1 else 's'}*")
            rows = ["| No. | Chapter | Quests |", "|--:|---|--:|"]
            for c in g["chapters"]:
                cell = f"**{escape_text(c['title'], True)}**" + (f": {escape_text(c['subtitle'], True)}" if c["subtitle"] else "")
                rows.append(f"| {c['number']:02d} | {cell} | {c['count']} |")
            out.append("\n".join(rows))
        return out

    def credits(self, b):
        rows, uncredited = b[1], b[2]
        groups = {}
        for name, mods in rows:
            low = name.casefold().lstrip("[(@_-.'\" ")
            first = (low[:1] or "#").upper()
            groups.setdefault(first if "A" <= first <= "Z" else "#", []).append((name, mods))
        entries = len({m.slug for _, ms in rows for m in ms})
        note = f" {uncredited} without author information {'is' if uncredited == 1 else 'are'} not listed." if uncredited else ""
        out = [f"*{len(rows)} authors, {entries} entries.{note}*"]
        for letter in sorted(groups, key=lambda x: (x == "#", x)):
            anchor = "other" if letter == "#" else letter.lower()
            out.append(f"### {'Other' if letter == '#' else letter} {{#credits-{anchor}}}")
            lines = []
            for name, mods in groups[letter]:
                links = ", ".join(f"[{escape_text(m.name)}](wiki:{m.pid})" for m in mods)
                lines.append(f"- {escape_text(name)}: {links}")
            out.append("\n".join(lines))
        return out

    # -- pages ----------------------------------------------------------------- #

    def front(self, title, slug, section, summary=""):
        lines = ["---", f"title: {one_line(title)}", f"slug: {slug}", f"section: {one_line(section)}"]
        if summary:
            lines.append(f"summary: {one_line(summary)}")
        return "\n".join(lines + ["---"]) + "\n"

    def page_file(self, slug, title, section, summary, blocks):
        return self.front(title, slug, section, summary) + "\n\n".join(self.blocks(blocks)) + "\n"

    def mod_list_file(self):
        parts = []
        for name, _, _ in self.wiki.categories:
            mods = sorted((m for m in self.site.mods if m.category == name), key=lambda m: (not m.key, m.name.lower()))
            parts.append(f"## {escape_text(name)} {{#{slugify(name)}}}\n\n{self.mod_bullets(mods)}")
        return self.front("Mods", "mods", "Mods") + "\n\n".join(parts) + "\n"

    def mod_file(self, mod):
        parts = [guard(escape_text(mod.blurb)) or "No description available."]
        if mod.notes:
            parts.append(":::note In Nytheria\n" + "\n\n".join(self.blocks(mod.notes, 1, True)) + "\n:::")
        parts.extend(self.blocks(mod.details))
        if mod.mentions:
            ordered = sorted(mod.mentions, key=lambda p: (not p.is_home, p.title.casefold()))
            bullets = "\n".join(f"- [{escape_text('Home' if p.is_home else p.title)}](wiki:{p.slug})" for p in ordered)
            parts.append(f"## Mentioned in {{#mentioned-in}}\n\n{bullets}")
        links = [(label, url) for label, url in (("CurseForge", mod.curseforge_url), ("Wiki / Docs", mod.wiki_url),
                                                 ("Source code", mod.source_url)) if url]
        if links:
            bullets = "\n".join(f"- [{label}]({self.url(('ext', url))})" for label, url in links)
            parts.append(f"## Links {{#links}}\n\n{bullets}")
        return self.front(mod.name, mod.pid, "Mods") + "\n\n".join(parts) + "\n"

    # -- the whole bundle ------------------------------------------------------ #

    def build(self):
        site, wiki = self.site, self.wiki
        for page in site.pages:
            if site.hero_of(page) and not page.is_home:
                self.want_image(wiki.heroes[page.slug])
        for hub in site.section_order:
            self.want_image(wiki.image(site.hub_heroes.get(hub, ""), "hub hero"))
        self.want_figures()
        for mod in site.mods:
            if mod.icon and (site.root / "static" / mod.icon).is_file():
                self.want_image(mod.icon, True, f"img/mods/{mod.slug}.png")
        self.plan_home()
        self.convert_all()
        for page in site.pages:
            self.files[f"pages/{page.slug}.md"] = self.page_file(page.slug, page.title, "" if page.is_home else page.section,
                                                                  page.summary, page.blocks).encode("utf-8")
        self.files["pages/mods.md"] = self.mod_list_file().encode("utf-8")
        for mod in site.mods:
            self.files[f"pages/mods/{mod.slug}.md"] = self.mod_file(mod).encode("utf-8")
        self.files["index.json"] = self.index_json().encode("utf-8")
        home = self.site_json()
        if home:
            self.files["site.json"] = home.encode("utf-8")
        return self.files

    # -- home page and footer: site.json ---------------------------------------- #

    def home_image(self, src, where, width=None, out=None, crop=None):
        """Registers an image named as the built page names it ('assets/img/...'); returns its bundle path, or None.
        Without a width it is the 640 px screenshot the pages use, else its own PNG `out` of that width."""
        image_id = self.wiki.image(src[len("assets/"):] if src.startswith("assets/") else src, where)
        if image_id is None:
            return None
        if width is None:
            self.want_image(image_id)
            return re.sub(r"\.[A-Za-z0-9]+$", "", image_id) + ".png"
        self.todo[out] = (self.site.root / "static" / image_id, False, width, crop)
        return out

    def plan_home(self):
        """Reads site/index.html and registers its images; the rest happens in site_json() once the PNGs exist."""
        path = self.site.root / "site" / "index.html"
        if not path.is_file():
            self.warn("[home] site/index.html not found: the bundle has no home page data (site.json)")
            return
        home, footer = site_html.parse_home(site_html.parse(path.read_text(encoding="utf-8")))
        hero = home["hero"]
        hero["image"] = self.home_image(hero["image"], "home hero", HERO_WIDTH, "img/home/hero.png")
        hero["logo"] = self.home_image(hero["logo"], "home logo", LOCKUP_WIDTH, "img/home/lockup.png")
        for b in home["beats"]:
            if b["kind"] == "beat":
                b["images"] = [self.home_image(i, "home " + b["id"]) for i in b["images"]]
            elif b["kind"] == "plate":
                b["image"] = self.home_image(b["image"], "home plate", PLATE_WIDTH, "img/home/plate.png")
            else:
                b["image"] = self.home_image(b["image"], "home trailer", POSTER_WIDTH, "img/home/trailer.png")
        footer["logo"] = self.home_image(footer["logo"], "footer logo", FOOTER_LOCKUP_WIDTH, "img/home/footer-lockup.png")
        footer["sky"] = self.home_image("assets/brand/night_1920.webp", "footer sky", SKY_WIDTH, "img/home/footer-sky.png", SKY_CROP)
        self.home_raw = (home, footer)

    def target(self, href, where):
        """A site address as a bundle link target ('wiki:slug#id' or an https address), '' when it points nowhere."""
        resolved = self.wiki.resolve_link(href, "index", where)
        return self.url(resolved) if resolved else ""

    def png(self, path):
        if not path:
            return None
        w, h = png_size(self.files[path])
        return {"path": path, "w": w, "h": h}

    def runs(self, runs, where):
        """Inline runs of the built page as {"t", "b"?, "link"?} (a link run holds a bundle link target)."""
        out = []
        for r in runs:
            run = {"t": clean(r["t"])}
            if r["b"]:
                run["b"] = True
            if r["href"]:
                run["link"] = self.target(r["href"], where)
            out.append(run)
        return out

    def site_json(self):
        """The home page (hero, numbers, beats) and the footer every page ends with, from the built site/index.html."""
        if not self.home_raw:
            return None
        home, footer = self.home_raw
        dump = lambda o: json.dumps(o, ensure_ascii=False)  # noqa: E731
        link = lambda l, where: {"label": one_line(l["label"]), "target": self.target(l["href"], where)}  # noqa: E731
        hero = home["hero"]
        out_hero = {"image": self.png(hero["image"]), "logo": self.png(hero["logo"]), "pitch": one_line(hero["pitch"]),
                    "primary": link(hero["primary"], "home hero"),
                    "secondary": dict(link(hero["secondary"], "home hero"), note=one_line(hero["secondary"]["note"])),
                    "install": link(hero["install"], "home hero"), "meta": one_line(hero["meta"]), "credit": one_line(hero["credit"])}
        beats = []
        for b in home["beats"]:
            if b["kind"] == "beat":
                where = "home " + b["id"]
                beats.append({"kind": "beat", "id": b["id"], "flip": b["flip"], "eyebrow": one_line(b["eyebrow"]),
                              "title": one_line(b["title"]), "paragraphs": [one_line(p) for p in b["paragraphs"]],
                              "note": one_line(b["note"]), "affiliate": one_line(b["affiliate"]),
                              "steps": [self.runs(r, where) for r in b["steps"]],
                              "links": [dict(link(l, where), button=l["button"]) for l in b["links"]],
                              "images": [self.png(i) for i in b["images"]], "caption": one_line(b["caption"])})
            elif b["kind"] == "plate":
                beats.append({"kind": "plate", "image": self.png(b["image"])})
            else:
                beats.append({"kind": "trailer", "title": one_line(b["title"]), "image": self.png(b["image"]),
                              "label": one_line(b["label"]), "note": one_line(b["note"]),
                              "target": self.target(b["href"], "home trailer")})
        columns = [{"title": one_line(c["title"]),
                    "links": [dict(link(l, "footer"), tag=one_line(l["tag"])) for l in c["links"]]} for c in footer["columns"]]
        out_footer = {"logo": self.png(footer["logo"]), "sky": self.png(footer["sky"]), "tagline": one_line(footer["tagline"]),
                      "columns": columns, "credits": self.runs(footer["credits"], "footer"), "disclaimer": one_line(footer["disclaimer"]),
                      "built": one_line(footer["built"])}
        numbers = [{"n": one_line(n["n"]), "label": one_line(n["label"])} for n in home["numbers"]]
        lines = ["{", '  "format": 1,', '  "home": {', f'    "hero": {dump(out_hero)},', f'    "numbers": {dump(numbers)},',
                 '    "beats": [', ",\n".join("      " + dump(b) for b in beats), "    ]", "  },", f'  "footer": {dump(out_footer)}', "}"]
        return "\n".join(lines) + "\n"

    def want_figures(self):
        def walk(blocks):
            for b in blocks:
                if b[0] == "fig":
                    self.want_image(b[1])
                elif b[0] == "list":
                    for _, bs in b[3]:
                        walk(bs)
                elif b[0] == "callout":
                    walk(b[3])
                elif b[0] == "quote":
                    walk(b[1])
        for page in self.site.pages:
            walk(page.blocks)
        for mod in self.site.mods:
            walk(mod.details)
            walk(mod.notes)

    def built_date(self):
        """Date of the website's last commit (the same on every run), else of its newest content file."""
        try:
            out = subprocess.run(["git", "-C", str(self.site.root), "log", "-1", "--format=%cs"], capture_output=True,
                                 text=True, check=True).stdout.strip()
            if out:
                return out
        except (OSError, subprocess.CalledProcessError):
            pass
        import datetime
        newest = max((p.stat().st_mtime for p in (self.site.root / "content").glob("*.md")), default=0)
        return datetime.date.fromtimestamp(newest).isoformat()

    def index_json(self):
        site = self.site
        dump = lambda o: json.dumps(o, ensure_ascii=False)  # noqa: E731
        whole = lambda x: int(x) if float(x).is_integer() else x  # noqa: E731
        by_section = {}
        for p in sorted((p for p in site.pages if not p.is_home), key=lambda p: (p.order, p.title.lower())):
            by_section.setdefault(p.section, []).append(p.slug)
        by_section.setdefault("Mods", []).insert(0, "mods")
        names = site.section_order + sorted(s for s in by_section if s not in site.section_order)
        names = [s for s in names if s in by_section]
        sections = [{"name": s, "icon": site.section_icons.get(s, ""), "pages": by_section[s]} for s in names]
        for sec in sections:
            groups = site.hub_groups(sec["name"], sec["pages"])
            if groups:
                sec["groups"] = [{"title": title, "pages": members} for title, members in groups]
        entries = []

        def page_entry(slug, title, section, order, summary, icon, hero):
            return {"slug": slug, "title": one_line(title), "section": section, "order": whole(order),
                    "summary": one_line(summary), "icon": icon, "hero": self.image_obj(hero) if hero else None}

        if site.home:
            entries.append(page_entry("index", site.home.title, "", site.home.order, site.home.summary, site.home.icon, None))
        for s in names:
            for slug in by_section[s]:
                if slug == "mods":
                    hero = self.wiki.image(site.hub_heroes.get(s, ""), "hub hero")
                    text = f"All {len(site.mods)} mods, resource packs and shaders in Nytheria."
                    entries.append(page_entry("mods", "Mods", s, -1, text, "chest", hero))
                else:
                    p = site.page_by_slug[slug]
                    entries.append(page_entry(slug, p.title, s, p.order, p.summary, p.icon, self.wiki.heroes[slug]))
        mods = []
        for m in site.mods:
            has_icon = bool(m.icon) and m.icon in self.images
            mods.append({"slug": m.slug, "name": one_line(m.name), "authors": [one_line(a) for a in m.authors],
                         "category": m.category, "type": m.type, "environment": m.environment, "version": one_line(m.version),
                         "summary": one_line(m.blurb), "custom": m.made_for_nytheria, "key": m.key,
                         "icon": self.image_obj(m.icon) if has_icon else None, "mod_id": one_line(m.mod_id),
                         "file": one_line(m.file), "tags": [one_line(t) for t in m.tags],
                         "links": [{"label": label, "url": url} for label, url in
                                   (("CurseForge", m.curseforge_url), ("Wiki / Docs", m.wiki_url), ("Source code", m.source_url)) if url],
                         "description": one_line(m.description) if m.summary and one_line(m.description) != one_line(m.summary) else ""})
        lines = ["{", '  "format": 1,', f'  "built": {dump(self.built_date())},', f'  "source": {dump(site.site_url)},',
                 '  "sections": [', ",\n".join("    " + dump(s) for s in sections), "  ],",
                 '  "pages": [', ",\n".join("    " + dump(e) for e in entries), "  ],",
                 '  "mods": [', ",\n".join("    " + dump(e) for e in mods), "  ]", "}"]
        return "\n".join(lines) + "\n"


# --------------------------------------------------------------------------- #
# Main
# --------------------------------------------------------------------------- #

def verify(wiki, files):
    """Checks the written bundle itself: every wiki: link and anchor, every image, characters, balanced callouts."""
    ids = {}
    for path, data in files.items():
        if path.startswith("pages/"):
            ids[path[6:-3]] = set(re.findall(r"\{#([A-Za-z0-9_-]+)\}", data.decode("utf-8")))
    index = json.loads(files["index.json"].decode("utf-8"))
    listed = {p["slug"] for p in index["pages"]} | {"mods/" + m["slug"] for m in index["mods"]}
    for slug in sorted(listed ^ set(ids)):
        wiki.warn(f"[bundle] page {slug} is in index.json or in pages/ but not in both")
    for entry in index["pages"] + index["mods"]:
        img = entry.get("hero") if "hero" in entry else entry.get("icon")
        if img and img["path"] not in files:
            wiki.warn(f"[bundle] image missing: {img['path']}")
    if "site.json" in files:
        text = files["site.json"].decode("utf-8")
        for path in re.findall(r'"path": "([^"]+)"', text):
            if path not in files:
                wiki.warn(f"[bundle] site.json: image missing: {path}")
        for slug, anchor in re.findall(r'"(?:target|link)": "wiki:([a-z0-9/-]+)(?:#([A-Za-z0-9_-]+))?"', text):
            if slug not in ids:
                wiki.warn(f"[bundle] site.json: link to missing page {slug}")
            elif anchor and anchor not in ids[slug]:
                wiki.warn(f"[bundle] site.json: link to missing section {slug}#{anchor}")
        if '"target": ""' in text or '"link": ""' in text:
            wiki.warn("[bundle] site.json: a link points nowhere")
        bad = {c for c in text if ord(c) > 255 and c not in EXTRA_CHARS or 0x7f <= ord(c) <= 0xa0}
        if bad:
            wiki.warn(f"[bundle] site.json: characters the font lacks: {''.join(sorted(bad))}")
    for path, data in sorted(files.items()):
        if not path.startswith("pages/"):
            continue
        text = data.decode("utf-8")
        body = re.sub(r"^```.*?^```", "", text, flags=re.S | re.M)
        for slug, anchor in re.findall(r"\]\(wiki:([a-z0-9/-]+)(?:#([A-Za-z0-9_-]+))?\)", body):
            if slug not in ids:
                wiki.warn(f"[bundle] {path}: link to missing page {slug}")
            elif anchor and anchor not in ids[slug]:
                wiki.warn(f"[bundle] {path}: link to missing section {slug}#{anchor}")
        for img, w, h in re.findall(r"!\[[^\]]*\]\(([^\s)]+) =(\d+)x(\d+)", body):
            if img not in files or png_size(files[img]) != (int(w), int(h)):
                wiki.warn(f"[bundle] {path}: image {img} missing or of another size")
        opens = len(re.findall(r"^\s*:::[a-z]+", body, re.M))
        closes = len(re.findall(r"^\s*:::\s*$", body, re.M))
        if opens != closes:
            wiki.warn(f"[bundle] {path}: {opens} callouts opened, {closes} closed")
        for needle in ("{{", "<!--", "](wiki:)", "](#"):
            if needle in body:
                wiki.warn(f"[bundle] {path}: contains '{needle}'")
        bad = {c for c in text if ord(c) > 255 and c not in EXTRA_CHARS or 0x7f <= ord(c) <= 0xa0}
        if bad:
            wiki.warn(f"[bundle] {path}: characters the font lacks: {''.join(sorted(bad))}")


def build_bundle(source):
    wiki = Wiki(source)
    emitter = Emitter(wiki)
    files = emitter.build()
    verify(wiki, files)
    return wiki, emitter, files


def disk_files(folder):
    return {p.relative_to(folder).as_posix(): p for p in folder.rglob("*") if p.is_file()} if folder.is_dir() else {}


def report(wiki, files):
    pages = [p for p in files if p.startswith("pages/") and not p.startswith("pages/mods/")]
    mods = [p for p in files if p.startswith("pages/mods/")]
    imgs = [p for p in files if p.startswith("img/")]
    icons = [p for p in imgs if p.startswith("img/mods/")]
    size = lambda names: sum(len(files[n]) for n in names)  # noqa: E731
    print(f"{len(pages)} pages ({size(pages) // 1024} KB), {len(mods)} mod pages ({size(mods) // 1024} KB), "
          f"{len(imgs)} images ({size(imgs) / 1048576:.2f} MB, of them {len(icons)} mod icons {size(icons) // 1024} KB), "
          f"index.json {len(files['index.json']) // 1024} KB, total {sum(len(d) for d in files.values()) / 1048576:.2f} MB")
    print(f"{len(wiki.warnings)} warnings")
    for w in wiki.warnings:
        print("  " + w)


def main():
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("--check", action="store_true", help="exit 1 if a fresh build differs from the files on disk")
    ap.add_argument("--source", default=str(DEFAULT_SOURCE), help="website checkout (default %(default)s)")
    args = ap.parse_args()
    wiki, _, files = build_bundle(args.source)
    on_disk = disk_files(OUT)
    if args.check:
        bad = [f"missing or changed: {p}" for p, data in sorted(files.items()) if p not in on_disk or on_disk[p].read_bytes() != data]
        bad += [f"stale file: {p}" for p in sorted(on_disk) if p not in files]
        for line in bad[:30]:
            print(line)
        print("check failed" if bad else "check ok")
        sys.exit(1 if bad else 0)
    for p in sorted(on_disk):
        if p not in files:
            on_disk[p].unlink()
    for p, data in sorted(files.items()):
        target = OUT / p
        target.parent.mkdir(parents=True, exist_ok=True)
        if not target.is_file() or target.read_bytes() != data:
            target.write_bytes(data)
    for d in sorted((p for p in OUT.rglob("*") if p.is_dir()), reverse=True):
        if not any(d.iterdir()):
            d.rmdir()
    report(wiki, files)


if __name__ == "__main__":
    main()
