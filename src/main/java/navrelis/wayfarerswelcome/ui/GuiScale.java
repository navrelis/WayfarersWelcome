package navrelis.wayfarerswelcome.ui;

/**
 * The guide's GUI scale: by default the largest integer scale that still gives at least 400x240 GUI pixels, or the
 * player's smaller preference (settings panel). Used by every backend.
 */
public final class GuiScale {
    public static final int MIN_WIDTH = 400;
    public static final int MIN_HEIGHT = 240;

    private static volatile int preferred; // 0 = auto
    private static volatile int lastMax = 1;

    private GuiScale() {}

    /** The player's preferred scale; 0 or less = auto. Any thread. */
    public static void setPreferred(int scale) {
        preferred = Math.max(0, scale);
    }

    /** The largest scale that fits a framebuffer (the auto scale), at least 1. */
    public static int maxFor(int framebufferWidth, int framebufferHeight) {
        return Math.max(1, Math.min(framebufferWidth / MIN_WIDTH, framebufferHeight / MIN_HEIGHT));
    }

    /** The scale to draw with: the auto scale, or the preference if that is smaller. Remembers the auto scale for {@link #lastMax}. */
    public static int pick(int framebufferWidth, int framebufferHeight) {
        int max = maxFor(framebufferWidth, framebufferHeight);
        lastMax = max;
        int p = preferred;
        return p <= 0 ? max : Math.max(1, Math.min(p, max));
    }

    /** The auto scale of the framebuffer last given to {@link #pick}: the upper limit the settings panel offers. */
    public static int lastMax() {
        return lastMax;
    }
}
