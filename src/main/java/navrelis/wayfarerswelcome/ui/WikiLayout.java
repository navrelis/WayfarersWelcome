package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import navrelis.wayfarerswelcome.content.wiki.WikiBlock;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSpan;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * A wiki page (docs/wiki-format.md) laid out for one width and GUI scale into positioned draw operations, in the guide's
 * style: headings in the pixel font, text in the body font, tables wrapped to the column, callouts as boxes (a spoiler
 * closed until clicked), images scaled down to fit and never drawn larger than 1:1 screen pixels. Coordinates are GUI
 * pixels relative to the layout origin; nothing is placed outside [0, width).
 */
final class WikiLayout {
    static final int LINE = PageLayout.LINE;
    private static final int GAP = 5, HEADING_GAP = 9, INDENT = 11, KEY_PAD = 3, CODE_PAD = 2, CELL_PAD = 3, BOX_LEFT = 9, BOX_RIGHT = 6, MIN_COLUMN = 22;
    private static final int GRID = 0x5A2B2118, HEADER_BG = 0x30C9A24A, CODE_BG = 0x1A2B2118, CODE_INK = 0xFF4A3424;

    sealed interface Op {}

    record TextOp(float x, float y, String text, int color, String link, Font font) implements Op {}

    record SpriteOp(String name, float x, float y, float w, float h) implements Op {}

    record FillOp(float x, float y, float w, float h, int color, String link) implements Op {}

    /** path: the full classpath path; loaded the first time it is drawn. */
    record ImageOp(String path, float x, float y, float w, float h) implements Op {}

