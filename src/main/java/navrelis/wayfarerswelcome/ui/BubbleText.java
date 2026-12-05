package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import navrelis.wayfarerswelcome.content.Span;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The Wayfarer's speech bubble text: spans word wrapped into positioned draw operations for one width and GUI scale (the
 * body font's widths depend on the scale), in the site's colours. Coordinates are relative to the text's origin.
 */
final class BubbleText {
    static final int LINE = WikiLayout.LINE;
    private static final int KEY_PAD = 6;
    private static final Set<String> UNITS = Set.of("GB", "MB", "%", "s", "ms", "fps", "FPS", "chunks", "blocks");

    sealed interface Op {}

    record TextOp(float x, float y, String text, int color, String link, Font font) implements Op {}

    record SpriteOp(String name, float x, float y, float w, float h) implements Op {}

    record FillOp(float x, float y, float w, float h, int color, String link) implements Op {}

    final List<Op> ops = new ArrayList<>();
    float height;
    private float y;

    private BubbleText() {}

    /** Spans wrapped to width with the body font. */
    static BubbleText text(Font body, List<Span> spans, float width) {
        BubbleText l = new BubbleText();
        l.wrap(body, spans, 0, width, WikiTheme.site().text());
        l.height = l.y;
        return l;
    }

    private record Piece(String text, Span span, float width) {}

    private static final class Word {
        final boolean spaceBefore;
        /** Starts with the next space-separated part of the key span that ended the previous word. */
        final boolean keyJoin;
        /** A unit after a number ("10 GB"): never starts a line, the number moves down with it. */
        boolean glue;
        final List<Piece> pieces = new ArrayList<>();
        float width;

        Word(boolean spaceBefore, boolean keyJoin) {
            this.spaceBefore = spaceBefore;
            this.keyJoin = keyJoin;
        }
    }

    /** Word wraps spans starting at the current y; leaves y below the last line. */
    private void wrap(Font font, List<Span> spans, float x0, float width, int color) {
        List<Word> words = new ArrayList<>();
        Word word = null;
        boolean space = false;
        StringBuilder text = new StringBuilder();
        for (Span span : spans) {
            if (span.key()) {
                // a long key span may break at its spaces; parts on one line join into one keycap again
                boolean first = true;
                for (String part : span.text().trim().split(" +")) {
                    if (part.isEmpty()) continue;
                    if (!first) words.add(word = new Word(true, true));
                    else if (word == null || space) words.add(word = new Word(space, false));
                    first = false;
                    add(font, word, part, span);
                }
                space = false;
                continue;
            }
            for (int i = 0; i < span.text().length(); i++) {
                char c = span.text().charAt(i);
                if (c == ' ') {
                    if (word != null) add(font, word, text, span);
                    space = true;
                } else {
                    if (word == null || space) {
                        if (word != null) add(font, word, text, span);
                        words.add(word = new Word(space, false));
                        space = false;
                    }
                    text.append(c);
                }
            }
            if (word != null) add(font, word, text, span);
        }
        if (words.isEmpty()) return;
        for (int i = 1; i < words.size(); i++) words.get(i).glue = isUnitAfterNumber(words.get(i - 1), words.get(i));

        float x = 0;
        boolean empty = true;
        for (int wi = 0; wi < words.size(); wi++) {
            Word w = words.get(wi);
            float sp = w.spaceBefore && !empty ? font.spaceAdvance : 0;
            boolean join = w.keyJoin && !empty;
            float need = w.width - (join ? 2 * KEY_PAD : 0);
            for (int j = wi + 1; j < words.size() && words.get(j).glue; j++) need += font.spaceAdvance + words.get(j).width;
            float start = x + sp;
            // keycap sprites start on a whole GUI pixel (body font widths are fractional)
            if (!join && w.pieces.get(0).span.key()) start = (float) Math.ceil(start);
            if (!empty && !w.glue && start + need > width) {
                y += LINE;
                start = 0;
                join = false;
            }
            x = start;
            for (int i = 0; i < w.pieces.size(); i++) {
                Piece p = w.pieces.get(i);
                if (i == 0 && join) {
                    x = joinKey(font, p.text) - x0;
                } else {
                    if (p.span.key()) x = (float) Math.ceil(x);
                    emit(font, p, x0 + x, color);
                    x += p.width;
                }
            }
            empty = false;
        }
        y += LINE;
    }

    private static String plainText(Word w) {
        StringBuilder sb = new StringBuilder();
        for (Piece p : w.pieces) {
            if (p.span.key()) return "";
            sb.append(p.text);
        }
        return sb.toString();
    }

