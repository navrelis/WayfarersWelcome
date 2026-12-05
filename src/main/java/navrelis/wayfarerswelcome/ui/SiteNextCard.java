package navrelis.wayfarerswelcome.ui;

import java.util.List;

/**
 * The previous / next page cards under an article (.next-page): each a surface box with "Previous in Section" or "Next in
 * Section" and the page's title with an arrow. Two cards sit side by side when both stay 260 px wide at least, else one
 * under the other; a single card spans the column.
 */
final class SiteNextCard extends SiteBlock {
    /** One card: the label, its link target and the page title. */
    record Card(String label, String target, String title) {}

    private static final int STEP = 26;
    private final List<Card> cards;

    SiteNextCard(List<Card> cards) {
        this.cards = cards;
    }

    /** Lays the cards out in the column [x, x + w) from document y y0. */
    void arrange(int x, int w, int y0, float s) {
        parts.clear();
        hits.clear();
        Assets a = Assets.get();
        Font labelF = a.display(Assets.Display.LABEL, 11.84f, s), titleF = a.display(Assets.Display.H3, 21.6f, s);
        WikiTheme t = WikiTheme.site();
        int n = cards.size();
        boolean row = n > 1 && (w - 16) / 2f >= 260;
        float cw = row ? (w - 16) / 2f : w, cy = y0, rowH = 0;
        for (int i = 0; i < n; i++) {
            Card c = cards.get(i);
            List<String> title = SiteDraw.wrap(titleF, c.title(), cw - 48 - 26, 4);
            float h = 20 + labelF.lineHeight + 4 + title.size() * STEP + 20;
            if (!row && i > 0) {
                cy += rowH + 16;
                rowH = 0;
            }
            float cx = row && i == 1 ? x + cw + 16 : x, top = cy;
            link(c.target(), cx, top, cw, h);
            part((int) top - 2, (int) Math.ceil(h) + 3, (b, oy) -> {
                boolean hot = hot(cx, top, cw, h);
                float by = oy + top - (hot ? 2 : 0);
                SiteDraw.framed(b, cx, by, cw, h, 12, t.surface(), hot ? t.accent() : SiteDraw.over(t.line(), t.background()));
                SiteDraw.text(b, labelF, c.label(), cx + 24, by + 20, t.accent());
                float ty = by + 20 + labelF.lineHeight + 4;
                for (int j = 0; j < title.size(); j++) {
                    float lx = cx + 24;
                    SiteDraw.text(b, titleF, title.get(j), lx, ty + j * STEP + (STEP - titleF.lineHeight) / 2f, t.heading());
                    if (j == title.size() - 1) arrow(b, lx + titleF.width(title.get(j)) + 8, ty + j * STEP + STEP / 2f, t.accent());
                }
            });
            rowH = Math.max(rowH, h);
        }
        bottom = (int) Math.ceil(cy + rowH);
    }
}
