package navrelis.wayfarerswelcome.ui;

/** The guide's GUI scale: the largest integer scale that still gives at least 400x240 GUI pixels. Used by every backend. */
public final class GuiScale {
    public static final int MIN_WIDTH = 400;
    public static final int MIN_HEIGHT = 240;

    private GuiScale() {}

    public static int pick(int framebufferWidth, int framebufferHeight) {
        return Math.max(1, Math.min(framebufferWidth / MIN_WIDTH, framebufferHeight / MIN_HEIGHT));
    }
}
