# tools/sound: sound effects

Two sources. `build_sfx.py` synthesises the speech blips, the tab tap and the tip chime (Python 3.12 standard library only, fixed random seeds, no third-party audio). `convert_sfx.py` turns one ElevenLabs take into the page turn (see "Page turn" below). Output goes to `src/main/resources/wayfarerswelcome/sounds/` (deliberately not under `assets/`, so Minecraft does not treat it as its own sound folder). Format: 16-bit PCM, mono, 44100 Hz WAV (readable by `javax.sound.sampled`, and exactly what `Sfx.parseWav` needs).

| File | Length | Peak | What |
|---|---|---|---|
| `voice_0.wav` to `voice_4.wav` | 46 to 60 ms | -14 dBFS | mascot speech blips, a soft "mm/oo" murmur: a gently gliding pitch (220 to 300 Hz) shaped by two low formants and a steep low-pass around 1.8 kHz, 10 ms attack, smooth release. `Sfx.voice()` plays one per 3 typed letters at most every 110 ms, pitch 0.95 to 1.05. |
| `page.wav` | 320 ms | -9 dBFS | page turn (ElevenLabs take, see below), about -28 LUFS |
| `tab.wav` | 55 ms | -8 dBFS | muted wood or leather tap |
| `tip.wav` | 250 ms | -18 dBFS | very quiet two-note chime (G5, D6), plays together with the page sound when a page has a tip |

```
py -3.12 tools/sound/build_sfx.py              # write the synthesised WAV files
py -3.12 tools/sound/build_sfx.py --preview    # also write tools/sound/preview/preview.wav
py -3.12 tools/sound/build_sfx.py --check      # exit 1 if any output differs from a fresh build
py -3.12 tools/sound/convert_sfx.py            # write page.wav
py -3.12 tools/sound/convert_sfx.py --check    # exit 1 if page.wav differs from a fresh conversion
```

`preview/preview.wav` plays every sound once (with gaps, `page.wav` read from the repo), then a 2 s typing run: a blip every 110 ms (the gap `Sfx.voice()` enforces) with pitch varied by plus or minus 5 percent. Run `convert_sfx.py` before `--preview` after a change to the page turn.

## Page turn

`sfx/page_turn.mp3` is one take (of four) from ElevenLabs sound effects, model eleven_text_to_sound_v2, prompt "Single soft page turn of a thick parchment journal, gentle quick paper flip, close-mic, warm and quiet, no background noise". The take is 1 s: a hissy rustle until 0.45 s, the flip at 0.48 to 0.56 s, a small rebound at 0.60 s. `convert_sfx.py` needs ffmpeg on the PATH and keeps 0.40 to 0.72 s: 5 ms fade in, 80 ms fade out, high-pass 120 Hz, low-pass 7 kHz, a gentle compressor, then a gain so the peak is -9 dBFS (loudness target -26 LUFS, 6 dB below the voice lines, is not reached under that peak limit: about -28 LUFS).

## Voice lines

`voice/greeting.mp3` and `voice/ready.mp3` are the Wayfarer's two spoken lines (ElevenLabs, voice "Maria Moody", model eleven_v4, 44.1 kHz mono). `convert_voice.py` turns them with ffmpeg into `voice_greeting.wav` (10.7 s) and `voice_ready.wav` (4.8 s): silence trimmed, 20 ms fade in, 100 ms fade out, -20 LUFS with a true peak of at most -3 dBFS, 16-bit mono 44100 Hz. `py -3.12 tools/sound/convert_voice.py` writes them, `--check` verifies them. They are not made by `build_sfx.py`.
