package navrelis.wayfarerswelcome.ui;

/** Nytheria colours (ARGB). */
public final class Palette {
    public static final int NAVY = 0xFF1B2340;
    static final int GOLD = 0xFFC9A24A;
    static final int PARCHMENT = 0xFFE9DCC0;
    static final int PLUM = 0xFF5B2A4E;
    static final int WHITE = 0xFFFFFFFF;

    private Palette() {}

    /** The game window's first paint and the guide's fallback ground: NAVY, or the pack's "background" colour. */
    public static int window() {
        return WikiTheme.site().window();
    }

    /** {r, g, b} in 0..1 of an ARGB colour, for GL clear colours. */
    public static float[] rgb(int argb) {
        return new float[] {(argb >> 16 & 0xFF) / 255f, (argb >> 8 & 0xFF) / 255f, (argb & 0xFF) / 255f};
    }

    /** Fallback colour for a GUI sprite whose texture is missing. */
    static int fallback(String sprite) {
        return sprite.equals("checkbox_checked") ? GOLD : NAVY;
    }
}
