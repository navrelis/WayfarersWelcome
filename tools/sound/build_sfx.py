"""Wayfarers Welcome sound effects: mascot voice blips, tab click, tip chime (the page turn is
convert_sfx.py, from an ElevenLabs take).

    py -3.12 tools/sound/build_sfx.py              # write the WAV files
    py -3.12 tools/sound/build_sfx.py --preview    # also write tools/sound/preview/preview.wav
    py -3.12 tools/sound/build_sfx.py --check      # exit 1 if any output differs from a fresh build

Python 3.12 standard library only (wave, struct, math, random with fixed seeds). Every sound is synthesised
here, no third-party audio. Output: 16-bit PCM, mono, 44100 Hz, 5 ms fade in and out, so the files play
through javax.sound.sampled without clicks. Deterministic: the same bytes on every run."""
import io
import math
import random
import struct
import sys
import wave
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
OUT = ROOT / "src/main/resources/wayfarerswelcome/sounds"
PREVIEW = HERE / "preview/preview.wav"
SR = 44100
FADE = 0.005
MIN_GAP = 0.110  # s between two voice blips, same as Sfx.VOICE_GAP_NANOS


def peak_db(x):
    return 20 * math.log10(max(abs(v) for v in x))


def finish(x, peak):
    """5 ms linear fade in and out, then scale so the final peak is the given linear level."""
    n = int(FADE * SR)
    x = list(x)
    for i in range(min(n, len(x))):
        g = i / n
        x[i] *= g
        x[-1 - i] *= g
    m = max(abs(v) for v in x)
    return [v * peak / m for v in x]


def wav_bytes(x):
    buf = io.BytesIO()
    with wave.open(buf, 'wb') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(b''.join(struct.pack('<h', max(-32767, min(32767, int(round(v * 32767))))) for v in x))
    return buf.getvalue()


# ----------------------------------------------------------------------------- voice blips
# soft "mm/oo" murmur: low formants only, harmonics rolled off hard above about 2 kHz
VOWELS = {
    'u': ((300, 800, 2300), (1.0, 0.15, 0.03)),
    'o': ((450, 850, 2400), (1.0, 0.30, 0.05)),
}
BANDWIDTH = (130, 180, 250)
LOWPASS = 1800.0
VOICE_PEAK = 0.20  # -14 dBFS
# (vowel, f0 Hz, glide over the blip, duration s)
VOICES = [('u', 220, +0.05, 0.056), ('o', 250, -0.04, 0.050), ('u', 270, +0.06, 0.060),
          ('o', 240, +0.04, 0.046), ('u', 300, -0.05, 0.052)]


def voice(vowel, f0, glide, dur):
    """Additive murmur: harmonics of a slowly gliding f0 shaped by two low formants and a steep low-pass."""
    forms, gains = VOWELS[vowel]
    n = int(dur * SR)
    kmax = int(2 * LOWPASS / f0)
    # weights follow the formant envelope at the harmonic's own frequency (the glide is small, so the weights
    # are computed at the centre pitch), a 1/k tilt and a 4th-order low-pass
    w = []
    for k in range(1, kmax + 1):
        f = k * f0
        a = sum(g / (1 + ((f - F) / b) ** 2) for F, g, b in zip(forms, gains, BANDWIDTH))
        w.append(a / k / (1 + (f / LOWPASS) ** 4))
    x, phase = [], 0.0
    for i in range(n):
        t = i / SR
        u = i / n
        f = f0 * (1 + glide * (u - 0.3))
        phase += 2 * math.pi * f / SR
        s = sum(a * math.sin((k + 1) * phase) for k, a in enumerate(w))
        attack = math.sin(0.5 * math.pi * min(1.0, t / 0.010)) ** 2  # 10 ms raised-cosine attack
        release = 1.0 if u < 0.35 else 0.5 + 0.5 * math.cos(math.pi * (u - 0.35) / 0.65)  # smooth tail to zero
        x.append(s * attack * release)
    return finish(x, VOICE_PEAK)


