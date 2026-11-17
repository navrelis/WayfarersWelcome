package navrelis.wayfarerswelcome.ui;

import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * A single-line text field in the guide's style: a parchment inset, the body font, a blinking caret and a placeholder.
 * The editing (caret, delete, word moves, length limit, filtering) is pure and has no Minecraft classes; hosts deliver
 * {@link #charTyped}, {@link #paste} and {@link #keyPressed} (GLFW key codes). The field only reacts while it has focus.
 */
final class TextField {
    static final int PAD = 4, MODS_CONTROL = 2;
    private static final int BACKSPACE = 259, DELETE = 261, HOME = 268, END = 269, LEFT = 263, RIGHT = 262, ESCAPE = 256;
    private static final float BLINK_SECONDS = 0.53f;
    private static final int PLACEHOLDER = 0xFF8A7A60;

    private final StringBuilder text = new StringBuilder();
    private final int maxLength;
    private final String placeholder;
    private Consumer<String> listener = s -> {};
    private int caret;
    private boolean focused;
    private float blink, scrollX;
    private int x, y, w, h;
    private ToDoubleFunction<String> measure = String::length;

    TextField(int maxLength, String placeholder) {
        this.maxLength = maxLength;
        this.placeholder = placeholder;
    }

    /** Called with the new text after every change of the text (not after caret moves). */
    void setChangeListener(Consumer<String> listener) {
        this.listener = listener;
    }

    String text() {
        return text.toString();
    }

    int caret() {
        return caret;
    }

    boolean focused() {
        return focused;
    }

    void setFocused(boolean focused) {
        this.focused = focused;
        blink = 0;
    }

    /** Replaces the text (cut to the maximum length), caret at the end. */
    void setText(String s) {
        String cut = filter(s, maxLength);
        if (cut.contentEquals(text)) return;
        text.setLength(0);
        text.append(cut);
        caret = text.length();
        changed();
    }

    // ---- input ----

    /** A typed code point; control characters and non-BMP code points (the fonts have none) are ignored. */
    boolean charTyped(int codepoint) {
        if (!focused) return false;
        if (accepts(codepoint)) insert(String.valueOf((char) codepoint));
        return true;
    }

    /** Pasted text at the caret: control characters (also line breaks) dropped, cut to the free room. */
    boolean paste(String s) {
        if (!focused) return false;
        insert(filter(s, maxLength));
        return true;
    }

    /** glfw key codes; true = consumed. Everything that edits or moves the caret is consumed while focused, so page shortcuts do not fire. */
    boolean keyPressed(int key, int mods) {
        if (!focused) return false;
        boolean ctrl = (mods & MODS_CONTROL) != 0;
        switch (key) {
            case BACKSPACE -> remove(ctrl ? wordStart(caret) : Math.max(0, caret - 1), caret);
            case DELETE -> remove(caret, ctrl ? wordEnd(caret) : Math.min(text.length(), caret + 1));
            case LEFT -> moveTo(ctrl ? wordStart(caret) : Math.max(0, caret - 1));
            case RIGHT -> moveTo(ctrl ? wordEnd(caret) : Math.min(text.length(), caret + 1));
            case HOME -> moveTo(0);
            case END -> moveTo(text.length());
            case ESCAPE -> {
                if (text.length() > 0) {
                    text.setLength(0);
                    caret = 0;
                    changed();
                } else {
                    setFocused(false);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Focus on a click inside, the caret at the nearest letter gap; a click outside takes the focus away (not consumed). */
    boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        if (!contains(mx, my)) {
            setFocused(false);
            return false;
        }
        setFocused(true);
        caret = caretAt(text.toString(), mx - (x + PAD) + scrollX, measure);
        return true;
    }

    boolean contains(double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ---- pure helpers ----

    static boolean accepts(int cp) {
        return cp >= 0x20 && cp <= 0xFFFF && !Character.isISOControl(cp) && !Character.isSurrogate((char) cp);
    }

    static String filter(String s, int room) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length() && sb.length() < room; i++) {
            if (accepts(s.charAt(i))) sb.append(s.charAt(i));
        }
        return sb.toString();
    }

    /** The letter gap (0..length) nearest to relX, measured from the text's left edge. */
    static int caretAt(String s, double relX, ToDoubleFunction<String> width) {
        int best = 0;
        double bestDist = Math.abs(relX);
        for (int i = 1; i <= s.length(); i++) {
            double d = Math.abs(relX - width.applyAsDouble(s.substring(0, i)));
            if (d < bestDist) {
                best = i;
                bestDist = d;
            }
        }
        return best;
    }

    private int wordStart(int from) {
        int i = from;
        while (i > 0 && Character.isWhitespace(text.charAt(i - 1))) i--;
        if (i > 0) {
            boolean word = isWord(text.charAt(i - 1));
            while (i > 0 && !Character.isWhitespace(text.charAt(i - 1)) && isWord(text.charAt(i - 1)) == word) i--;
        }
        return i;
    }

    private int wordEnd(int from) {
        int n = text.length(), i = from;
        while (i < n && Character.isWhitespace(text.charAt(i))) i++;
        if (i < n) {
            boolean word = isWord(text.charAt(i));
            while (i < n && !Character.isWhitespace(text.charAt(i)) && isWord(text.charAt(i)) == word) i++;
        }
        return i;
    }

    private static boolean isWord(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private void insert(String s) {
        s = s.substring(0, Math.min(s.length(), maxLength - text.length()));
        if (s.isEmpty()) return;
        text.insert(caret, s);
        caret += s.length();
        changed();
    }

    private void remove(int from, int to) {
        if (from >= to) return;
        text.delete(from, to);
        caret = from;
        changed();
    }

    private void moveTo(int pos) {
        caret = pos;
        blink = 0;
    }

    private void changed() {
        blink = 0;
        listener.accept(text.toString());
    }

    // ---- drawing ----

    /** Draws the field in the box (GUI pixels) and remembers the box for clicks. */
    void render(RenderBackend b, Font font, int bx, int by, int bw, int bh, float dt) {
        layout(bx, by, bw, bh, font::width);
        Draw.sprite(b, "callout", x, y, w, h);
        if (focused) Draw.outline(b, x, y, w, h, Palette.GOLD);
        drawText(b, font, Palette.BODY, PLACEHOLDER, dt);
    }

    /** Only the text, caret and placeholder in the box, in these colours (the box is drawn by the caller); remembers the box for clicks. */
    void renderText(RenderBackend b, Font font, int bx, int by, int bw, int bh, float dt, int ink, int placeholderInk) {
        layout(bx, by, bw, bh, font::width);
        drawText(b, font, ink, placeholderInk, dt);
    }

    private void drawText(RenderBackend b, Font font, int ink, int placeholderInk, float dt) {
        blink += dt;
        int innerW = w - 2 * PAD;
        String s = text.toString();
        scrollX = scrollFor((float) measure.applyAsDouble(s.substring(0, caret)), (float) measure.applyAsDouble(s), innerW, scrollX);
        b.pushScissor(x + PAD, y, innerW, h);
        try {
            if (s.isEmpty()) {
                font.drawLeft(b, placeholder, x + PAD, y, h, placeholderInk);
            } else {
                font.drawLeft(b, s, x + PAD - scrollX, y, h, ink);
            }
            if (focused && blink % (2 * BLINK_SECONDS) < BLINK_SECONDS) {
                float cx = x + PAD - scrollX + (float) measure.applyAsDouble(s.substring(0, caret));
                b.fill(Math.round(cx), y + 3, 1, h - 6, ink);
            }
        } finally {
            b.popScissor();
        }
    }

    /** Box and text measure, without drawing (tests, hosts that lay out before they draw). */
    void layout(int bx, int by, int bw, int bh, ToDoubleFunction<String> measure) {
        x = bx;
        y = by;
        w = bw;
        h = bh;
        this.measure = measure;
    }

    /** The scroll that keeps the caret inside the inner width (room for the caret's own pixel), no more than needed. */
    static float scrollFor(float caretX, float textW, float innerW, float scroll) {
        float s = scroll;
        if (caretX - s > innerW - 1) s = caretX - innerW + 1;
        if (caretX < s) s = caretX;
        return Math.max(0, Math.min(s, Math.max(0, textW - innerW + 1)));
    }
}
