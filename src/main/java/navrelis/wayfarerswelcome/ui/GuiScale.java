package navrelis.wayfarerswelcome.ui;

/**
 * The guide's device scale: device pixels per layout pixel, where layout pixels are the website's CSS px. Auto is what a
 * browser uses: the display scale of the window's monitor (Windows' 125 % = 1.25), or without one max(1, height / 1080).
 * The player's guide size multiplies it ({@link #ZOOMS}, percent), and it never shrinks the layout below 360x240 CSS px.
 * Used by every backend.
 */
public final class GuiScale {
    public static final int MIN_WIDTH = 360;
    public static final int MIN_HEIGHT = 240;
    /** The guide size steps, percent of auto; 100 = auto. */
    public static final int[] ZOOMS = {75, 90, 100, 110, 125, 150};
    public static final int AUTO = 100;

    private static volatile int zoom = AUTO;
    private static volatile float contentScale; // 0 = unknown

    private GuiScale() {}

    /** The player's guide size in percent of auto (snapped to a step). Any thread. */
    public static void setZoom(int percent) {
        zoom = snap(percent);
    }

    /** The window's content scale as the host reports it (glfwGetWindowContentScale); 0 or less = unknown. Any thread. */
    public static void setContentScale(float scale) {
        contentScale = scale > 0 && Float.isFinite(scale) ? scale : 0;
    }

    /** The nearest guide size step; values outside the steps' range (old integer scales 0..10) are auto. */
    public static int snap(int percent) {
        if (percent < ZOOMS[0] || percent > ZOOMS[ZOOMS.length - 1]) return AUTO;
        int best = AUTO;
        for (int z : ZOOMS) if (Math.abs(z - percent) < Math.abs(best - percent)) best = z;
        return best;
    }

    /** The auto scale for a framebuffer: the content scale, or without one max(1, height / 1080). */
    public static float auto(int framebufferHeight) {
        float c = contentScale;
        return c > 0 ? c : Math.max(1, framebufferHeight / 1080f);
    }

    /** The scale to draw with: auto times the guide size, at most what keeps 360x240 layout pixels. */
    public static float pick(int framebufferWidth, int framebufferHeight) {
        float s = auto(framebufferHeight) * zoom / 100f;
        return Math.max(0.25f, Math.min(s, Math.min(framebufferWidth / (float) MIN_WIDTH, framebufferHeight / (float) MIN_HEIGHT)));
    }

    /**
     * Layout pixels per art pixel for pixel art meant at about cssPerArt layout pixels each: a whole number of device
     * pixels (at least one), so every art pixel is the same size on screen at any scale.
     */
    public static float art(float scale, float cssPerArt) {
        return Math.max(1, Math.round(cssPerArt * scale)) / scale;
    }

    /** Layout pixels for a framebuffer size at a scale, rounded up so fills reach the window's edge. */
    public static int size(int framebufferSize, float scale) {
        return (int) Math.ceil(framebufferSize / scale - 1e-4f);
    }
}
