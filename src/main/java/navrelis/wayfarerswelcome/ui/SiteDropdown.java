package navrelis.wayfarerswelcome.ui;

import java.util.List;
import navrelis.wayfarerswelcome.render.RenderBackend;

/** What the wiki panel needs of an open dropdown: a {@link SiteList} under a header part, or the full-width {@link SiteMenuPanel}. */
interface SiteDropdown {
    List<SiteList.Row> rows();

    GuideView.Rect box();

    SiteList.Row rowAt(double x, double y);

    boolean scrollBy(double amount);

    int scroll();

    void scrollTo(int scroll);

    int maxScroll();

    void reveal(String slug);

    void draw(RenderBackend b, WikiTheme t, Font body, Font label, String current, int mx, int my);
}
