---
title: Direct Download
slug: download
section: Server
summary: A temporary direct download of the Nytheria v1.0.2 client and server packs while CurseForge reviews two mods, with file sizes and SHA-256 hashes.
---
## Downloads {#downloads}

- **Play Nytheria**: For players. Import the zip in the CurseForge app. Do not unzip it. [Download client pack](https://github.com/navrelis/Nytheria-Downloads/releases/download/v1.0.2/Nytheria-v1.0.2.zip) (v1.0.2 · ZIP · about 60 MB). [How to install it](wiki:download#client-pack)
- **Run a server**: For server owners. Unzip it into an empty folder. Players do not need this one. [Download server pack](https://github.com/navrelis/Nytheria-Downloads/releases/download/v1.0.2/NytheriaServer-v1.0.2.zip) (v1.0.2 · ZIP · about 852 MB). [How to set it up](wiki:download#server-pack)

CurseForge still has the older v2.0.x beta. [Nytheria on CurseForge](https://www.curseforge.com/minecraft/modpacks/nytheria)

CurseForge is still reviewing two of the mods in Nytheria. Until it has approved them, you can also download the v1.0.2 packs directly from this page. The direct downloads are temporary. They are hosted on GitHub and will be removed when CurseForge has approved the mods.

**v1.0.2 (10 December 2026) is newer than the v2.0.x beta on CurseForge, even though its number is lower.** The v2.0.x beta is the older pack.

Both packs are for Minecraft 1.21.1 with Fabric Loader 0.19.5.

## Client pack {#client-pack}

The client pack is a CurseForge profile zip. It holds the pack's list of 411 files that the CurseForge app downloads, and it carries 2 mod jars itself: Ember's Questing 1.9.0 and Nytheria Compat 1.0.10. You still need the CurseForge app and an internet connection, because the app downloads the other mods.

1. Download `Nytheria-v1.0.2.zip`. Do not unzip it.
2. Open the CurseForge app and choose **Minecraft** as the game.
3. Look for the option to create a new profile and import a zip file, then pick `Nytheria-v1.0.2.zip`.
4. Wait until the app has downloaded everything.
5. [Set the memory](wiki:installation#set-the-memory) to 10 GB before you play.

:::note Menu names can differ
The names of the buttons come from the CurseForge app and can change between app versions. If a button is called something else on your screen, look for the same step. We have not tested this import ourselves yet. If it fails, tell us on [Discord](https://discord.gg/kSp9d7YS2a).
:::

If you play an older Nytheria profile, copy your worlds before you switch. Open the old profile's folder from its menu in the app and copy the `saves` folder somewhere safe.

## Server pack {#server-pack}

1. Download `NytheriaServer-v1.0.2.zip` and unzip it into an empty folder.
2. Follow [Get a Server](wiki:running-a-server) from the step "unpack the server pack" on.
3. Every player needs the matching client version. Use the v1.0.2 client pack from this page. The v2.0.x beta from CurseForge does not match.

## Check your download {#check-your-download}

Each zip has a SHA-256 hash. If the hash of your file is different, the file is not the one we uploaded. Delete it and download it again.

| File | Size | SHA-256 |
|---|---|---|
| `Nytheria-v1.0.2.zip` | 60,266,066 bytes | `84f3da63fb9e0a08ecdaeeb3400ef0e5520de5356ca718cfe3adbbd1faa5a8b6` |
| `NytheriaServer-v1.0.2.zip` | 852,398,347 bytes | `d8b799c15233a7b5e34ee9457faa019fa70f42750b5be423147f813b4753190a` |

In Windows PowerShell, go to the folder with the file and run:

```
Get-FileHash .\Nytheria-v1.0.2.zip -Algorithm SHA256
```

On Linux, run:

```
sha256sum NytheriaServer-v1.0.2.zip
```

If your antivirus program warns about a file, do not open it. Tell us on [Discord](https://discord.gg/kSp9d7YS2a) which file and which warning you got.
