package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSearch;
import navrelis.wayfarerswelcome.ui.GuideView.Rect;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WikiPanelTest {
    private static final WikiIndex INDEX = WikiLayoutTest.INDEX;
    private static final WikiSearch SEARCH = WikiSearch.of(INDEX);
    private static final int BACKSPACE = 259, LEFT = 263, RIGHT = 262, ENTER = 257, ESCAPE = 256, DOWN = 264, UP = 265, END = 269, KEY_K = 75, CTRL = 2, ALT = 4;

    private final List<String> events = new ArrayList<>(), slugs = new ArrayList<>();
    private SiteHeader.Action action = new SiteHeader.Action("Close", true, -1);
    private WikiPanel panel;

    @AfterAll
    static void reset() {
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
    }

    @BeforeEach
    void setUp() {
        panel = new WikiPanel(INDEX, SEARCH, listener());
    }

    private WikiPanel.Listener listener() {
        return new WikiPanel.Listener() {
            @Override
            public void settings() {
                events.add("settings");
            }

            @Override
            public void opened(String slug, String title, String summary, boolean byHistory) {
                events.add((byHistory ? "history:" : "open:") + title);
                slugs.add(slug);
            }

            @Override
            public void external(String url) {
                events.add("web:" + url);
            }

            @Override
            public SiteHeader.Action action() {
                return action;
            }

            @Override
            public void close() {
                events.add("close");
            }
        };
    }

    /** Lays out like a 1280x720 window at content scale 1 (1280x720 CSS px), or at another size. */
    private void show() {
        show(1280, 720, 1);
    }

    private void show(int w, int h, float scale) {
        panel.prepare(w, h, scale, GuideView.MEASURE);
    }

    /** The middle of a menu item's chevron part (a click there opens the dropdown; the label opens the landing page). */
    private static double chevron(Rect r) {
        return r.right() - SiteHeader.TRIGGER_W / 2.0;
    }

    private static double cx(Rect r) {
        return r.x() + r.w() / 2.0;
    }

    private static double cy(Rect r) {
        return r.y() + r.h() / 2.0;
    }

    private void enter() {
        panel.open("guide-basics", null); // the fixture has no home page: its first page
    }

    @Test
    void openingAPageTellsTheGuideItsSlug() {
        enter();
        assertEquals("guide-basics", panel.slug());
        assertEquals(List.of("open:Guide Basics"), events);
        assertEquals(List.of("guide-basics"), slugs);
        panel.follow("wiki:callouts");
        assertEquals(List.of("guide-basics", "callouts"), slugs);
        assertTrue(panel.back());
        assertEquals(List.of("guide-basics", "callouts", "guide-basics"), slugs, "history reports the slug too");
    }

    @Test
    void linksNavigateAndHistoryRestoresTheScroll() {
        enter();
        show();
        assertTrue(panel.maxScroll() > 50);
        panel.scroll = 50;
        panel.follow("wiki:lists-and-tables");
        show();
        assertEquals("lists-and-tables", panel.slug());
        assertEquals(0, panel.scroll);
        assertTrue(panel.canBack());
        assertFalse(panel.canForward());
        assertTrue(panel.back());
        show();
        assertEquals("guide-basics", panel.slug());
        assertEquals(50, panel.scroll);
        assertTrue(panel.canForward());
        assertTrue(panel.forward());
        show();
        assertEquals("lists-and-tables", panel.slug());
        assertTrue(events.contains("history:Lists & Tables"));
        assertFalse(panel.forward());
    }

    @Test
    void anAnchorScrollsToItsHeading() {
        enter();
        panel.follow("wiki:callouts#the-lore-box");
        show();
        assertEquals("callouts", panel.slug());
        assertTrue(panel.scroll > 0, "scrolled to the heading, not left at the top");
        panel.follow("wiki:lists-and-tables#no-such-heading");
        show();
        assertEquals(0, panel.scroll, "an unknown anchor opens the top");
    }

    @Test
    void unknownPagesAreIgnoredAndAddressesGoToTheBrowser() {
        enter();
        events.clear();
        assertFalse(panel.open("no-such-page", null));
        panel.follow("wiki:no-such-page");
        panel.follow("not a link");
        assertEquals("guide-basics", panel.slug());
        assertEquals(List.of(), events);
        panel.follow("https://fabricmc.net");
        assertEquals(List.of("web:https://fabricmc.net"), events);
        events.clear();
        panel.follow("https://nytheria.pages.dev/callouts.html#the-lore-box"); // a site address of a bundled page
        assertEquals("callouts", panel.slug());
        assertEquals(List.of("open:Callouts"), events);
        events.clear();
        panel.follow("https://nytheria.pages.dev/not-bundled"); // the site's, but not in the bundle: the browser
        assertEquals(List.of("web:https://nytheria.pages.dev/not-bundled"), events);
    }

    @Test
    void headerAndColumnsFitAWideAndASmallWindow() {
        enter();
        for (int[] s : new int[][] {{1280, 720, 1}, {854, 480, 1}}) {
            show(s[0], s[1], s[2]);
            SiteHeader h = panel.header;
            String at = s[0] + "x" + s[1];
            List<Rect> parts = new ArrayList<>();
            for (SiteHeader.Hit hit : h.hits) parts.add(hit.rect());
            for (int i = 0; i < parts.size(); i++) {
                Rect r = parts.get(i);
                assertTrue(r.x() >= SiteHeader.GUTTER && r.right() <= s[0] - SiteHeader.GUTTER && r.y() >= 0 && r.bottom() <= SiteHeader.H, at + ": inside the bar " + r);
                for (int j = i + 1; j < parts.size(); j++) {
                    Rect o = parts.get(j);
                    boolean overlap = r.x() < o.right() && o.x() < r.right() && r.y() < o.bottom() && o.y() < r.bottom();
                    assertFalse(overlap, at + ": " + h.hits.get(i).part() + " overlaps " + h.hits.get(j).part());
                }
            }
            SitePage p = panel.page;
            int measure = GuideView.MEASURE;
            assertTrue(p.colW <= measure, at + ": the article keeps the guide's measure");
            assertTrue(p.colX >= SitePage.GUTTER && p.colX + p.colW <= s[0] - SitePage.GUTTER, at + ": the article is inside the window");
            if (p.rail) assertTrue(p.railX + SitePage.RAIL_W <= s[0] - SitePage.GUTTER, at + ": the rail is inside the window");
        }
        show(1280, 720, 1);
        assertEquals(0, panel.header.level, "1280 wide: every section menu");
        assertTrue(panel.page.rail, "and the rail (1280 and wider)");
        show(854, 480, 1);
        assertFalse(panel.page.rail, "854 wide: the site hides the TOC under 1280 px");
        show(600, 480, 1);
        assertFalse(panel.page.rail, "600 wide: no rail, the article takes the width");
    }

    @Test
    void aSectionMenuOpensClosesAndOpensAPage() {
        enter();
        show();
        Rect guides = panel.header.menuRect(0);
        assertNotNull(guides);
        assertTrue(panel.mouseClicked(chevron(guides), cy(guides), 0));
        assertEquals(0, panel.openMenu);
        SiteDropdown list = panel.dropdown();
        assertNotNull(list);
        assertTrue(list.box().y() >= SiteHeader.H, "under the header");
        assertEquals(List.of("guide-basics", "lists-and-tables"), list.rows().stream().map(SiteList.Row::slug).toList());
        assertTrue(panel.mouseClicked(chevron(guides), cy(guides), 0), "a second click closes it");
        assertNull(panel.dropdown());
        panel.mouseClicked(chevron(guides), cy(guides), 0);
        assertTrue(panel.keyPressed(ESCAPE, 0), "Escape closes it");
        assertNull(panel.dropdown());
        panel.mouseClicked(chevron(guides), cy(guides), 0);
        list = panel.dropdown();
        events.clear();
        SiteMenuPanel menu = assertInstanceOf(SiteMenuPanel.class, list, "a section menu is the full-width panel");
        assertEquals(new Rect(0, SiteHeader.H, 1280, menu.box.h()), menu.box);
        Rect second = menu.cells.get(1);
        assertNotEquals(menu.cells.get(0).x(), second.x(), "two pages: one per column");
        assertTrue(panel.mouseClicked(second.x() + 10, menu.box.y() + second.y() + 4, 0)); // the second row
        assertEquals("lists-and-tables", panel.slug());
        assertEquals(List.of("open:Lists & Tables"), events);
        assertNull(panel.dropdown(), "opening a page closes the menu");
        show();
        panel.mouseClicked(chevron(guides), cy(guides), 0);
        assertTrue(panel.mouseClicked(cx(guides), SiteHeader.H + 150, 0), "a click on the page only closes the menu");
        assertNull(panel.dropdown());
    }

    @Test
    void theFoldedMenuListsEverySection() {
        enter();
        show(480, 400, 1);
        assertTrue(panel.header.level >= 1, "a narrow bar folds its menus");
        Rect menu = panel.header.menuRect(-1);
        assertNotNull(menu);
        panel.mouseClicked(cx(menu), cy(menu), 0);
        List<String> titles = panel.dropdown().rows().stream().map(SiteList.Row::title).toList();
        assertEquals(List.of("GUIDES", "Guide Basics", "Lists & Tables", "STORY & QUESTS", "Callouts"), titles);
    }

    @Test
    void searchShowsResultsInTheModalAndOpensThem() {
        enter();
        show();
        assertNull(panel.modal(), "closed");
        assertTrue(panel.keyPressed(KEY_K, CTRL), "Ctrl+K: the search");
        assertTrue(panel.field.focused());
        for (char c : "lore".toCharArray()) assertTrue(panel.charTyped(c));
        assertEquals("lore", panel.field.text());
        assertNull(panel.dropdown(), "no dropdown under the pill");
        SiteSearchModal m = panel.modal();
        assertNotNull(m);
        assertEquals(SiteList.Kind.RESULT, m.rows().get(0).kind());
        assertEquals(new Rect(300, 72, 680, m.panel.h()), m.panel, "680 wide, centred, 10 % from the top");
        events.clear();
        assertTrue(panel.mouseClicked(m.panel.x() + 40, m.rowY(0) + 10, 0)); // the first result
        assertEquals("callouts", panel.slug());
        assertEquals(1, events.size());
        assertFalse(panel.field.focused());
        assertNull(panel.modal(), "the modal closes with the field");
    }

    @Test
    void resultsListTitleMatchesFirstThenPagesModsSectionsKeepingTheSearchOrder() {
        WikiIndex real = WikiPanel.bundle();
        WikiSearch search = WikiSearch.of(real);
        WikiPanel p = new WikiPanel(real, search, listener());
        p.open("waystones", null);
        p.prepare(1280, 720, 1, GuideView.MEASURE);
        p.keyPressed(KEY_K, CTRL);
        p.paste("way");
        List<SiteList.Row> rows = p.modal().rows();
        List<String> order = List.of("PAGE", "MOD", "SECTION");
        for (int i = 1; i < rows.size(); i++) {
            SiteList.Row a = rows.get(i - 1), b = rows.get(i);
            int ka = (WikiPanel.titleMatches(a.title(), "way") ? 0 : 3) + order.indexOf(a.label()), kb = (WikiPanel.titleMatches(b.title(), "way") ? 0 : 3) + order.indexOf(b.label());
            assertTrue(ka <= kb, "row " + i + " " + a.label() + " " + a.title() + " then " + b.label() + " " + b.title());
        }
        assertEquals("waystones", rows.get(0).slug());
        assertEquals("PAGE", rows.get(0).label(), "the Waystones guide is a page hit: its title matches");
        assertNull(rows.get(0).anchor());
        SiteList.Row section = rows.stream().filter(r -> r.label().equals("SECTION")).findFirst().orElseThrow();
        assertEquals(section.title() + "", section.sub().substring(section.sub().indexOf(" > ") + 3), "a section's sub line is page > heading");
        for (String label : order) assertTrue(rows.stream().anyMatch(r -> r.label().equals(label)), "the bundle has " + label + " hits for way");
        List<String> expected = new ArrayList<>();
        for (boolean title : new boolean[] {true, false}) {
            for (String label : order) {
                for (var r : search.search("way", WikiPanel.SEARCH_MAX)) {
                    String l = r.heading() != null ? "SECTION" : r.slug().startsWith("mods/") ? "MOD" : "PAGE";
                    if (l.equals(label) && WikiPanel.titleMatches(r.heading() != null ? r.heading() : r.title(), "way") == title) expected.add(r.slug() + "#" + r.anchor());
                }
            }
        }
        assertEquals(expected, rows.stream().map(r -> r.slug() + "#" + r.anchor()).toList(), "WikiSearch's order inside each group");
    }

    @Test
    void aTitleMatchIsAWordPrefixOfAnyQueryWord() {
        assertTrue(WikiPanel.titleMatches("Fresh Waystones Texture", "way"));
        assertTrue(WikiPanel.titleMatches("Wayfarer's Journal", "JOUR way"));
        assertTrue(WikiPanel.titleMatches("The three-way rule", "way"), "a hyphen splits words");
        assertFalse(WikiPanel.titleMatches("Stellar View", "way"));
        assertFalse(WikiPanel.titleMatches("Subway", "way"), "inside a word is not a title match");
        assertFalse(WikiPanel.titleMatches("Tips", ""));
    }

    @Test
    void ctrlKTogglesAndTheDimAndTheEscChipClose() {
        enter();
        show();
        panel.keyPressed(KEY_K, CTRL);
        assertNotNull(panel.modal());
        panel.keyPressed(KEY_K, CTRL);
        assertNull(panel.modal(), "Ctrl+K again closes it");
        panel.keyPressed(KEY_K, CTRL);
        panel.paste("lore");
        assertTrue(panel.mouseClicked(5, 700, 0), "a click on the dim");
        assertNull(panel.modal());
        assertEquals("", panel.field.text());
        assertEquals("guide-basics", panel.slug(), "it only closed");
        panel.keyPressed(KEY_K, CTRL);
        SiteSearchModal m = panel.modal();
        assertTrue(panel.mouseClicked(m.panel.x() + 100, m.panel.y() + 3, 0), "the panel's own padding");
        assertNotNull(panel.modal(), "a click on the panel keeps it open");
        assertTrue(panel.mouseClicked(m.esc.x() + 2, m.esc.y() + 2, 0));
        assertNull(panel.modal(), "the Esc chip");
    }

    @Test
    void arrowKeysSelectAndEnterOpensTheSelectedRow() {
        enter();
        show();
        panel.keyPressed(KEY_K, CTRL);
        panel.paste("a");
        SiteSearchModal m = panel.modal();
        assertTrue(m.count() >= 2, "the fixture has several pages with an a");
        String second = m.rows().get(1).slug();
        assertTrue(panel.keyPressed(DOWN, 0));
        assertEquals(1, panel.modal().selected());
        assertTrue(panel.keyPressed(UP, 0));
        assertTrue(panel.keyPressed(UP, 0));
        assertEquals(m.count() - 1, panel.modal().selected(), "wraps to the last");
        assertTrue(panel.keyPressed(DOWN, 0));
        assertTrue(panel.keyPressed(DOWN, 0));
        assertEquals(1, panel.modal().selected());
        assertTrue(panel.keyPressed(ENTER, 0));
        assertEquals(second, panel.slug());
        assertNull(panel.modal());
    }

    @Test
    void searchPillClickOpensTheModalAndTheBadgesShow() {
        enter();
        show();
        Rect pill = panel.header.search;
        panel.mouseClicked(cx(pill), cy(pill), 0);
        assertTrue(panel.field.focused());
        panel.paste("test mod");
        SiteList.Row first = panel.modal().rows().get(0);
        assertEquals("mods/test-mod", first.slug());
        assertEquals("MOD", first.label());
        panel.field.setText("lore");
        assertEquals("PAGE", panel.modal().rows().get(0).label());
        assertTrue(panel.keyPressed(ESCAPE, 0)); // closes at once
        assertNull(panel.modal());
        assertEquals("", panel.field.text(), "and forgets the query");
        assertFalse(panel.keyPressed(ESCAPE, 0), "then Escape is the guide's again");
    }

    @Test
    void enterInTheFieldOpensTheFirstResult() {
        enter();
        panel.field.setFocused(true);
        panel.paste("lore");
        assertTrue(panel.keyPressed(ENTER, 0));
        assertEquals("callouts", panel.slug());
        assertEquals("", panel.field.text(), "the query is empty again on the new page");
        assertFalse(panel.field.focused());
    }

    @Test
    void aClickedResultClearsTheField() {
        enter();
        show();
        panel.field.setFocused(true);
        panel.paste("lore");
        SiteSearchModal m = panel.modal();
        assertTrue(panel.mouseClicked(m.panel.x() + 40, m.rowY(0) + 10, 0));
        assertEquals("callouts", panel.slug());
        assertEquals("", panel.field.text());
        assertFalse(panel.field.focused());
    }

    @Test
    void aModPageUnderlinesTheModsMenu() {
        WikiIndex real = WikiPanel.bundle();
        WikiPanel p = new WikiPanel(real, WikiSearch.of(real), listener());
        assertTrue(p.open("mods/waystones", null));
        p.prepare(1280, 720, 1, GuideView.MEASURE);
        int mods = -1;
        for (int i = 0; i < real.sections().size(); i++) if (real.sections().get(i).name().equals("Mods")) mods = i;
        assertTrue(mods >= 0);
        assertEquals(mods, p.activeSection());
        assertTrue(p.open("waystones", null));
        assertNotEquals(mods, p.activeSection(), "a guide is not under Mods");
    }

    @Test
    void nothingFoundShowsAnInfoRow() {
        enter();
        show();
        panel.field.setFocused(true);
        panel.paste("zzzzqqq");
        SiteSearchModal m = panel.modal();
        assertEquals(SiteList.Kind.INFO, m.rows().get(0).kind());
        assertTrue(m.rows().get(0).title().contains("zzzzqqq"));
        events.clear();
        assertTrue(panel.mouseClicked(m.panel.x() + 40, m.list.y() + 10, 0));
        assertEquals(List.of(), events, "the info row is not a link");
        assertTrue(panel.keyPressed(ENTER, 0), "Enter has nothing to open");
        assertTrue(panel.field.focused());
    }

    @Test
    void theOnThisPageEntryFollowsTheScroll() {
        enter();
        show();
        SitePage p = panel.page;
        List<WikiLayout.Heading> headings = p.layout.headings();
        assertTrue(headings.size() >= 2);
        assertNull(p.activeHeading(0), "above the first heading");
        WikiLayout.Heading second = headings.get(1);
        int at = p.anchorScroll(second.id());
        assertEquals(second, p.activeHeading(at));
        assertEquals(headings.get(0), p.activeHeading(p.anchorScroll(headings.get(0).id())));
        // a click on an entry of the rail scrolls to its heading
        int ry = p.railScreenY(SiteHeader.H, panel.scroll);
        SitePage.Hit hit = null;
        for (int y = ry; y < ry + 200 && hit == null; y++) {
            SitePage.Hit h = p.hitAt(p.railX + 20, y, SiteHeader.H, panel.scroll);
            if (h != null && h.kind() == SitePage.Kind.ANCHOR && h.anchor().equals(second.id())) hit = h;
        }
        assertNotNull(hit, "the rail lists the second heading");
        for (int y = ry; y < ry + 200; y++) {
            SitePage.Hit h = p.hitAt(p.railX + 20, y, SiteHeader.H, panel.scroll);
            if (h != null && second.id().equals(h.anchor())) {
                panel.mouseClicked(p.railX + 20, y, 0);
                break;
            }
        }
        assertEquals(Math.min(at, panel.maxScroll()), panel.scroll);
        assertEquals("guide-basics", panel.slug(), "same page, no history entry");
        assertFalse(panel.canBack());
    }

    @Test
    void theSectionBarGoesToThePreviousAndNextPage() {
        enter();
        show();
        SitePage p = panel.page;
        assertNull(p.prev);
        assertEquals("lists-and-tables", p.next);
        assertEquals("1 of 2 pages in Guides", p.count());
        assertTrue(p.barY > 0, "under the hero");
        Rect next = null;
        for (int x = 0; x < 640 && next == null; x++) {
            SitePage.Hit h = p.hitAt(x, SiteHeader.H + p.barY + SitePage.BAR_H / 2.0, SiteHeader.H, 0);
            if (h != null && h.kind() == SitePage.Kind.NEXT) next = h.rect();
        }
        assertNotNull(next);
        panel.mouseClicked(cx(next), SiteHeader.H + cy(next), 0);
        assertEquals("lists-and-tables", panel.slug());
        show();
        assertEquals("guide-basics", panel.page.prev);
        assertNull(panel.page.next);
        // the section bar's title opens the section's page list under the bar
        Rect menu = panel.page.sectionMenuRect();
        panel.mouseClicked(cx(menu), SiteHeader.H + cy(menu), 0);
        assertTrue(panel.sectionMenu);
        SiteDropdown list = panel.dropdown();
        assertEquals(List.of("guide-basics", "lists-and-tables"), list.rows().stream().map(SiteList.Row::slug).toList());
        assertTrue(list.box().y() >= SiteHeader.H + menu.bottom());
    }

    @Test
    void aModPageHasItsHeaderAndDetails() {
        assertTrue(panel.open("mods/test-mod", null));
        assertEquals(List.of("open:Test Mod"), events);
        show();
        SitePage p = panel.page;
        assertNotNull(p.mod);
        assertEquals(0, p.heroH, "no hero band");
        assertEquals(-1, p.barY, "no section bar");
        assertEquals("Client", SitePage.runsOn(p.mod.environment()));
        assertTrue(p.articleTop > SitePage.ICON_BOX, "the article starts under the icon and title");
    }

    @Test
    void theDetailsCardShowsTheModVersion() {
        WikiIndex real = WikiPanel.bundle();
        assertEquals("21.1.46", real.mod("waystones").version());
        SitePage p = new SitePage(real, "mods/waystones", real.document("mods/waystones"));
        p.arrange(1280, 720, 1, SitePage.Fonts.of(1, 1280), GuideView.MEASURE);
        assertTrue(p.details.facts.stream().anyMatch(f -> f.label().equals("VERSION") && f.lines().equals(List.of("21.1.46"))), "VERSION in the card: " + p.details.facts);
    }

    @Test
    void aNarrowBarOpensTheSameModalFromItsIcon() {
        enter();
        show(480, 400, 1);
        assertEquals(2, panel.header.level, "480 wide: the search is an icon");
        Rect icon = panel.header.search;
        assertEquals(SiteHeader.ICON, icon.w());
        assertTrue(panel.mouseClicked(cx(icon), cy(icon), 0));
        assertTrue(panel.field.focused(), "the icon opens the modal");
        show(480, 400, 1);
        for (char c : "lore".toCharArray()) panel.charTyped(c);
        SiteSearchModal m = panel.modal();
        assertTrue(m.compact);
        assertEquals(new Rect(8, 12, 464, m.panel.h()), m.panel, "8 px gutters, 12 from the top");
        assertTrue(m.panel.bottom() <= 400 - 12);
        assertTrue(panel.keyPressed(ESCAPE, 0));
        assertFalse(panel.field.focused());
    }

    @Test
    void historyKeysAndMouseButtons() {
        enter();
        show();
        panel.follow("wiki:callouts");
        assertTrue(panel.keyPressed(BACKSPACE, 0), "Backspace goes back when not typing");
        assertEquals("guide-basics", panel.slug());
        assertTrue(panel.keyPressed(RIGHT, ALT));
        assertEquals("callouts", panel.slug());
        assertTrue(panel.keyPressed(LEFT, ALT));
        assertEquals("guide-basics", panel.slug());
        assertTrue(panel.mouseClicked(300, 200, 4), "the mouse's forward button");
        assertEquals("callouts", panel.slug());
        assertTrue(panel.mouseClicked(300, 200, 3), "and its back button");
        assertEquals("guide-basics", panel.slug());
        panel.field.setFocused(true);
        panel.paste("ab");
        assertTrue(panel.keyPressed(BACKSPACE, 0));
        assertEquals("a", panel.field.text());
        assertEquals("guide-basics", panel.slug(), "Backspace edits the field while typing");
        int before = panel.scroll;
        assertTrue(panel.keyPressed(265, 0), "up belongs to the open search");
        assertEquals(before, panel.scroll, "and does not scroll the page");
    }

    @Test
    void scrollKeysWheelAndThumb() {
        enter();
        show();
        assertTrue(panel.maxScroll() > 0);
        panel.keyPressed(DOWN, 0);
        assertTrue(panel.scroll > 0);
        panel.keyPressed(END, 0);
        assertEquals(panel.maxScroll(), panel.scroll);
        panel.mouseScrolled(300, 200, 1000);
        assertEquals(0, panel.scroll, "the wheel scrolls the page");
        Rect track = panel.scrollTrack();
        assertTrue(panel.mouseClicked(cx(track), track.bottom() - 1, 0), "a press on the track grabs the thumb");
        assertEquals(panel.maxScroll(), panel.scroll);
        assertTrue(panel.mouseDragged(track.y()));
        assertEquals(0, panel.scroll);
        assertTrue(panel.mouseReleased());
        assertFalse(panel.mouseDragged(track.bottom()), "released");
    }

    @Test
    void theWheelScrollsAnOpenDropdownFirst() {
        enter();
        show(480, 180, 1);
        Rect menu = panel.header.menuRect(-1);
        panel.mouseClicked(cx(menu), cy(menu), 0);
        SiteDropdown list = panel.dropdown();
        assertTrue(list.maxScroll() > 0, "the folded menu is taller than this window");
        assertTrue(panel.mouseScrolled(list.box().x() + 5, list.box().y() + 5, -2));
        assertTrue(list.scroll() > 0, "the dropdown scrolled");
        assertEquals(0, panel.scroll, "the page did not");
    }

    @Test
    void theHeaderButtons() {
        enter();
        show();
        events.clear();
        Rect gear = panel.header.gear;
        panel.mouseClicked(cx(gear), cy(gear), 0);
        Rect close = panel.header.close;
        panel.mouseClicked(cx(close), cy(close), 0);
        assertEquals(List.of("settings", "close"), events);
        action = new SiteHeader.Action("Loading 40%", false, 0.4f);
        events.clear();
        panel.mouseClicked(cx(close), cy(close), 0);
        assertEquals(List.of(), events, "a disabled ember button does nothing");
        panel.follow("wiki:callouts");
        Rect logo = panel.header.logo;
        panel.mouseClicked(cx(logo), cy(logo), 0);
        assertEquals("guide-basics", panel.slug(), "the logo: home (here the first page)");
    }

    @Test
    void theBandShiftsThePageTopAndItsHitTests() {
        enter();
        show();
        int h0 = panel.viewH(), track0 = panel.scrollTrack().y();
        assertEquals(720 - SiteHeader.H, h0);
        panel.setBand(20);
        show();
        assertEquals(h0 - 20, panel.viewH(), "the page is shorter by the band");
        assertEquals(track0 + 20, panel.scrollTrack().y());
        assertEquals(panel.viewH() - 4, panel.scrollTrack().h());
        SitePage p = panel.page;
        int top = SiteHeader.H + 20;
        Rect next = null;
        for (int x = 0; x < 1280 && next == null; x++) {
            SitePage.Hit h = p.hitAt(x, top + p.barY + SitePage.BAR_H / 2.0, top, 0);
            if (h != null && h.kind() == SitePage.Kind.NEXT) next = h.rect();
        }
        assertNotNull(next);
        assertTrue(panel.mouseClicked(cx(next), top + cy(next), 0), "the click under the band lands on the page");
        assertEquals("lists-and-tables", panel.slug());
        panel.setBand(0);
        show();
        assertEquals(track0, panel.scrollTrack().y());
        assertEquals(h0, panel.viewH());
    }

    @Test
    void clicksInTheBandAreNotTheWikis() {
        enter();
        panel.setBand(18);
        show();
        events.clear();
        for (int y : new int[] {SiteHeader.H, SiteHeader.H + 9, SiteHeader.H + 17}) {
            for (double x : new double[] {10, 320, 630}) assertFalse(panel.mouseClicked(x, y, 0), "in the band at " + x + "," + y);
        }
        assertEquals(List.of(), events);
        assertEquals("guide-basics", panel.slug());
        assertTrue(panel.mouseClicked(320, SiteHeader.H + 18, 0), "the first row under the band is the page's");
        assertTrue(panel.mouseClicked(320, SiteHeader.H - 1, 0), "the header is the wiki's");
        panel.field.setFocused(true);
        assertTrue(panel.mouseClicked(320, SiteHeader.H + 5, 0));
        assertFalse(panel.field.focused(), "the dim covers the band: a click there closes the search");
    }

    @Test
    void theGearIsKeptAtEveryHeaderLevel() {
        enter();
        boolean[] seen = new boolean[3];
        for (int w = 1280; w >= 480; w -= 16) {
            show(w, 480, 1);
            SiteHeader h = panel.header;
            seen[h.level] = true;
            Rect gear = h.gear, close = h.close;
            String at = "width " + w + " level " + h.level;
            assertEquals(SiteHeader.BUTTON_H, gear.w(), at);
            assertEquals(SiteHeader.BUTTON_H, gear.h(), at);
            assertEquals(close.x() - 6, gear.right(), at + ": left of the ember button");
            assertTrue(gear.x() >= h.search.right(), at + ": right of the search");
            assertTrue(h.hits.stream().anyMatch(x -> x.part() == SiteHeader.Part.SETTINGS && x.rect() == gear), at);
            events.clear();
            panel.mouseClicked(cx(gear), cy(gear), 0);
            assertEquals(List.of("settings"), events, at);
        }
        assertTrue(seen[0] && seen[1] && seen[2], "the widths covered all three levels");
        show(480, 480, 1);
        panel.field.setFocused(true);
        show(480, 480, 1);
        assertEquals(SiteHeader.BUTTON_H, panel.header.gear.w(), "the gear stays");
        panel.keyPressed(ESCAPE, 0);
        events.clear();
        panel.mouseClicked(cx(panel.header.gear), cy(panel.header.gear), 0);
        assertEquals(List.of("settings"), events);
    }

    @Test
    void theGearIconHasEightTeethARingAndAHole() {
        float s = 4, body = 3.3f * s, tip = 4.6f * s, hole = 1.6f * s, tooth = 0.95f * s;
        assertFalse(SiteHeader.gearPixel(0.5f, 0.5f, body, tip, hole, tooth), "the hole");
        assertTrue(SiteHeader.gearPixel(2.5f * s, 0.5f, body, tip, hole, tooth), "the ring");
        int teeth = 0;
        boolean was = false;
        float r = (body + tip) / 2;
        for (int i = 0; i < 360 * 4; i++) {
            double a = Math.toRadians(22.5 + i / 4.0); // starts in a gap
            boolean on = SiteHeader.gearPixel((float) (r * Math.cos(a)), (float) (r * Math.sin(a)), body, tip, hole, tooth);
            if (on && !was) teeth++;
            was = on;
        }
        assertEquals(8, teeth);
        assertFalse(SiteHeader.gearPixel(tip + 1, 0, body, tip, hole, tooth), "nothing beyond the teeth");
    }

    @Test
    void bubbleTextCutsAtASentenceOrAWord() {
        assertEquals("Short.", WikiPanel.bubbleText("Short.", 50));
        assertEquals("One two three. Four five.", WikiPanel.bubbleText("One two three. Four five. Six seven eight nine ten.", 30));
        assertEquals("Alpha beta...", WikiPanel.bubbleText("Alpha beta gamma delta epsilon", 17));
        assertEquals("Who can edit or break a waystone...", WikiPanel.bubbleText("Who can edit or break a waystone, and where wild ones generate", 38), "no comma before the dots");
        assertEquals("Alpha beta...", WikiPanel.bubbleText("Alpha beta; - : gamma delta", 19), "a run of separators goes");
        assertEquals("", WikiPanel.bubbleText(null, 10));
    }
}
