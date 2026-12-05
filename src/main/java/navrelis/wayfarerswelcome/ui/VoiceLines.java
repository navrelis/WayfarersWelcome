package navrelis.wayfarerswelcome.ui;

import java.util.EnumSet;
import java.util.Set;

/**
 * When the boot guide speaks its two voice lines, as pure state (no audio, no drawing): the greeting once at the very
 * start, the ready line once when loading is done. "Once" is per run of the game, not per view, so the guide that is
 * made again after the early window never repeats a line. The caller plays the sound and shows the text.
 */
final class VoiceLines {
    enum Line {
        /** Each part is shown in the bubble in turn (a part has to fit the bubble, which is at most 56 px high). */
        GREETING("voice_greeting", "Welcome to Nytheria, traveller. The road ahead's still being drawn, so take a seat.",
                "Have a look through my journal while you wait. I'll tell you the moment it's ready."),
        READY("voice_ready", "There we are. The road's ready whenever you are. Off you go, traveller.");

        final String sound;
        final String[] parts;

        Line(String sound, String... parts) {
            this.sound = sound;
            this.parts = parts;
        }

        int chars() {
            return VoiceLines.chars(parts);
        }
    }

    private static final Set<Line> SPOKEN = EnumSet.noneOf(Line.class);

    private Line active;
    private String[] parts;
    private int part;
    private double endsAt;

    /** Forgets which lines were spoken in this run (tests). */
    static synchronized void resetRun() {
        SPOKEN.clear();
    }

    /**
     * The line to start now, or null. A line is used up the first time it is due, spoken or not (so switching the voice on
     * later does not play a stale greeting). When loading is already done at the first check, only the ready line is due.
     * Only the boot guide speaks.
     */
    synchronized Line due(boolean enabled, boolean boot, boolean loadingDone) {
        if (!boot) return null;
        if (loadingDone && SPOKEN.add(Line.READY)) {
            SPOKEN.add(Line.GREETING);
            return enabled ? Line.READY : null;
        }
        if (SPOKEN.add(Line.GREETING)) return enabled ? Line.GREETING : null;
        return null;
    }

    /** The line is playing from now (seconds) for this long, with its own text. */
    void begin(Line line, double now, double seconds) {
        begin(line, line.parts, now, seconds);
    }

    /** The line is playing from now (seconds) for this long, showing these parts (a pack mascot's; none: no text). */
    void begin(Line line, String[] parts, double now, double seconds) {
        active = line;
        this.parts = parts;
        part = 0;
        endsAt = now + seconds;
    }

    /** The text now shown in the bubble; null when no line is active, "" when the line has no text. */
    String text() {
        return active == null ? null : part < parts.length ? parts[part] : "";
    }

    /** Characters in the active line's text (0 when none is active). */
    int chars() {
        return active == null ? 0 : chars(parts);
    }

    static int chars(String[] parts) {
        int n = 0;
        for (String p : parts) n += p.length();
        return n;
    }

    /** Moves on to the next part of the line; false if this was the last one. */
    boolean nextPart() {
        if (active == null || part + 1 >= parts.length) return false;
        part++;
        return true;
    }

    Line active() {
        return active;
    }

    /** Seconds of the active line's audio left at now. */
    double left(double now) {
        return endsAt - now;
    }

    /** True once, when the active line has run its length. */
    boolean finished(double now) {
        if (active == null || now < endsAt) return false;
        active = null;
        return true;
    }

    /** The line is over early (Continue, a new line); true if one was active. */
    boolean stop() {
        boolean was = active != null;
        active = null;
        return was;
    }

    /** Characters per second that make a text of this many characters finish together with the audio. */
    static float charsPerSecond(int chars, double seconds) {
        return seconds <= 0 ? Float.MAX_VALUE : (float) (chars / seconds);
    }
}