# ----------------------------------------------------------------------------- tab click
def tab():
    """Muted wood/leather tap: a low damped thump plus a short lowpassed noise tick."""
    rnd = random.Random(77)
    n = int(0.055 * SR)
    lp = 0.0
    x = []
    for i in range(n):
        t = i / SR
        thump = math.sin(2 * math.pi * (190 - 1500 * t) * t) * math.exp(-t / 0.014)
        lp += 0.18 * (rnd.uniform(-1, 1) - lp)
        tick = lp * math.exp(-t / 0.004)
        knock = math.sin(2 * math.pi * 620 * t) * math.exp(-t / 0.006) * 0.3
        x.append(thump * 0.9 + tick * 1.6 + knock)
    return finish(x, 0.40)


# ----------------------------------------------------------------------------- tip chime
def bell(freq, dur):
    n = int(dur * SR)
    x = []
    for i in range(n):
        t = i / SR
        s = (math.sin(2 * math.pi * freq * t) + 0.22 * math.sin(2 * math.pi * 2 * freq * t)
             + 0.08 * math.sin(2 * math.pi * 2.76 * freq * t))
        x.append(s * min(1.0, t / 0.004) * math.exp(-t / 0.075))
    return x


def tip():
    """Gentle two-note chime (G5 then D6), very quiet (-18 dBFS peak)."""
    n = int(0.250 * SR)
    x = [0.0] * n
    for start, freq, gain in ((0.0, 784.0, 1.0), (0.095, 1174.7, 0.8)):
        b = bell(freq, 0.250 - start)
        o = int(start * SR)
        for i, v in enumerate(b):
            x[o + i] += v * gain
    return finish(x, 0.125)


# ----------------------------------------------------------------------------- build
def build_sounds():
    out = {f"voice_{i}.wav": voice(*v) for i, v in enumerate(VOICES)}
    out["tab.wav"] = tab()
    out["tip.wav"] = tip()
    return out


def resample(x, r):
    """Pitch shift by factor r (>1 higher, shorter) with linear interpolation."""
    n = int((len(x) - 1) / r)
    y = []
    for i in range(n):
        p = i * r
        j = int(p)
        f = p - j
        y.append(x[j] * (1 - f) + x[j + 1] * f)
    return y


def mix(dst, src, start):
    if len(dst) < start + len(src):
        dst.extend([0.0] * (start + len(src) - len(dst)))
    for i, v in enumerate(src):
        dst[start + i] += v


def read_wav(path):
    with wave.open(str(path), 'rb') as w:
        return [v / 32768 for v, in struct.iter_unpack('<h', w.readframes(w.getnframes()))]


def build_preview(snd):
    """Each sound with gaps (page.wav is read from convert_sfx.py's output), then a 2 s typing run: voice blips
    every MIN_GAP (the gap Sfx.voice() enforces), pitch 0.95 to 1.05 as in Sfx.voice()."""
    gap = [0.0] * int(0.45 * SR)
    seq = []
    snd = dict(snd, **{"page.wav": read_wav(OUT / "page.wav")})
    for name in ("voice_0.wav", "voice_1.wav", "voice_2.wav", "voice_3.wav", "voice_4.wav", "page.wav", "tab.wav", "tip.wav"):
        seq += snd[name] + gap
    rnd = random.Random(2024)
    run = []
    for k in range(int(2.0 / MIN_GAP)):
        r = 1 + rnd.uniform(-0.05, 0.05)
        mix(run, resample(snd[f"voice_{k % 5}.wav"], r), int(k * MIN_GAP * SR))
    return seq + run + [0.0] * int(0.3 * SR)


def build(with_preview):
    snd = build_sounds()
    files = {str(OUT / k): wav_bytes(v) for k, v in snd.items()}
    if with_preview:
        files[str(PREVIEW)] = wav_bytes(build_preview(snd))
    return files, snd


def main():
    args = sys.argv[1:]
    if '--check' in args:
        files, _ = build(PREVIEW.is_file())
        bad = [p for p, b in files.items() if not Path(p).is_file() or Path(p).read_bytes() != b]
        for p in bad:
            print("DIFFERS:", p)
        print("check failed" if bad else f"check ok ({len(files)} files)")
        sys.exit(1 if bad else 0)
    files, snd = build('--preview' in args)
    for p, b in files.items():
        Path(p).parent.mkdir(parents=True, exist_ok=True)
        Path(p).write_bytes(b)
    for k, v in snd.items():
        print(f"{k}: {len(v) / SR * 1000:.0f} ms, peak {peak_db(v):.1f} dBFS")
    print(f"wrote {len(files)} files")


if __name__ == '__main__':
    main()
