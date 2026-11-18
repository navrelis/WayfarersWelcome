package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The website's search dialog (.search-dialog): the page dimmed, a 680 px panel 10 % from the top with the input and an Esc chip
 * over the result rows (icon, title with the match marked, path line, PAGE / MOD / SECTION badge) and a key hint line. This class
 * is the layout, the selection and the drawing; the query lives in the panel's {@link TextField} and the rows come from the search.
 * Rows are {@link SiteList.Row}s of kind RESULT, or one INFO row (the state: preparing, nothing found; sub is its second line).
 */
final class SiteSearchModal {
    /** CSS px from the site's .search-panel / .search-bar / .search-result / .search-hint. */
    static final int WIDTH = 680, GAP = 16, RADIUS = 16, BAR = 67, INPUT_H = 46, LIST_PAD = 6, ROW = 70, FOOTER = 37, ICON = 32;
    private static final int INFO_ONE = 63, INFO_TWO = 98, SMALL_W = 720, INPUT_PAD = 4, ESC_W = 38, ESC_H = 24;
    /** The site's dark --overlay rgba(4,6,16,.72) and --mark. */
    static final int DIM = 0xB8040610, MARK = 0xFF6B5310;

    private List<SiteList.Row> rows = List.of();
    private String query = "";
    private int selected, scroll;
    private int lastMx = Integer.MIN_VALUE, lastMy = Integer.MIN_VALUE;
    /** The window's size (CSS px) of the last {@link #layout}. */
    private int width, height;
    boolean compact; // package-private for tests: a window of 720 px or less drops the hint line and the gutters
    GuideView.Rect panel, input, list, esc; // package-private for tests

    // ---- state ----

    /** The rows for this query. A new query selects the first row and scrolls to the top. */
    void setRows(List<SiteList.Row> rows, String query) {
        boolean same = query.equals(this.query) && rows.size() == this.rows.size();
        this.rows = rows;
        this.query = query;
        if (!same) {
            selected = 0;
            scroll = 0;
        }
        selected = Math.min(selected, Math.max(0, count() - 1));
    }

    List<SiteList.Row> rows() {
        return rows;
    }

    int selected() {
        return selected;
    }

    int scroll() {
        return scroll;
    }

    /** The number of result rows (an INFO row does not count). */
    int count() {
        int n = 0;
        for (SiteList.Row r : rows) if (r.kind() == SiteList.Kind.RESULT) n++;
        return n;
    }

    /** The selected result, or null. */
    SiteList.Row selectedRow() {
        int n = 0;
        for (SiteList.Row r : rows) if (r.kind() == SiteList.Kind.RESULT && n++ == selected) return r;
        return null;
    }

    /** Arrow keys: one row on, wrapping round at both ends like the site. */
    void move(int delta) {
        int n = count();
        if (n == 0) return;
        selected = ((selected + delta) % n + n) % n;
        reveal();
    }

    // ---- layout ----

    private int height(SiteList.Row r) {
        return r.kind() == SiteList.Kind.RESULT ? ROW : r.sub() == null ? INFO_ONE : INFO_TWO;
    }

    private int contentH() {
        int h = 0;
        for (SiteList.Row r : rows) h += height(r);
        return rows.isEmpty() ? 0 : h + 2 * LIST_PAD;
    }

    /** Places the panel for a window of w x h CSS px. */
    void layout(int w, int h) {
        width = w;
        height = h;
        compact = w <= SMALL_W;
        int side = compact ? 8 : GAP, top = compact ? 12 : h / 10;
        int pw = Math.min(WIDTH, w - 2 * side);
        int maxH = compact ? h - 24 : h * 76 / 100;
        int footer = compact ? 0 : FOOTER;
        int listH = Math.max(0, Math.min(contentH(), maxH - BAR - footer));
        panel = new GuideView.Rect((w - pw) / 2, top, pw, BAR + listH + footer);
        input = new GuideView.Rect(panel.x() + 16, panel.y() + 10, pw - 32, INPUT_H);
        esc = new GuideView.Rect(panel.right() - 16 - ESC_W, input.y() + (INPUT_H - ESC_H) / 2, ESC_W, ESC_H);
        list = new GuideView.Rect(panel.x(), panel.y() + BAR, pw, listH);
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }

    int maxScroll() {
        return Math.max(0, contentH() - list.h());
    }

    private int offset(int index) {
        int y = LIST_PAD;
        for (int i = 0; i < index; i++) y += height(rows.get(i));
        return y;
    }

    private int selectedIndex() {
        int n = 0;
        for (int i = 0; i < rows.size(); i++) if (rows.get(i).kind() == SiteList.Kind.RESULT && n++ == selected) return i;
        return -1;
    }

