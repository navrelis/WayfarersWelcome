# Pack choice (`pack_choice` in `welcome.json`)

The guide can let the player choose one of 2 to 4 resource packs, with comparison pictures. Without the block the feature is off.

```json
"pack_choice": {
  "id": "gui-1",
  "title": "Choose your look",
  "text": "You can change this at any time in the guide.",
  "options": [
    {"name": "Dark Look", "pack": "file/A.zip", "text": "Dark panels and pale text.", "pictures": "dark", "default": true},
    {"name": "Light Look", "pack": "file/B.zip", "text": "Bright panels and dark text.", "pictures": "light"}
  ],
  "scenes": [{"file": "inventory.png", "name": "Inventory"}, {"file": "chest.png", "name": "Chest"}],
  "replaces": ["file/Old Pack*.zip"]
}
```

| Key | Needed | Meaning |
|---|---|---|
| `id` | yes | Each player is asked once per `id`. A new `id` asks everyone again. |
| `title`, `text` | no | Heading and one line under it. |
| `options` | yes | 2 to 4 entries. |
| `options[].name` | yes | Shown on the card and the button. |
| `options[].pack` | yes | The pack's id as `options.txt` writes it: `file/` and the file name in `resourcepacks/`. |
| `options[].text` | no | One short line. |
| `options[].pictures` | no | Folder under `config/wayfarerswelcome/pictures/`. |
| `options[].default` | no | Preselected for new players. Without it: the first option. |
| `scenes` | no | The buttons that switch all pictures at once: `file` in each pictures folder, `name` on the button. |
| `replaces` | no | Other packs that the pick takes over from, `*` allowed. |

Pictures: `config/wayfarerswelcome/pictures/<pictures>/<scene file>`, PNG, all the same size (480 x 270 works well). A missing picture shows an empty framed card.

A broken block is logged and turns the feature off. An option whose file is not in `resourcepacks/` is not offered; with fewer than two left there is no choice page.

## What the player sees

- **New player:** the choice is the first page of the first launch. Continuing without a click takes the preselected pack.
- **Existing player:** asked once at the next start. The active option is preselected (else the default). Continuing without a click changes nothing.
- While the question is open, "Continue automatically" waits.
- Later the page is in the guide's `Guide` menu. A pick there applies at once with one resource reload.

## What changes in the selected packs

Exactly one option stays selected. It takes the place of the option or `replaces` pack that was selected before; the other options and `replaces` matches are unselected. With none selected before, it goes to the top. Every other pack keeps its place.

A pick made before Minecraft reads the selected packs needs no extra reload. A later pick reloads once after loading, and only if it differs from the pack in use. The guide changes the list through the game; it never writes `options.txt` itself.

`player_state.json` keeps `pack_choice_id` and `pack_choice`. A file `pack_choice_pending` holds a pick until the game has taken it over.
