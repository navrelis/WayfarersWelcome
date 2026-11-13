"""Wayfarers Welcome voice lines: tools/sound/voice/*.mp3 (ElevenLabs, voice "Maria Moody", eleven_v4, 44.1 kHz mono)
to the 16-bit PCM mono 44100 Hz WAV that audio/Sfx plays.

    py -3.12 tools/sound/convert_voice.py            # write the WAV files
    py -3.12 tools/sound/convert_voice.py --check    # exit 1 if a WAV differs from a fresh conversion

Needs ffmpeg on the PATH. Per file: trim leading and trailing silence, 20 ms fade in, 100 ms fade out, loudness
-20 LUFS with a true peak of at most -3 dBFS (speech, so quieter in peak than the -8 dBFS blips but about as loud
overall), resample to 44100 Hz, mono. Output goes next to the sound effects in src/main/resources/wayfarerswelcome/sounds/."""
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
OUT = ROOT / "src/main/resources/wayfarerswelcome/sounds"
LINES = {"greeting": "voice_greeting", "ready": "voice_ready"}
TRIM = "silenceremove=start_periods=1:start_threshold=-50dB:start_silence=0.03"
FILTER = (f"{TRIM},areverse,{TRIM},afade=t=in:d=0.1,areverse,afade=t=in:d=0.02,"
          "loudnorm=I=-20:TP=-3:LRA=7,aresample=44100")


def convert(src, dst):
    cmd = ["ffmpeg", "-y", "-loglevel", "error", "-i", str(src), "-af", FILTER,
           "-ac", "1", "-ar", "44100", "-c:a", "pcm_s16le", "-fflags", "+bitexact", "-flags:a", "+bitexact",
           "-map_metadata", "-1", "-f", "wav", str(dst)]
    subprocess.run(cmd, check=True)


def main():
    check = "--check" in sys.argv
    bad = []
    for name, out in LINES.items():
        src, dst = HERE / "voice" / f"{name}.mp3", OUT / f"{out}.wav"
        if check:
            tmp = HERE / "voice" / f".{out}.check.wav"
            convert(src, tmp)
            if not dst.is_file() or dst.read_bytes() != tmp.read_bytes():
                bad.append(str(dst))
            tmp.unlink()
        else:
            OUT.mkdir(parents=True, exist_ok=True)
            convert(src, dst)
            print("wrote", dst)
    if check:
        for p in bad:
            print("DIFFERS:", p)
        print("check failed" if bad else "check ok")
        sys.exit(1 if bad else 0)


if __name__ == "__main__":
    main()