    /** Scrolls the least that brings the selected row fully into view. */
    private void reveal() {
        int i = selectedIndex();
        if (i < 0) return;
        int top = offset(i), bottom = top + height(rows.get(i));
        if (top - LIST_PAD < scroll) scroll = Math.max(0, top - LIST_PAD);
        else if (bottom + LIST_PAD > scroll + list.h()) scroll = bottom + LIST_PAD - list.h();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }

    /** The y of row i's top edge on screen. */
    int rowY(int i) {
        return list.y() + offset(i) - scroll;
    }

    /** The index (into rows) of the result row under a point, or -1. */
    int rowAt(double x, double y) {
        if (!list.contains(x, y)) return -1;
        for (int i = 0; i < rows.size(); i++) {
            int ry = rowY(i);
            if (rows.get(i).kind() == SiteList.Kind.RESULT && y >= ry && y < ry + ROW) return i;
        }
        return -1;
    }

    /** Which result (0-based among the result rows) a rows index is. */
    private int resultNumber(int index) {
        int n = 0;
        for (int i = 0; i < index; i++) if (rows.get(i).kind() == SiteList.Kind.RESULT) n++;
        return n;
    }

    /** The mouse moved over a result: it becomes the selected one (like the site's mousemove). Does nothing while the pointer rests. */
    void pointer(int mx, int my) {
        if (mx == lastMx && my == lastMy) return;
        lastMx = mx;
        lastMy = my;
        int i = rowAt(mx, my);
        if (i >= 0) selected = resultNumber(i);
    }

    /** The result row under a click, or null. Also selects it. */
    SiteList.Row click(double x, double y) {
        int i = rowAt(x, y);
        if (i < 0) return null;
        selected = resultNumber(i);
        return rows.get(i);
    }

    boolean outside(double x, double y) {
        return !panel.contains(x, y);
    }

