package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.ui.GuideView.Rect;
import org.junit.jupiter.api.Test;

class SiteHeaderTest {
    private static final List<String> SECTIONS = List.of("Guide", "Play together", "Story & quests", "World", "Guides", "Server", "Mods");

    private static SiteHeader laid(int w, float scale, String widest, boolean searchOpen) {
        SiteHeader h = new SiteHeader(SECTIONS);
        SitePage.Fonts f = SitePage.Fonts.of(scale, w);
        h.layout(w, scale, f.nav(), f.body(), widest, searchOpen);
        return h;
    }

    private static void assertClean(SiteHeader h, int w, String at) {
        List<Rect> parts = new ArrayList<>();
        for (SiteHeader.Hit hit : h.hits) parts.add(hit.rect());
        for (int i = 0; i < parts.size(); i++) {
            Rect r = parts.get(i);
            assertTrue(r.x() >= 0 && r.right() <= w && r.y() >= 0 && r.bottom() <= SiteHeader.H, at + ": inside the bar " + h.hits.get(i));
            for (int j = i + 1; j < parts.size(); j++) {
                Rect o = parts.get(j);
                boolean overlap = r.x() < o.right() && o.x() < r.right() && r.y() < o.bottom() && o.y() < r.bottom();
                assertFalse(overlap, at + ": " + h.hits.get(i).part() + " overlaps " + h.hits.get(j).part());
            }
        }
    }

    @Test
    void nothingOverlapsAtEveryWidthIncludingThePhoneBar() {
        for (String widest : new String[] {"Close", "Loading 100%"}) {
            for (boolean open : new boolean[] {false, true}) {
                for (int w = 360; w <= 2100; w += 10) assertClean(laid(w, 1, widest, open), w, w + " " + widest + " open=" + open);
            }
        }
    }

    @Test
    void theBootBarAt360CssPxKeepsEveryPart() {
        SiteHeader h = laid(360, 1, "Loading 100%", false);
        assertEquals(3, h.level);
        assertClean(h, 360, "360");
        assertNotNull(h.menuRect(-1), "the folded Menu");
        assertTrue(h.hits.stream().noneMatch(x -> x.part() == SiteHeader.Part.BACK || x.part() == SiteHeader.Part.FORWARD), "no arrows on a phone bar");
        assertEquals(h.search.w(), h.gear.w(), "the search is an icon");
        assertTrue(h.close.x() >= h.gear.right() && h.gear.x() >= h.search.right() && h.search.x() >= h.menuRect(-1).right(), "menu, search, gear, button in order");
        assertTrue(h.menuRect(-1).x() >= h.logo.right(), "the Menu clears the logo");
        assertEquals(360 - SiteHeader.GUTTER, h.close.right());
    }

    @Test
    void theBootBarAt854CssPxIsClean() {
        SiteHeader h = laid(854, 1, "Loading 100%", false);
        assertClean(h, 854, "854");
        assertTrue(h.level >= 1);
    }

    @Test
    void aWideBarKeepsAllSevenMenusInsideTheSitesWrap() {
        SiteHeader h = laid(1920, 1, "Close", false);
        assertEquals(0, h.level);
        assertClean(h, 1920, "1920");
        assertEquals(7, h.hits.stream().filter(x -> x.part() == SiteHeader.Part.MENU).count());
        int wrapLeft = (1920 - SiteHeader.WRAP) / 2 + SiteHeader.GUTTER;
        assertEquals(wrapLeft, h.logo.x(), "contents sit in the 1400 wrap");
        assertEquals(1920 - wrapLeft, h.close.right());
        assertEquals(SiteHeader.MENU_H, h.menuRect(0).h());
        h = laid(2560, 1, "Close", false);
        assertEquals((2560 - SiteHeader.WRAP) / 2 + SiteHeader.GUTTER, h.logo.x());
    }
}
