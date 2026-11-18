package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSite;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * A part of a site page built from parts that are laid out once ({@link #arrange}) and painted per frame: the home page, the
 * footer, the previous/next card. All coordinates are document coordinates in CSS px (y 0 is the top of the page under the
 * header); the hits are links (target: "wiki:slug" or an https address) the page hands to the panel.
 */
abstract class SiteBlock {
    /** CSS: --ink, --brass, --brass-hi, --ember, --ember-deep and the dotted trail's colour. */
    static final int INK = SiteDraw.INK, BRASS = 0xFFE0A324, BRASS_HI = SiteDraw.BRASS_HI, EMBER = 0xFFFF9A3C, EMBER_DEEP = 0xFFE2622B, EMBER_HOT = 0xFFFFF2B8;

    interface Paint {
        void run(RenderBackend b, int oy);
    }

    record Part(int y, int h, Paint paint) {}

    /** One word of a flowed text: its place in the line, and its link target (null for none). */
    record Placed(String text, float x, boolean bold, String link, float w) {}

    final List<Part> parts = new ArrayList<>();
    final List<SitePage.Hit> hits = new ArrayList<>();
    /** The block's bottom in document coordinates (set by arrange). */
    int bottom;
    /** The pointer in document coordinates; far away when it is not over the page. */
    private float mx = -1e9f, my = -1e9f;
    /** The document rows being painted (set by {@link #draw}), for parts that paint only what shows. */
    protected int from, to;

    protected void part(int y, int h, Paint paint) {
        parts.add(new Part(y, h, paint));
    }

    protected void link(String target, float x, float y, float w, float h) {
        if (target == null || target.isEmpty()) return;
        hits.add(new SitePage.Hit(SitePage.Kind.LINK, target, null, new GuideView.Rect((int) Math.floor(x), (int) Math.floor(y), (int) Math.ceil(w) + 1, (int) Math.ceil(h) + 1)));
    }

    protected boolean hot(float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Paints the parts that show between document y from and to; oy: the screen y of document y 0. */
    final void draw(RenderBackend b, int oy, int from, int to, double pointerX, double pointerY) {
        this.from = from;
        this.to = to;
        mx = (float) pointerX;
        my = (float) (pointerY - oy);
        for (Part p : parts) if (p.y() < to && p.y() + p.h() > from) p.paint().run(b, oy);
    }

    // ---- helpers ----

    static float clamp(float lo, float v, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** x of text of width w centred in [x, x + width). */
    static float centred(float x, float width, float w) {
        return x + (width - w) / 2;
    }

    /** An image cover-cropped into the box (px, py: the 0..1 position of the crop), tinted, with round corners over ground (r > 0). */
    static void image(RenderBackend b, WikiIndex.Image img, float x, float y, float w, float h, float r, int ground, int tint, float px, float py) {
        if (img == null || w <= 0 || h <= 0) return;
        float s = b.guiScale();
        int pw = Math.max(1, Math.round(w * s)), ph = Math.max(1, Math.round(h * s));
        float k = Math.max(pw / (float) img.w(), ph / (float) img.h());
        int tw = Math.max(1, Math.round(img.w() * k)), th = Math.max(1, Math.round(img.h() * k));
        RenderBackend.Texture tex = Assets.texture(b, img.path(), tw, th);
        if (tex == null) {
            b.fill(x, y, w, h, 0xFF11152E);
        } else {
            float fu = Math.min(1, pw / (float) tw), fv = Math.min(1, ph / (float) th), u0 = (1 - fu) * px, v0 = (1 - fv) * py;
            b.blit(tex, x, y, w, h, u0, v0, u0 + fu, v0 + fv, tint);
        }
        if (r > 0) cornerMask(b, x, y, w, h, r, ground);
    }

    /** What lies outside the round corners of a box, painted in the ground colour (the curve of {@link SiteDraw#rounded}). */
    static void cornerMask(RenderBackend b, float x, float y, float w, float h, float r, int argb) {
        float s = b.guiScale(), row = 1f / s;
        int rows = Math.round(Math.min(r, Math.min(w, h) / 2) * s);
        for (int i = 0; i < rows; i++) {
            float inset = inset(rows, i) / s;
            if (inset <= 0) continue;
            for (float ry : new float[] {y + i * row, y + h - (i + 1) * row}) {
                b.fill(x, ry, inset, row, argb);
                b.fill(x + w - inset, ry, inset, row, argb);
            }
        }
    }

    /** The inset in device px of device row i (from the box's edge) of a corner of the given radius in device px. */
    private static float inset(int rows, int i) {
        double dy = rows - i - 0.5;
        return (float) Math.ceil(rows - Math.sqrt(Math.max(0, (double) rows * rows - dy * dy)) - 0.25);
    }

    /** The outline of a rounded box, bw CSS px thick (at least one device px); the inside and the outside stay as they are. */
    static void outline(RenderBackend b, float x, float y, float w, float h, float r, float bw, int argb) {
        float s = b.guiScale(), row = 1f / s;
        int th = Math.max(1, Math.round(bw * s)), rows = Math.round(Math.min(r, Math.min(w, h) / 2) * s), total = Math.round(h * s);
        for (int j = 0; j < total; j++) {
            int fromEdge = Math.min(j, total - 1 - j);
            float outer = fromEdge < rows ? inset(rows, fromEdge) / s : 0;
            float ry = y + j * row;
            if (fromEdge < th) {
                b.fill(x + outer, ry, w - 2 * outer, row, argb);
                continue;
            }
            int innerRows = Math.max(0, rows - th), innerEdge = fromEdge - th;
            float inner = th / s + (innerEdge < innerRows ? inset(innerRows, innerEdge) / s : 0);
            float wide = Math.max(outer + th / s, inner) - outer;
            b.fill(x + outer, ry, wide, row, argb);
            b.fill(x + w - outer - wide, ry, wide, row, argb);
        }
    }

    /** A square turned 45 degrees: half is the distance of its corners from the centre. */
    static void diamond(RenderBackend b, float cx, float cy, float half, int argb) {
        float s = b.guiScale(), row = 1f / s;
        int n = Math.round(half * s);
        for (int j = -n; j < n; j++) {
            int d = n - (j < 0 ? -j - 1 : j) - 1;
            b.fill(cx - (d + 1) / s, cy + j * row, 2 * (d + 1) / s, row, argb);
        }
    }

    /** A disc of radius r (a rounded box). */
    static void disc(RenderBackend b, float cx, float cy, float r, int argb) {
        SiteDraw.rounded(b, cx - r, cy - r, 2 * r, 2 * r, r, argb);
    }

    /** A triangle pointing right: left edge x, top y, width w, height h. */
    static void playTriangle(RenderBackend b, float x, float y, float w, float h, int argb) {
        float s = b.guiScale(), row = 1f / s;
        int n = Math.round(h * s);
        for (int j = 0; j < n; j++) {
            float f = 1 - Math.abs(2 * (j + 0.5f) / n - 1);
            b.fill(x, y + j * row, w * f, row, argb);
        }
    }

    /** An arrow pointing right (the site's text-link marker), its tip at x + 12. */
    static void arrow(RenderBackend b, float x, float cy, int argb) {
        float px = 1f / b.guiScale();
        b.fill(x, cy - px, 11, Math.max(px, 1.5f / b.guiScale()), argb);
        SiteDraw.chevron(b, x + 8, cy, 7, 'r', argb);
    }

    /** Underline under text (the site's 3 or 4 px offset). */
    static void underline(RenderBackend b, Font f, float x, float y, float w, int argb) {
        float px = 1f / b.guiScale();
        b.fill(x, y + f.ascent + 3, w, Math.max(px, f.underlineThickness), argb);
    }

    /** Runs flowed into lines of at most width: words keep their bold and link; a line's words carry their x. */
    static List<List<Placed>> flow(List<WikiSite.Run> runs, Font f, float width) {
        List<List<Placed>> lines = new ArrayList<>();
        List<Placed> line = new ArrayList<>();
        float x = 0, space = f.width(" ");
        boolean gap = false;
        for (WikiSite.Run r : runs) {
            String text = r.text();
            int i = 0;
            while (i < text.length()) {
                if (text.charAt(i) == ' ') {
                    gap = true;
                    i++;
                    continue;
                }
                int e = i;
                while (e < text.length() && text.charAt(e) != ' ') e++;
                String word = text.substring(i, e);
                float ww = f.width(word), start = x + (gap && !line.isEmpty() ? space : 0);
                if (start + ww > width && !line.isEmpty()) {
                    lines.add(line);
                    line = new ArrayList<>();
                    start = 0;
                }
                line.add(new Placed(word, start, r.bold(), r.link(), ww));
                x = start + ww;
                gap = false;
                i = e;
            }
        }
        if (!line.isEmpty()) lines.add(line);
        return lines;
    }
}
