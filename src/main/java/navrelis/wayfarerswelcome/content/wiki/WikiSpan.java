package navrelis.wayfarerswelcome.content.wiki;

/** A run of inline text with one style (flags, see the constants). link is a target ("wiki:...", "https://...") or null. A hard line break is a span "\n". */
public record WikiSpan(String text, int flags, String link) {
    public static final int BOLD = 1, ITALIC = 2, STRIKE = 4, CODE = 8, KEY = 16;
    public static final String BREAK = "\n";

    public boolean is(int flag) {
        return (flags & flag) != 0;
    }

    public boolean isBreak() {
        return BREAK.equals(text) && flags == 0;
    }
}
