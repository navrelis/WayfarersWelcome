"""Reads the website's built home page (site/index.html) into plain data for build_wiki.py: the hero, the numbers, the beats and
the footer. Only the markup that page uses is understood; raw hrefs and image sources are returned as they are, build_wiki.py
resolves them. Python standard library only."""
import re
from html.parser import HTMLParser

VOID = {"img", "br", "hr", "meta", "link", "input", "source", "wbr", "path", "use", "area", "base", "col"}


class Node:
    __slots__ = ("tag", "attrs", "kids")

    def __init__(self, tag, attrs):
        self.tag = tag
        self.attrs = dict(attrs)
        self.kids = []

    def has(self, cls):
        return cls in (self.attrs.get("class") or "").split()

    def elements(self):
        return [k for k in self.kids if isinstance(k, Node)]

    def find_all(self, tag=None, cls=None):
        out = []
        for k in self.elements():
            if (tag is None or k.tag == tag) and (cls is None or k.has(cls)):
                out.append(k)
            out.extend(k.find_all(tag, cls))
        return out

    def find(self, tag=None, cls=None):
        found = self.find_all(tag, cls)
        return found[0] if found else None

    def text(self):
        parts = []
        for k in self.kids:
            parts.append(k if isinstance(k, str) else k.text())
        return re.sub(r"\s+", " ", "".join(parts)).strip()


class _Builder(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.root = Node("#root", [])
        self.stack = [self.root]

    def handle_starttag(self, tag, attrs):
        node = Node(tag, [(k, v or "") for k, v in attrs])
        self.stack[-1].kids.append(node)
        if tag not in VOID:
            self.stack.append(node)

    def handle_startendtag(self, tag, attrs):
        self.stack[-1].kids.append(Node(tag, [(k, v or "") for k, v in attrs]))

    def handle_endtag(self, tag):
        for i in range(len(self.stack) - 1, 0, -1):
            if self.stack[i].tag == tag:
                del self.stack[i:]
                return

    def handle_data(self, data):
        self.stack[-1].kids.append(data)


def parse(text):
    builder = _Builder()
    builder.feed(text)
    return builder.root


def link(a):
    return {"label": a.text(), "href": a.attrs.get("href", ""), "ext": a.attrs.get("target") == "_blank" or a.has("ext")}


def own_text(node):
    """The text of a node without its element children (a button's label next to its <small>)."""
    return re.sub(r"\s+", " ", "".join(k for k in node.kids if isinstance(k, str))).strip()


def runs(node):
    """Inline content as runs: {"t": text, "b": bold, "href": address or None}, neighbours with the same look merged."""
    out = []

    def walk(n, bold, href):
        for k in n.kids:
            if isinstance(k, str):
                out.append({"t": re.sub(r"\s+", " ", k), "b": bold, "href": href})
            elif k.tag in ("strong", "b"):
                walk(k, True, href)
            elif k.tag == "a":
                walk(k, bold, k.attrs.get("href", ""))
            else:
                walk(k, bold, href)

    walk(node, False, None)
    merged = []
    for r in out:
        if merged and merged[-1]["b"] == r["b"] and merged[-1]["href"] == r["href"]:
            merged[-1]["t"] += r["t"]
        else:
            merged.append(dict(r))
    if merged:
        merged[0]["t"] = merged[0]["t"].lstrip()
        merged[-1]["t"] = merged[-1]["t"].rstrip()
    return [r for r in merged if r["t"]]


def image(img):
    return img.attrs.get("src", "") if img is not None else ""


def parse_beat(sec):
    text = sec.find("div", "beat-text")
    media = sec.find("figure", "beat-media")
    beat = {"kind": "beat", "id": sec.attrs.get("id", ""), "flip": sec.has("beat-flip"),
            "eyebrow": text.find("p", "eyebrow").text(), "title": text.find("h2").text(), "paragraphs": [], "note": "",
            "steps": [], "links": [], "affiliate": "", "images": [], "caption": ""}
    if media is not None:
        beat["images"] = [image(media.find("img"))]
        cap = media.find("figcaption")
        beat["caption"] = cap.text() if cap is not None else ""
    else:
        beat["images"] = [image(i) for i in sec.find("div", "beat-media").find_all("img")]
    for p in text.find_all("p"):
        if p.has("eyebrow"):
            continue
        if p.has("note"):
            beat["note"] = p.text()
        elif p.has("aff-note"):
            beat["affiliate"] = p.text()
        elif p.has("beat-links") or p.has("beat-actions"):
            for a in p.find_all("a"):
                beat["links"].append(dict(link(a), button=a.has("btn")))
        else:
            beat["paragraphs"].append(p.text())
    steps = text.find("ol", "steps")
    if steps is not None:
        beat["steps"] = [runs(li) for li in steps.find_all("li")]
    return beat


def parse_home(doc):
    """The home page and the footer of a built index.html (a parsed tree, see parse())."""
    main = doc.find("main")
    hero = main.find("section", "hero")
    actions = hero.find("div", "hero-actions")
    primary, secondary = actions.find("a", "btn-primary"), actions.find("a", "btn-stack")
    note = secondary.find("small")
    home = {
        "hero": {"image": image(hero.find("img", "hero-img")), "logo": image(hero.find("h1").find("img")),
                 "pitch": hero.find("p", "hero-pitch").text(), "primary": link(primary),
                 "secondary": dict(link(secondary), label=own_text(secondary), note=note.text() if note is not None else ""),
                 "install": link(hero.find("p", "hero-install").find("a")), "meta": hero.find("p", "hero-meta").text(),
                 "credit": hero.find("p", "hero-credit").text()},
        "numbers": [{"n": li.find("span", "n").text(), "label": li.find("span", "l").text()}
                    for li in main.find("section", "numbers").find_all("li")],
        "beats": [],
    }
    for k in main.find("div", "trail").elements():
        if k.tag == "section" and k.has("beat"):
            home["beats"].append(parse_beat(k))
        elif k.tag == "figure" and k.has("plate"):
            home["beats"].append({"kind": "plate", "image": image(k.find("img"))})
        elif k.tag == "section" and k.has("trailer"):
            a = k.find("a", "trailer-facade")
            label = a.find("span", "trailer-label")
            small = label.find("small")
            home["beats"].append({"kind": "trailer", "title": k.find("h2").text(), "image": image(a.find("img")),
                                  "href": a.attrs.get("href", ""), "label": own_text(label),
                                  "note": small.text() if small is not None else ""})
    foot = doc.find("footer", "site-footer")
    brand = foot.find("div", "footer-brand")
    columns = []
    for col in foot.find("div", "footer-cols").elements():
        items = []
        for li in col.find("ul").find_all("li"):
            a = li.find("a")
            tag = li.find("span", "promo-tag")
            items.append(dict(link(a), tag=tag.text() if tag is not None else ""))
        columns.append({"title": col.find("p", "footer-heading").text(), "links": items})
    bottom = foot.find("div", "footer-bottom").find_all("p")
    footer = {"logo": image(brand.find("img")), "tagline": brand.find("p").text(), "columns": columns,
              "credits": runs(bottom[0]), "disclaimer": bottom[1].text(), "built": bottom[2].text()}
    return home, footer
