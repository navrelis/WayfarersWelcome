package navrelis.wayfarerswelcome.ui;

/** Nytheria colours (ARGB). */
public final class Palette {
    public static final int NAVY = 0xFF1B2340;
    static final int GOLD = 0xFFC9A24A;
    static final int PARCHMENT = 0xFFE9DCC0;
    static final int PLUM = 0xFF5B2A4E;
    static final int INK = 0xFF2B2118;
    static final int WHITE = 0xFFFFFFFF;
    static final int CREAM = 0xFFFFF6DE;
    static final int CREAM_DISABLED = 0xFFC9B080;
    static final int BODY = INK;
    static final int HEADING = 0xFF7B3148;
    /** **bold** text: a colour, not a second drawing pass. */
    static final int EMPHASIS = 0xFF8C3B12;
    /** The speech bubble's outline. */
    static final int OUTLINE = 0xFF090B1A;
    static final int LINK = 0xFF2F5D8A;
    static final int LINK_HOVER = 0xFF7B3148;

    private Palette() {}

    /** {r, g, b} in 0..1 of an ARGB colour, for GL clear colours. */
    public static float[] rgb(int argb) {
        return new float[] {(argb >> 16 & 0xFF) / 255f, (argb >> 8 & 0xFF) / 255f, (argb & 0xFF) / 255f};
    }

    /** Fallback colour for a GUI sprite whose texture is missing. */
    static int fallback(String sprite) {
        return switch (sprite) {
            case "frame", "keycap", "checkbox", "scroll_track" -> NAVY;
            case "page", "speech", "speech_tail", "tab_selected" -> PARCHMENT;
            case "tab", "button", "scroll_thumb" -> PLUM;
            case "tab_hover", "button_hover" -> 0xFF7A3D69;
            case "button_disabled" -> 0xFF4A4458;
            case "progress_frame" -> INK;
            case "progress_fill", "divider", "checkbox_checked", "ram_warn" -> GOLD;
            case "callout" -> 0xFFDCCBA6;
            case "ram_ok" -> 0xFF5E9A4A;
            case "ram_bad" -> 0xFFB5483A;
            default -> PLUM;
        };
    }
}
