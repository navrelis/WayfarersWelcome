package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.ui.GuideView.Rect;
import org.junit.jupiter.api.Test;

class SiteHeaderTest {
    private static final List<String> SECTIONS = List.of("Guide", "Play together", "Story & quests", "World", "Guides", "Server", "Mods");

    /** The bundle's real sections (the website's six hubs). */
    private static final List<String> HUBS = List.of("Play together", "Story & quests", "World", "Guides", "Server", "Mods");

    private static SiteHeader laid(int w, float scale, String widest) {
        return laid(SECTIONS, w, scale, widest);
    }

    private static SiteHeader laid(List<String> sections, int w, float scale, String widest) {
        SiteHeader h = new SiteHeader(sections);
        SitePage.Fonts f = SitePage.Fonts.of(scale, w);
        h.layout(w, scale, f.nav(), f.body(), widest);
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
            for (int w = 360; w <= 2100; w += 10) assertClean(laid(w, 1, widest), w, w + " " + widest);
        }
    }

    @Test
    void theBootBarAt360CssPxKeepsEveryPart() {
        SiteHeader h = laid(360, 1, "Loading 100%");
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
        SiteHeader h = laid(854, 1, "Loading 100%");
        assertClean(h, 854, "854");
        assertTrue(h.level >= 1);
    }

    private static void assertFullMenuRow(SiteHeader h, int w, String at) {
        assertEquals(0, h.level, at + ": no folded Menu");
        assertEquals(h.sections.size(), h.hits.stream().filter(x -> x.part() == SiteHeader.Part.MENU && x.index() >= 0).count(), at);
        assertNull(h.menuRect(-1), at);
        assertClean(h, w, at);
    }

    @Test
    void theFullMenuRowFitsAt1920ByBootAndInGameAndAt1280InGame() {
        // the in-game guide has the site's six hubs plus its own "Guide" section: seven menus
        for (String widest : new String[] {"Loading 100%", "Close"}) assertFullMenuRow(laid(1920, 1, widest), 1920, "1920 " + widest);
        assertFullMenuRow(laid(1280, 1, "Close"), 1280, "1280 in game");
        assertFullMenuRow(laid(HUBS, 1280, 1, "Loading 100%"), 1280, "1280 boot, the site's six hubs");
    }

    @Test
    void theArrowsGoBeforeTheMenusFoldAndTheirHitsGoWithThem() {
        boolean seenNoArrows = false;
        for (int w = 2100; w >= 360; w -= 2) {
            SiteHeader h = laid(HUBS, w, 1, "Loading 100%");
            boolean arrows = h.hits.stream().anyMatch(x -> x.part() == SiteHeader.Part.BACK || x.part() == SiteHeader.Part.FORWARD);
            if (h.level == 0 && !arrows) {
                seenNoArrows = true;
                assertNull(h.menuRect(-1), w + ": menus stay full while the arrows are gone");
                assertNotEquals(SiteHeader.Part.BACK, h.hitAt(h.back.x() + 1, h.back.y() + 1).part(), w + ": no BACK hit");
                assertNotEquals(SiteHeader.Part.FORWARD, h.hitAt(h.forward.x() + 1, h.forward.y() + 1).part(), w + ": no FORWARD hit");
            }
            if (w >= 1280 && h.level == 0 && arrows) assertFalse(seenNoArrows, w + ": arrows never return once dropped at level 0 (above the 1280 compact breakpoint)");
        }
        assertTrue(seenNoArrows, "some width drops the arrows before folding");
    }

    @Test
    void aMenuItemIsALabelHitAndAChevronHitSideBySide() {
        SiteHeader h = laid(1920, 1, "Close");
        for (int i = 0; i < h.sections.size(); i++) {
            Rect item = h.menuRect(i);
            SiteHeader.Hit label = h.hitAt(item.x() + 3, item.y() + item.h() / 2.0), chevron = h.hitAt(item.right() - 3, item.y() + item.h() / 2.0);
            assertEquals(SiteHeader.Part.MENU_LABEL, label.part(), "the label: " + i);
            assertEquals(SiteHeader.Part.MENU, chevron.part(), "the chevron: " + i);
            assertEquals(i, label.index());
            assertEquals(i, chevron.index());
            assertEquals(SiteHeader.TRIGGER_W, chevron.rect().w());
            assertEquals(item.w(), label.rect().w() + chevron.rect().w(), "together the whole item");
        }
        SiteHeader folded = laid(360, 1, "Loading 100%");
        assertTrue(folded.hits.stream().noneMatch(x -> x.part() == SiteHeader.Part.MENU_LABEL), "the folded Menu has no landing page");
    }

    @Test
    void aWideBarKeepsAllSevenMenusInsideTheSitesWrap() {
        SiteHeader h = laid(1920, 1, "Close");
        assertEquals(0, h.level);
        assertClean(h, 1920, "1920");
        assertEquals(7, h.hits.stream().filter(x -> x.part() == SiteHeader.Part.MENU).count());
        int wrapLeft = (1920 - SiteHeader.WRAP) / 2 + SiteHeader.GUTTER;
        assertEquals(wrapLeft, h.logo.x(), "contents sit in the 1400 wrap");
        assertEquals(1920 - wrapLeft, h.close.right());
        assertEquals(SiteHeader.MENU_H, h.menuRect(0).h());
        h = laid(2560, 1, "Close");
        assertEquals((2560 - SiteHeader.WRAP) / 2 + SiteHeader.GUTTER, h.logo.x());
    }

    @Test
    void theBrandMarkIsTheNytheriaLogoNotTheModIcon() throws Exception {
        assertEquals("/assets/wayfarerswelcome/textures/brand_mark.png", Branding.DEFAULT_LOGO);
        byte[] mark, icon;
        try (InputStream in = SiteHeader.class.getResourceAsStream(Branding.DEFAULT_LOGO)) {
            assertNotNull(in, "brand_mark.png is in the resources");
            mark = in.readAllBytes();
        }
        try (InputStream in = SiteHeader.class.getResourceAsStream("/assets/wayfarerswelcome/icon.png")) {
            icon = in.readAllBytes();
        }
        assertFalse(Arrays.equals(mark, icon), "the header mark is not the mod icon");
        BufferedImage img = ImageIO.read(new java.io.ByteArrayInputStream(mark));
        assertEquals(img.getWidth(), img.getHeight(), "square");
        assertTrue(img.getWidth() >= SiteHeader.LOGO * 4, "only ever downscaled (area filter) up to 4 device px per CSS px");
    }

    @Test
    void theHeaderDrawsTheBrandMarkAtEveryFoldLevel() {
        Set<Integer> levels = new TreeSet<>();
        for (int fw = 360; fw <= 2560; fw += 40) {
            ImageBackend b = new ImageBackend(fw, 1080, 0);
            b.raster = false;
            SiteHeader h = laid(b.width, b.scale, "Close");
            SitePage.Fonts f = SitePage.Fonts.of(b.scale, b.width);
            h.draw(b, WikiTheme.site(), f.nav(), f.body(), f.label(), -1, -1, false, false, new SiteHeader.Action("Close", true, 1), -1, -1);
            levels.add(h.level);
            float[] at = b.lastBlit.get(Branding.DEFAULT_LOGO);
            assertNotNull(at, fw + ": the brand mark is drawn (level " + h.level + ")");
            assertArrayEquals(new float[] {h.logo.x(), h.logo.y(), SiteHeader.LOGO, SiteHeader.LOGO}, at, fw + ": at the logo");
            assertNull(b.lastBlit.get("/assets/wayfarerswelcome/icon.png"), fw + ": not the mod icon");
        }
        assertEquals(Set.of(0, 1, 2, 3), levels, "every fold level was drawn");
    }
}