    private static boolean isUnitAfterNumber(Word before, Word word) {
        if (!word.spaceBefore) return false;
        String number = plainText(before);
        String unit = plainText(word).replaceAll("[.,;:!?)]+$", "");
        return !number.isEmpty() && Character.isDigit(number.charAt(number.length() - 1)) && UNITS.contains(unit);
    }

    /** Appends a key part (after a space) to the last keycap on this line; returns the keycap's new right edge. */
    private float joinKey(Font font, String part) {
        int i = ops.size() - 1;
        while (!(ops.get(i) instanceof SpriteOp s && s.name().equals("keycap"))) i--;
        SpriteOp cap = (SpriteOp) ops.get(i);
        TextOp t = (TextOp) ops.get(i + 1);
        String joined = t.text() + " " + part;
        float w = keyWidth(font, joined);
        ops.set(i, new SpriteOp(cap.name(), cap.x(), cap.y(), w, cap.h()));
        ops.set(i + 1, new TextOp(t.x(), t.y(), joined, t.color(), t.link(), t.font()));
        return cap.x() + w;
    }

    /** A keycap's width: whole GUI pixels, so its nine-slice edges stay on the pixel grid. */
    private static float keyWidth(Font font, String text) {
        return (float) Math.ceil(font.width(text)) + 2 * KEY_PAD;
    }

    private void add(Font font, Word word, CharSequence text, Span span) {
        if (text.isEmpty()) return;
        String s = text.toString();
        float w = span.key() ? keyWidth(font, s) : font.width(s);
        word.pieces.add(new Piece(s, span, w));
        word.width += w;
        if (text instanceof StringBuilder sb) sb.setLength(0);
    }

    private void emit(Font font, Piece p, float x, int color) {
        Span s = p.span;
        String link = s.link();
        if (s.key()) {
            // a cap about 24 px high centred on the line (a whole number of device px per art px); letters raised one art
            // px so they clear its thick bottom edge (font.texels is the device scale for a face)
            float k = GuiScale.art(font.texels, WikiLayout.SPRITE_ART), capH = Math.round(24 / k) * k;
            ops.add(new SpriteOp("keycap", x, y + (LINE - capH) / 2, p.width, capH));
            ops.add(new TextOp(x + KEY_PAD, y - k, p.text, WikiTheme.site().heading(), link, font));
            return;
        }
        WikiTheme t = WikiTheme.site();
        int c = link != null ? t.link() : s.bold() ? t.strong() : s.italic() ? t.em() : color;
        ops.add(new TextOp(x, y, p.text, c, link, font));
        if (link != null) {
            // the underline spans whole texels (screen pixels for the body font), like the glyphs
            float k = font.texels, ux = Math.round(x * k) / k;
            ops.add(new FillOp(ux, y + font.underlineOffset, Math.round((x + p.width) * k) / k - ux, font.underlineThickness, c, link));
        }
    }

    /** Number of characters in text ops (for the type-on effect). */
    int chars() {
        int n = 0;
        for (Op op : ops) if (op instanceof TextOp t) n += t.text().length();
        return n;
    }

    /** Number of non-space characters among the first limit characters of the text ops (for the bubble's voice). */
    int nonSpace(int limit) {
        int n = 0;
        for (Op op : ops) {
            if (!(op instanceof TextOp t)) continue;
            for (int i = 0; i < t.text().length() && limit > 0; i++, limit--) if (t.text().charAt(i) != ' ') n++;
        }
        return n;
    }

    /** Draws at (ox, oy); only the first limit characters. Ops outside [clipTop, clipBottom) are skipped. */
    void draw(RenderBackend b, float ox, float oy, int limit, float clipTop, float clipBottom) {
        int shown = 0;
        for (Op op : ops) {
            if (shown >= limit) return;
            switch (op) {
                case TextOp t -> {
                    if (oy + t.y + LINE < clipTop || oy + t.y > clipBottom) {
                        shown += t.text().length();
                        continue;
                    }
                    String s = t.text().length() <= limit - shown ? t.text() : t.text().substring(0, limit - shown);
                    t.font().draw(b, s, ox + t.x(), oy + t.y(), t.color());
                    shown += t.text().length();
                }
                case SpriteOp s -> {
                    if (oy + s.y() + s.h() >= clipTop && oy + s.y() <= clipBottom) Draw.sprite(b, s.name(), ox + s.x(), oy + s.y(), s.w(), s.h());
                }
                case FillOp f -> b.fill(ox + f.x(), oy + f.y(), f.w(), f.h(), f.color());
            }
        }
    }
}
