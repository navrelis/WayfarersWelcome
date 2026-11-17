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

    private static double cy(GuideView.Rect r) {
        return r.y() + r.h() / 2.0;
    }

    private void click(GuideView.Rect r) {
        assertTrue(v.mouseClicked(cx(r), cy(r), 0));
    }

    private void clickGuideButton() {
        click(v.wiki.header.guide);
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
    void theHeaderArrowsAreBackAndForward() {
        open();
        v.openWiki(null);
        frames(2);
        int page = v.pageIndex();
        assertFalse(v.wiki.canBack());
        assertFalse(v.wiki.canForward());
        click(v.wiki.header.back); // nothing to go back to: nothing happens
        click(v.wiki.header.forward);
        assertEquals(WikiPanel.HOME, v.wiki.slug());
        assertEquals(page, v.pageIndex(), "the guide page did not turn either");
        assertTrue(v.wikiOpen);

        assertTrue(v.openWiki(new WikiLinks.Target("waystones", "")));
        frames(2);
        assertEquals("waystones", v.wiki.slug());
        assertTrue(v.wiki.canBack());
        assertFalse(v.wiki.canForward());
        click(v.wiki.header.back);
        assertEquals(WikiPanel.HOME, v.wiki.slug());
        assertTrue(v.wiki.canForward());
        assertFalse(v.wiki.canBack());
        click(v.wiki.header.forward);
        assertEquals("waystones", v.wiki.slug());

        v.keyPressed(LEFT, ALT); // Alt+Left, like a browser
        assertEquals(WikiPanel.HOME, v.wiki.slug());
        assertEquals(page, v.pageIndex());
    }

    @Test
    void escapeInTheSearchFieldClearsAndUnfocusesWithoutClosingTheScreen() {
        open();
        v.openWiki(null);
        frames(2);
        click(v.wiki.header.search);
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
    void theWayfarerStandsBottomRightWithHerBubbleToHerLeft() {
        open();
        v.openWiki(new WikiLinks.Target("waystones", ""));
        frames(2);
        GuideView.Rect m = v.wikiMascot, bubble = v.bubble;
        assertTrue(m.right() <= b.guiWidth() - WikiPanel.SCROLL_W && m.bottom() <= b.guiHeight(), "bottom right, clear of the scroll bar");
        assertTrue(m.y() >= SiteHeader.H, "never over the header");
        assertTrue(bubble.right() <= m.x(), "the bubble is to her left");
        assertTrue(bubble.y() >= SiteHeader.H && bubble.bottom() <= b.guiHeight());
        assertTrue(v.bubbleChars() > 0);
        // the smallest window: still under the header
        b = new ImageBackend(854, 480, 0);
        frames(1);
        assertTrue(v.wikiMascot.y() >= SiteHeader.H && v.bubble.y() >= SiteHeader.H);
    }

    @Test
    void theBubbleHidesWhenThePageScrollsOrAfterAWhileAndHerClickBringsItBack() {
        open();
        assertTrue(v.openWiki(new WikiLinks.Target("dimension-overworld", "")));
        frames(2);
        assertFalse(v.bubbleHidden, "a newly opened page shows its summary even though the page settled its scroll");
        assertTrue(v.mouseScrolled(b.guiWidth() / 2.0, b.guiHeight() / 2.0, -2));
        assertTrue(v.wiki.scroll > 0, "the wheel scrolls the page");
        assertEquals(v.wiki.scroll, v.getScroll());
        assertEquals(0, v.scroll, "the guide's own page is untouched");
        frames(1);
        assertTrue(v.bubbleHidden, "scrolling hides the bubble");
        click(v.wikiMascot);
        frames(1);
        assertFalse(v.bubbleHidden, "a click on her shows it again");
        frames((int) ((GuideView.BUBBLE_HIDE + 8) / 0.1f)); // the bubble types for a few seconds, then 10 s
        assertTrue(v.bubbleHidden, "it goes after a while");
        v.openWiki(new WikiLinks.Target("waystones", ""));
        frames(1);
        assertFalse(v.bubbleHidden, "another page brings it back");
    }

    /** The bubble's own fill at its top left (inside its border), or true: whether the card is drawn. */
    private boolean bubbleDrawn() {
        v.render(b, -1, -1, 0);
        int px = (v.bubble.x() + 2) * b.scale, py = (v.bubble.y() + 2) * b.scale;
        return b.image.getRGB(px, py) == (WikiTheme.SITE.surface2() | 0xFF000000);
    }

    @Test
    void theBubbleHidesOnAClickOrAKeyAndIsNeverDrawnUnderADropdown() {
        open();
        v.openWiki(new WikiLinks.Target("waystones", ""));
        frames(2);
        assertTrue(bubbleDrawn(), "the page's summary is in the card");
        assertTrue(v.mouseClicked(b.guiWidth() / 2.0, b.guiHeight() / 2.0, 0)); // on the page
        assertTrue(v.bubbleHidden, "any click hides it");
        click(v.wikiMascot);
        assertFalse(v.bubbleHidden, "her own click shows it again");
        v.charTyped('a');
        assertTrue(v.bubbleHidden, "a typed character hides it");
        click(v.wikiMascot);
        v.keyPressed(264, 0); // down
        assertTrue(v.bubbleHidden, "a key hides it");
        frames(1); // the page scrolled by the key: that was the last scroll seen
        click(v.wikiMascot);
        frames(1);
        assertTrue(bubbleDrawn());
        v.wiki.openMenu = v.wiki.header.level == 0 ? 0 : -1; // a section menu, or the folded "Menu"
        frames(1);
        assertFalse(v.bubbleHidden);
        assertNotNull(v.wiki.dropdown(), "the menu is open");
        assertFalse(bubbleDrawn(), "not drawn while a header menu is open");
    }

    @Test
    void atBootTheEmberButtonShowsTheLoadAndThenContinues() {
        Path config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        var state = new navrelis.wayfarerswelcome.content.PlayerState();
        state.firstLaunchSeen = true;
        state.voiceLines = false;
        state.autoContinue = false;
        state.save(config.resolve("player_state.json"));
        content = Content.load(config);
        v = new GuideView(GuideView.Mode.BOOT, content);
        b = new ImageBackend(1280, 720, 0);
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, ""));
        frames(1);
        assertTrue(v.openWiki(null));
        frames(30);
        SiteHeader.Action a = v.wikiAction();
        assertFalse(a.enabled());
        assertTrue(a.label().startsWith("Loading ") && a.label().endsWith("%"), a.label());
        assertTrue(a.fraction() > 0 && a.fraction() < 1, "the progress line under the header");
        click(v.wiki.header.close);
        assertFalse(v.wantsToClose(), "nothing to continue to yet");
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        frames(1);
        assertEquals(new SiteHeader.Action("Continue", true, 1), v.wikiAction());
        click(v.wiki.header.close);
        assertTrue(v.wantsToClose());

        v = new GuideView(GuideView.Mode.INGAME, content);
        assertEquals(new SiteHeader.Action("Close", true, -1), v.wikiAction());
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
