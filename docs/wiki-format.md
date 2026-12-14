# In-game wiki: bundle format and Java API

The Nytheria website (https://nytheria.pages.dev, source `../Website_Nytheria`) is shipped inside the jar as an
offline snapshot and read in the guide. Three parts:

| Part | Owner | What |
|---|---|---|
| Converter `tools/wiki/` | t37 | reads the site source, expands every shortcode, writes the bundle below |
| Engine `content/wiki/`, `ui/WikiLayout` | t36 | loads the bundle, parses the dialect, searches, lays out and draws a page |
| Wiki screen in `GuideView` | t38 | navigation, history, search box, scrolling, hero, clicks |

The Java side never sees a site shortcode, a `.webp`, raw HTML or a comment. Everything the site can show is turned
into the constructs of this document by the converter.

## 1. Bundle layout

Everything lives under `src/main/resources/wayfarerswelcome/wiki/` (classpath root `/wayfarerswelcome/wiki/`; outside
`assets/` so the resource manager never parses it).

```
wayfarerswelcome/wiki/
  index.json              sections, pages, mods (section 2)
  pages/<slug>.md         one page per site page, in the dialect (section 3)
  pages/mods.md           the mod list (slug "mods")
  pages/mods/<slug>.md    one page per mod entry (slug "mods/<modslug>")
  img/<name>.png          every image, PNG, already scaled down (section 4)
```

- A slug is `[a-z0-9-]+`, optionally prefixed by `mods/`. The page file of slug `s` is `pages/s.md`.
- All text files are UTF-8 without BOM, `\n` line ends.
- Paths inside `index.json` and inside pages are relative to the bundle root (`img/shots/journal_road.png`); the Java
  side prefixes `/wayfarerswelcome/wiki/`.

**A pack's own bundle.** With `"wiki": "custom"` in `welcome.json`, the guide reads the same layout from
`config/wayfarerswelcome/wiki/` instead of the jar (`WikiIndex.load("config:wiki/")`). Paths stay relative to that folder;
the Java side turns them into `config:wiki/...` texture paths, read from the config folder. A path that would leave the
config folder (absolute, a drive letter, `..` past the top) is not read. A missing or broken `index.json` (bad JSON, wrong
`format`) gives an empty bundle and one warning in the log: the guide then shows no wiki, only the pack's guide pages.
`"wiki": "none"` gives the same empty bundle (`WikiIndex.empty()`).

## 2. index.json

```json
{
  "format": 1,
  "built": "2026-11-17",
  "source": "https://nytheria.pages.dev",
  "sections": [
    {"name": "Play together", "icon": "people", "pages": ["multiplayer", "quest-teams-and-servers"]},
    {"name": "Mods", "icon": "chest", "pages": ["mods", "made-for-nytheria"],
     "groups": [{"title": "", "pages": ["mods", "made-for-nytheria"]}]}
  ],
  "pages": [
    {"slug": "getting-started", "title": "Getting Started", "section": "Guides", "order": 0,
     "summary": "Your first hours, step by step...", "icon": "sun",
     "hero": {"path": "img/shots/friends_campfire_night_low.png", "w": 640, "h": 360}}
  ],
  "mods": [
    {"slug": "sodium", "name": "Sodium", "authors": ["jellysquid3"], "category": "Performance",
     "type": "mod", "environment": "client", "version": "1.0", "summary": "One or two sentences.", "custom": false, "key": false,
     "icon": {"path": "img/mods/sodium.png", "w": 32, "h": 32},
     "mod_id": "sodium", "file": "sodium-fabric-1.0.jar", "tags": ["performance", "rendering"],
     "links": [{"label": "CurseForge", "url": "https://www.curseforge.com/minecraft/mc-mods/sodium"}],
     "description": "The mod's own description (only when it differs from the summary)."}
  ]
}
```

| Key | Meaning |
|---|---|
| `format` | always 1; the Java side ignores a bundle with another number (logs once, wiki shows as empty) |
| `sections` | the site's hubs in the site's order (`SECTION_ORDER`, unknown ones after). `pages`: slugs in the hub's order (by `order`, then title); the first one is the hub's landing page. `mods` (the mod list) is the landing page of "Mods". `groups` (optional, only for hubs with rules in the site's `data/hub_groups.json`): the same slugs in titled groups `{title, pages}`, in the order the site's hub menu shows them (first matching rule wins; `mods` matches as the site's `mods/index`; a title `""` is a group without heading; pages no rule fits end in a group "More"; the Mods hub groups its `mod-*` pages by mod category). Without `groups` the hub is one untitled group |
| `pages` | every page of `pages/` except the mod pages, in section order then page order. `index` (the home page) is included with section `""` and is not listed in any section |
| `pages[].icon` | a site icon name (home, book, tree, sword, ...) or `""`; the UI may ignore it |
| `pages[].hero` | the page's `hero:` or its hub's hero, or `null`. An image object: `path`, `w`, `h` in pixels of the PNG |
| `mods` | every enabled entry of `data/mods.json` merged with its catalog record (name override, category, summary, key, tags `nytheria` = `custom`), sorted by name (case-insensitive). Each one has a page `mods/<slug>` |
| `mods[].icon` | image object or `null` (no icon: the UI draws a letter) |
| `mods[].mod_id`, `file`, `tags` | the DETAILS card rows Mod ID, File and Tags (the site's `mod_id`, `file`, catalog tags) |
| `mods[].links` | `{label, url}` for CurseForge, "Wiki / Docs" and "Source code" (those that have an address); the DETAILS card shows them as buttons that open outside the game |
| `mods[].description` | the mod's own description for "Description from the mod"; `""` when it equals the summary |

Unknown keys are ignored, missing optional keys mean `""`, `0`, `false` or `null`.

## 3. Page dialect

A page is front matter plus a body in a strict Markdown subset. Anything the parser does not recognise is shown as
plain text; the parser never throws on content.

### 3.1 Front matter

```
---
title: Getting Started
slug: getting-started
section: Guides
summary: One sentence.
---
```

Only `title` is read by the page parser (the rest is in `index.json`). The page title is not repeated in the body:
the body never contains a level 1 heading.

### 3.2 Blocks

Blocks are separated by blank lines. A line that starts a block (heading, list item, `>`, fence, `:::`, rule, table,
image) also ends the paragraph before it.

| Construct | Syntax | Notes |
|---|---|---|
| Heading | `## Title {#id}`, `### Title {#id}`, `#### Title {#id}` | levels 2 to 4 only; the converter always writes the id, the same id the site uses, so `#anchor` links keep working. Without `{#id}` the parser derives one (lowercase, runs of other characters become `-`) |
| Paragraph | lines of text | single line breaks are spaces |
| Hard line break | a line ending in `\` | the converter turns the site's two-trailing-spaces breaks into `\` |
| Bullet list | `- item` | |
| Ordered list | `1. item` | the first number is the start; later numbers are counted, not read |
| Task list | `- [ ] open`, `- [x] done` | |
| Nested lists | indent by 2 spaces per level (`  - sub`) | up to 3 levels; deeper items are shown at level 3. A list item holds inline text only (continuation lines indented by 2 spaces per level join the item) |
| Table | GFM: header row, separator row `|:---|:---:|---:|`, body rows | alignment left, centre, right; `\|` is a literal bar; a row with fewer cells is padded, extra cells are dropped. Cells wrap to fit the column; a table whose columns would get narrower than 22 GUI px is drawn stacked (each row as `Header: value` lines) |
| Blockquote | `> text` on every line | holds paragraphs only |
| Fenced code | three backticks, optional language, three backticks | shown verbatim, wrapped at the column edge; the language is ignored |
| Rule | `---` alone (after the front matter) | |
| Callout | `:::kind Title` ... `:::` | kind: `tip`, `note`, `warning`, `lore`, `spoiler`. Title optional (defaults: Tip, Note, Warning, From the Lamplighter's Journal, Spoiler). Holds any blocks except headings, including a nested callout (depth 2) |
| Image | `![alt](img/x.png =WxH "Caption")` alone on a line | `=WxH` is the PNG's size in pixels (required); caption optional. Inline images inside text are not part of the dialect |

The spoiler callout is drawn collapsed (title row only) until clicked.

### 3.3 Inline

| Construct | Syntax |
|---|---|
| Bold | `**text**` |
| Italic | `*text*` |
| Strike | `~~text~~` |
| Inline code | `` `code` `` (the GFM backtick-run rule; a longer run may hold backticks) |
| Key | `[[Ctrl]]`; a combination is written key by key: `[[Ctrl]]+[[K]]`. The plus key is `[[+]]`, the grave key ``[[`]]`` |
| Link | `[label](target)` |
| Bare URL | `https://...` becomes a link to itself |
| Escape | `\` before any ASCII punctuation gives that character literally (`\*`, `\[`, `\|`, `\\`) |

Link targets (the only ones the converter writes):

| Target | Meaning |
|---|---|
| `wiki:<slug>` | another page, e.g. `wiki:getting-started`, `wiki:mods`, `wiki:mods/sodium` |
| `wiki:<slug>#<id>` | a heading of a page, also of the same page (the converter always writes the slug) |
| `https://...` or `http://...` | an external address; the wiki never opens a browser, the UI decides what a click does |

Characters: the fonts cover Latin-1 plus U+2013, U+2014 (dashes), U+2018, U+2019, U+201C, U+201D (curly quotes),
U+2022 (bullet), U+2026 (ellipsis) and U+20AC (euro). The converter replaces other characters with a close
equivalent (`→` to `->`, `×` stays, `■ ☑ ❖` and emoji are dropped). A character missing from the font is drawn as `?`.

## 4. Images

- Every image is a PNG under `img/`, keeping the site's folder names: `img/shots/<name>.png` (screenshots, from
  `.webp`), `img/renders/<name>.png` (item renders), `img/mods/<slug>.png` (mod icons).
- Screenshots are scaled down to at most 640 px wide (aspect kept, smooth filter). Item renders and mod icons that are
  pixel art keep their size or are reduced by whole factors with nearest neighbour (mod icons to 32 x 32 or smaller).
- The engine draws an image at its pixel size in screen pixels (1 texel = 1 screen pixel) and scales it down only
  when it is wider than the column; it never draws an image larger than 1:1. Textures are loaded the first time an
  image is on screen.

## 5. Shortcodes and site features: what the converter writes

| Site source | Bundle |
|---|---|
| `<!-- comment -->` | removed |
| `[text](getting-started)`, `(getting-started.md)`, `(getting-started.html#x)` | `[text](wiki:getting-started)`, `[text](wiki:getting-started#x)` |
| `[text](#x)` | `[text](wiki:<this slug>#x)` |
| `[text](mods)`, `[text](mods/sodium)` | `[text](wiki:mods)`, `[text](wiki:mods/sodium)` |
| `![alt](img/shots/a.webp "Cap")` | `![alt](img/shots/a.png =640x360 "Cap")` on its own line |
| two trailing spaces at a line end | `\` at the line end |
| `{{mod:slug}}` / `{{mod:slug\|Label}}` | `[Name](wiki:mods/slug)` / `[Label](wiki:mods/slug)` (the name is the catalog name) |
| `{{mods:slugs=...}}`, `{{mods:category=...; limit=n}}`, `{{mods:tag=x}}`, `{{mods:key}}` | a bullet list in the site's card order, one item per entry: `- [Name](wiki:mods/slug): summary` (summary cut at 180 characters like the site's cards); an empty grid becomes `*No entries yet.*` |
| `{{kbd:Ctrl+K}}` | `[[Ctrl]]+[[K]]` (`{{kbd:Ctrl++}}` gives `[[Ctrl]]+[[+]]`) |
| `{{link:key}}` / `{{link:key\|Label}}` | `[Label](https://...)` with the site's label for the key; an empty value gives the plain text `Label (coming soon)` |
| `{{stat:name}}` | the number as plain text |
| `{{icon:name}}` | removed (with one adjacent space) |
| `{{quests}}` / `{{quests:group=Title}}` | per group: `#### Group title {#quests-<group-slug>}`, a paragraph `*n chapters, m quests*`, then a table `\| No. \| Chapter \| Quests \|` (right-aligned numbers; the chapter cell is `**Title**`, or `**Title**: subtitle` when there is one). Chapter numbers count through the whole book as on the site. A sealed group becomes `:::note A hidden part` with `It appears in your book when you reach it.` |
| `{{credits}}` | per first letter `### A {#credits-a}`, then one bullet per author: `- Author: [Entry](wiki:mods/slug), [Entry](wiki:mods/slug)` |
| `{{downloads}}` | one bullet per download card of the site (title, text, links, version and size), then the CurseForge line |
| `{{dl:key}}` | replaced in the page source by the value from `data/downloads.json`, before parsing |
| a link to `quests/...` | the Quest Guide is not bundled: it becomes the link to the website |
| `## Title {#custom}` / `## Title` | `## Title {#custom}` / `## Title {#<site id>}` |
| a `#` heading inside a spoiler | `**text**` paragraph |
| raw HTML | left as text (the site escapes it too) |

Generated pages:

- `mods.md` (title "Mods"): one `## Category {#<category-slug>}` per category in the site's order, each with the bullet
  list format above.
- `mods/<slug>.md` (title = entry name): a paragraph with the summary (the facts, Author(s), Category, Type, Environment and Version, are in the
  `mods` entry of `index.json`, not in the page); `:::note In Nytheria` with `pack_notes` when there is one; `details_md` converted like a
  page; `## Mentioned in {#mentioned-in}` with a bullet list of the pages that link the entry, when there are any; the
  CurseForge, wiki and source addresses as `https` links under `## Links {#links}`.

## 6. Java API

Package `navrelis.wayfarerswelcome.content.wiki` (pure Java, no Minecraft classes):

```java
// the bundle
WikiIndex index = WikiIndex.load();                    // /wayfarerswelcome/wiki/; never throws, empty when missing
WikiIndex test = WikiIndex.load("/wiki-fixture/");     // any classpath root
List<WikiIndex.Section> s = index.sections();          // record Section(String name, String icon, List<String> pages, List<Group> groups) // record Group(String title, List<String> pages)
List<WikiIndex.PageInfo> p = index.pages();            // record PageInfo(slug, title, section, order, summary, icon, Image hero)
List<WikiIndex.Mod> m = index.mods();                  // record Mod(slug, name, authors, category, type, environment, summary, custom, key, Image icon)
WikiIndex.PageInfo info = index.page("getting-started"); // null when unknown
WikiIndex.Mod mod = index.mod("sodium");               // null when unknown
WikiDoc doc = index.document("getting-started");       // parsed page (cached); null when the file is missing
// record Image(String path, int w, int h): path is the full classpath path ("/wayfarerswelcome/wiki/img/...")

// links
WikiLink l = WikiLink.parse("wiki:getting-started#keys"); // record WikiLink(String slug, String anchor, String url)
// slug "getting-started", anchor "keys", url null; for https targets slug and anchor are null; null for anything else

// the parser
WikiDoc d = WikiParser.parse(markdown);                // record WikiDoc(String title, List<WikiBlock> blocks)
d.headings();                                          // List<WikiBlock.Heading> in page order (also inside callouts)
d.plainText();                                         // the body as plain text (search)

// search
WikiSearch search = WikiSearch.of(index);              // reads and lowercases every page once (call off the render thread if needed)
List<WikiSearch.Result> r = search.search("waysto", 20);
// record Result(String slug, String title, String anchor, String heading, String snippet)
// anchor/heading: the best matching section, null for a title/summary hit; snippet: one line of text around the hit
```

Package `navrelis.wayfarerswelcome.ui` (package-private, like `PageLayout`):

```java
WikiLayout layout = new WikiLayout(doc, index);        // index: image paths; keeps the spoiler state
layout.layout(width, guiScale);                        // GUI pixels; cheap no-op when width and scale are unchanged
float h = layout.height();
float y = layout.anchorY("keys");                      // top of that heading relative to the layout, -1 if unknown
String link = layout.linkAt(x, y);                     // link target under a point relative to the layout origin, or null
boolean changed = layout.toggleAt(x, y);               // opens/closes a spoiler there; true: height changed, relayout done
layout.draw(backend, ox, oy, clipTop, clipBottom, hoveredLink);
// draws at (ox, oy); the caller pushes the scissor; ops outside [clipTop, clipBottom) are skipped and their images
// are not loaded; hoveredLink (a target from linkAt, or null) is drawn in the hover colour
```

Fonts and colours come from the guide: headings in the pixel font, body in the Inter face for the GUI scale,
`Palette` colours, the `divider`, `keycap`, `callout` and `checkbox` sprites.

## 7. Test fixture

`src/test/resources/wiki-fixture/` is a tiny bundle that uses every construct of section 3: `index.json`, three pages
(`guide-basics`, `lists-and-tables`, `callouts`), one mod page (`mods/test-mod`) and one 32 x 16 PNG
(`img/shots/tiny.png`).

## 8. site.json: home page and footer

`wiki/site.json` (written by `tools/wiki/build_wiki.py` from the site's `index.html`, read by `WikiIndex.site()` into `WikiSite`)
holds what the website's home page and footer show. A missing or broken file gives `WikiSite.NONE`: no home page (slug `index`
is the ordinary page) and no footer. Every key may be missing (empty string, list or null image).

```json
{ "format": 1,
  "home": {
    "hero": {"image": IMG, "logo": IMG, "pitch": "...", "primary": LINK, "secondary": {LINK + "note": "..."}, "install": LINK, "meta": "A · B · C", "credit": "..."},
    "numbers": [{"n": "1,725", "label": "quests"}],
    "beats": [BEAT, ...] },
  "footer": {"logo": IMG, "sky": IMG, "tagline": "...", "columns": [{"title": "...", "links": [{LINK + "tag": "Affiliate link"}]}],
            "credits": [RUN, ...], "disclaimer": "...", "built": "Built 2026-11-18"} }
```

- `IMG`: `{"path": "img/...", "w": px, "h": px}` (path relative to the bundle). `LINK`: `{"label", "target", "button"}`;
  `target` is `wiki:slug[#id]` or an https address. `RUN`: `{"t": text, "b": bold, "link": target}`.
- `BEAT.kind` is `beat` (`id`, `flip`, `eyebrow`, `title`, `paragraphs[]`, `note`, `steps[]` of run lists, `links[]`, `affiliate`,
  `images[]`: one picture, or the nine of the dimensions mosaic, `caption`), `plate` (`image`: a picture between two beats) or
  `trailer` (`title`, `image`: the poster, `label`, `note`, `target`: a click copies it to the clipboard, no video plays in the game).
- The UI: `ui/SiteHome` (home), `ui/SiteFooter` (footer on every page), `ui/SiteNextCard` (previous/next cards under an article);
  their links are `SitePage.Kind.LINK` hits that `WikiPanel` hands to `follow`.
