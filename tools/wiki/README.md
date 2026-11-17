# tools/wiki: the in-game wiki bundle

`build_wiki.py` reads the Nytheria website source (`../Website_Nytheria`, its `main` checkout, read only) and writes the offline wiki the guide shows, into `src/main/resources/wayfarerswelcome/wiki/`. The bundle format is `docs/wiki-format.md`.

```
py -3.12 tools/wiki/build_wiki.py                 # refresh the bundle (about 20 s)
py -3.12 tools/wiki/build_wiki.py --check         # exit 1 if a fresh build differs from the files on disk
py -3.12 tools/wiki/build_wiki.py --source DIR    # another website checkout
```

Needs Python 3.12 (standard library only) and ffmpeg on the PATH. Run it again after the website changed (new page, mod list, quest data), check `git diff --stat`, commit the bundle.

## What it does

- Reads `content/*.md` (not `_*`), `data/mods.json`, `data/catalog/*.json`, `data/quests.json`, `data/links.json`, `data/redirects.txt`. Categories, hubs, hub heroes and quest labels are read from the site's own `generator/*.py` (`ast.literal_eval`), so they cannot drift.
- Parses every Markdown body with a port of the site's own rules (nested lists, tables, callouts, code spans) and resolves every shortcode and link. A fresh build prints its warnings; the site's own build has none, so a warning is a real problem. Kinds: `[mod-link]`, `[dead-link]`, `[dead-anchor]`, `[markdown]`, `[catalog]`, `[bundle]` (the written files themselves: every `wiki:` link and anchor, every image and its size, balanced callouts, fonts).
- Writes `index.json`, `pages/*.md`, `pages/mods.md`, `pages/mods/<slug>.md` and `img/`.
- Images: screenshots at most 640 px wide (256 colour palette PNG, or RGB when smaller); mod icons fit into 32 x 32 (area filter, 128 colours). Every image a page uses (hero, hub hero, inline) is converted; the BisectHosting banner (an image inside a link) becomes a plain link.
- Characters the font lacks are mapped or dropped (`clean`): emoji, `■ ☑ ❖` are dropped, `→` becomes `->`, `ω` becomes `w`, nbsp becomes a space.
- Two things the site does that the format has no syntax for, handled without new syntax: a table inside a list item ends the list (the next items start a new list with the right number), and a heading inside a callout becomes a bold paragraph.
- Choices where the format leaves room: `built` is the date of the website's last commit (so `--check` stays stable); the home page `index` has no hero; the "Description from the mod" block of a mod page is not included (compact pages).

`--check` and a second run give identical bytes. ffmpeg output can differ between ffmpeg versions; if `--check` fails only on `img/`, rebuild with the same ffmpeg on every machine.