    /** A clickable area: a link target or a spoiler to toggle. */
    private record Hit(float x, float y, float w, float h, String link, WikiBlock.Callout toggle) {
        boolean contains(float px, float py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private record Piece(String text, WikiSpan span, float w) {}

    private static final class Word {
        final boolean spaceBefore, breakBefore;
        final List<Piece> pieces = new ArrayList<>();
        float w;

        Word(boolean spaceBefore, boolean breakBefore) {
            this.spaceBefore = spaceBefore;
            this.breakBefore = breakBefore;
        }
    }

    private static final class Line {
        final List<Piece> pieces = new ArrayList<>();
        final List<Float> xs = new ArrayList<>();
        float width;

        void add(Piece p, float x) {
            pieces.add(p);
            xs.add(x);
            width = x + p.w;
        }
    }

    private final WikiDoc doc;
    private final WikiIndex index;
    private final WikiTheme theme;
    private final Set<WikiBlock.Callout> open = Collections.newSetFromMap(new IdentityHashMap<>());
    final List<Op> ops = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> anchors = new HashMap<>();
    private final List<Heading> headings = new ArrayList<>();
    private float width = -1, height, y;
    private int scale;
    private Font heading, body;

    /** A level 2 or 3 heading after layout: id is its anchor, y its top relative to the layout. */
    record Heading(int level, String id, String text, float y) {}

    /** index resolves image paths; the layout keeps which spoilers are open. The parchment book look. */
    WikiLayout(WikiDoc doc, WikiIndex index) {
        this(doc, index, WikiTheme.BOOK);
    }

    WikiLayout(WikiDoc doc, WikiIndex index, WikiTheme theme) {
        this.doc = doc;
        this.index = index;
        this.theme = theme;
    }

    /** Lays the page out for a width (GUI pixels) and GUI scale; nothing happens when both are unchanged. */
    void layout(float width, int guiScale) {
        if (width == this.width && guiScale == scale) return;
        this.width = width;
        scale = guiScale;
        rebuild();
    }

    private void rebuild() {
        ops.clear();
        hits.clear();
        anchors.clear();
        headings.clear();
        Assets assets = Assets.get();
        heading = assets.font;
        body = assets.body(scale);
        y = 0;
        blocks(doc.blocks(), 0, (float) Math.floor(width), Palette.BODY);
        height = y;
    }

    float height() {
        return height;
    }

    /** The level 2 and 3 headings in page order (not those inside a closed spoiler), for an "On this page" list. */
    List<Heading> headings() {
        return Collections.unmodifiableList(headings);
    }

    /** The top of a heading relative to the layout, or -1 when there is no such anchor (or it is in a closed spoiler). */
    float anchorY(String id) {
        Float a = anchors.get(id);
        return a == null ? -1 : a;
    }

    /** The link target under a point relative to the layout origin, or null. */
    String linkAt(float x, float y) {
        for (Hit h : hits) if (h.link != null && h.contains(x, y)) return h.link;
        return null;
    }

    /** Opens or closes the spoiler under a point and lays the page out again; true when one was toggled. */
    boolean toggleAt(float x, float y) {
        for (Hit h : hits) {
            if (h.toggle != null && h.contains(x, y)) {
                if (!open.remove(h.toggle)) open.add(h.toggle);
                rebuild();
                return true;
            }
        }
        return false;
    }

    /**
     * Draws at (ox, oy); ops outside [clipTop, clipBottom) (screen GUI coordinates) are skipped, and their images are not
     * loaded. hovered: a link target (from linkAt) drawn in the hover colour, or null. The caller sets the scissor.
     */
    void draw(RenderBackend b, float ox, float oy, float clipTop, float clipBottom, String hovered) {
        for (Op op : ops) {
            switch (op) {
                case TextOp t -> {
                    if (oy + t.y() + LINE < clipTop || oy + t.y() > clipBottom) continue;
                    int c = t.link() != null && t.link().equals(hovered) && t.color() == Palette.LINK ? Palette.LINK_HOVER : t.color();
                    t.font().draw(b, t.text(), ox + t.x(), oy + t.y(), c);
                }
                case SpriteOp s -> {
                    if (oy + s.y() + s.h() >= clipTop && oy + s.y() <= clipBottom) Draw.sprite(b, s.name(), ox + s.x(), oy + s.y(), s.w(), s.h());
                }
                case FillOp f -> {
                    if (oy + f.y() + f.h() < clipTop || oy + f.y() > clipBottom) continue;
                    int c = f.link() != null && f.link().equals(hovered) && f.color() == Palette.LINK ? Palette.LINK_HOVER : f.color();
                    b.fill(ox + f.x(), oy + f.y(), f.w(), f.h(), c);
                }
                case ImageOp i -> {
                    if (oy + i.y() + i.h() < clipTop || oy + i.y() > clipBottom) continue;
                    RenderBackend.Texture t = Assets.texture(b, i.path(), Math.max(1, Math.round(i.w() * b.guiScale())), Math.max(1, Math.round(i.h() * b.guiScale())));
                    if (t != null) b.blit(t, ox + i.x(), oy + i.y(), i.w(), i.h(), 0, 0, 1, 1, Palette.WHITE);
                    else b.fill(ox + i.x(), oy + i.y(), i.w(), i.h(), CODE_BG);
                }
            }
        }
    }

    // ---------------------------------------------------------------- blocks

    private void blocks(List<WikiBlock> blocks, float x0, float w, int color) {
        for (int i = 0; i < blocks.size(); i++) {
            WikiBlock block = blocks.get(i);
            if (i > 0) y += block instanceof WikiBlock.Heading ? HEADING_GAP : GAP;
            block(block, x0, w, color);
        }
    }

    private void block(WikiBlock block, float x0, float w, int color) {
        switch (block) {
            case WikiBlock.Heading h -> {
                anchors.putIfAbsent(h.id(), y);
                if (h.level() == 2 || h.level() == 3) {
                    StringBuilder sb = new StringBuilder();
                    for (WikiSpan sp : h.spans()) sb.append(sp.isBreak() ? " " : sp.text());
                    headings.add(new Heading(h.level(), h.id(), sb.toString(), y));
                }
                if (h.level() == 4) {
                    text(body, flagged(h.spans(), WikiSpan.BOLD), x0, w, Palette.HEADING, WikiBlock.Align.LEFT);
                } else {
                    text(heading, h.spans(), x0, w, Palette.HEADING, WikiBlock.Align.LEFT);
                    if (h.level() == 2) {
                        ops.add(new SpriteOp("divider", x0, y, w, 5));
                        y += 5;
                    }
                }
            }
            case WikiBlock.Paragraph p -> text(body, p.spans(), x0, w, color, WikiBlock.Align.LEFT);
            case WikiBlock.ListBlock l -> list(l, x0, w, color);
            case WikiBlock.Table t -> table(t, x0, w, color);
            case WikiBlock.Quote q -> {
                float top = y;
                blocks(q.blocks(), x0 + 8, w - 8, Palette.HEADING);
                ops.add(new FillOp(x0 + 1, top, 2, y - top, Palette.GOLD, null));
            }
            case WikiBlock.Code c -> code(c, x0, w);
            case WikiBlock.Rule r -> {
                y += 2;
                ops.add(new SpriteOp("divider", x0, y, w, 5));
                y += 7;
            }
            case WikiBlock.Callout c -> callout(c, x0, w);
            case WikiBlock.Image i -> image(i, x0, w, color);
        }
    }

    private void list(WikiBlock.ListBlock l, float x0, float w, int color) {
        float numberW = (float) Math.ceil(body.width("00.")) + 3;
        for (int n = 0; n < l.items().size(); n++) {
            WikiBlock.Item item = l.items().get(n);
            if (n > 0) y += 1;
            float x = x0 + item.depth() * INDENT, markerW;
            if (item.task() >= 0) {
                ops.add(new SpriteOp(item.task() == 1 ? "checkbox_checked" : "checkbox", x, y + 1, 10, 10));
                markerW = 14;
            } else if (item.ordered()) {
                String label = item.number() + ".";
                markerW = Math.max(numberW, (float) Math.ceil(body.width(label)) + 3);
                ops.add(new TextOp(x + markerW - 3 - body.width(label), y, label, Palette.HEADING, null, body));
            } else {
                if (body.has('•')) ops.add(new TextOp(x + 2, y, "•", Palette.HEADING, null, body));
                else ops.add(new FillOp(x + 2, y + 5, 3, 3, Palette.HEADING, null));
                markerW = 10;
            }
            float tx = x + markerW;
            text(body, item.spans(), tx, x0 + w - tx, color, WikiBlock.Align.LEFT);
            if (item.spans().isEmpty()) y += LINE;
        }
    }

    private void code(WikiBlock.Code c, float x0, float w) {
        int index = ops.size();
        float top = y;
        y += 4;
        float inner = w - 12;
        for (String line : c.text().split("\n", -1)) {
            String rest = line.stripTrailing();
            if (rest.isEmpty()) y += LINE;
            while (!rest.isEmpty()) {
                int n = fit(body, rest, inner);
                ops.add(new TextOp(x0 + 7, y, rest.substring(0, n), CODE_INK, null, body));
                rest = rest.substring(n);
                y += LINE;
            }
        }
        y += 2;
        ops.add(index, new FillOp(x0, top, w, y - top, CODE_BG, null));
        ops.add(index + 1, new FillOp(x0, top, 2, y - top, Palette.GOLD, null));
    }

    /** How many characters of s fit in width (at least one). */
    private static int fit(Font font, String s, float width) {
        int n = 1;
        while (n < s.length() && font.width(s.substring(0, n + 1)) <= width) n++;
        return n;
    }

    private static int kindColor(String kind) {
        return switch (kind) {
            case "tip" -> 0xFF3D6B2C;
            case "warning" -> 0xFFA3501A;
            case "lore" -> Palette.PLUM;
            case "spoiler" -> 0xFF6A5577;
            default -> Palette.LINK;
        };
    }

    private void callout(WikiBlock.Callout c, float x0, float w) {
        int index = ops.size();
        float top = y;
        int color = kindColor(c.kind());
        boolean spoiler = c.kind().equals("spoiler"), closed = spoiler && !open.contains(c);
        float ix = x0 + BOX_LEFT, iw = w - BOX_LEFT - BOX_RIGHT;
        y += 4;
        float titleX = ix;
        if (spoiler) {
            triangle(ix, y + 3, closed, color);
            titleX += 8;
        }
        List<WikiSpan> title = new ArrayList<>(List.of(new WikiSpan(c.title(), 0, null)));
        if (closed) title.add(new WikiSpan(" (click to show)", WikiSpan.ITALIC, null));
        text(body, title, titleX, ix + iw - titleX, color, WikiBlock.Align.LEFT);
        float titleBottom = y + 2;
        if (!closed && !c.blocks().isEmpty()) {
            y += 2;
            blocks(c.blocks(), ix, iw, c.kind().equals("lore") ? Palette.HEADING : Palette.BODY);
        }
        y += 3;
        ops.add(index, new SpriteOp("callout", x0, top, w, y - top));
        // the kind's colour over the sprite's own two-pixel accent on the left
        ops.add(index + 1, new FillOp(x0 + 1, top, 1, y - top, color, null));
        ops.add(index + 2, new FillOp(x0, top + 1, 1, y - top - 2, color, null));
        if (spoiler) hits.add(new Hit(x0, top, w, (closed ? y : titleBottom) - top, null, c));
    }

    /** A 5 px triangle: pointing right (closed) or down (open). */
    private void triangle(float x, float ty, boolean right, int color) {
        for (int r = 0; r < (right ? 5 : 3); r++) {
            if (right) ops.add(new FillOp(x + 1, ty + r, r < 3 ? r + 1 : 5 - r, 1, color, null));
            else ops.add(new FillOp(x + r, ty + 1 + r, 5 - 2 * r, 1, color, null));
        }
    }

    private void image(WikiBlock.Image i, float x0, float w, int color) {
        if (i.width() <= 0 || i.height() <= 0) return;
        float dw = (float) Math.floor(Math.min(w, i.width() / (float) scale) * scale) / scale;
        float dh = Math.max(1, Math.round(dw * i.height() / i.width() * scale)) / (float) scale;
        float dx = x0 + (float) Math.floor((w - dw) / 2 * scale) / scale;
        ops.add(new ImageOp(index.resolve(i.path()), dx, y, dw, dh));
        y += dh;
        if (!i.caption().isEmpty()) {
            y += 3;
            text(body, List.of(new WikiSpan(i.caption(), WikiSpan.ITALIC, null)), x0, w, color, WikiBlock.Align.CENTER);
        }
    }

    // ---------------------------------------------------------------- tables

    private void table(WikiBlock.Table t, float x0, float w, int color) {
        int n = t.align().size();
        if (n == 0) return;
        List<List<List<WikiSpan>>> rows = new ArrayList<>();
        List<List<WikiSpan>> header = new ArrayList<>();
        for (List<WikiSpan> cell : t.header()) header.add(flagged(cell, WikiSpan.BOLD));
        boolean hasHeader = header.stream().anyMatch(c -> !c.isEmpty());
        if (hasHeader) rows.add(header);
        rows.addAll(t.rows());
        if (rows.isEmpty()) return;

        float[] min = new float[n], max = new float[n];
        for (List<List<WikiSpan>> row : rows) {
            for (int c = 0; c < n; c++) {
                float lineW = 0;
                for (Word word : words(body, row.get(c))) {
                    min[c] = Math.max(min[c], word.w);
                    lineW += word.w + (word.spaceBefore && lineW > 0 ? body.spaceAdvance : 0);
                }
                max[c] = Math.max(max[c], lineW);
            }
        }
        float sumMin = 0, sumMax = 0;
        for (int c = 0; c < n; c++) {
            max[c] = (float) Math.ceil(max[c]);
            min[c] = Math.min((float) Math.ceil(min[c]), max[c]);
            sumMin += min[c];
            sumMax += max[c];
        }
        // cells shed their padding before words get broken; a column narrower than MIN_COLUMN stacks the table instead
        int pad = sumMin <= Math.floor(w) - n * 2 * CELL_PAD - (n + 1) ? CELL_PAD : 1;
        float avail = (float) Math.floor(w) - n * 2 * pad - (n + 1);
        // too narrow even for the longest words: the columns with the longest words give way first (a cap on every minimum)
        float cap = Float.MAX_VALUE;
        if (sumMin > avail) {
            float lo = 0, hi = 0;
            for (float m : min) hi = Math.max(hi, m);
            for (int it = 0; it < 30; it++) {
                float mid = (lo + hi) / 2, sum = 0;
                for (float m : min) sum += Math.min(m, mid);
                if (sum <= avail) lo = mid;
                else hi = mid;
            }
            cap = lo;
        }
        float[] col = new float[n];
        for (int c = 0; c < n; c++) {
            float v;
            if (sumMax <= avail) v = max[c];
            else if (sumMin <= avail) v = min[c] + (max[c] - min[c]) * (avail - sumMin) / (sumMax - sumMin);
            else v = Math.min(min[c], cap);
            col[c] = (float) Math.floor(v);
            if (col[c] < Math.min(MIN_COLUMN, max[c])) {
                stacked(rows, hasHeader ? header : null, x0, w, color);
                return;
            }
        }
        float tw = n + 1 + n * 2 * pad;
        for (float v : col) tw += v;

        float top = y;
        ops.add(new FillOp(x0, y, tw, 1, GRID, null));
        y += 1;
        for (int r = 0; r < rows.size(); r++) {
            List<List<Line>> cells = new ArrayList<>();
            int lines = 1;
            for (int c = 0; c < n; c++) {
                List<Line> l = wrap(body, rows.get(r).get(c), col[c]);
                cells.add(l);
                lines = Math.max(lines, l.size());
            }
            float rowTop = y, rowH = lines * LINE + 3;
            if (r == 0 && hasHeader) ops.add(new FillOp(x0 + 1, rowTop, tw - 2, rowH, HEADER_BG, null));
            float cx = x0 + 1 + pad;
            for (int c = 0; c < n; c++) {
                y = rowTop + 2;
                emit(cells.get(c), body, cx, col[c], color, t.align().get(c));
                cx += col[c] + 2 * pad + 1;
            }
            y = rowTop + rowH;
            ops.add(new FillOp(x0, y, tw, 1, GRID, null));
            y += 1;
        }
        float bx = x0;
        for (int c = 0; c <= n; c++) {
            ops.add(new FillOp(bx, top + 1, 1, y - top - 2, GRID, null));
            if (c < n) bx += col[c] + 2 * pad + 1;
        }
    }

    /** A table too wide for the column: each body row as a block of "Header: value" lines between rules. */
    private void stacked(List<List<List<WikiSpan>>> rows, List<List<WikiSpan>> header, float x0, float w, int color) {
        ops.add(new FillOp(x0, y, w, 1, GRID, null));
        y += 1;
        for (int r = header == null ? 0 : 1; r < rows.size(); r++) {
            y += 2;
            List<List<WikiSpan>> row = rows.get(r);
            for (int c = 0; c < row.size(); c++) {
                if (row.get(c).isEmpty()) continue;
                List<WikiSpan> spans = new ArrayList<>();
                if (header != null && !header.get(c).isEmpty()) {
                    spans.addAll(header.get(c));
                    spans.add(new WikiSpan(": ", WikiSpan.BOLD, null));
                }
                spans.addAll(row.get(c));
                text(body, spans, x0 + CELL_PAD, w - 2 * CELL_PAD, color, WikiBlock.Align.LEFT);
            }
            y += 1;
            ops.add(new FillOp(x0, y, w, 1, GRID, null));
            y += 1;
        }
    }

    // ---------------------------------------------------------------- inline text

    private static List<WikiSpan> flagged(List<WikiSpan> spans, int flag) {
        List<WikiSpan> out = new ArrayList<>();
        for (WikiSpan s : spans) out.add(s.isBreak() || s.is(WikiSpan.KEY) || s.is(WikiSpan.CODE) ? s : new WikiSpan(s.text(), s.flags() | flag, s.link()));
        return out;
    }

    /** Word wraps spans into the width and emits them at the current y; leaves y below the last line. */
    private void text(Font font, List<WikiSpan> spans, float x, float w, int color, WikiBlock.Align align) {
        emit(wrap(font, spans, w), font, x, w, color, align);
    }

    private void emit(List<Line> lines, Font font, float x, float w, int color, WikiBlock.Align align) {
        for (Line line : lines) {
            float off = switch (align) {
                case LEFT -> 0;
                case CENTER -> (float) Math.floor((w - line.width) / 2);
                case RIGHT -> (float) Math.floor(w - line.width);
            };
            float lx = x + Math.max(0, off);
            for (int i = 0; i < line.pieces.size(); i++) {
                Piece p = line.pieces.get(i);
                if (i > 0) bridge(font, line.pieces.get(i - 1), lx + line.xs.get(i - 1), p, lx + line.xs.get(i));
                piece(font, p, lx + line.xs.get(i), color);
            }
            y += LINE;
        }
    }

    private static float pieceWidth(Font font, String text, WikiSpan span) {
        if (span.is(WikiSpan.KEY)) return (float) Math.ceil(font.width(text)) + 2 * KEY_PAD;
        if (span.is(WikiSpan.CODE)) return (float) Math.ceil(font.width(text)) + 2 * CODE_PAD;
        return font.width(text);
    }

    /** Spans split into words (runs between spaces; a key is never split at its spaces). */
    private static List<Word> words(Font font, List<WikiSpan> spans) {
        List<Word> words = new ArrayList<>();
        Word word = null;
        boolean space = false, br = false;
        StringBuilder text = new StringBuilder();
        for (WikiSpan span : spans) {
            if (span.isBreak()) {
                br = true;
                space = false;
                word = null;
                continue;
            }
            if (span.is(WikiSpan.KEY)) {
                if (word == null || space || br) words.add(word = new Word(space, br));
                add(font, word, span.text(), span);
                space = br = false;
                continue;
            }
            for (int i = 0; i < span.text().length(); i++) {
                char c = span.text().charAt(i);
                if (c == ' ') {
                    if (word != null) add(font, word, text, span);
                    space = true;
                } else {
                    if (word == null || space || br) {
                        if (word != null) add(font, word, text, span);
                        words.add(word = new Word(space, br));
                        space = br = false;
                    }
                    text.append(c);
                }
            }
            if (word != null) add(font, word, text, span);
        }
        return words;
    }

    private static void add(Font font, Word word, CharSequence text, WikiSpan span) {
        if (text.isEmpty()) return;
        String s = text.toString();
        float w = pieceWidth(font, s, span);
        word.pieces.add(new Piece(s, span, w));
        word.w += w;
        if (text instanceof StringBuilder sb) sb.setLength(0);
    }

    private static List<Line> wrap(Font font, List<WikiSpan> spans, float width) {
        List<Line> lines = new ArrayList<>();
        Line line = new Line();
        lines.add(line);
        for (Word word : words(font, spans)) {
            boolean empty = line.pieces.isEmpty();
            float sp = word.spaceBefore && !empty ? font.spaceAdvance : 0;
            if (word.breakBefore || !empty && line.width + sp + word.w > width) {
                lines.add(line = new Line());
                sp = 0;
            }
            float x = line.width + sp;
            for (Piece p : word.pieces) {
                if (p.span.is(WikiSpan.KEY) || p.span.is(WikiSpan.CODE)) x = (float) Math.ceil(x);
                if (x + p.w <= width) {
                    line.add(p, x);
                    x += p.w;
                    continue;
                }
                // too long for a line of its own: break it between characters
                String rest = p.text;
                while (!rest.isEmpty()) {
                    float pad = p.w - font.width(p.text);
                    int n = fitPiece(font, rest, Math.max(0, width - x - pad - (pad > 0 ? 1 : 0)));
                    if (n == 0) {
                        if (line.pieces.isEmpty()) n = 1;
                        else {
                            lines.add(line = new Line());
                            x = 0;
                            continue;
                        }
                    }
                    String part = rest.substring(0, n);
                    Piece q = new Piece(part, p.span, pieceWidth(font, part, p.span));
                    line.add(q, x);
                    x += q.w;
                    rest = rest.substring(n);
                    if (!rest.isEmpty()) {
                        lines.add(line = new Line());
                        x = 0;
                    }
                }
            }
        }
        if (lines.size() == 1 && line.pieces.isEmpty()) lines.clear();
        return lines;
    }

    /** How many characters of s fit in width (may be 0). */
    private static int fitPiece(Font font, String s, float width) {
        int n = 0;
        while (n < s.length() && font.width(s.substring(0, n + 1)) <= width) n++;
        return n;
    }

    private void piece(Font font, Piece p, float x, int color) {
        WikiSpan s = p.span;
        String link = s.link();
        if (link != null) hits.add(new Hit(x, y, p.w + 1, LINE, link, null));
        if (s.is(WikiSpan.KEY)) {
            // as in PageLayout: a 13 px cap from 1 px above the line, letters raised to clear its thick bottom edge
            ops.add(new SpriteOp("keycap", x, y - 1, p.w, LINE + 1));
            ops.add(new TextOp(x + KEY_PAD, y - (font.texels > 1 ? 1 : 2), p.text, Palette.CREAM, link, font));
            return;
        }
        if (s.is(WikiSpan.CODE)) {
            ops.add(new FillOp(x, y, p.w, LINE - 1, CODE_BG, null));
            ops.add(new TextOp(x + CODE_PAD, y, p.text, link != null ? Palette.LINK : CODE_INK, link, font));
            if (link != null) underline(font, x + CODE_PAD, p.w - 2 * CODE_PAD, font.underlineOffset, Palette.LINK, link);
            return;
        }
        int c = link != null ? Palette.LINK : s.is(WikiSpan.BOLD) ? Palette.EMPHASIS : s.is(WikiSpan.ITALIC) ? Palette.HEADING : color;
        ops.add(new TextOp(x, y, p.text, c, link, font));
        if (link != null) underline(font, x, p.w, font.underlineOffset, c, link);
        if (s.is(WikiSpan.STRIKE)) underline(font, x, p.w, Math.round(font.ascent * 0.62f * font.texels) / (float) font.texels, c, null);
    }

    /** The space between two pieces of one code span or one link on a line gets the code background or the underline too. */
    private void bridge(Font font, Piece a, float ax, Piece b, float bx) {
        float gap = bx - (ax + a.w);
        if (gap <= 0 || a.span != b.span || a.span.is(WikiSpan.KEY)) return;
        if (a.span.is(WikiSpan.CODE)) ops.add(new FillOp(ax + a.w, y, gap, LINE - 1, CODE_BG, null));
        else if (a.span.link() != null) underline(font, ax + a.w, gap, font.underlineOffset, Palette.LINK, a.span.link());
        if (a.span.link() != null) hits.add(new Hit(ax + a.w, y, gap, LINE, a.span.link(), null));
    }

    /** A line under (or through) text, on whole texels like the glyphs. */
    private void underline(Font font, float x, float w, float dy, int color, String link) {
        float k = font.texels, ux = Math.round(x * k) / k;
        ops.add(new FillOp(ux, y + dy, Math.round((x + w) * k) / k - ux, font.underlineThickness, color, link));
    }
}
