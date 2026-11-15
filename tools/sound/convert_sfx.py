"""Wayfarers Welcome page-turn sound: tools/sound/sfx/page_turn.mp3 (ElevenLabs sound effects, model
eleven_text_to_sound_v2, prompt "Single soft page turn of a thick parchment journal, gentle quick paper flip,
close-mic, warm and quiet, no background noise") to the 16-bit PCM mono 44100 Hz WAV that audio/Sfx plays.

    py -3.12 tools/sound/convert_sfx.py            # write sounds/page.wav
    py -3.12 tools/sound/convert_sfx.py --check    # exit 1 if the WAV differs from a fresh conversion

Needs ffmpeg on the PATH. The take is 1 s: a faint, hissy rustle for 0.45 s, then the flip at 0.48 to 0.56 s and a small
rebound at 0.60 s. Only START to END (0.40 to 0.72 s) is kept, so the sound is 0.32 s: 80 ms of paper lift, the
flip, the rebound. 5 ms fade in, 80 ms fade out, high-pass 120 Hz, low-pass 7 kHz (less hiss), a gentle
compressor (the flip is about 25 dB above the rustle, which would otherwise leave the sound very quiet under
the peak limit). The gain is then the smaller of: integrated loudness -26 LUFS (6 dB below the -20 LUFS
voice lines) and a peak of -9 dBFS. The peak binds: the result is about -28 LUFS (ebur128 on the WAV padded to
0.8 s, it reports nothing for less than 400 ms). Output goes next to the other sound effects
in src/main/resources/wayfarerswelcome/sounds/."""
import re
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
OUT = ROOT / "src/main/resources/wayfarerswelcome/sounds"
SRC = HERE / "sfx/page_turn.mp3"
START, END = 0.40, 0.72
TARGET_LUFS, PEAK_DB = -26.0, -9.0
FILTER = (f"atrim=start={START}:end={END},asetpts=PTS-STARTPTS,highpass=f=120,lowpass=f=7000,"
          "acompressor=threshold=0.015:ratio=5:attack=1:release=50,"
          f"afade=t=in:d=0.005,afade=t=out:st={END - START - 0.08:.2f}:d=0.08")


def encode(dst, gain):
    cmd = ["ffmpeg", "-y", "-loglevel", "error", "-i", str(SRC), "-af", f"{FILTER},volume={gain:.2f}dB",
           "-ac", "1", "-ar", "44100", "-c:a", "pcm_s16le", "-fflags", "+bitexact", "-flags:a", "+bitexact",
           "-map_metadata", "-1", "-f", "wav", str(dst)]
    subprocess.run(cmd, check=True)


def measure(wav):
    """Integrated loudness (LUFS) and true peak (dBFS) of a WAV, from ffmpeg's ebur128 summary. The WAV is padded
    with silence first: ebur128 measures in 400 ms blocks and reports -70 LUFS for anything shorter."""
    r = subprocess.run(["ffmpeg", "-nostats", "-i", str(wav), "-af", "apad=pad_dur=0.5,ebur128=peak=true", "-f", "null", "-"],
                       capture_output=True, text=True, check=True)
    summary = r.stderr[r.stderr.rindex("Summary:"):]
    return (float(re.search(r"^\s+I:\s+(-?[\d.]+) LUFS", summary, re.M).group(1)),
            float(re.search(r"^\s+Peak:\s+(-?[\d.]+) dBFS", summary, re.M).group(1)))


def convert(dst):
    """Render at unit gain, measure that file, then render again with the gain that meets the targets."""
    tmp = dst.with_name(".page.unit.wav")
    encode(tmp, 0.0)
    lufs, peak = measure(tmp)
    tmp.unlink()
    encode(dst, min(TARGET_LUFS - lufs, PEAK_DB - peak - 0.05))


def main():
    dst = OUT / "page.wav"
    if "--check" in sys.argv:
        tmp = HERE / "sfx/.page.check.wav"
        convert(tmp)
        bad = not dst.is_file() or dst.read_bytes() != tmp.read_bytes()
        tmp.unlink()
        print(f"DIFFERS: {dst}\ncheck failed" if bad else "check ok")
        sys.exit(1 if bad else 0)
    OUT.mkdir(parents=True, exist_ok=True)
    convert(dst)
    print("wrote", dst)


if __name__ == "__main__":
    main()
