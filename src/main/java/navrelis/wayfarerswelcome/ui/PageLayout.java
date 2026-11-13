package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import navrelis.wayfarerswelcome.content.Block;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Span;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * Page blocks laid out into positioned draw operations for one width and GUI scale (the body font's widths depend on the
 * scale). Coordinates are relative to the text area. Headings use the pixel font, everything else the body font.
 */
final class PageLayout {
    static final int LINE = 12;
    private static final int KEY_PAD = 3;
    private static final Set<String> UNITS = Set.of("GB", "MB", "%", "s", "ms", "fps", "FPS", "chunks", "blocks");

    sealed interface Op {}

    record TextOp(float x, float y, String text, int color, String link, Font font) implements Op {}

    record SpriteOp(String name, float x, float y, float w, float h) implements Op {}

    record FillOp(float x, float y, float w, float h, int color, String link) implements Op {}

    final List<Op> ops = new ArrayList<>();
    float height;
    private final Font heading, body;
    private float y;

    private PageLayout(Font heading, Font body) {
        this.heading = heading;
        this.body = body;
    }

    /** A page body; tip is the tip shown by ::tip:: (may be null). */
    static PageLayout page(Font heading, Font body, List<Block> blocks, float width, List<Span> tip, Content content) {
        PageLayout l = new PageLayout(heading, body);
        Block previous = null;
        for (Block block : blocks) {
            if (previous != null) l.y += previous instanceof Block.Bullet && block instanceof Block.Bullet ? 1 : 5;
            l.block(block, width, tip, content);
            previous = block;
        }
        l.height = l.y;
        return l;
    }

    /** Plain wrapped text, e.g. the speech bubble. */
    static PageLayout text(Font body, List<Span> spans, float width, int color) {
        PageLayout l = new PageLayout(body, body);
        l.wrap(body, spans, 0, width, color);
        l.height = l.y;
        return l;
    }

    private void block(Block block, float width, List<Span> tip, Content content) {
        switch (block) {
            case Block.Heading h -> {
                wrap(heading, h.spans(), 0, width, Palette.HEADING);
                if (h.level() == 1) {
                    ops.add(new SpriteOp("divider", 0, y, width, 5));
                    y += 5;
                }
            }
            case Block.Paragraph p -> wrap(body, p.spans(), 0, width, Palette.BODY);
            case Block.Bullet bl -> {
                if (body.has('•')) ops.add(new TextOp(2, y, "•", Palette.HEADING, null, body));
                else ops.add(new FillOp(2, y + 5, 3, 3, Palette.HEADING, null));
                wrap(body, bl.spans(), 10, width - 10, Palette.BODY);
            }
            case Block.Callout c -> box("callout", c.spans(), width, 0);
            case Block.Tip t -> {
                if (tip != null) {
                    List<Span> spans = new ArrayList<>();
                    spans.add(new Span("Tip: ", true, false, false, null));
                    spans.addAll(tip);
                    box("callout", spans, width, 0);
                }
            }
            case Block.RamCheck r -> ramCheck(width, content);
        }
    }

    /** A boxed paragraph; gem is the width reserved on the left for an icon (0 for none). */
    private int box(String sprite, List<Span> spans, float width, int gem) {
        int index = ops.size();
        float top = y;
        y += 4;
        wrap(body, spans, 7 + gem, width - 12 - gem, Palette.BODY);
        y += 2;
        ops.add(index, new SpriteOp(sprite, 0, top, width, y - top));
        return index;
    }

    private void ramCheck(float width, Content content) {
        float allocated = Content.allocatedGb();
        float recommended = content.ramNumber("ram_recommended_gb", 10);
        float minimum = content.ramNumber("ram_minimum_gb", 8);
        // Runtime.maxMemory() reports a little less than -Xmx, so allow some slack
        String gem, verdict;
        if (allocated >= recommended * 0.95f) {
            gem = "ram_ok";
            verdict = "That is enough. You are all set.";
        } else if (allocated >= minimum * 0.95f) {
            gem = "ram_warn";
            verdict = "This works, but more memory runs smoother.";
        } else {
            gem = "ram_bad";
            verdict = "Too little. Raise the memory in your launcher.";
        }
        List<Span> spans = List.of(
                new Span(String.format(Locale.ROOT, "Allocated: %.1f GB.", allocated), true, false, false, null),
                Span.plain(" Recommended " + content.variables().getOrDefault("ram_recommended_gb", "10")
                        + " GB, minimum " + content.variables().getOrDefault("ram_minimum_gb", "8") + " GB. " + verdict));
        float top = y;
        box("callout", spans, width, 12);
        ops.add(new SpriteOp(gem, 7, top + 5, 9, 9));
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
            // 13 px cap from 1 px above the line; letters higher than body text so they clear its thick bottom edge
            // (2 px for the pixel font, 1 px for the body font, whose capitals start higher in the line)
            ops.add(new SpriteOp("keycap", x, y - 1, p.width, LINE + 1));
            ops.add(new TextOp(x + KEY_PAD, y - (font.texels > 1 ? 1 : 2), p.text, Palette.CREAM, link, font));
            return;
        }
        int c = link != null ? Palette.LINK : s.bold() ? Palette.EMPHASIS : s.italic() ? Palette.HEADING : color;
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

    /** Draws at (ox, oy); only the first limit characters; hovered = link url under the mouse. Ops outside [clipTop, clipBottom) are skipped. */
    void draw(RenderBackend b, float ox, float oy, int limit, String hovered, float clipTop, float clipBottom) {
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
                    int c = t.link() != null && t.link().equals(hovered) && t.color() == Palette.LINK ? Palette.LINK_HOVER : t.color();
                    t.font().draw(b, s, ox + t.x(), oy + t.y(), c);
                    shown += t.text().length();
                }
                case SpriteOp s -> {
                    if (oy + s.y() + s.h() >= clipTop && oy + s.y() <= clipBottom) Draw.sprite(b, s.name(), ox + s.x(), oy + s.y(), s.w(), s.h());
                }
                case FillOp f -> {
                    int c = f.link() != null && f.link().equals(hovered) ? Palette.LINK_HOVER : f.color();
                    b.fill(ox + f.x(), oy + f.y(), f.w(), f.h(), c);
                }
            }
        }
    }

    /** The link url at a point relative to the layout origin, or null. */
    String linkAt(float x, float y) {
        for (Op op : ops) {
            if (op instanceof TextOp t && t.link() != null && x >= t.x() && x < t.x() + t.font().width(t.text()) + 1 && y >= t.y() && y < t.y() + LINE) {
                return t.link();
            }
        }
        return null;
    }
}
