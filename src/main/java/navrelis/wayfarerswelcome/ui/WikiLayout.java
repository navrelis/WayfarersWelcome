package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.wiki.WikiBlock;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSpan;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * A wiki page (docs/wiki-format.md) laid out for one width and GUI scale into positioned draw operations, in the website's
 * style (dark theme, Archivo headings, more air between blocks, an accent bar over section headings, tinted callouts, tables as
 * one surface with row rules, a spoiler closed until clicked); images are scaled down to fit and never drawn larger than 1:1
 * screen pixels. Coordinates are CSS px (style.css .prose) relative to the layout origin; nothing is placed outside [0, width).
 */
final class WikiLayout {
    /** A body line (17 px x 1.68, rounded), the scroll step's unit. */
    static final int LINE = 29;
    /** CSS px: list indent (1.4rem), kbd and code side padding, table cell padding when narrow, the narrowest column, a code block line. */
    private static final float INDENT = 22.4f, KEY_PAD = 6, CODE_PAD = 6, MIN_COLUMN = 44, CODE_LINE = 22;
    private static final int CELL_PAD = 6;
    /** CSS px: --radius-sm (callouts, code blocks, tables, spoilers, images), the lore box's radius, --radius (webp images). */
    private static final float RADIUS = 8, LORE_RADIUS = 4, IMAGE_RADIUS = 12;
    /** CSS px per art pixel of the checkbox and keycap sprites (drawn at a whole number of device px each). */
    static final float SPRITE_ART = 2;

    sealed interface Op {}

    record TextOp(float x, float y, String text, int color, String link, Font font) implements Op {}

    record SpriteOp(String name, float x, float y, float w, float h) implements Op {}

    /** radius > 0: a box with rounded corners (SiteDraw.rounded); border != 0 also draws a one screen pixel border (SiteDraw.framed). */
    record FillOp(float x, float y, float w, float h, int color, String link, float radius, int border) implements Op {
        FillOp(float x, float y, float w, float h, int color, String link) {
            this(x, y, w, h, color, link, 0, 0);
        }
    }

    /** path: the full classpath path; loaded the first time it is drawn. radius > 0: the corners are cut round over the ground colour bg. */
    record ImageOp(String path, float x, float y, float w, float h, float radius, int bg) implements Op {
        ImageOp(String path, float x, float y, float w, float h) {
            this(path, x, y, w, h, 0, 0);
        }
    }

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
    private float scale;
    private Font body, cell, h2, h3, nav, label, callTitle, code;
    /** What the blocks being laid out stand on (the page, or a callout's tint), for the round corners of images. */
    private int ground;
    /** Distance between two lines of body text. */
    private int pitch = LINE;
    /** One screen pixel in GUI pixels (hairlines and small shapes are drawn on whole screen pixels). */
    private float hair;

    /** A level 2 or 3 heading after layout: id is its anchor, y its top relative to the layout. */
    record Heading(int level, String id, String text, float y) {}

    /** index resolves image paths; the layout keeps which spoilers are open. */
    WikiLayout(WikiDoc doc, WikiIndex index, WikiTheme theme) {
        this.doc = doc;
        this.index = index;
        this.theme = theme;
    }

