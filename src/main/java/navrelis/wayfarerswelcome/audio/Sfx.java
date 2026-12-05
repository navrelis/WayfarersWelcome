package navrelis.wayfarerswelcome.audio;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.LockSupport;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.ConfigDir;
import navrelis.wayfarerswelcome.content.WelcomeConfig;
import navrelis.wayfarerswelcome.render.ImageSource;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The guide's own sound effects. No Minecraft classes: the guide runs before Minecraft's sound engine exists (early window,
 * boot overlay), so this plays through javax.sound.sampled on one daemon thread. Every method returns at once from any thread.
 *
 * Volume = Minecraft's master volume (options.txt) x sfx_volume (welcome.json) x the player's own volume (settings panel,
 * {@link #setPlayerVolume}), 0 when the player muted the guide. The Wayfarer's voice lines use the player's volume boosted by
 * {@link #VOICE_BOOST} (capped at 1) so they sit above the blips. At 0 nothing is played and no audio line is opened. Any Java Sound problem switches Sfx off for the rest of the run.
 */
public final class Sfx {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    static final int RATE = 44100, MAX_VOICES = 8, BLOCK = 512, VOICE_VARIANTS = 5, LINE_FADE_FRAMES = RATE * 3 / 10;
    static final float VOICE_BOOST = 1.6f;
    /** Least time between two speech blips: a fast bubble gives at most about nine a second. */
    static final long VOICE_GAP_NANOS = 110_000_000L;
    private static final long IDLE_CLOSE_NANOS = 2_000_000_000L, MASTER_REREAD_NANOS = 2_000_000_000L;
    private static final String PATH = "/wayfarerswelcome/sounds/";

    /** line: a voice line on the same mixer; a line request without a name means stop the line. */
    private record Request(String name, float pitch, boolean line) {}

    private static final ConcurrentLinkedQueue<Request> QUEUE = new ConcurrentLinkedQueue<>();
    private static Thread thread;
    private static final Map<String, Float> LINE_SECONDS = new ConcurrentHashMap<>();
    private static volatile boolean disabled;
    private static volatile float playerVolume = 1f;
    private static volatile boolean playerMuted;
    private static volatile long lastVoice = System.nanoTime() - VOICE_GAP_NANOS;

    private Sfx() {}

    /** One speech blip: a random one of five, pitch 0.95 to 1.05; skipped when the last one was under {@link #VOICE_GAP_NANOS} ago. */
    public static void voice() {
        long now = System.nanoTime();
        if (!voiceDue(now, lastVoice)) return;
        lastVoice = now;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        play(new Request("voice_" + r.nextInt(VOICE_VARIANTS), 0.95f + r.nextFloat() * 0.1f, false));
    }

    public static void page() {
        play(new Request("page", 1f, false));
    }

    public static void tab() {
        play(new Request("tab", 1f, false));
    }

    public static void tip() {
        play(new Request("tip", 1f, false));
    }

    /** The player's own volume (0..1) and mute switch; takes effect for the next sound. Any thread. */
    public static void setPlayerVolume(float volume, boolean muted) {
        playerVolume = WelcomeConfig.clampVolume(volume);
        playerMuted = muted;
    }

    /** A spoken line (sounds/NAME.wav, or a "config:" file such as a pack mascot's): one at a time, a new line fades the old one out. Louder than the blips: see {@link #lineVolume(float, float, float, boolean)}. */
    public static void line(String name) {
        play(new Request(name, 1f, true));
    }

    /** Fades the current voice line out over about 0.3 s; nothing happens when no line plays. */
    public static void stopLine() {
        if (thread != null) play(new Request(null, 1f, true));
    }

    /** Length of sounds/NAME.wav (or a "config:" file) in seconds, 0 if it cannot be read. */
    public static float lineSeconds(String name) {
        return LINE_SECONDS.computeIfAbsent(key(name), k -> {
            try (InputStream in = open(name)) {
                return in == null ? 0f : parseWav(in.readAllBytes()).length / (float) RATE;
            } catch (IOException | RuntimeException e) {
                return 0f;
            }
        });
    }

    /** A sound's WAV: "config:..." a file in the config folder, else sounds/NAME.wav in the jar; null if missing. */
    private static InputStream open(String name) throws IOException {
        return name.startsWith(Branding.CONFIG_PREFIX) ? ImageSource.open(name) : Sfx.class.getResourceAsStream(PATH + name + ".wav");
    }

    /** A sound's cache key: a "config:" sound by its file (the config folder can change), a jar sound by name. */
    private static String key(String name) {
        Path file = Branding.configFile(name);
        return file != null ? file.toString() : name;
    }

    private static void play(Request request) {
        if (disabled) return;
        try {
            QUEUE.add(request);
            ensureThread();
            LockSupport.unpark(thread);
        } catch (Throwable t) {
            disable(t);
        }
    }

    private static synchronized void ensureThread() {
        if (thread != null) return;
        Thread t = new Thread(Sfx::run, "WayfarersWelcome-Sfx");
        t.setDaemon(true);
        thread = t;
        t.start();
    }

    private static void disable(Throwable t) {
        if (!disabled) LOG.info("Wayfarers Welcome sound effects are off: {}", t.toString());
        disabled = true;
        QUEUE.clear();
    }

    // ---- the sound thread ----

    private static final Map<String, short[]> CACHE = new HashMap<>();
    private static float master = 1f, sfx = -1f;
    private static long masterRead;

    private static void run() {
        SourceDataLine line = null;
        try {
            List<Playing> active = new ArrayList<>();
            short[] block = new short[BLOCK];
            byte[] bytes = new byte[BLOCK * 2];
            long lastAudible = System.nanoTime();
            while (!disabled) {
                for (Request r; (r = QUEUE.poll()) != null; ) {
                    if (r.line) fadeOutLine(active);
                    if (r.name == null) continue;
                    Playing p = newPlaying(load(r.name), r.pitch, r.line ? lineVolume() : volume());
                    if (p == null) continue;
                    p.line = r.line;
                    if (active.size() >= MAX_VOICES) dropOldestEffect(active);
                    active.add(p);
                }
                if (active.isEmpty()) {
                    long idle = System.nanoTime() - lastAudible;
                    if (line != null && idle >= IDLE_CLOSE_NANOS) {
                        line.close();
                        line = null;
                    }
                    if (line != null) LockSupport.parkNanos(IDLE_CLOSE_NANOS - idle);
                    else LockSupport.park();
                    continue;
                }
                if (line == null) line = open();
                for (Playing p : active) {
                    if (p.line) p.gain = lineVolume(); // volume and mute changes reach a line that is already speaking
                }
                mix(active, block, BLOCK);
                for (int i = 0; i < BLOCK; i++) {
                    bytes[2 * i] = (byte) block[i];
                    bytes[2 * i + 1] = (byte) (block[i] >> 8);
                }
                line.write(bytes, 0, bytes.length);
                lastAudible = System.nanoTime();
            }
        } catch (Throwable t) {
            disable(t);
        } finally {
            if (line != null) line.close();
        }
    }

    private static SourceDataLine open() throws Exception {
        AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
        SourceDataLine line = AudioSystem.getSourceDataLine(format);
        line.open(format, 8192); // about 93 ms: short enough that a new sound is not far behind
        line.start();
        return line;
    }

    private static short[] load(String name) throws IOException {
        short[] pcm = CACHE.get(key(name));
        if (pcm == null) {
            try (InputStream in = open(name)) {
                if (in == null) throw new IOException("missing sound " + name);
                pcm = parseWav(in.readAllBytes());
            }
            CACHE.put(key(name), pcm);
        }
        return pcm;
    }

    private static float volume() {
        long now = System.nanoTime();
        if (masterRead == 0 || now - masterRead >= MASTER_REREAD_NANOS) {
            masterRead = now;
            try {
                master = masterVolume(FabricLoader.getInstance().getGameDir().resolve("options.txt"));
            } catch (RuntimeException e) {
                master = 1f;
            }
        }
        if (sfx < 0) sfx = WelcomeConfig.load(ConfigDir.get().resolve("welcome.json")).sfxVolume();
        return effectiveVolume(master, sfx, playerVolume, playerMuted);
    }

    /** Like {@link #volume()} but for voice lines; volume() refreshes the cached master and sfx values. */
    private static float lineVolume() {
        volume();
        return lineVolume(master, sfx, playerVolume, playerMuted);
    }

    // ---- pure parts (unit tests) ----

    /** A blip may play when at least {@link #VOICE_GAP_NANOS} have passed since the last one (System.nanoTime values). */
    static boolean voiceDue(long now, long last) {
        return now - last >= VOICE_GAP_NANOS;
    }

    /** Minecraft master x welcome.json x the player's volume, each clamped to 0..1; 0 when muted. */
    static float effectiveVolume(float master, float sfx, float player, boolean muted) {
        if (muted) return 0f;
        return WelcomeConfig.clampVolume(master) * WelcomeConfig.clampVolume(sfx) * WelcomeConfig.clampVolume(player);
    }

    /** Voice lines: Minecraft master x welcome.json x min(1, the player's volume x {@link #VOICE_BOOST}); 0 when muted. */
    static float lineVolume(float master, float sfx, float player, boolean muted) {
        if (muted) return 0f;
        return WelcomeConfig.clampVolume(master) * WelcomeConfig.clampVolume(sfx) * Math.min(1f, WelcomeConfig.clampVolume(player) * VOICE_BOOST);
    }

    /** soundCategory_master from options.txt; 1 if the file or the key is missing or the value is not a number. */
    static float masterVolume(Path options) {
        try {
            for (String line : Files.readAllLines(options, StandardCharsets.UTF_8)) {
                if (line.startsWith("soundCategory_master:")) {
                    float v = Float.parseFloat(line.substring(line.indexOf(':') + 1).trim());
                    return Float.isNaN(v) ? 1f : WelcomeConfig.clampVolume(v);
                }
            }
        } catch (IOException | RuntimeException e) {
            // unreadable or malformed: full volume, like Minecraft's own default
        }
        return 1f;
    }

    /** 16-bit PCM mono 44100 Hz WAV to samples. */
    static short[] parseWav(byte[] wav) throws IOException {
        ByteBuffer b = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN);
        if (wav.length < 12 || !tag(wav, 0, "RIFF") || !tag(wav, 8, "WAVE")) throw new IOException("not a WAV file");
        boolean fmtOk = false;
        for (int pos = 12; pos + 8 <= wav.length; ) {
            int size = b.getInt(pos + 4), body = pos + 8;
            if (size < 0) break;
            if (tag(wav, pos, "fmt ") && size >= 16 && body + 16 <= wav.length) {
                fmtOk = b.getShort(body) == 1 && b.getShort(body + 2) == 1 && b.getInt(body + 4) == RATE && b.getShort(body + 14) == 16;
            } else if (tag(wav, pos, "data")) {
                if (!fmtOk) break;
                short[] pcm = new short[Math.min(size, wav.length - body) / 2];
                b.position(body);
                b.asShortBuffer().get(pcm);
                return pcm;
            }
            pos = body + size + (size & 1);
        }
        throw new IOException("unsupported WAV (need 16-bit PCM mono 44100 Hz)");
    }

    private static boolean tag(byte[] b, int at, String s) {
        return at + 4 <= b.length && new String(b, at, 4, StandardCharsets.ISO_8859_1).equals(s);
    }

    /** One sound being played: pcm read at `step` samples per output sample, scaled by `gain`. */
    static final class Playing {
        final short[] pcm;
        final double step;
        float gain;
        double pos;
        boolean line;
        int fadeLeft, fadeTotal;

        Playing(short[] pcm, double step, float gain) {
            this.pcm = pcm;
            this.step = step;
            this.gain = gain;
        }

        boolean done() {
            return pos >= pcm.length;
        }

        /** Fades out linearly over this many output samples, then ends. */
        void startFade(int frames) {
            if (fadeTotal > 0) return;
            fadeTotal = fadeLeft = Math.max(1, frames);
        }

        /** Linear interpolation between neighbouring samples. */
        float sample() {
            int i = (int) pos;
            float a = pcm[i], c = i + 1 < pcm.length ? pcm[i + 1] : 0f;
            return (a + (c - a) * (float) (pos - i)) * gain * (fadeTotal > 0 ? (float) fadeLeft / fadeTotal : 1f);
        }
    }

    /** null when the volume is 0 (the sound is skipped and no line is opened). */
    static Playing newPlaying(short[] pcm, float pitch, float volume) {
        return volume > 0f ? new Playing(pcm, pitch, volume) : null;
    }

    /** Starts the fade-out of the voice line that is playing, if any. */
    static void fadeOutLine(List<Playing> active) {
        for (Playing p : active) {
            if (p.line) p.startFade(LINE_FADE_FRAMES);
        }
    }

    /** Makes room for a new sound: the oldest one that is not a voice line goes. */
    static void dropOldestEffect(List<Playing> active) {
        for (int i = 0; i < active.size(); i++) {
            if (!active.get(i).line) {
                active.remove(i);
                return;
            }
        }
        active.remove(0);
    }

    /** Adds the next `frames` samples of every active sound, clamps to 16 bit, and drops the finished sounds. */
    static void mix(List<Playing> active, short[] out, int frames) {
        for (int f = 0; f < frames; f++) {
            float sum = 0;
            for (Playing p : active) {
                if (p.done()) continue;
                sum += p.sample();
                p.pos += p.step;
                if (p.fadeTotal > 0 && --p.fadeLeft <= 0) p.pos = p.pcm.length;
            }
            out[f] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(sum)));
        }
        active.removeIf(Playing::done);
    }
}
