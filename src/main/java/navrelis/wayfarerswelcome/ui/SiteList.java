package navrelis.wayfarerswelcome.ui;

import java.util.List;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * A dropdown panel of the wiki header (a section's pages, the collapsed "Menu", search results): a rounded surface box
 * with a line border, rows that scroll inside it with the wheel, the current page marked like the site's hub panel.
 */
final class SiteList implements SiteDropdown {
    enum Kind { GROUP, PAGE, RESULT, INFO }

    /** sub: a result's heading (or its section), shown under the title; kind label: "MOD" or "" (results only). */
    record Row(Kind kind, String slug, String title, String sub, String anchor, String label) {
        static Row page(String slug, String title) {
            return new Row(Kind.PAGE, slug, title, null, null, "");
        }

        boolean clickable() {
            return kind == Kind.PAGE || kind == Kind.RESULT;
        }
    }

    /** CSS px from the site's .hub-panel / .sm-group a (44 px rows, radius 8) and .search-panel results. */
    static final int PAD = 12, ROW = 44, GROUP = 30, RESULT = 60, RADIUS = 12;

    final List<Row> rows;
    final GuideView.Rect box;
    int scroll; // package-private for tests
    private final int[] offsets;

    /** The panel at x, y, at most maxH tall (it scrolls past that). */
    SiteList(List<Row> rows, int x, int y, int w, int maxH) {
        this.rows = rows;
        offsets = new int[rows.size() + 1];
        for (int i = 0; i < rows.size(); i++) offsets[i + 1] = offsets[i] + height(rows.get(i));
        int h = Math.min(maxH, offsets[rows.size()] + 2 * PAD);
        box = new GuideView.Rect(x, y, w, Math.max(ROW + 2 * PAD, h));
    }

    @Override
    public List<Row> rows() {
        return rows;
    }

    @Override
    public GuideView.Rect box() {
        return box;
    }

    @Override
    public int scroll() {
        return scroll;
    }

    @Override
    public void scrollTo(int scroll) {
        this.scroll = scroll;
    }

    static int height(Row r) {
        return switch (r.kind()) {
            case GROUP -> GROUP;
            case RESULT -> RESULT;
            default -> ROW;
        };
    }

    /** The widest a panel needs to be for these rows, padding included. */
    static int width(List<Row> rows, Font body, Font label) {
        float w = 0;
        for (Row r : rows) {
            Font f = r.kind() == Kind.GROUP ? label : body;
            w = Math.max(w, f.width(r.title()) + (r.label().isEmpty() ? 0 : label.width(r.label()) + 16));
        }
        return (int) Math.ceil(w) + 2 * PAD + 24 + 8;
    }

    @Override
    public int maxScroll() {
        return Math.max(0, offsets[rows.size()] - (box.h() - 2 * PAD));
    }

    /** Scrolls so the row of this slug is in view (the current page of a long list). */
    @Override
    public void reveal(String slug) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).clickable() && rows.get(i).slug().equals(slug)) {
                int view = box.h() - 2 * PAD;
                scroll = Math.max(0, Math.min(maxScroll(), offsets[i] - (view - height(rows.get(i))) / 2));
                return;
            }
        }
    }

    @Override
    public boolean scrollBy(double amount) {
        int before = scroll;
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.round(amount * ROW * 2)));
        return scroll != before || box.h() > 0;
    }

    /** The row under a point, or null. */
    @Override
    public Row rowAt(double x, double y) {
        if (!box.contains(x, y)) return null;
        int rel = (int) Math.floor(y - box.y() - PAD + scroll);
        for (int i = 0; i < rows.size(); i++) {
            if (rel >= offsets[i] && rel < offsets[i + 1]) return rows.get(i);
        }
        return null;
    }

    @Override
    public void draw(RenderBackend b, WikiTheme t, Font body, Font label, String current, int mx, int my) {
        SiteDraw.framed(b, box.x(), box.y(), box.w(), box.h(), RADIUS, t.surface(), SiteDraw.over(lineStrong(t), t.surface()));
        int in = box.x() + PAD, iw = box.w() - 2 * PAD - (maxScroll() > 0 ? 8 : 0);
        b.pushScissor(box.x() + 1, box.y() + PAD, box.w() - 2, box.h() - 2 * PAD);
        Row hover = rowAt(mx, my);
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int y = box.y() + PAD + offsets[i] - scroll, h = height(r);
            if (y + h <= box.y() || y >= box.bottom()) continue;
            switch (r.kind()) {
                case GROUP -> label.drawLeft(b, GuideView.fit(label, r.title(), iw - 24), in + 12, y + 6, h - 8, t.accent());
                case INFO -> body.drawLeft(b, GuideView.fit(body, r.title(), iw - 24), in + 12, y, h, t.muted());
                default -> {
                    boolean selected = r.kind() == Kind.PAGE && r.slug().equals(current);
                    if (selected) {
                        SiteDraw.rounded(b, in, y, iw, h, 8, SiteDraw.ACCENT_SOFT);
                        b.fill(in, y, 3, h, t.accent());
                    } else if (r == hover) {
                        SiteDraw.rounded(b, in, y, iw, h, 8, t.surface2());
                    }
                    int ink = selected || r == hover ? t.heading() : t.text2();
                    float labelW = r.label().isEmpty() ? 0 : label.width(r.label()) + 12;
                    if (r.kind() == Kind.RESULT) {
                        body.drawLeft(b, GuideView.fit(body, r.title(), iw - 24 - labelW), in + 12, y + 8, 24, ink);
                        if (r.sub() != null) body.drawLeft(b, GuideView.fit(body, r.sub(), iw - 24), in + 12, y + 32, 20, t.muted());
                        if (labelW > 0) label.drawLeft(b, r.label(), in + iw - 12 - label.width(r.label()), y + 8, 24, t.muted());
                    } else {
                        body.drawLeft(b, GuideView.fit(body, r.title(), iw - 24), in + 12, y, h, ink);
                    }
                }
            }
        }
        b.popScissor();
        if (maxScroll() > 0) {
            int track = box.h() - 2 * PAD, thumb = Math.max(24, track * track / (offsets[rows.size()]));
            SiteDraw.rounded(b, box.right() - PAD - 4, box.y() + PAD + (track - thumb) * scroll / maxScroll(), 4, thumb, 2, t.surface3());
        }
    }

    /** The site's --line-strong (alpha .26 where --line has .12). */
    static int lineStrong(WikiTheme t) {
        int a = Math.min(255, Math.round((t.line() >>> 24) * 2.17f));
        return a << 24 | t.line() & 0xFFFFFF;
    }
}
