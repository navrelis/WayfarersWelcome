package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The wiki mode of the in-game guide, driven through mouse, wheel and keys on the real bundle. */
class GuideViewWikiTest {
    private static final int ENTER = 257, ESCAPE = 256, LEFT = 263, ALT = 4;

    @TempDir
    Path dir;

    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
    }

    private Content content;
    private GuideView v;
    private ImageBackend b;

    private void open() {
        Path config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        content = Content.load(config);
        v = new GuideView(GuideView.Mode.INGAME, content);
        b = new ImageBackend(1280, 720, 0);
        frames(1);
    }

    private void frames(int n) {
        b.raster = false;
        for (int i = 0; i < n; i++) v.render(b, -1, -1, 0.1f);
        b.raster = true;
    }

    private static double cx(GuideView.Rect r) {
        return r.x() + r.w() / 2.0;
    }

    private void clickWikiTab() {
        v.mouseScrolled(v.tabs.x() + 2, v.tabs.y() + 2, -100); // the last tab into view
        int i = content.pages().size();
        assertTrue(v.mouseClicked(v.tabs.x() + 10, v.tabs.y() + i * 18 - v.tabScroll + 8, 0));
        frames(2);
    }

    private void clickGuideButton() {
        assertTrue(v.mouseClicked(cx(v.tabs), v.tabs.y() + WikiPanel.BUTTON_H / 2.0, 0));
        frames(2);
    }

    @Test
    void theWikiTabOpensWikiMode() {
        open();
        assertNull(v.wiki, "laying out the guide with a Wiki tab does not parse the wiki index");
        assertFalse(v.wikiOpen);
        clickWikiTab();
        assertTrue(v.wikiOpen);
        assertEquals(WikiPanel.HOME, v.wiki.slug());
    }

    @Test
    void theLinksPageWikiLinkOpensTheWikiHome() {
        open();
        int links = content.indexOf("links");
        assertTrue(links >= 0);
        v.tabScroll = 0;
        v.mouseScrolled(v.tabs.x() + 2, v.tabs.y() + 2, -links);
        v.mouseClicked(v.tabs.x() + 10, v.tabs.y() + links * 18 - v.tabScroll + 8, 0);
        frames(2);
        assertFalse(v.wikiOpen);
        List<String> browser = new ArrayList<>();
        v.setLinkOpener(browser::add);
        for (int y = v.text.y(); y < v.text.bottom() && !v.wikiOpen; y += 3) {
            for (int x = v.text.x(); x < v.text.right() && !v.wikiOpen; x += 4) v.mouseClicked(x, y, 0);
        }
        assertTrue(v.wikiOpen, "a link on the Links page opens the wiki; the other links went to the browser: " + browser);
        assertEquals(WikiPanel.HOME, v.wiki.slug());
    }

    @Test
    void previousAndNextAreBackAndForwardInWikiMode() {
        open();
        v.openWiki(null);
        frames(2);
        assertFalse(v.wiki.canBack());
        assertFalse(v.wiki.canForward());
        v.mouseClicked(cx(v.prev), v.prev.y() + 1, 0); // disabled: nothing happens
        v.mouseClicked(cx(v.next), v.next.y() + 1, 0);
        assertEquals(WikiPanel.HOME, v.wiki.slug());
        assertEquals(0, v.pageIndex(), "the guide page did not turn either"); // the page it started on

        assertTrue(v.openWiki(new WikiLinks.Target("waystones", "")));
        frames(2);
        assertEquals("waystones", v.wiki.slug());
        assertTrue(v.wiki.canBack());
        assertFalse(v.wiki.canForward());
        v.mouseClicked(cx(v.prev), v.prev.y() + 1, 0);
        assertEquals(WikiPanel.HOME, v.wiki.slug());
        assertTrue(v.wiki.canForward());
        assertFalse(v.wiki.canBack());
        v.mouseClicked(cx(v.next), v.next.y() + 1, 0);
        assertEquals("waystones", v.wiki.slug());

        v.keyPressed(LEFT, ALT); // Alt+Left, like a browser
        assertEquals(WikiPanel.HOME, v.wiki.slug());
        assertEquals(0, v.pageIndex());
    }

    @Test
    void escapeInTheSearchFieldClearsAndUnfocusesWithoutClosingTheScreen() {
        open();
        v.openWiki(null);
        frames(2);
        v.mouseClicked(cx(v.tabs), v.tabs.y() + WikiPanel.BUTTON_H + WikiPanel.GAP + WikiPanel.BUTTON_H / 2.0, 0);
        assertTrue(v.wiki.field.focused());
        for (char c : "way".toCharArray()) v.charTyped(c);
        assertEquals("way", v.wiki.field.text());

        assertTrue(v.keyPressed(ESCAPE, 0)); // first: clears the text
        assertFalse(v.wantsToClose());
        assertEquals("", v.wiki.field.text());
        assertTrue(v.wiki.field.focused());
        assertTrue(v.keyPressed(ESCAPE, 0)); // second: leaves the field
        assertFalse(v.wiki.field.focused());
        assertFalse(v.wantsToClose(), "the field took the Escape keys");

        assertTrue(v.keyPressed(ESCAPE, 0));
        assertTrue(v.wantsToClose(), "with nothing to unfocus, Escape closes the in-game screen as before");
    }

    @Test
    void theGuideButtonReturnsToThePageThatWasOpen() {
        open();
        int links = content.indexOf("links");
        v.tabScroll = 0;
        v.mouseScrolled(v.tabs.x() + 2, v.tabs.y() + 2, -links);
        v.mouseClicked(v.tabs.x() + 10, v.tabs.y() + links * 18 - v.tabScroll + 8, 0);
        frames(2);
        assertEquals(links, v.pageIndex());
        clickWikiTab();
        assertTrue(v.wikiOpen);
        clickGuideButton();
        assertFalse(v.wikiOpen);
        assertEquals(links, v.pageIndex());
        clickWikiTab(); // and the wiki is where it was left
        assertEquals(WikiPanel.HOME, v.wiki.slug());
    }

    @Test
    void theWheelScrollsTheColumnOverTheColumnAndThePageOverThePage() {
        open();
        assertTrue(v.openWiki(new WikiLinks.Target("dimension-overworld", "")));
        frames(3);
        assertNotNull(v.wiki);
        double colX = cx(v.tabs), colY = v.tabs.y() + 80;
        double pageX = v.text.right() - 20, pageY = v.text.y() + 40;

        assertTrue(v.mouseScrolled(colX, colY, -2));
        assertTrue(v.wiki.navScroll > 0, "the column scrolled");
        assertEquals(0, v.wiki.scroll, "the page did not");

        int column = v.wiki.navScroll;
        assertTrue(v.mouseScrolled(pageX, pageY, -2));
        assertEquals(column, v.wiki.navScroll, "the column did not");
        assertTrue(v.wiki.scroll > 0, "the page scrolled");
        assertEquals(v.wiki.scroll, v.getScroll());
        assertEquals(0, v.scroll, "the guide's own page is untouched");
    }

    /** Every page and mod of the real bundle: the summary in the bubble fits it (whole sentences or a word and "...") and is not empty. */
    @Test
    void everyWikiSummaryFitsTheBubble() {
        navrelis.wayfarerswelcome.content.wiki.WikiIndex index = WikiPanel.bundle();
        List<String> slugs = new ArrayList<>();
        for (var page : index.pages()) slugs.add(page.slug());
        for (var mod : index.mods()) slugs.add("mods/" + mod.slug());
        assertTrue(slugs.size() > 500);
        List<String> problems = new ArrayList<>();
        for (int[] size : new int[][] {{1280, 720, 2}, {1280, 720, 3}, {854, 480, 2}}) {
            Path config = dir.resolve("config");
            Defaults.copyIfMissing(config, Defaults.ROOT);
            var state = new navrelis.wayfarerswelcome.content.PlayerState();
            state.guideScale = size[2];
            state.save(config.resolve("player_state.json"));
            v = new GuideView(GuideView.Mode.INGAME, Content.load(config));
            b = new ImageBackend(size[0], size[1], 0);
            assertEquals(size[2], b.guiScale());
            frames(1);
            for (String slug : slugs) {
                if (!v.openWiki(new WikiLinks.Target(slug, ""))) {
                    problems.add(slug + ": did not open");
                    continue;
                }
                frames(1);
                if (v.bubbleClipped()) problems.add(slug + " @" + size[0] + "s" + size[2] + ": bubble clipped");
                if (v.bubbleChars() == 0) problems.add(slug + " @" + size[0] + "s" + size[2] + ": empty bubble");
            }
        }
        assertEquals(List.of(), problems);
    }

    /** Prints what the first layout pays for the wiki tab (run alone for a cold JVM); no assertion. */
    @Test
    void printIndexLoadTime() {
        for (int i = 0; i < 3; i++) {
            long t = System.nanoTime();
            var index = navrelis.wayfarerswelcome.content.wiki.WikiIndex.load();
            System.out.printf("WikiIndex.load() #%d: %.1f ms, %d pages%n", i + 1, (System.nanoTime() - t) / 1e6, index.pages().size());
        }
    }
}