    void scrollBy(double amount) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.round(amount * ROW * 2)));
    }

    /** A click on the Esc chip. */
    boolean onEsc(double x, double y) {
        return esc.contains(x, y);
    }

    /** Where the query text starts (after the magnifier and the input's 4 px padding) and how wide it may be (up to the Esc chip). */
    int textX() {
        return panel.x() + 16 + 18 + 10 + INPUT_PAD;
    }

    int textW() {
        return esc.x() - 10 - textX();
    }

    // ---- highlight ----

    /** The [from, to) ranges of text that match a word of the query (2 letters or more, anywhere in the word), merged, in order. */
    static List<int[]> marks(String text, String query) {
        List<int[]> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        String hay = text.toLowerCase(java.util.Locale.ROOT);
        if (hay.length() != text.length()) return out;
        List<int[]> all = new ArrayList<>();
        for (String word : query.toLowerCase(java.util.Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (word.length() < 2) continue;
            for (int at = hay.indexOf(word); at >= 0; at = hay.indexOf(word, at + word.length())) all.add(new int[] {at, at + word.length()});
        }
        all.sort((a, b) -> Integer.compare(a[0], b[0]));
        for (int[] m : all) {
            if (!out.isEmpty() && m[0] <= out.get(out.size() - 1)[1]) out.get(out.size() - 1)[1] = Math.max(out.get(out.size() - 1)[1], m[1]);
            else out.add(m);
        }
        return out;
    }

    // ---- drawing ----

    /**
     * The dim over the whole window and the panel. icon: a result's slug to the classpath path of its icon (null for a page glyph).
     * The field draws the query into the input; dt is the frame time for its caret.
     */
    void draw(RenderBackend b, WikiTheme t, TextField field, Function<String, String> icon, float dt, int mx, int my) {
        float s = b.guiScale();
        Assets a = Assets.get();
        Font inputFont = a.body(18.4f, 18.4f * 1.3f, s), title = a.body(17f, 17f * 1.5f, s), sub = a.body(13.12f, 13.12f * 1.4f, s);
        Font kind = a.display(Assets.Display.LABEL, 10.24f, s), small = a.body(12.48f, 12.48f * 1.6f, s), chip = a.body(12.16f, 12.16f * 1.4f, s);
        b.fill(0, 0, width, height, DIM);
        int line = SiteDraw.over(t.line(), t.surface()), strong = SiteDraw.over(SiteList.lineStrong(t), t.surface());
        // the panel's soft shadow, then the box
        SiteDraw.rounded(b, panel.x() - 1, panel.y() + 8, panel.w() + 2, panel.h() + 8, RADIUS + 4, 0x30000000);
        SiteDraw.framed(b, panel.x(), panel.y(), panel.w(), panel.h(), RADIUS, t.surface(), SiteDraw.over(SiteList.lineStrong(t), SiteDraw.over(DIM, t.background())));

        // the bar: magnifier, input, Esc chip
        magnifier(b, panel.x() + 16, input.y() + (INPUT_H - 15) / 2f, t.accent(), t.surface());
        field.renderText(b, inputFont, textX() - TextField.PAD, input.y(), textW() + 2 * TextField.PAD, INPUT_H, dt, t.text(), t.muted());
        SiteDraw.framed(b, esc.x(), esc.y(), esc.w(), esc.h(), 6, t.surface2(), strong);
        chip.drawCentred(b, "Esc", esc.x(), esc.y(), esc.w(), esc.h(), t.muted(), false);
        SiteDraw.hline(b, panel.x() + 1, panel.y() + BAR - 1f / s, panel.w() - 2, line);

        // the rows
        if (list.h() > 0) {
            b.pushScissor(list.x() + 1, list.y(), list.w() - 2, list.h());
            for (int i = 0; i < rows.size(); i++) {
                SiteList.Row r = rows.get(i);
                int y = rowY(i), h = height(r);
                if (y + h <= list.y() || y >= list.bottom()) continue;
                if (r.kind() == SiteList.Kind.RESULT) drawResult(b, t, title, sub, kind, r, icon, i == selectedIndex(), list.x() + LIST_PAD, y, list.w() - 2 * LIST_PAD);
                else drawInfo(b, t, title, sub, r, list.x(), y, list.w(), h);
            }
            b.popScissor();
            if (maxScroll() > 0) {
                int track = list.h() - 2 * LIST_PAD, thumb = Math.max(24, track * list.h() / contentH());
                SiteDraw.rounded(b, list.right() - 8, list.y() + LIST_PAD + (track - thumb) * scroll / maxScroll(), 4, thumb, 2, t.surface3());
            }
        }

        // the hint line
        if (!compact) {
            int fy = panel.bottom() - FOOTER;
            SiteDraw.hline(b, panel.x() + 1, fy, panel.w() - 2, line);
            int x = panel.x() + 16, by = fy + 1, bh = FOOTER - 2;
            x = arrowsChip(b, t, strong, x, by, bh);
            x = hintText(b, small, "to move", x + 6, by, bh, t.muted());
            x = hintText(b, small, "·", x + 8, by, bh, t.muted());
            x = keyChip(b, t, chip, strong, "Enter", x + 8, by, bh);
            x = hintText(b, small, "to open", x + 6, by, bh, t.muted());
            x = hintText(b, small, "·", x + 8, by, bh, t.muted());
            x = keyChip(b, t, chip, strong, "Esc", x + 8, by, bh);
            hintText(b, small, "to close", x + 6, by, bh, t.muted());
        }
    }

    private void drawResult(RenderBackend b, WikiTheme t, Font title, Font sub, Font kind, SiteList.Row r, Function<String, String> icon, boolean selected, int x, int y, int w) {
        if (selected) {
            SiteDraw.rounded(b, x, y, w, ROW, 10, SiteDraw.ACCENT_SOFT);
            b.pushScissor(x, y, 3, ROW); // the brass bar is the left edge of the rounded box
            SiteDraw.rounded(b, x, y, w, ROW, 10, t.accent());
            b.popScissor();
        }
        int ix = x + 10, iy = y + (ROW - ICON) / 2;
        drawIcon(b, t, title, r, icon.apply(r.slug()), ix, iy);
        int tx = ix + ICON + 12, right = x + w - 10;
        String badge = r.label().toUpperCase(java.util.Locale.ROOT);
        float bw = badge.isEmpty() ? 0 : kind.width(badge);
        int room = (int) (right - tx - (bw > 0 ? bw + 12 : 0));
        marked(b, title, r.title(), query, tx, y + 9, 26, room, t.text(), t.text());
        if (bw > 0) kind.drawLeft(b, badge, right - bw, y + 9, 26, t.muted());
        if (r.sub() != null) marked(b, sub, r.sub(), query, tx, y + 37, 24, right - tx, t.muted(), t.text());
    }

    /** A 32 px box: the mod's icon, its first letter, or for a page the book glyph. */
    private void drawIcon(RenderBackend b, WikiTheme t, Font font, SiteList.Row r, String path, int x, int y) {
        SiteDraw.rounded(b, x, y, ICON, ICON, 8, t.surface2());
        RenderBackend.Texture tex = path == null ? null : Assets.texture(b, path, Math.round(ICON * b.guiScale()), Math.round(ICON * b.guiScale()));
        if (tex != null) {
            b.blit(tex, x, y, ICON, ICON, 0, 0, 1, 1, Palette.WHITE);
        } else if (r.slug().startsWith("mods/")) {
            font.drawCentred(b, r.title().isEmpty() ? "?" : r.title().substring(0, 1).toUpperCase(java.util.Locale.ROOT), x, y, ICON, ICON, t.accent(), false);
        } else {
            book(b, x + (ICON - 18) / 2f, y + (ICON - 18) / 2f, t.accent());
        }
    }

    private void drawInfo(RenderBackend b, WikiTheme t, Font title, Font sub, SiteList.Row r, int x, int y, int w, int h) {
        if (r.sub() == null) {
            title.drawCentred(b, GuideView.fit(title, r.title(), w - 36), x, y, w, h, t.muted(), false);
            return;
        }
        title.drawCentred(b, GuideView.fit(title, r.title(), w - 36), x, y + 18, w, 28, t.text(), false);
        sub.drawCentred(b, GuideView.fit(sub, r.sub(), w - 36), x, y + 18 + 28 + 2, w, 22, t.muted(), false);
    }

    /** s cut to maxW with the matches of the query marked (a --mark box, the text in the text colour). */
    private static void marked(RenderBackend b, Font font, String s, String query, float x, float by, float bh, float maxW, int ink, int markInk) {
        String shown = GuideView.fit(font, s, maxW);
        List<int[]> marks = marks(s, query);
        float[] cap = font.ink("H");
        float capH = cap[3] - cap[1];
        for (int[] m : marks) {
            int from = Math.min(m[0], shown.length()), to = Math.min(m[1], shown.length());
            if (from >= to) continue;
            float x0 = x + font.width(shown.substring(0, from)), x1 = x + font.width(shown.substring(0, to));
            float boxH = capH * 1.55f / b.guiScale();
            SiteDraw.rounded(b, x0 - 1, by + (bh - boxH) / 2f, x1 - x0 + 2, boxH, 2, MARK);
        }
        font.drawLeft(b, shown, x, by, bh, ink);
        if (ink == markInk) return;
        for (int[] m : marks) {
            int from = Math.min(m[0], shown.length()), to = Math.min(m[1], shown.length());
            if (from < to) font.drawLeft(b, shown.substring(from, to), x + font.width(shown.substring(0, from)), by, bh, markInk);
        }
    }

    private static int hintText(RenderBackend b, Font font, String s, int x, int by, int bh, int ink) {
        font.drawLeft(b, s, x, by, bh, ink);
        return x + (int) Math.ceil(font.width(s));
    }

    /** The site's kbd: a surface-2 box with a thicker bottom edge. */
    private static int keyChip(RenderBackend b, WikiTheme t, Font font, int border, String s, int x, int by, int bh) {
        int w = Math.max(20, (int) Math.ceil(font.width(s)) + 12), h = 18, y = by + (bh - h) / 2;
        SiteDraw.framed(b, x, y, w, h, 5, t.surface2(), border);
        b.fill(x + 3, y + h - 2, w - 6, 1, border);
        font.drawCentred(b, s, x, y, w, h - 1, t.text(), false);
        return x + w;
    }

    /** The two arrow keys as one chip pair. */
    private static int arrowsChip(RenderBackend b, WikiTheme t, int border, int x, int by, int bh) {
        int h = 18, y = by + (bh - h) / 2;
        for (int i = 0; i < 2; i++) {
            int cx = x + i * 23;
            SiteDraw.framed(b, cx, y, 20, h, 5, t.surface2(), border);
            b.fill(cx + 3, y + h - 2, 14, 1, border);
            SiteDraw.chevron(b, cx + 10, y + (h - 1) / 2f + (i == 0 ? 1 : -1), 7, i == 0 ? 'u' : 'd', t.text());
        }
        return x + 43;
    }

    /** A magnifying glass of 15 px: a 11 px ring and a short handle (the site's search icon). */
    private static void magnifier(RenderBackend b, float x, float y, int ink, int bg) {
        float s = b.guiScale(), px = 1f / s;
        int t = Math.max(1, Math.round(s * 1.8f));
        SiteDraw.rounded(b, x, y, 11, 11, 5.5f, ink);
        SiteDraw.rounded(b, x + t * px, y + t * px, 11 - 2 * t * px, 11 - 2 * t * px, 5.5f, bg);
        for (int i = 0, n = Math.round(5f * s); i < n; i++) b.fill(x + 9.5f + i * px, y + 9.5f + i * px, t * px, t * px, ink);
    }

    /** A closed book of 18 px: a frame, a spine and two lines of text. */
    private static void book(RenderBackend b, float x, float y, int ink) {
        float px = 1f / b.guiScale(), th = 1.6f;
        SiteDraw.rounded(b, x + 2, y + 1, 14, 16, 2, ink);
        SiteDraw.rounded(b, x + 2 + th, y + 1 + th, 14 - 2 * th, 16 - 2 * th, 1, SiteDraw.alpha(0xFF1B2145, 1));
        b.fill(x + 5, y + 1, th, 16, ink);
        b.fill(x + 8.5f, y + 6, 5, th - px, ink);
        b.fill(x + 8.5f, y + 9.5f, 5, th - px, ink);
    }
}
