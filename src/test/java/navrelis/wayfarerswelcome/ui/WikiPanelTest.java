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
    private static final int BACKSPACE = 259, LEFT = 263, RIGHT = 262, ENTER = 257, ALT = 4;
    private static final Rect NAV = new Rect(20, 20, 90, 150), TEXT = new Rect(120, 21, 230, 60);

    private final List<String> events = new ArrayList<>();
    private WikiPanel panel;

    @AfterAll
    static void reset() {
        GuiScale.setPreferred(0);
    }

    @BeforeEach
    void setUp() {
        panel = new WikiPanel(INDEX, SEARCH, new WikiPanel.Listener() {
            @Override
            public void toGuide() {
                events.add("guide");
            }

            @Override
            public void opened(String title, String summary, boolean byHistory) {
                events.add((byHistory ? "history:" : "open:") + title);
            }

            @Override
            public void external(String url) {
                events.add("web:" + url);
            }
        });
        panel.place(NAV, TEXT);
    }

    private void show() {
        panel.prepare(3);
    }

    @Test
    void browseRowsListSectionsAndTheirPages() {
        List<WikiPanel.Row> rows = WikiPanel.browseRows(INDEX);
        assertEquals(List.of("Guides", "Guide Basics", "Lists & Tables", "Story & quests", "Callouts"), rows.stream().map(WikiPanel.Row::title).toList());
        assertEquals(WikiPanel.Kind.HEADER, rows.get(0).kind());
        assertEquals("guide-basics", rows.get(1).slug());
    }

    @Test
    void realBundleBrowseRowsHaveHomeAndAllMods() {
        WikiIndex real = WikiPanel.bundle();
        List<WikiPanel.Row> rows = WikiPanel.browseRows(real);
        assertEquals("index", rows.get(0).slug());
        assertEquals(427, rows.stream().filter(r -> r.kind() == WikiPanel.Kind.MOD).count());
        int mods = rows.indexOf(rows.stream().filter(r -> r.slug().equals("mods")).findFirst().orElseThrow());
        assertEquals("Mods", rows.get(mods - 1).title(), "the Mods section header sits right above the mod list page");
        assertEquals(WikiPanel.Kind.HEADER, rows.stream().filter(r -> r.kind() == WikiPanel.Kind.MOD).findFirst().map(r -> rows.get(rows.indexOf(r) - 1).kind()).orElseThrow(),
                "a letter header above the first mod");
    }

    @Test
    void enterOpensTheFirstPageWhenThereIsNoHome() {
        panel.enter();
        assertEquals("guide-basics", panel.slug());
        assertEquals(List.of("open:Guide Basics"), events);
        events.clear();
        panel.enter(); // coming back from the guide: the same page
        assertEquals("guide-basics", panel.slug());
        assertEquals(List.of("open:Guide Basics"), events);
    }

    @Test
    void linksNavigateAndHistoryRestoresTheScroll() {
        panel.enter();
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
        panel.enter();
        panel.follow("wiki:callouts#the-lore-box");
        show();
        assertEquals("callouts", panel.slug());
        assertTrue(panel.scroll > 0, "scrolled to the heading, not left at the top");
        panel.follow("wiki:callouts#no-such-heading");
        show();
        assertEquals(0, panel.scroll, "an unknown anchor opens the top");
    }

    @Test
    void unknownPagesAreIgnoredAndAddressesGoToTheBrowser() {
        panel.enter();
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
    void modPagesOpenWithTheirName() {
        assertTrue(panel.open("mods/test-mod", null));
        assertEquals(List.of("open:Test Mod"), events);
    }

    @Test
    void clicksInTheColumn() {
        panel.enter();
        show();
        events.clear();
        assertTrue(panel.mouseClicked(NAV.x() + 5, NAV.y() + 5, 0)); // "< Guide"
        assertEquals(List.of("guide"), events);
        // rows start below the button, the field and a gap: header "Guides", then Guide Basics, Lists & Tables
        int listTop = NAV.y() + WikiPanel.BUTTON_H + WikiPanel.GAP + WikiPanel.BUTTON_H + WikiPanel.GAP + 2;
        events.clear();
        assertTrue(panel.mouseClicked(NAV.x() + 10, listTop + WikiPanel.HEADER_H + WikiPanel.PITCH + 4, 0));
        assertEquals("lists-and-tables", panel.slug());
        assertTrue(panel.mouseClicked(NAV.x() + 10, listTop + 2, 0), "a header does nothing but is in the column");
        assertEquals("lists-and-tables", panel.slug());
        assertFalse(panel.mouseClicked(TEXT.x() + 5, TEXT.y() + 5, 0), "the page area is the guide's");
        assertFalse(panel.mouseClicked(NAV.x() + 5, NAV.y() + 5, 1), "only the left button");
    }

    @Test
    void searchShowsResultsAndOpensThemAtTheirAnchor() {
        panel.enter();
        show();
        panel.drawNav(new ImageBackend(1280, 720, 0), Assets.get().font, Assets.get().body(3), -1, -1, 0); // the field learns its box when it is drawn
        panel.mouseClicked(NAV.x() + 5, NAV.y() + WikiPanel.BUTTON_H + WikiPanel.GAP + 5, 0); // focus the field
        assertTrue(panel.field.focused());
        for (char c : "lore".toCharArray()) assertTrue(panel.charTyped(c));
        assertEquals("lore", panel.field.text());
        events.clear();
        int listTop = NAV.y() + 2 * (WikiPanel.BUTTON_H + WikiPanel.GAP) + 2;
        assertTrue(panel.mouseClicked(NAV.x() + 10, listTop + 4, 0)); // the first result
        assertEquals("callouts", panel.slug());
        assertEquals(1, events.size());
        show();
        assertTrue(panel.scroll >= 0);
    }

    @Test
    void enterInTheFieldOpensTheFirstResult() {
        panel.enter();
        panel.field.setFocused(true);
        panel.paste("lore");
        assertTrue(panel.keyPressed(ENTER, 0));
        assertEquals("callouts", panel.slug());
    }

    @Test
    void nothingFoundShowsAnInfoRow() {
        panel.enter();
        show();
        panel.field.setFocused(true);
        panel.paste("zzzzqqq");
        int listTop = NAV.y() + 2 * (WikiPanel.BUTTON_H + WikiPanel.GAP) + 2;
        events.clear();
        assertTrue(panel.mouseClicked(NAV.x() + 10, listTop + 4, 0));
        assertEquals(List.of(), events, "the info row is not a link");
    }

    @Test
    void backspaceAltArrowsAndTypingKeys() {
        panel.enter();
        panel.follow("wiki:callouts");
        assertTrue(panel.keyPressed(BACKSPACE, 0), "Backspace goes back when not typing");
        assertEquals("guide-basics", panel.slug());
        assertTrue(panel.keyPressed(RIGHT, ALT));
        assertEquals("callouts", panel.slug());
        assertTrue(panel.keyPressed(LEFT, ALT));
        assertEquals("guide-basics", panel.slug());
        panel.field.setFocused(true);
        panel.paste("ab");
        assertTrue(panel.keyPressed(BACKSPACE, 0));
        assertEquals("a", panel.field.text());
        assertEquals("guide-basics", panel.slug(), "Backspace edits the field while typing");
        assertFalse(panel.keyPressed(265, 0), "up is left to the page");
    }

    @Test
    void escapeClearsThenLeavesTheField() {
        panel.enter();
        panel.field.setFocused(true);
        panel.paste("ab");
        assertTrue(panel.keyPressed(256, 0));
        assertEquals("", panel.field.text());
        assertTrue(panel.field.focused());
        assertTrue(panel.keyPressed(256, 0));
        assertFalse(panel.field.focused());
        assertFalse(panel.keyPressed(256, 0), "then Escape is the guide's again");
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