    /** Lays the page out for a width (CSS px) and device scale; nothing happens when both are unchanged. */
    void layout(float width, float guiScale) {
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
        body = assets.body(scale);
        h2 = assets.display(Assets.Display.H2, scale);
        h3 = assets.display(Assets.Display.H3, scale);
        nav = assets.display(Assets.Display.NAV, scale);
        label = assets.display(Assets.Display.LABEL, scale);
        callTitle = assets.display(Assets.Display.NAV, 16.32f, scale); // .callout-title 1.02rem
        code = assets.body(13.76f, CODE_LINE, scale); // .codeblock pre .86rem / 1.6
        cell = assets.body(14.88f, 14.88f * Assets.BODY_LINE, scale); // table .93rem
        ground = theme.background();
        pitch = body.lineHeight;
        hair = 1f / scale;
        y = 0;
        blocks(doc.blocks(), 0, (float) Math.floor(width), theme.text());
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
                    if (oy + t.y() + Math.max(LINE, t.font().lineHeight) < clipTop || oy + t.y() > clipBottom) continue;
                    int c = t.link() != null && t.link().equals(hovered) && t.color() == theme.link() ? theme.linkHover() : t.color();
                    t.font().draw(b, t.text(), ox + t.x(), oy + t.y(), c);
                }
                case SpriteOp s -> {
                    if (oy + s.y() + s.h() >= clipTop && oy + s.y() <= clipBottom) Draw.sprite(b, s.name(), ox + s.x(), oy + s.y(), s.w(), s.h());
                }
                case FillOp f -> {
                    if (oy + f.y() + f.h() < clipTop || oy + f.y() > clipBottom) continue;
                    int c = f.link() != null && f.link().equals(hovered) && f.color() == theme.link() ? theme.linkHover() : f.color();
                    if (f.radius() <= 0) b.fill(ox + f.x(), oy + f.y(), f.w(), f.h(), c);
                    else if (f.border() == 0) SiteDraw.rounded(b, ox + f.x(), oy + f.y(), f.w(), f.h(), f.radius(), c);
                    else SiteDraw.framed(b, ox + f.x(), oy + f.y(), f.w(), f.h(), f.radius(), c, f.border());
                }
                case ImageOp i -> {
                    if (oy + i.y() + i.h() < clipTop || oy + i.y() > clipBottom) continue;
                    RenderBackend.Texture t = Assets.texture(b, i.path(), Math.max(1, Math.round(i.w() * b.guiScale())), Math.max(1, Math.round(i.h() * b.guiScale())));
                    if (t != null) b.blit(t, ox + i.x(), oy + i.y(), i.w(), i.h(), 0, 0, 1, 1, Palette.WHITE);
                    else b.fill(ox + i.x(), oy + i.y(), i.w(), i.h(), theme.codeBg());
                    if (i.radius() > 0) cornerMask(b, ox + i.x(), oy + i.y(), i.w(), i.h(), i.radius(), i.bg());
                }
            }
        }
    }

    /** Paints what lies outside the round corners of a box (the curve of SiteDraw.rounded) in the colour of the ground. */
    private static void cornerMask(RenderBackend b, float x, float y, float w, float h, float r, int argb) {
        float s = b.guiScale(), row = 1f / s;
        int rows = Math.round(Math.min(r, Math.min(w, h) / 2) * s);
        for (int i = 0; i < rows; i++) {
            double dy = rows - i - 0.5;
            float inset = (float) Math.ceil(rows - Math.sqrt(Math.max(0, (double) rows * rows - dy * dy)) - 0.25) / s;
            if (inset <= 0) continue;
            for (float ry : new float[] {y + i * row, y + h - (i + 1) * row}) {
                b.fill(x, ry, inset, row, argb);
                b.fill(x + w - inset, ry, inset, row, argb);
            }
        }
    }

    // ---------------------------------------------------------------- blocks

    private void blocks(List<WikiBlock> blocks, float x0, float w, int color) {
        for (int i = 0; i < blocks.size(); i++) {
            WikiBlock block = blocks.get(i);
            if (i > 0) y += Math.max(marginBottom(blocks.get(i - 1)), marginTop(block));
            block(block, x0, w, color);
        }
    }

    /**
     * The website's block margins in CSS px (h2 3.2rem / 1rem, h3 2.2rem / .6rem, h4 1.6rem / .4rem, p and lists 0 / 1.1rem,
     * code 1.4rem, figures 2rem, the rest 1.6rem); the larger of the two meeting ones is used.
     */
    private static float marginBottom(WikiBlock b) {
        if (b instanceof WikiBlock.Heading h) return h.level() == 2 ? 16 : h.level() == 3 ? 9.6f : 6.4f;
        return b instanceof WikiBlock.Paragraph || b instanceof WikiBlock.ListBlock ? 17.6f : other(b);
    }

    private static float marginTop(WikiBlock b) {
        if (b instanceof WikiBlock.Heading h) return h.level() == 2 ? 51.2f : h.level() == 3 ? 35.2f : 25.6f;
        return b instanceof WikiBlock.Paragraph || b instanceof WikiBlock.ListBlock ? 0 : other(b);
    }

    private static float other(WikiBlock b) {
        return b instanceof WikiBlock.Code ? 22.4f : b instanceof WikiBlock.Image ? 32 : 25.6f;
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
                    text(body, flagged(h.spans(), WikiSpan.BOLD), x0, w, theme.heading(), WikiBlock.Align.LEFT);
                } else {
                    if (h.level() == 2) { // h2::before, a 28 x 3 brass bar 14 px above the text
                        ops.add(new FillOp(x0, y, 28, 3, theme.accent(), null));
                        y += 3 + 14;
                    }
                    text(h.level() == 2 ? h2 : h3, h.spans(), x0, w, theme.heading(), WikiBlock.Align.LEFT);
                }
            }
            case WikiBlock.Paragraph p -> text(body, p.spans(), x0, w, color, WikiBlock.Align.LEFT);
            case WikiBlock.ListBlock l -> list(l, x0, w, color);
            case WikiBlock.Table t -> table(t, x0, w, color);
            case WikiBlock.Quote q -> {
                float top = y;
                blocks(q.blocks(), x0 + 23, w - 23, theme.text2());
                ops.add(new FillOp(x0, top, 3, y - top, theme.plum(), null));
            }
            case WikiBlock.Code c -> code(c, x0, w);
            case WikiBlock.Rule r -> {
                y += 16;
                ops.add(new FillOp(x0, y, w, hair, theme.lineStrong(), null));
                y += 17;
            }
            case WikiBlock.Callout c -> callout(c, x0, w);
            case WikiBlock.Image i -> image(i, x0, w);
        }
    }

    private void list(WikiBlock.ListBlock l, float x0, float w, int color) {
        float numberW = Math.max(INDENT, (float) Math.ceil(body.width("00.")) + 6);
        for (int n = 0; n < l.items().size(); n++) {
            WikiBlock.Item item = l.items().get(n);
            if (n > 0) y += 4.8f; // li margin .3rem
            float x = x0 + item.depth() * INDENT, markerW;
            if (item.task() >= 0) {
                float box = 10 * GuiScale.art(scale, SPRITE_ART);
                ops.add(new SpriteOp(item.task() == 1 ? "checkbox_checked" : "checkbox", snap(x), snap(y + (pitch - box) / 2), box, box));
                markerW = box + 6;
            } else if (item.ordered()) {
                String label = item.number() + ".";
                markerW = Math.max(numberW, (float) Math.ceil(body.width(label)) + 6);
                ops.add(new TextOp(x + markerW - 6 - body.width(label), y + leading(body), label, theme.accent(), null, body));
            } else {
                diamond(x + INDENT - 16.8f + 3, y + 11.2f + 3); // li::before: a 6 px square turned 45deg, left -1.05rem, top .66em
                markerW = INDENT;
            }
            float tx = x + markerW;
            text(body, item.spans(), tx, x0 + w - tx, color, WikiBlock.Align.LEFT);
            if (item.spans().isEmpty()) y += pitch;
        }
    }

    /** The bullet, a small accent diamond centred on (cx, cy). */
    private void diamond(float cx, float cy) {
        int n = Math.round(8.5f * scale) | 1;
        float left = snap(cx), top = snap(cy) - n / 2 * hair;
        for (int r = 0; r < n; r++) {
            int k = Math.min(r, n - 1 - r);
            ops.add(new FillOp(left - k * hair, top + r * hair, (2 * k + 1) * hair, hair, theme.accent(), null));
        }
    }

    /** v CSS px on whole screen pixels. */
    private float snap(float v) {
        return Math.round(v * scale) / scale;
    }

    /** Space above the glyphs of a line of this font when the line is looser than the font's own line (body text). */
    private float leading(Font f) {
        return snap((pitch(f) - f.lineHeight) / 2f);
    }

    private float pitch(Font f) {
        return f == body ? pitch : f.lineHeight;
    }

    /** .codeblock pre: padding 16 x 18, .86rem / 1.6. */
    private void code(WikiBlock.Code c, float x0, float w) {
        int index = ops.size();
        float top = y;
        y += 16;
        float inner = w - 36;
        for (String line : c.text().split("\n", -1)) {
            String rest = line.stripTrailing();
            if (rest.isEmpty()) y += CODE_LINE;
            while (!rest.isEmpty()) {
                int n = fit(code, rest, inner);
                ops.add(new TextOp(x0 + 18, y, rest.substring(0, n), theme.codeInk(), null, code));
                rest = rest.substring(n);
                y += CODE_LINE;
            }
        }
        y += 16;
        ops.add(index, new FillOp(x0, top, w, y - top, theme.codeBg(), null, RADIUS, 0));
    }

    /** How many characters of s fit in width (at least one). */
    private static int fit(Font font, String s, float width) {
        int n = 1;
        while (n < s.length() && font.width(s.substring(0, n + 1)) <= width) n++;
        return n;
    }

    /** A callout as the website draws it: tinted box, a bar in the kind's colour, the title in Archivo (no title row without one); a spoiler is a surface box. */
    private void callout(WikiBlock.Callout c, float x0, float w) {
        int index = ops.size();
        float top = y;
        boolean spoiler = c.kind().equals("spoiler"), closed = spoiler && !open.contains(c), lore = c.kind().equals("lore");
        boolean ny = c.kind().equals("note") && c.title().equals("In " + Branding.get().packName());
        int ink = switch (c.kind()) {
            case "tip" -> theme.tip();
            case "warning" -> theme.warn();
            case "lore" -> 0xFF92501F;
            case "spoiler" -> theme.heading();
            default -> ny ? theme.ny() : theme.note();
        };
        int bg = switch (c.kind()) {
            case "tip" -> theme.tipBg();
            case "warning" -> theme.warnBg();
            case "lore" -> 0xFFF1E4C4;
            case "spoiler" -> theme.surface();
            default -> ny ? theme.nyBg() : theme.noteBg();
        };
        int bar = ny ? theme.plum() : ink;
        // .callout padding 16 20 6 (+ 10 under the last child), border-left 4; .callout-lore 24 28 12; .spoiler summary 12 18, body 14 18 4
        float pad = lore ? 28 : spoiler ? 18 : 20, bx = spoiler || lore ? 0 : 4;
        float ix = x0 + bx + pad, iw = w - (ix - x0) - pad;
        y += lore ? 24 : spoiler ? 12 : 16;
        float titleX = ix, headTop = y;
        Font titleFont = lore ? label : callTitle;
        if (spoiler) {
            triangle(ix, y + (titleFont.lineHeight - 5 * GuiScale.art(scale, SPRITE_ART)) / 2f, closed, theme.muted());
            titleX += 16;
        }
        float titleY = y;
        boolean untitled = c.title().isEmpty() && !spoiler;
        if (!untitled) text(titleFont, List.of(new WikiSpan(c.title(), 0, null)), titleX, ix + iw - titleX - (spoiler ? 60 : 0), ink, WikiBlock.Align.LEFT);
        if (spoiler) {
            String hint = closed ? "Show" : "Hide";
            ops.add(new TextOp(ix + iw - label.width(hint), titleY + Math.max(0, snap((titleFont.lineHeight - label.lineHeight) / 2f)), hint, theme.muted(), null, label));
        }
        float titleBottom = y + (spoiler ? 12 : 0);
        if (!closed && !c.blocks().isEmpty()) {
            if (spoiler) {
                y += 12;
                ops.add(new FillOp(x0 + hair, y, w - 2 * hair, hair, theme.lineStrong(), null));
                y += 14;
            } else if (!untitled) {
                y += 6;
            }
            int outer = ground;
            ground = bg;
            blocks(c.blocks(), ix, iw, lore ? 0xFF3E2A14 : theme.text());
            ground = outer;
            y += spoiler ? 4 + 10 : lore ? 12 + 10 : 6 + 10;
        } else {
            y += 12;
        }
        float h = y - top;
        if (spoiler) { // border 1px dashed line-strong (drawn solid), radius-sm
            ops.add(index, new FillOp(x0, top, w, h, bg, null, RADIUS, SiteDraw.over(theme.lineStrong(), bg)));
        } else if (lore) { // inset 1px rgba(146,80,31,.25), radius 4
            ops.add(index, new FillOp(x0, top, w, h, bg, null, LORE_RADIUS, SiteDraw.over(0x4092501F, bg)));
        } else { // the bar is the box in the kind's colour with the tint drawn 4px in from the left, both radius-sm
            ops.add(index, new FillOp(x0 + bx, top, w - bx, h, bg, null, RADIUS, 0));
            ops.add(index, new FillOp(x0, top, w, h, bar, null, RADIUS, 0));
        }
        if (spoiler) hits.add(new Hit(x0, top, w, (closed ? y : titleBottom) - top, null, c));
    }

    /** A 5 art px triangle (whole device px per art px): pointing right (closed) or down (open). */
    private void triangle(float x, float ty, boolean right, int color) {
        float k = GuiScale.art(scale, SPRITE_ART);
        x = snap(x);
        ty = snap(ty);
        for (int r = 0; r < (right ? 5 : 3); r++) {
            if (right) ops.add(new FillOp(x + k, ty + r * k, (r < 3 ? r + 1 : 5 - r) * k, k, color, null));
            else ops.add(new FillOp(x + r * k, ty + (1 + r) * k, (5 - 2 * r) * k, k, color, null));
        }
    }

    private void image(WikiBlock.Image i, float x0, float w) {
        if (i.width() <= 0 || i.height() <= 0) return;
        float dw = (float) Math.floor(Math.min(w, i.width() / scale) * scale) / scale;
        float dh = Math.max(1, Math.round(dw * i.height() / i.width() * scale)) / scale;
        float dx = x0 + (float) Math.floor((w - dw) / 2 * scale) / scale;
        String path = index.resolve(i.path());
        ops.add(new ImageOp(path, dx, y, dw, dh, path.endsWith(".webp") ? IMAGE_RADIUS : RADIUS, ground));
        y += dh;
        if (!i.caption().isEmpty()) { // figcaption: margin-top 12, an 18 x 2 brass dash, gap 10
            y += 12;
            ops.add(new FillOp(x0, y + snap(leading(body) + body.ascent * 0.62f), 18, 2, theme.accent(), null));
            text(body, List.of(new WikiSpan(i.caption(), 0, null)), x0 + 28, w - 28, theme.muted(), WikiBlock.Align.LEFT);
        }
    }

    // ---------------------------------------------------------------- tables

    private void table(WikiBlock.Table t, float x0, float w, int color) {
        int n = t.align().size();
        if (n == 0) return;
        List<List<List<WikiSpan>>> rows = new ArrayList<>();
        List<List<WikiSpan>> header = new ArrayList<>();
        header.addAll(t.header());
        boolean hasHeader = header.stream().anyMatch(c -> !c.isEmpty());
        if (hasHeader) rows.add(header);
        rows.addAll(t.rows());
        if (rows.isEmpty()) return;

        float[] min = new float[n], max = new float[n];
        for (int r = 0; r < rows.size(); r++) {
            List<List<WikiSpan>> row = rows.get(r);
            Font rowFont = r == 0 && hasHeader ? label : cell;
            for (int c = 0; c < n; c++) {
                float lineW = 0;
                for (Word word : words(rowFont, row.get(c))) {
                    min[c] = Math.max(min[c], word.w);
                    lineW += word.w + (word.spaceBefore && lineW > 0 ? rowFont.spaceAdvance : 0);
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
        int padFull = 14; // th, td padding 10px 14px
        int pad = sumMin <= Math.floor(w) - n * 2 * padFull ? padFull
                : sumMin <= Math.floor(w) - n * 2 * CELL_PAD ? CELL_PAD : 1;
        float avail = (float) Math.floor(w) - n * 2 * pad;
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
            if (sumMax <= avail) v = max[c] + (avail - sumMax) * max[c] / sumMax;
            else if (sumMin <= avail) v = min[c] + (max[c] - min[c]) * (avail - sumMin) / (sumMax - sumMin);
            else v = Math.min(min[c], cap);
            col[c] = (float) Math.floor(v);
            if (col[c] < Math.min(MIN_COLUMN, max[c])) {
                stacked(rows, hasHeader ? header : null, x0, w, color);
                return;
            }
        }
        siteTable(t, rows, hasHeader, col, pad, x0, color);
    }

    /**
     * The website's table: one surface with a hairline border, the header row on surface-2 in small tracked capitals, a rule
     * under every row, no column rules. Cells have 14 CSS px of side padding (shed when narrow) and 10 above and below.
     */
    private void siteTable(WikiBlock.Table t, List<List<List<WikiSpan>>> rows, boolean hasHeader, float[] col, int pad, float x0, int color) {
        int n = col.length, index = ops.size();
        float tw = 0;
        for (float v : col) tw += v + 2 * pad;
        float top = y, padY = pad >= 14 ? 10 : 6;
        for (int r = 0; r < rows.size(); r++) {
            boolean head = r == 0 && hasHeader;
            Font f = head ? label : cell;
            List<List<Line>> cells = new ArrayList<>();
            int lines = 1;
            for (int c = 0; c < n; c++) {
                List<Line> l = wrap(f, rows.get(r).get(c), col[c]);
                cells.add(l);
                lines = Math.max(lines, l.size());
            }
            float rowTop = y, rowH = lines * pitch(f) + 2 * padY;
            if (head) { // clipped by the table's round corners: a round box that runs on under the row, with the surface laid back over the run
                boolean more = rows.size() > 1;
                float run = more ? RADIUS : 0;
                ops.add(new FillOp(x0 + hair, rowTop + hair, tw - 2 * hair, rowH - hair + run, theme.surface2(), null, RADIUS - hair, 0));
                if (more) ops.add(new FillOp(x0 + hair, rowTop + rowH, tw - 2 * hair, run, theme.surface(), null));
            }
            float cx = x0 + pad;
            for (int c = 0; c < n; c++) {
                y = rowTop + padY;
                emit(cells.get(c), f, cx, col[c], head ? theme.muted() : color, t.align().get(c));
                cx += col[c] + 2 * pad;
            }
            y = rowTop + rowH;
            if (r < rows.size() - 1) ops.add(new FillOp(x0 + hair, y - hair, tw - 2 * hair, hair, theme.line(), null));
        }
        ops.add(index, new FillOp(x0, top, tw, y - top, theme.surface(), null, RADIUS, SiteDraw.over(theme.line(), theme.surface())));
    }

    /** A table too wide for the column: each body row as a block of "Header: value" lines between rules. */
    private void stacked(List<List<List<WikiSpan>>> rows, List<List<WikiSpan>> header, float x0, float w, int color) {
        int grid = theme.line();
        ops.add(new FillOp(x0, y, w, hair, grid, null));
        y += 1;
        for (int r = header == null ? 0 : 1; r < rows.size(); r++) {
            y += 10;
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
            y += 10;
            ops.add(new FillOp(x0, y, w, hair, grid, null));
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
            float lead = leading(font), lineTop = y;
            y += lead;
            for (int i = 0; i < line.pieces.size(); i++) {
                Piece p = line.pieces.get(i);
                if (i > 0) bridge(font, line.pieces.get(i - 1), lx + line.xs.get(i - 1), p, lx + line.xs.get(i));
                piece(font, p, lx + line.xs.get(i), color);
            }
            y = lineTop + pitch(font);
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
        int lh = font.lineHeight;
        if (link != null) hits.add(new Hit(x, y, p.w + 1, lh, link, null));
        if (s.is(WikiSpan.KEY)) {
            // kbd: a cap about 24 px high centred on the line, letters raised to clear its thick bottom edge
            float k = GuiScale.art(scale, SPRITE_ART), capH = Math.round(24 / k) * k;
            ops.add(new SpriteOp("keycap", snap(x), snap(y + (lh - capH) / 2), p.w, capH));
            ops.add(new TextOp(x + KEY_PAD, y - k, p.text, theme.heading(), link, font));
            return;
        }
        if (s.is(WikiSpan.CODE)) { // padding 1px 6px around .86em text: a box about 21 px high centred on the line
            float top = snap(y + (lh - 21) / 2f);
            ops.add(new FillOp(x + 2 * hair, top, p.w - 4 * hair, 21, theme.inlineCodeBg(), null));
            ops.add(new FillOp(x, top + 2 * hair, p.w, 21 - 4 * hair, theme.inlineCodeBg(), null));
            ops.add(new TextOp(x + CODE_PAD, y, p.text, link != null ? theme.link() : theme.codeInk(), link, font));
            if (link != null) underline(font, x + CODE_PAD, p.w - 2 * CODE_PAD, font.underlineOffset, theme.link(), link);
            return;
        }
        int c = link != null ? theme.link() : s.is(WikiSpan.BOLD) ? theme.strong() : s.is(WikiSpan.ITALIC) ? theme.em() : color;
        ops.add(new TextOp(x, y, p.text, c, link, font));
        if (link != null) underline(font, x, p.w, font.underlineOffset, c, link);
        if (s.is(WikiSpan.STRIKE)) underline(font, x, p.w, Math.round(font.ascent * 0.62f * font.texels) / (float) font.texels, c, null);
    }

    /** The space between two pieces of one code span or one link on a line gets the code background or the underline too. */
    private void bridge(Font font, Piece a, float ax, Piece b, float bx) {
        float gap = bx - (ax + a.w);
        if (gap <= 0 || a.span != b.span || a.span.is(WikiSpan.KEY)) return;
        if (a.span.is(WikiSpan.CODE)) ops.add(new FillOp(ax + a.w, snap(y + (font.lineHeight - 21) / 2f), gap, 21, theme.inlineCodeBg(), null));
        else if (a.span.link() != null) underline(font, ax + a.w, gap, font.underlineOffset, theme.link(), a.span.link());
        if (a.span.link() != null) hits.add(new Hit(ax + a.w, y, gap, font.lineHeight, a.span.link(), null));
    }

    /** A line under (or through) text, on whole texels like the glyphs. */
    private void underline(Font font, float x, float w, float dy, int color, String link) {
        float k = font.texels, ux = Math.round(x * k) / k;
        ops.add(new FillOp(ux, y + dy, Math.round((x + w) * k) / k - ux, font.underlineThickness, color, link));
    }
}
