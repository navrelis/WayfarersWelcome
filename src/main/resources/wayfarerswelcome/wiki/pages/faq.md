---
title: FAQ
slug: faq
section: Guides
summary: Short answers to what players ask most: install and memory, performance, keys, the quest book, dimensions, bosses, playing together and death.
---
These are the questions players ask most about Nytheria, with short answers and a link to the page that holds the detail. Fixes for problems that already happened, such as a crash or a key that does nothing, are on [Troubleshooting](wiki:troubleshooting). If your question is not here, use the search ([[Ctrl]]+[[K]]) or ask on [the Nytheria Discord](https://discord.gg/kSp9d7YS2a).

## Install and updates {#install-and-updates}

### What do I need to play Nytheria? {#what-do-i-need-to-play-nytheria}

Minecraft Java Edition with the CurseForge app. The pack runs on Minecraft 1.21.1 with Fabric Loader 0.19.5 and Java 21, and the app installs all of it for you. Steps are on [Installation](wiki:installation).

### How much memory should I give the game? {#how-much-memory-should-i-give-the-game}

Set the slider to 10 GB (10,240 MB). Below 8 GB (8,192 MB) the pack is not supported. The CurseForge app does not read the pack's memory file, so you set the value yourself in the profile options. See [Installation](wiki:installation#set-the-memory).

### Do I need the Java arguments? {#do-i-need-the-java-arguments}

No, they are optional. The pack ships a tuned line that reduces long pauses, and you paste it into the additional arguments field of the profile yourself. Do not add `-Xmx` or `-Xms` to it, because the memory slider sets those. The line is on [Installation](wiki:installation#optional-tuned-java-arguments).

### Why is the first start slow? {#why-is-the-first-start-slow}

The pack loads several hundred mods, and [Wayfarer's Compat](wiki:mods/wayfarer-s-compat) remaps its four NeoForge jars once, which adds up to about half a minute the first time. Later starts are faster.

### What is Wayfarer's Compat, and why does the pack need it? {#what-is-wayfarers-compat-and-why-does-the-pack-need-it}

Wayfarer's Compat is Navrelis's compatibility layer, based on Kilt. It lets four NeoForge jars run on Fabric: L_Ender's Cataclysm, the Astral Dimension, Curios API and Lionfish API. The Twilight Forest is a native Fabric port and does not use it. See [Made for Nytheria](wiki:made-for-nytheria) and [Credits](wiki:credits).

### Will an update reset my settings? {#will-an-update-reset-my-settings}

No. The pack applies its defaults only to settings you never changed, and a later update only reaches settings that are still untouched. Copy your worlds from the `saves` folder before every update anyway. See [Installation](wiki:installation#updating-the-pack).

### Can I add or remove mods? {#can-i-add-or-remove-mods}

You can, but nobody can help with the result. Removing a mod that adds blocks, creatures, biomes or structures leaves holes in an existing world, so test changes on a copy. A pack update can also undo them. See [Installation](wiki:installation#updating-the-pack).

## Performance {#performance}

### Can my PC run Nytheria? {#can-my-pc-run-nytheria}

The pack needs 8 GB of memory for the game at the very least and recommends 10 GB, so a PC with 16 GB of RAM is the practical starting point. If your PC is weaker, lower the render distance and switch shaders off. See [Performance & Shaders](wiki:performance-and-shaders#tips-for-a-weaker-pc).

### Are shaders on by default? {#are-shaders-on-by-default}

No. The pack starts with shaders off and preselects the Complementary Unbound plus Euphoria Patches preset, so Toggle Shaders on the [[K]] wheel starts them. The same wheel opens the shader screen. Three shader packs ship: BSL, Complementary Unbound and Derivative. See [Performance & Shaders](wiki:performance-and-shaders#shaders).

### How do I get more frames per second? {#how-do-i-get-more-frames-per-second}

Turn shaders off first, then lower the render distance. The pack also includes [Sodium](wiki:mods/sodium), [TickMender](wiki:mods/tickmender) and dozens of other performance mods. The steps in order are on [Performance & Shaders](wiki:performance-and-shaders#tips-for-a-weaker-pc).

## Keys and controls {#keys-and-controls}

### What does the H key do? {#what-does-the-h-key-do}

[[H]] is the shared toggle key. Five artifact toggles, Aether invisibility, the Twilight Forest red thread and Toggle Enchantments sit on it, 8 actions in total, and it opens a wheel when you hold it. The Helium Flamingo has no key and uses the sprint key. The Cataclysm armor abilities are on the [[X]] wheel, the storage highlight is on [[B]], and the AdventureZ dragon fire breath is on [[G]]. See [Controls](wiki:controls#the-h-ability-key).

### Why does a wheel open when I press K for shaders? {#why-does-a-wheel-open-when-i-press-k-for-shaders}

[[K]] carries two actions: Toggle Shaders and the shader pack screen. A key you have never picked on opens its wheel straight away. Pick "Toggle Shaders" once, and from then on a quick tap toggles the shaders. See [Controls](wiki:controls#keybind-wheels).

### Why does a wheel open when I hold a key? {#why-does-a-wheel-open-when-i-hold-a-key}

That is [Keybind Overrides](wiki:mods/keybind-overrides). When several mods want the same key, hold it, move the mouse to the action and let go. A quick tap repeats your last pick. See [Controls](wiki:controls#keybind-wheels).

### Which key opens the quest book? {#which-key-opens-the-quest-book}

[[L]] opens the journal. The journal shows the quest book as a road and opens it at the right chapter. See [The Story](wiki:the-story).

### Does the slash key open the chat? {#why-does-the-slash-key-not-open-the-chat}

Yes. [[/]] opens the chat with the slash already typed, as in vanilla, and [[T]] opens it empty. Voice chat is on the [[J]] wheel. See [Controls](wiki:controls).

### Which key is Ultimine? {#which-key-is-ultimine}

The backtick key [[`]], left of [[1]] (labelled `^` on German keyboards). Hold it while you mine. See [Controls](wiki:controls#ultimine-key).

### How do I use the Cataclysm armor and weapon abilities? {#how-do-i-use-the-cataclysm-armor-and-weapon-abilities}

The helmet, chestplate and boots abilities are on the [[X]] wheel: hold [[X]] and pick one. The main "Cataclysm Ability" has no key, so bind it first: open **Options > Controls > Key Binds**, search for "Cataclysm" and pick a free key. See [Controls](wiki:controls#combat-and-abilities).

### How do I change the Ultimine shape? {#how-do-i-change-the-ultimine-shape}

Hold the Ultimine key and sneak to open the shape menu, then scroll the mouse wheel (or press [[Up]] and [[Down]]) while the Ultimine key is held. See [Controls](wiki:controls#ultimine-key).

### Which key opens my backpack or storage terminal? {#which-key-opens-my-backpack-or-storage-terminal}

[[B]] is a wheel with seven actions: open your backpack, backpack tool swap, backpack inventory interaction, open your bound wireless terminal, toggle restock, highlight connected inventories and open your equipped ender chest. See [Controls](wiki:controls#inventory-storage-and-recipes).

### How do I use push to talk in voice chat? {#how-do-i-use-push-to-talk-in-voice-chat}

Hold [[V]] while you talk. Push to talk has its own key, and the other voice chat actions are on the [[J]] wheel. See [Controls](wiki:controls#voice-chat).

### How do I look up a recipe? {#how-do-i-look-up-a-recipe}

Open your inventory and point at an item with [EMI Remastered](wiki:mods/emi-remastered): [[R]] shows how it is made and [[U]] shows what it is used for. EMI also lists mob drops and chest loot.

## The quest book {#the-quest-book}

### How big is the quest book? {#how-big-is-the-quest-book}

It has 1,725 quests in 52 chapters, sorted into 13 groups such as First Roads, The Deep, The Burning Road and The Far Shore. See [The Quest Book](wiki:quest-book) and the [chapter map](wiki:quest-book#chapter-map).

### What counts for a quest? {#what-counts-for-a-quest}

What you really do: eating, crafting, fishing, building, killing, taming, trading, sleeping, travelling, and standing in a biome or a structure. The quest page tells you how it counts. See [The Quest Book](wiki:quest-book#how-quests-count).

### Do I have to follow the book in order? {#do-i-have-to-follow-the-book-in-order}

No. The book runs in flexible mode, so you can work on several chapters at once and early work still counts. See [Progression Route](wiki:progression).

### Does the book lock the dimensions? {#does-the-book-lock-the-dimensions}

No. The Nether, the Aether, the End and the others depend only on their own recipes and portals. The book guides you but never blocks a portal.

### Is quest progress shared with friends? {#is-quest-progress-shared-with-friends}

Yes. Every chapter is kept per team, so the people in your party share it. A quest one of you finishes is done for all, and each player claims their own rewards. See [Play with Friends](wiki:multiplayer#teams-and-shared-quests).

### Who is the Wayfarer? {#who-is-the-wayfarer}

An old traveller who left a trail of campfires across the world. The quest book is her journal, and the story runs beside the realm chapters. It starts on your first night with a torn leaf in your pocket. See [The Story](wiki:the-story).

### Does she speak? {#is-her-voice-recorded}

Her lines are spoken aloud, with 256 short voice lines in the mod. They play on the Voice/Speech slider of the sound options, so you can turn them down on their own, and [[Enter]] skips a line in a conversation.

### Do I have to play the story? {#do-i-have-to-play-the-story}

No. The story is its own group of 12 chapters, and it runs beside the others. You can leave it for later, though the first night is the easiest place to start it.

### What do I need on a server for the book and the story? {#what-do-i-need-on-a-server-for-the-book-and-the-story}

[Nytheria Quests](wiki:mods/nytheria-quests), [Ember's Questing](wiki:mods/ember-s-questing) and GeckoLib on the server and on every client, with the same versions. FTB Quests must not be installed next to them. FTB Teams stays, because it handles parties. See [Troubleshooting](wiki:troubleshooting#quests-and-the-journal).

### Are there quests I can skip? {#are-there-quests-i-can-skip}

Yes. Some quests are optional, and some stay hidden until you reach them. See [The Quest Book](wiki:quest-book#optional-and-hidden-quests).

## Dimensions and travel {#dimensions-and-travel}

### How many dimensions are there? {#how-many-dimensions-are-there}

Nine dimensions in eight realms: the Overworld, the Nether, the End, the Aether, the Otherside, Eternal Starlight, the Twilight Forest, the Astral Dimension and Setback. The Astral Dimension and Setback count as one realm. See [Dimensions](wiki:dimensions).

### How do I get to the Aether? {#how-do-i-get-to-the-aether}

Build a portal frame of glowstone and pour water into it. See [The Aether](wiki:dimension-aether).

### How do I get to the Otherside? {#how-do-i-get-to-the-otherside}

Build a frame of Reinforced Deepslate, as in an Ancient City, and light it with the Heart of the Deep. Wardens always drop the Heart. See [The Otherside](wiki:dimension-otherside).

### How do I get to Eternal Starlight? {#how-do-i-get-to-eternal-starlight}

Find the Portal Ruins in the Overworld, complete the frame of chiseled voidstone and light it with the Orb of Prophecy. The Gatekeeper waits at the ruins. See [Eternal Starlight](wiki:dimension-eternal-starlight).

### How do I get to the Twilight Forest? {#how-do-i-get-to-the-twilight-forest}

Make a pool of water ringed with plants and throw a diamond into it. No advancement is needed. See [The Twilight Forest](wiki:dimension-twilight-forest).

### How do I get to the Astral Dimension and Setback? {#how-do-i-get-to-the-astral-dimension-and-setback}

The Astral Dimension needs a frame of Glowing Obsidian, lit with Glint and Steel, which is glowstone dust and an iron ingot. Setback needs a frame of Gloomy Obsidian, lit with a Nanta Star. See [Astral Dimension & Setback](wiki:dimension-astral-and-setback).

### Do beds and respawn anchors work everywhere? {#do-beds-and-respawn-anchors-work-everywhere}

No. Beds work in the Overworld, the Aether, the Otherside, Eternal Starlight and the Twilight Forest. Respawn anchors do not work in the Overworld: they work only in the Nether, Eternal Starlight and the Astral Dimension. See [Difficulty, Death & Graves](wiki:difficulty-scaling#where-you-respawn).

### How much do waystones cost? {#how-much-do-waystones-cost}

They cost experience points, not levels. A trip in the same dimension costs about 1 point per 100 blocks, at most 27 points, and a trip to another dimension costs 27 points. Scrolls, warp plates and global waystones are free. See [Waystones](wiki:waystones).

### How do I find a biome? {#how-do-i-find-a-biome}

Craft a [Nature's Compass](wiki:mods/nature-s-compass) and pick the biome. Each search costs 10 experience levels and starts a 10 minute cooldown, and the compass wears out: it can crumble from the sixth search on and works at most 11 times. For structures use the [Explorer's Compass](wiki:mods/explorer-s-compass) (20 levels, 20 minute cooldown, radius 10,000 blocks, also 11 searches at most). See [Exploration & Travel](wiki:exploration-and-travel#finding-biomes-and-structures-with-the-compasses).

### Why can I not break a loot chest, and does it refill? {#why-can-i-not-break-a-loot-chest-and-does-it-refill}

Chests in structures use [Lootr Remastered](wiki:mods/lootr-remastered), which gives every player their own loot. You can break one while you sneak, but breaking it takes the chest away from others, so leave it standing. A chest you have opened refills for you only: it re-rolls every 72 real hours, up to 3 times, and then it decays for you. Other players keep their own copy. See [Per-Player Loot](wiki:lootr-and-loot).

## Bosses and the End {#bosses-and-the-end}

### How many bosses are there? {#how-many-bosses-are-there}

Around 40 bosses with their own boss bar from ten mods, plus 16 mini-bosses (56 in total). Three of the 40 cannot be met in normal play. See [Bosses](wiki:bosses).

### Why do Eyes of Ender not work? {#why-do-eyes-of-ender-not-work}

[End Remastered \[NeoForge/Fabric\]](wiki:mods/end-remastered-neoforge-fabric) replaces them. Vanilla Eyes of Ender can be neither thrown nor placed, and you use End Remastered eyes instead. See [The End Portal & the Ender Dragon](wiki:ender-dragon).

### How many eyes does the End portal need? {#how-many-eyes-does-the-end-portal-need}

There are 16 eye types, but the portal frame has 12 sockets, and any 12 eyes fill it. A thrown eye breaks 1 time in 10. See [The End Portal & the Ender Dragon](wiki:ender-dragon#how-the-portal-works).

### How strong is the Ender Dragon? {#how-strong-is-the-ender-dragon}

The pack sets its health to 600, three times Vanilla. It also gets new attacks, respawning crystals and extra mobs. See [The Ender Dragon](wiki:ender-dragon).

### What is Boss Ultimatum? {#what-is-boss-ultimatum}

It punishes deaths in boss fights. From the third player it kills, every further player death restores the boss to half of its maximum health. The Ender Dragon works differently: from its second player kill, each further kill heals it by 120 HP. Cataclysm, the Twilight Forest, the Astral Dimension, Eternal Starlight, the Void Shadow, the Warden and the Elder Guardian are not covered. See [Bosses](wiki:bosses#boss-ultimatum).

## Multiplayer {#multiplayer}

### What should my friends and I do first? {#what-should-my-friends-and-i-do-first}

Make a party before the first night with [[P]] or `/ftbteams party create <name>`, set up voice chat, and place your first campfires together. [Getting Started](wiki:getting-started#with-friends-who-does-what) has the whole first evening, with a split of chapters for two to four players.

### How do I get to a friend? {#how-do-i-get-to-a-friend}

Type `/tpa <player>` to ask to teleport to them, and they answer with `/tpaccept`. Both steps have a 10 second cooldown and a 3 second warm-up. Waystones also work, and cost experience points, not levels. See [Commands](wiki:commands#homes-and-teleports) and [Waystones](wiki:waystones).

### Can my friends join while I am offline? {#can-my-friends-join-while-i-am-offline}

Not with a world opened through [e4mc](wiki:mods/e4mc): it exists only while you play it. For a world that stays up, run or rent a server. See [Play with Friends](wiki:multiplayer).

### How do I play with friends? {#how-do-i-play-with-friends}

Open your singleplayer world with [e4mc](wiki:mods/e4mc), which needs no port forwarding, run your own server, or rent one. Then make a party so you share the quest book. See [Play with Friends](wiki:multiplayer).

### Do my friends need their own copy of the pack? {#do-my-friends-need-their-own-copy-of-the-pack}

Yes. Everyone installs the same pack version, and the story mod has to match on the server and on every client. See [Installation](wiki:installation).

### How do I run a server? {#how-do-i-run-a-server}

The server needs the same mod versions as the clients, Java 21, the game port 25565 on TCP and the voice chat port 24454 on UDP. Pick the server pack that matches the client pack you play. See [Get a Server](wiki:running-a-server).

### How does voice chat work? {#how-does-voice-chat-work}

[Simple Voice Chat](wiki:mods/simple-voice-chat) is included. Players hear each other within 48 blocks, and whispering reaches 24 blocks. See [Multiplayer](wiki:multiplayer#voice-chat).

### How do I protect my base? {#how-do-i-protect-my-base}

Claim it with [Open Parties and Claims: Team Claims](wiki:mods/open-parties-and-claims-team-claims). Claims in the pack come from Open Parties and Claims with a Team Claims layer, and the pack has no FTB Chunks. A player can claim up to 500 chunks, and a team has its own pool on top of that. Player-versus-player combat is allowed inside claims. See [Claims & Parties](wiki:multiplayer#claims-and-parties).

### Do we see the same map? {#do-we-see-the-same-map}

On a server, yes. [Unified Xaero Worldmap](wiki:mods/unified-xaero-worldmap) shares explored map tiles between all players. See [Exploration & Travel](wiki:exploration-and-travel#maps).

## Death and survival {#death-and-survival}

### I died. Where are my items? {#i-died-where-are-my-items}

In a grave where you died. It holds your items and your experience. Right-click it to collect everything. It never times out, and other players can rob it after 24 hours. `/back` takes you to your death position. See [Difficulty, Death & Graves](wiki:difficulty-scaling).

### Is there a penalty for dying? {#is-there-a-penalty-for-dying}

Yes. Every death except one caused by another player or a command starts a penalty: 50 % more hunger for 5 active minutes and 30 % less damage dealt for 5 minutes of fighting. See [Difficulty, Death & Graves](wiki:difficulty-scaling#the-death-penalty).

### Why do I get hungry so slowly? {#why-do-i-get-hungry-so-slowly}

[HungerDial](wiki:mods/hungerdial) cuts hunger drain by 35 %. Food values are unchanged. See [Farming & Cooking](wiki:farming-and-cooking#the-hunger-dial).

### Is the difficulty the same for everyone? {#is-the-difficulty-the-same-for-everyone}

No. [Player Difficulty](wiki:mods/player-difficulty) gives every player their own multiplier, from 1.00 up to 2.50, based on the bosses and dimensions they have completed, their gear, kills and play time, and eased after a death. `/scaling` shows yours. See [Difficulty, Death & Graves](wiki:difficulty-scaling).

## About the pack {#about-the-pack}

### Who made Nytheria? {#who-made-nytheria}

Navrelis made the pack and 32 of its mods, from the quest book to Wayfarer's Compat. See [Made for Nytheria](wiki:made-for-nytheria) and [Credits](wiki:credits).

## Still stuck? {#still-stuck}

Check [Troubleshooting](wiki:troubleshooting) for fixes, and ask on [the Nytheria Discord](https://discord.gg/kSp9d7YS2a). Say what you did, which key or screen is involved and attach the log from the crash window if there was one.

## See also {#see-also}

- [Troubleshooting](wiki:troubleshooting) - fixes for startup, crashes, keys and servers
- [Installation](wiki:installation) - memory, Java arguments and updates
- [Controls](wiki:controls) - every key and the Keybind Overrides wheels
- [The Quest Book](wiki:quest-book) - how the book works
- [Bosses](wiki:bosses) - all bosses, Boss Ultimatum and preparation
- [Tips & Tricks](wiki:tips-and-tricks) - short tips by topic
