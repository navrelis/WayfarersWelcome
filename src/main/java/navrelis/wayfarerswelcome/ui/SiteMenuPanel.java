package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * A section's menu as the website's .hub-panel: a full-width panel directly under the header (border top and bottom, drop shadow)
 * with its pages in three balanced columns inside a 1240 px wrap (padding 18/24, gap 32). A group row ({@link SiteList.Kind#GROUP})
 * starts a titled group that is never split over two columns; without groups every page row can start a column. Rows are at least
 * 44 px high and wrap to more lines when a title is long. Taller than the window allows: it scrolls.
 */
final class SiteMenuPanel implements SiteDropdown {
    /** CSS px from the site's .hub-panel-inner, .hub-group, .hub-group-title and .hub-panel a. */
    static final int WRAP = 1240, PAD_X = 24, PAD_TOP = 18, PAD_BOTTOM = 22, COLUMNS = 3, GAP = 32, ROW = 44, ROW_PAD = 8, TEXT_PAD = 12;
    static final int LINE = 20, TITLE_H = 22, GROUP_GAP = 14, RADIUS = 8, LINK_LINES = 3;
    private static final float LINK_SIZE = 15.2f, TITLE_SIZE = 11.2f;

    final List<SiteList.Row> rows;
    final GuideView.Rect box;
    /** Where each row sits (a link's whole box, a group title's line), inside the box when not scrolled. */
    final List<GuideView.Rect> cells = new ArrayList<>();
    int scroll; // package-private for tests
    private final List<List<String>> lines = new ArrayList<>();
    private final int content;
    private final Font link, title;

    /** The panel for a window of width w, its top edge at y, at most maxH tall. link: the 15.2 px body face, title: the 11.2 px label face. */
    SiteMenuPanel(List<SiteList.Row> rows, int w, int y, int maxH, Font link, Font title) {
        this.rows = rows;
        this.link = link;
        this.title = title;
        int wrap = Math.min(WRAP, w), inner = wrap - 2 * PAD_X, col = Math.max(1, (inner - (COLUMNS - 1) * GAP) / COLUMNS);
        int x0 = (w - wrap) / 2 + PAD_X;
        boolean grouped = rows.stream().anyMatch(r -> r.kind() == SiteList.Kind.GROUP);
        int[] heights = new int[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            SiteList.Row r = rows.get(i);
            if (r.kind() == SiteList.Kind.GROUP) {
                lines.add(List.of(r.title()));
                heights[i] = TITLE_H;
            } else {
                List<String> l = SiteDraw.wrap(link, r.title(), col - 2 * TEXT_PAD, LINK_LINES);
                lines.add(l);
                heights[i] = Math.max(ROW, 2 * ROW_PAD + Math.max(1, l.size()) * LINE);
            }
        }
        // blocks: a group with its pages (and the gap after it), or a single page when there are no groups
        List<int[]> blocks = new ArrayList<>(); // first row, row count, height
        for (int i = 0; i < rows.size(); i++) {
            boolean start = !grouped || rows.get(i).kind() == SiteList.Kind.GROUP || blocks.isEmpty();
            if (start) blocks.add(new int[] {i, 0, grouped ? GROUP_GAP : 0});
            int[] b = blocks.get(blocks.size() - 1);
            b[1]++;
            b[2] += heights[i];
        }
        int cap = split(blocks);
        int colX = 0, colY = 0, used = 0, tallest = 0;
        for (int[] b : blocks) {
            if (colY > 0 && colY + b[2] > cap && used < COLUMNS - 1) {
                used++;
                colY = 0;
            }
            colX = x0 + used * (col + GAP);
            for (int i = b[0]; i < b[0] + b[1]; i++) {
                cells.add(new GuideView.Rect(colX, 1 + PAD_TOP + colY, col, heights[i]));
                colY += heights[i];
            }
            colY += grouped ? GROUP_GAP : 0;
            tallest = Math.max(tallest, colY);
        }
        content = 1 + PAD_TOP + tallest + PAD_BOTTOM + 1;
        box = new GuideView.Rect(0, y, w, Math.min(maxH, content));
    }

    /** The panel for a window of width w at device scale `scale` (the faces are the site's 15.2 px body and 11.2 px label). */
    static SiteMenuPanel of(List<SiteList.Row> rows, int w, int y, int maxH, float scale) {
        Assets a = Assets.get();
        return new SiteMenuPanel(rows, w, y, maxH, a.body(LINK_SIZE, LINE, scale), a.display(Assets.Display.LABEL, TITLE_SIZE, scale));
    }

    /** The smallest column height with which these blocks fit three columns, each block whole in one column. */
    private static int split(List<int[]> blocks) {
        int total = 0, tallest = 0;
        for (int[] b : blocks) {
            total += b[2];
            tallest = Math.max(tallest, b[2]);
        }
        for (int cap = Math.max(tallest, (total + COLUMNS - 1) / COLUMNS); ; cap++) {
            int used = 1, y = 0;
            for (int[] b : blocks) {
                if (y > 0 && y + b[2] > cap) {
                    used++;
                    y = 0;
                }
                y += b[2];
            }
            if (used <= COLUMNS) return cap;
        }
    }

    @Override
    public List<SiteList.Row> rows() {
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

    @Override
    public int maxScroll() {
        return Math.max(0, content - box.h());
    }

    @Override
    public boolean scrollBy(double amount) {
        int before = scroll;
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.round(amount * ROW * 2)));
        return scroll != before || box.h() > 0;
    }

    /** Scrolls so the row of this slug is in view. */
    @Override
    public void reveal(String slug) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).clickable() && rows.get(i).slug().equals(slug)) {
                GuideView.Rect c = cells.get(i);
                scroll = Math.max(0, Math.min(maxScroll(), c.y() - (box.h() - c.h()) / 2));
                return;
            }
        }
    }

    @Override
    public SiteList.Row rowAt(double x, double y) {
        if (!box.contains(x, y)) return null;
        for (int i = 0; i < rows.size(); i++) {
            if (cells.get(i).contains(x, y - box.y() + scroll)) return rows.get(i);
        }
        return null;
    }

    @Override
    public void draw(RenderBackend b, WikiTheme t, Font body, Font label, String current, int mx, int my) {
        shadow(b);
        b.fill(box.x(), box.y(), box.w(), box.h(), t.background());
        int line = SiteDraw.over(t.line(), t.background());
        SiteDraw.hline(b, 0, box.y(), box.w(), line);
        SiteDraw.hline(b, 0, box.bottom() - 1f / b.guiScale(), box.w(), line);
        b.pushScissor(box.x(), box.y(), box.w(), box.h());
        SiteList.Row hover = rowAt(mx, my);
        for (int i = 0; i < rows.size(); i++) {
            SiteList.Row r = rows.get(i);
            GuideView.Rect c = cells.get(i);
            int y = box.y() + c.y() - scroll;
            if (y + c.h() <= box.y() || y >= box.bottom()) continue;
            List<String> text = lines.get(i);
            if (r.kind() == SiteList.Kind.GROUP) {
                title.drawLeft(b, text.get(0), c.x() + TEXT_PAD, y, TITLE_H - 4, t.muted());
                continue;
            }
            boolean active = r.slug().equals(current);
            if (r == hover) SiteDraw.rounded(b, c.x(), y, c.w(), c.h(), RADIUS, t.surface2());
            int ink = active || r == hover ? t.heading() : t.text2();
            int top = y + (c.h() - text.size() * LINE) / 2;
            for (int k = 0; k < text.size(); k++) {
                link.drawLeft(b, text.get(k), c.x() + TEXT_PAD, top + k * LINE, LINE, ink);
                if (active) link.drawLeft(b, text.get(k), c.x() + TEXT_PAD + 1f / b.guiScale(), top + k * LINE, LINE, ink); // the site's weight 650, as a double strike
            }
        }
        b.popScissor();
        if (maxScroll() > 0) {
            int track = box.h() - 4, thumb = Math.max(24, track * box.h() / content);
            SiteDraw.rounded(b, box.right() - 8 - 4, box.y() + 2 + (track - thumb) * scroll / maxScroll(), 4, thumb, 2, t.surface3());
        }
    }

    /** The site's box-shadow 0 24px 50px rgba(0,0,0,.3) under the panel: a gaussian edge of sigma 25, 24 px lower. */
    private void shadow(RenderBackend b) {
        float s = b.guiScale();
        int rowsBelow = Math.round(74 * s);
        for (int i = 0; i < rowsBelow; i++) {
            float d = i / s;
            float a = 0.3f / (1 + (float) Math.exp(1.702 * (d - 24) / 25)); // logistic stand-in for the gaussian
            b.fill(box.x(), box.bottom() + d, box.w(), 1f / s, SiteDraw.alpha(0xFF000000, a));
        }
    }
}
