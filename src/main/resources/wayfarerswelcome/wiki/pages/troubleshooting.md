---
title: Troubleshooting
slug: troubleshooting
section: Server
summary: Real fixes for the usual problems: a slow first start, memory and crashes, wrong Java, mod mismatches when joining a server, keys that open a wheel, the L journal, shaders and voice chat.
---
Most trouble in a pack with about 400 mods comes from memory, from a key that several mods share, or from a client and a server that do not match. This page lists the problems players meet most, with the message you see and the fix. Each answer links the page that holds the detail.

## Quick checklist {#quick-checklist}

Run through this list first. It solves most problems.

1. The game runs on **Java 21** and **10 GB of memory** (8 GB at the very least). See [Installation](wiki:installation).
2. Everybody in your group has the **same pack version**, and the server was updated to it.
3. **Shaders are off** ([[K]]) while you look for the cause.
4. You started the pack from the **CurseForge app**.
5. You did not add or remove mods yourself.

## Startup and memory {#startup-and-memory}

### Why is the first start so slow? {#why-is-the-first-start-so-slow}

The first start takes longer than later ones. [Wayfarer's Compat](wiki:mods/wayfarer-s-compat) remaps the four NeoForge jars once, which adds up to about half a minute the first time, and the game loads several hundred mods. Wait for the loading screen to finish.

### How much memory does the game need? {#how-much-memory-does-the-game-need}

Give it 10 GB (10,240 MB). Below 8 GB (8,192 MB) the pack is not supported. The CurseForge app does not read the pack's memory file, so you set the slider in the profile options yourself. Steps are on [Installation](wiki:installation#set-the-memory).

### The game closes with "OutOfMemoryError" or freezes for a second now and then {#the-game-closes-with-outofmemoryerror-or-freezes-for-a-second-now-and-then}

This is memory. The message is `java.lang.OutOfMemoryError: Java heap space`, or the game stalls for a second or two during a long flight through new land. Raise the slider to 10,240 MB, close other big programs and keep shaders off while you test. The optional tuned arguments on the [Installation](wiki:installation#optional-tuned-java-arguments) page help with the pauses. At 8 GB a long flight can still cause one or two full garbage collections of 1.2 to 1.9 seconds, whatever the arguments, which is why the pack recommends 10 GB.

### The game says it needs Java 21, or "Unsupported class version" {#the-game-says-it-needs-java-21-or-unsupported-class-version}

Minecraft 1.21.1 and this pack need Java 21. The CurseForge app brings its own Java, so this message appears when the profile points at an older Java that was picked by hand. Open the profile options and set the Java path back to the app's default. On a server, set `JAVA` in `variables.txt` to a Java 21 installation.

### The game warns me about memory. What does it mean? {#the-game-warns-me-about-memory-what-does-it-mean}

[Memory Settings](wiki:mods/memory-settings) warns when the game has less than 4,096 MB or more than 12,288 MB, and when your value is more than 30 percent away from its own table. TickMender shows a title-screen hint with the recommended Java arguments. It adds "This modpack runs best with 10 GB of memory" when your heap is below 10,000 MB and your PC has at least 16,000 MB of RAM. Raise the slider, or use the **Done** or **Do not show again** buttons once you have set it. See [Performance & Shaders](wiki:performance-and-shaders#memory-first).

### Will an update erase my settings? {#will-an-update-erase-my-settings}

No setting you changed yourself is overwritten. The pack's defaults reach only settings you never touched, and Keybind Overrides writes a one-time backup of your old options as `options.txt.keybindoverrides-backup`. Back up your worlds before you update anyway: open the instance folder and copy the `saves` folder.

### "Incompatible mods found!" when the game starts {#incompatible-mods-found-when-the-game-starts}

Fabric Loader stops at start when a mod is missing or has the wrong version. The message names the mod and the version it wants. In Nytheria this happens when mods were changed by hand, or when only part of an update arrived. Nytheria Quests, for example, needs Ember's Questing and GeckoLib 4.9.3 or newer, and it refuses to load next to FTB Quests. Fix it by reinstalling the pack in the CurseForge app, and do not add or remove mods yourself.

### The menus and the Jade box look like plain Minecraft {#the-menus-and-the-jade-box-look-like-plain-minecraft}

Menus and inventory screens can use the resource pack Mandala's GUI x Nytheria. It is in the pack but switched off by default: open **Options > Resource Packs** and move it to the selected side.

## Crashes and freezes {#crashes-and-freezes}

### The game crashes or freezes after some time. What should I check? {#the-game-crashes-or-freezes-after-some-time-what-should-i-check}

Memory comes first. Compare your slider with the 10 GB recommendation. If the problem stays, lower the render distance and turn shaders off with the [[K]] wheel. The steps are on [Performance & Shaders](wiki:performance-and-shaders#tips-for-a-weaker-pc).

### "Failed to create fence object" or other graphics crashes {#failed-to-create-fence-object-or-other-graphics-crashes}

A crash report with `java.lang.RuntimeException: Failed to create fence object` (the first lines mention Sodium's render code) points at the graphics driver. It was seen once in testing. Update your graphics driver, close other programs that use the graphics card and start the game again. If it comes back, switch shaders off and lower the render distance, and send the crash report to the Nytheria Discord.

### The game crashes when I place a book on a book pile {#the-game-crashes-when-i-place-a-book-on-a-book-pile}

A Supplementaries book pile holds at most four books, and a fifth book crashed the game with `Cannot set property books to 5 on supplementaries:book_pile`. TickMender has a switch for it, `supplementariesBookPileLimit`, and it is on in the pack. If you still see this crash, report it with the crash log.

### A crash window with a log upload opened. What now? {#a-crash-window-with-a-log-upload-opened-what-now}

That is [Crash Assistant](wiki:mods/crash-assistant), which shows a crash window with a log upload after a crash. Upload the log and share the link on [the Nytheria Discord](https://discord.gg/kSp9d7YS2a). Its own "help" link points to a different community that does not belong to Nytheria, so use our Discord instead. The crash reports are also saved in the `crash-reports` folder of the game folder.

### Can I switch off one of TickMender's fixes? {#can-i-switch-off-one-of-tickmenders-fixes}

TickMender has 57 switches in `config/tickmender.json`, and all but `irisSameDimensionReload` are on in the pack. If you suspect one of them, report which one you changed before you ask for help, because the fixes touch other mods such as Puzzles Lib, the Aether and Better Caves. See [TickMender](wiki:mod-tickmender).

### The screen shakes too much in a boss fight {#the-screen-shakes-too-much-in-a-boss-fight}

TickMender limits camera shake to half strength and 6 degrees per frame, and [Camera Overhaul](wiki:mods/cameraoverhaul) has a screen-shake maximum of 2.5. Mod settings screens open through [Mod Menu](wiki:mods/mod-menu).

## Keys {#keys}

### Why does a key open a wheel instead of doing one thing? {#why-does-a-key-open-a-wheel-instead-of-doing-one-thing}

Several mods use the same key, and [Keybind Overrides](wiki:mods/keybind-overrides) lets you choose. Hold the key, move the mouse to the action and let go. A quick tap repeats your last pick. The shared keys are listed on [Controls](wiki:controls#keybind-wheels). Type `/keybindoverrides conflicts` to see the keys that carry more than one action.

### Which key do I press for my boss gear or artifact? {#which-key-do-i-press-for-my-boss-gear-or-artifact}

[[H]] for the artifact toggles, Aether invisibility, the Twilight Forest red thread and Toggle Enchantments, which share it. The L_Ender's Cataclysm armor abilities and the other Twilight Forest actions are on the [[X]] wheel, and the AdventureZ dragon fire breath is on [[G]]. The main Cataclysm Ability has no key: search for "Cataclysm" in **Options > Controls > Key Binds** and give it one. See [Controls](wiki:controls#combat-and-abilities).

### Does the slash key open the chat? {#why-does-the-slash-key-not-open-the-chat}

Yes. [[/]] opens the chat with the slash already typed, as in vanilla. Advancements moved to the [[U]] wheel, because [[L]] is the journal. See [Commands](wiki:commands).

### Ultimine does nothing {#ultimine-does-nothing-or-i-have-no-world-2-key}

Hold the Ultimine key while you mine a block with a tool in hand. It is the backtick key [[`]], left of [[1]] (labelled `^` on German keyboards). Ultimine stops when the tool has 2 durability left. If you moved the key, search for "Ultimine" in Key Binds. See [Controls](wiki:controls#ultimine-key).

### Two things happen when I press Space, Shift or Ctrl {#two-things-happen-when-i-press-space-shift-or-ctrl}

Jump, sneak and sprint are hold actions, so the pack keeps their keys in "all fire" mode. [[Space]] also fires the Aether's Gravitite jump and Astral Dimension's Magma Wings, [[Left Shift]] also fires Carry On, and [[Left Ctrl]] also boosts the Soul Elytra. Rebind the extra action if it gets in your way.

### I cannot hold push to talk {#i-cannot-hold-push-to-talk}

Push to talk is on [[V]], a key of its own, so you can hold it. If you moved it onto a key that other actions use, Keybind Overrides fires all of them together. Give push to talk a free key again in Key Binds.

### The middle mouse button picks a block or sorts {#the-middle-mouse-button-opens-a-small-wheel-or-sorts-and-picks-at-once}

Pick Block and four sort actions share the middle mouse button. The pack keeps Keybind Overrides away from the sort actions, so there is no wheel: the button picks a block in the world and sorts inside an inventory screen.

## Quests and the journal {#quests-and-the-journal}

### The L key does nothing, or the journal tab is missing {#the-l-key-does-nothing-or-the-journal-tab-is-missing}

The journal needs [Nytheria Quests](wiki:mods/nytheria-quests), [Ember's Questing](wiki:mods/ember-s-questing) and GeckoLib on every client, and on a server on both sides, with matching versions. A client with a different Ember's Questing version than the server cannot connect at all. FTB Quests must not be installed next to the quest mod: the game refuses to start with it. FTB Teams is fine, because it handles parties. Before you find her book, [[L]] shows only the torn leaf and what the fire told it. See [The Story](wiki:the-story).

### How do I open the quest book itself? {#how-do-i-open-the-quest-book-itself}

Through the journal on [[L]], or from its tab in your inventory. The journal opens the quest book at the right chapter. See [The Quest Book](wiki:quest-book).

### A quest will not count {#a-quest-will-not-count}

Quests count what you do in the world, so read the quest page for how it counts. Some tasks need you to be somewhere, for example in a biome or a structure, and some need a lit campfire nearby or the right time of day. If you expect shared progress, check that you and your friends are in the same party. A friend who is not on your team keeps a separate book.

Run `/nytheriaquests eq explain <quest>` if you are an operator: it says why a task is or is not counting.

### The fire does not answer, or the Wayfarer does not speak {#the-fire-does-not-answer-or-the-wayfarer-does-not-speak}

The prologue fire answers only after dark (in the Aether the hour does not matter), only a lit campfire that counts as your team's own, and only with the torn leaf in your inventory. A campfire counts as yours when someone on your team placed it, or when a member has rested beside it for 30 seconds without a break, so a fire you did not light can become yours by sitting at it. A campfire on ground that another team has claimed never counts. A soul campfire counts only in the Aether, where a plain campfire cannot burn. Everywhere else it never counts, and a soul campfire within 6 blocks of you stops the ordinary fire from answering at all. Her later fires need the quest chapter that asks for them. If you hear nothing, check the Voice slider in the sound options and that the story mod is on every client.

### I lost the leaf {#i-lost-the-leaf}

Once you open the chest under the fallen spruce, the leaf is replaced by her journal, so it is not lost. Before that, an operator can hand out another with `/nytheriaquests story prologue leaf`.

### My items were not taken when I finished an item task {#my-items-were-not-taken-when-i-finished-an-item-task}

That is intended. Item tasks check what you carry and do not use up your items.

## Shaders and visuals {#shaders-and-visuals}

### Shaders are on, but the world looks normal. Or I cannot find them {#shaders-are-on-but-the-world-looks-normal-or-i-cannot-find-them}

Use the [[K]] wheel to toggle shaders, or to open the shader screen and select a pack. The pack ships three shader packs: [BSL Shaders](wiki:mods/bsl-shaders), [Complementary Shaders - Unbound](wiki:mods/complementary-shaders-unbound) and [Derivative Shaders](wiki:mods/derivative-shaders), plus the Complementary Unbound with Euphoria Patches preset, which is selected for you. See [Performance & Shaders](wiki:performance-and-shaders#shaders).

### A shader pack fails to load, or the screen turns black {#a-shader-pack-fails-to-load-or-the-screen-turns-black}

Update your graphics driver first. Then turn shaders off with the [[K]] wheel and pick the lighter BSL pack in the shader screen (on the same wheel). The Euphoria Patches preset is made from Complementary Unbound when the game starts, so a restart rebuilds it. If the problem only appears with shaders on, a long render distance and the shadow distance are the usual cost, so lower the render distance too.

### The sky looks different with shaders, or torches light too strongly {#the-sky-looks-different-with-shaders-or-torches-light-too-strongly}

[Stellar View Remastered](wiki:mods/stellar-view-remastered) hands the sky to the shader while one is active and takes it back when shaders go off. Dynamic Lighting adds ordinary block light, so a shader pack with its own hand-held light can count a torch twice.

### The game is full screen and I want a window {#the-game-is-full-screen-and-i-want-a-window}

Press [[F11]]. The pack starts in full screen.

## Voice chat and servers {#voice-chat-and-servers}

### I cannot join a server, or the game says the mods do not match {#i-cannot-join-a-server-or-the-game-says-the-mods-do-not-match}

The client and the server need the same mod versions. Common messages are "Failed to synchronize registry data from server", "Network Protocol Error" and "mismatched mod channel list". Check these, in this order:

1. **The pack version.** Update your pack in the CurseForge app to the version the server runs, or ask the owner to update the server.
2. **The quest mods.** Nytheria Quests, Ember's Questing and Wayfarer's Compat must be on both sides, with the same versions.
3. **Player Difficulty.** A server refuses a client without it and shows "This server requires the Player Difficulty mod 2.1.1 on the client. Install it and join again." The pack includes it, so reinstall the pack.
4. **Mods you added.** Remove mods you added yourself.

Server owners: the server pack must match the pack version players use. See [Get a Server](wiki:running-a-server).

### I was refused with a Nytheria Shield message {#i-was-refused-with-a-nytheria-shield-message}

The server runs the optional Nytheria Shield and has refused your game. The text of the message comes from the server's owner. The usual reasons are an out of date client jar, or mods and packs that the server does not allow. Put the pack back as it was shipped and ask the server's staff. See [Nytheria Shield](wiki:mod-nytheria-shield).

### Voice chat does not work on a server {#voice-chat-does-not-work-on-a-server}

Voice chat uses its own port, **24454 on UDP**, besides the game port 25565 on TCP, and both must be open. A voice icon that shows a connection problem means your game could not reach the voice port, so the server owner has to open it. Players without the voice chat mod are not kicked. The range is 48 blocks and whispering reaches 24 blocks.

The pack starts you **muted**, with the microphone on push to talk. Press your push to talk key, or unmute in the voice chat screen, which you reach through the [[J]] wheel. Push to talk is [[V]]. If nobody hears you, check the microphone in the voice chat settings. See [Play with Friends](wiki:multiplayer#voice-chat).

### How can I show my world to friends without port forwarding? {#how-can-i-show-my-world-to-friends-without-port-forwarding}

[e4mc](wiki:mods/e4mc) opens a singleplayer world to friends without port forwarding. If it does not connect, run `/e4mc doctor`.

### A command says I lack permission {#a-command-says-i-lack-permission}

Many commands that look like player commands need operator rights: `/hat`, `/heal`, `/fly`, `/open` and others. See [Commands](wiki:commands#operator-commands). On a server, ranks decide the rest.

### I died and my items are gone {#i-died-and-my-items-are-gone}

They are in a grave. Use `/gravestones latest` to see where your latest grave is, and `/back` to teleport to your death position. Right-click the grave to collect items and XP. Other players can rob it after 24 hours. See [Difficulty, Death & Graves](wiki:difficulty-scaling).

### The server will not start or keeps stopping {#the-server-will-not-start-or-keeps-stopping}

Read the console from the top. The usual causes are Java that is not version 21, `RAM` in `variables.txt` set higher than the machine can give (the machine needs about 25 % more than `RAM`), or Configured, Stellar View Remastered or Mod Menu in the server's `mods` folder. All three must stay off a server. See [Get a Server](wiki:running-a-server).

## Still stuck? {#still-stuck}

Ask on [the Nytheria Discord](https://discord.gg/kSp9d7YS2a). Say what you did, which key or screen is involved, which pack version you run, and attach the log from the crash window if there was one. The [FAQ](wiki:faq) answers the common questions about the pack itself, and [Performance & Shaders](wiki:performance-and-shaders) covers slow games.

## See also {#see-also}

- [Installation](wiki:installation) - memory, Java arguments and updates
- [Performance & Shaders](wiki:performance-and-shaders) - speed, video settings and shaders
- [Controls](wiki:controls) - every key and the Keybind Overrides wheels
- [Commands](wiki:commands) - player and operator commands
- [Get a Server](wiki:running-a-server) - server pack, ports and ranks
