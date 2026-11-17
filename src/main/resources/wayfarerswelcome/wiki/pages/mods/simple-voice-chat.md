---
title: Simple Voice Chat
slug: mods/simple-voice-chat
section: Mods
---
Adds proximity voice chat: nearby players hear you, and groups let you talk across the world.

| | |
|---|---|
| Author | henkelmax |
| Category | Multiplayer & Social |
| Type | Mod |
| Environment | Client & Server |
| Version | 1.21.1-2.6.22 |

:::note In Nytheria
Port 24454, voice range 48 blocks, whisper range 24 blocks, groups enabled, recording allowed (`config/voicechat/voicechat-server.properties`). Players without the mod are not kicked (`force_voice_chat` is false).
:::

### What it adds {#what-it-adds}

Simple Voice Chat adds voice chat inside the game. Players close to you hear you, and the volume drops with distance. You can also whisper, and **groups** let a team talk regardless of distance.

### Getting started {#getting-started}

- The first time you join a world or server with voice chat, a setup screen asks you to choose your microphone and between **push-to-talk** and **voice activation**.
- In Nytheria all voice chat actions (menu, mute, push-to-talk, groups, settings, volume, hide icons, disable) share the [[/]] key. [Polybind](wiki:mods/polybind) turns it into a wheel, so tap or hold the key and pick the action.
- You can give every action its own key under *Controls*.

### Tips {#tips}

- On a server, the port **24454** (UDP) must be open, otherwise voice chat does not connect.
- Voice range is 48 blocks and whisper range 24 blocks.
- If nobody hears you, check the microphone icon and the input device in the voice chat settings.
- More details are on [Multiplayer](wiki:multiplayer).

## Mentioned in {#mentioned-in}

- [Commands](wiki:commands)
- [FAQ](wiki:faq)
- [Getting Started](wiki:getting-started)
- [Play with Friends](wiki:multiplayer)
- [Tips & Tricks](wiki:tips-and-tricks)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/simple-voice-chat)
- [Wiki / Docs](https://modrepo.de/minecraft/voicechat/wiki)
- [Source code](https://github.com/henkelmax/simple-voice-chat)
