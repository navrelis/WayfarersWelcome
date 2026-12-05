package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The guide as the website, driven through mouse, wheel and keys on the real bundle and the default pages. */
class GuideViewWikiTest {
    private static final int ESCAPE = 256, LEFT = 263, ALT = 4;

    @TempDir
    Path dir;

    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
    }

    @BeforeEach
    void newRun() {
        GuideView.lastSlug = null;
    }

    @org.junit.jupiter.api.AfterEach
    void resetScale() {
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0); // views apply the player state's guide size
    }

    private Content content;
    private GuideView v;
    private ImageBackend b;

    private Path config() {
        Path config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        return config;
    }

    private void open() {
        content = Content.load(config());
        v = new GuideView(GuideView.Mode.INGAME, content);
        b = new ImageBackend(1280, 720, 0);
        frames(1);
    }

    /** A boot guide after the first launch (no voice line, auto-continue off unless asked). */
    private void boot(boolean autoContinue) {
        Path config = config();
        PlayerState state = new PlayerState();
        state.firstLaunchSeen = true;
        state.voiceLines = false;
        state.autoContinue = autoContinue;
        state.save(config.resolve("player_state.json"));
        content = Content.load(config);
        v = new GuideView(GuideView.Mode.BOOT, content);
        b = new ImageBackend(1280, 720, 0);
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, ""));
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

    private static double cy(GuideView.Rect r) {
        return r.y() + r.h() / 2.0;
    }

    private void click(GuideView.Rect r) {
        assertTrue(v.mouseClicked(cx(r), cy(r), 0));
    }

    @Test
    void theGuideIsTheSitesFirstSectionAndOpensOnWelcomeInGame() {
        open();
        assertEquals(GuidePages.SECTION, v.wiki.header.sections.get(0));
        assertEquals("guide/welcome", v.wiki.slug());
        for (var p : content.pages()) assertTrue(v.wiki.open(GuidePages.slug(p), null), p.id());
        assertTrue(v.wiki.open("waystones", null), "the wiki's own pages are there too");
    }

    @Test
    void aHubsLabelOpensItsLandingPageAndOnlyTheChevronOpensThePanel() {
        open();
        b = new ImageBackend(1920, 1080, 0);
        frames(1);
        int guides = v.wiki.header.sections.indexOf("Guides");
        assertTrue(guides >= 0 && v.wiki.header.level == 0);
        GuideView.Rect item = v.wiki.header.menuRect(guides);
        assertTrue(v.mouseClicked(item.x() + 4, cy(item), 0));
        assertEquals("getting-started", v.wiki.slug(), "the label: the hub's first page");
        assertEquals(Integer.MIN_VALUE, v.wiki.openMenu, "no panel");
        assertTrue(v.mouseClicked(item.right() - 4, cy(item), 0));
        assertEquals(guides, v.wiki.openMenu, "the chevron: the panel");
        assertEquals("getting-started", v.wiki.slug());
    }

    @Test
    void aHubPanelShowsItsGroupTitlesAndTheFoldedMenuKeepsSectionHeadings() {
        open();
        b = new ImageBackend(1920, 1080, 0);
        frames(1);
        v.wiki.openMenu = v.wiki.header.sections.indexOf("Guides");
        var rows = v.wiki.dropdown().rows();
        var titles = rows.stream().filter(r -> r.kind() == SiteList.Kind.GROUP).map(SiteList.Row::title).toList();
        assertEquals(java.util.List.of("START HERE", "GEAR", "DAILY LIFE", "REFERENCE", "MORE"), titles);
        assertEquals(SiteList.Kind.GROUP, rows.get(0).kind(), "a title comes before its first link");
        assertEquals("getting-started", rows.get(1).slug());
        v.wiki.openMenu = v.wiki.header.sections.indexOf("Server");
        assertTrue(v.wiki.dropdown().rows().stream().noneMatch(r -> r.kind() == SiteList.Kind.GROUP), "a hub without groups: a flat list");
    }

    @Test
    void theInGameGuideOpensWhereThisRunLeftIt() {
        open();
        assertTrue(v.wiki.open("waystones", null));
        open();
        assertEquals("waystones", v.wiki.slug(), "the page last opened in this run");
        GuideView.lastSlug = "no-such-page";
        open();
        assertEquals("guide/welcome", v.wiki.slug(), "a page that is gone: Welcome");
    }

    private PlayerState savedState() {
        return PlayerState.load(dir.resolve("config").resolve("player_state.json"));
    }

    @Test
    void theLastPageIsSavedAndTheNextGameOpensThere() {
        open();
        assertEquals("", savedState().lastPage, "the start page is not a page the player read");
        assertTrue(v.wiki.open("waystones", null));
        assertEquals("waystones", savedState().lastPage);
        GuideView.lastSlug = null; // a new run of the game
        open();
        assertEquals("waystones", v.wiki.slug(), "the saved last_page");
        new GuideView(GuideView.Mode.BOOT, content);
        assertEquals("waystones", savedState().lastPage, "the boot guide's start page does not replace it");

        PlayerState old = savedState();
        old.lastPage = "first_steps"; // an id from an older version
        old.save(dir.resolve("config").resolve("player_state.json"));
        GuideView.lastSlug = null;
        open();
        assertEquals("guide/welcome", v.wiki.slug(), "an unknown last_page: Welcome");
    }

    /** The search modal's placeholder is drawn whole (or not at all), never cut at the box's edge. */
    @Test
    void theSearchPlaceholderFitsTheFocusedFieldAtEverySize() {
        for (float[] s : new float[][] {{1280, 720, 1}, {1920, 1080, 1.25f}, {2560, 1440, 1.25f}, {240, 320, 1}}) {
            Path config = config();
            v = new GuideView(GuideView.Mode.INGAME, Content.load(config));
            GuiScale.setContentScale(s[2]);
            b = new ImageBackend((int) s[0], (int) s[1], 0);
            assertTrue(b.guiScale() <= s[2] + 1e-6f, "the scale never exceeds the content scale; a 240 px window shrinks to fit 360 CSS px");
            frames(1);
            click(v.wiki.header.search); // the pill or, in a narrow window, its icon
            assertTrue(v.wiki.field.focused());
            frames(1);
            SiteSearchModal m = v.wiki.modal();
            assertTrue(v.wiki.field.placeholderFits(m.textW()), s[0] + "x" + s[1] + " s" + s[2] + ": " + m.panel);
        }
    }

    @Test
    void bootOpensTheFirstLaunchPageThenTheTipsPageWithTheSameTipInTheBubble() {
        content = Content.load(config());
        v = new GuideView(GuideView.Mode.BOOT, content);
        assertEquals(GuidePages.PREFIX + content.config().firstLaunchPage(), v.wiki.slug(), "first launch");
        v = new GuideView(GuideView.Mode.BOOT, content); // the state file now says the first launch was seen
        assertEquals("guide/" + GuideView.TIPS_PAGE, v.wiki.slug(), "later launches");
        assertTrue(content.tips().contains(v.bubbleSpans()), "the bubble says the tip: " + v.bubbleSpans());
    }

    @Test
    void theSearchFindsGuidePages() throws Exception {
        open();
        click(v.wiki.header.search);
        for (char c : "bisect".toCharArray()) v.charTyped(c);
        List<SiteList.Row> rows = v.wiki.results();
        for (int i = 0; i < 200 && v.wiki.searching(); i++) {
            Thread.sleep(50);
            rows = v.wiki.results();
        }
        rows = v.wiki.results();
        assertTrue(rows.stream().anyMatch(r -> r.slug() != null && r.slug().startsWith(GuidePages.PREFIX)), rows.toString());
    }

    @Test
    void theLinksPageWikiLinkOpensTheWikiHome() {
        open();
        assertTrue(v.wiki.open("guide/links", null));
        frames(2);
        List<String> copied = new ArrayList<>();
        v.setClipboard(copied::add);
        SitePage page = v.wiki.page;
        for (int notch = 0; notch < 60 && "guide/links".equals(v.wiki.slug()); notch++) {
            for (int y = SiteHeader.H + Math.max(0, page.barY + SitePage.BAR_H - v.wiki.scroll); y < b.guiHeight() && "guide/links".equals(v.wiki.slug()); y += 3) { // under the section bar (its prev/next go elsewhere)
                for (int x = page.colX; x < page.colX + page.colW && "guide/links".equals(v.wiki.slug()); x += 4) {
                    v.mouseClicked(x, y, 0);
                    if (v.wiki.dropdown() != null) v.keyPressed(ESCAPE, 0);
                }
            }
            v.wiki.scroll += b.guiHeight() / 2; // the link may be below the fold
            frames(1);
        }
        assertEquals(WikiPanel.HOME, v.wiki.slug(), "a link on the Links page opens the wiki; the other links were copied: " + copied);
    }

    @Test
    void aClickedLinkIsCopiedAndTheNoticeShows() {
        open();
        double[] now = {1000};
        v.clock = () -> now[0];
        List<String> copied = new ArrayList<>();
        v.setClipboard(copied::add);
        v.copyLink("file:///C:/Windows/System32/calc.exe");
        assertEquals(List.of(), copied, "only http/https links are copied");
        assertFalse(v.linkNotice.visible(now[0]));
        v.copyLink("https://nytheria.pages.dev");
        assertEquals(List.of("https://nytheria.pages.dev"), copied);
        assertTrue(v.linkNotice.visible(now[0]));
        frames(1); // drawn without problems

        now[0] += 5;
        v.setClipboard(url -> {
            throw new IllegalStateException("no clipboard");
        });
        v.copyLink("https://nytheria.pages.dev"); // logged, never thrown
        v.copyLink("https://nytheria.pages.dev");
        assertFalse(v.linkNotice.visible(now[0]), "no notice when the copy failed");
    }

    @Test
    void theHeaderArrowsAreBackAndForward() {
        open();
        b = new ImageBackend(1920, 1080, 0); // the bar drops its arrows at 1280 (Alt+Left and the mouse buttons stay)
        frames(1);
        assertFalse(v.wiki.canBack());
        assertFalse(v.wiki.canForward());
        click(v.wiki.header.back); // nothing to go back to: nothing happens
        click(v.wiki.header.forward);
        assertEquals("guide/welcome", v.wiki.slug());

        assertTrue(v.wiki.open("waystones", null));
        frames(2);
        assertTrue(v.wiki.canBack());
        click(v.wiki.header.back);
        assertEquals("guide/welcome", v.wiki.slug());
        assertTrue(v.wiki.canForward());
        click(v.wiki.header.forward);
        assertEquals("waystones", v.wiki.slug());

        v.keyPressed(LEFT, ALT); // Alt+Left, like a browser
        assertEquals("guide/welcome", v.wiki.slug());
    }

    @Test
    void escapeClosesTheSearchModalWithoutClosingTheScreen() {
        open();
        click(v.wiki.header.search);
        assertTrue(v.wiki.field.focused());
        for (char c : "way".toCharArray()) v.charTyped(c);
        assertEquals("way", v.wiki.field.text());

        assertTrue(v.keyPressed(ESCAPE, 0)); // closes the modal and forgets the query
        assertFalse(v.wantsToClose());
        assertEquals("", v.wiki.field.text());
        assertFalse(v.wiki.field.focused());

        assertTrue(v.keyPressed(ESCAPE, 0));
        assertTrue(v.wantsToClose(), "with nothing to unfocus, Escape closes the in-game screen");
    }

    @Test
    void theGearTogglesTheSettingsCardAndAClickOutsideOrEscapeClosesIt() {
        open();
        frames(40);
        assertTrue(bubbleDrawn());
        click(v.wiki.header.gear);
        assertTrue(v.settingsOpen);
        frames(1);
        assertTrue(v.card.x() >= 0 && v.card.right() <= b.guiWidth() - SiteHeader.GUTTER && v.card.y() == SiteHeader.H + 6, v.card.toString());
        assertFalse(bubbleDrawn(), "no bubble while the card is open");
        click(v.card); // on the card: it stays
        assertTrue(v.settingsOpen);
        click(v.wiki.header.gear);
        assertFalse(v.settingsOpen, "the gear closes it again");

        click(v.wiki.header.gear);
        String slug = v.wiki.slug();
        click(v.wiki.header.search);
        assertFalse(v.settingsOpen, "a click outside closes it");
        assertFalse(v.wiki.field.focused(), "and does nothing else");
        assertEquals(slug, v.wiki.slug());

        click(v.wiki.header.gear);
        assertTrue(v.keyPressed(ESCAPE, 0));
        assertFalse(v.settingsOpen, "Escape closes the card");
        assertFalse(v.wantsToClose(), "and not the screen");
    }

    @Test
    void theBootStripSitsUnderTheHeaderAndItsSwitchTogglesAutoContinue() {
        boot(false);
        assertEquals(SiteHeader.H + GuideView.BAND + 2, v.wiki.scrollTrack().y(), "the page starts under the strip");
        assertTrue(v.autoSwitch.y() == SiteHeader.H && v.autoSwitch.right() <= b.guiWidth() - SiteHeader.GUTTER);
        assertFalse(v.thinBar, "a full track at 1280x720");
        click(v.autoSwitch);
        assertTrue(PlayerState.load(dir.resolve("config").resolve("player_state.json")).autoContinue, "on, and saved");
        assertFalse(v.wantsToClose());
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        assertTrue(v.wantsToClose(), "auto-continue fires once loading is done");

        boot(false);
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        assertFalse(v.wantsToClose(), "off: waits for Continue");

        open();
        assertEquals(SiteHeader.H + 2, v.wiki.scrollTrack().y(), "no strip in game");
    }

    @Test
    void autoContinueWaitsForTheIntro() {
        Intro.resetRun();
        boot(true);
        double[] now = {0};
        v.clock = () -> now[0];
        v.withIntro();
        frames(1);
        assertTrue(v.introRunning());
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        assertFalse(v.wantsToClose(), "not during the intro");
        now[0] = Intro.LENGTH + 0.1;
        frames(1);
        assertTrue(v.wantsToClose(), "when the intro ends");
        Intro.resetRun();
    }

    @Test
    void theStripBarBecomesALineInNarrowWindows() {
        boot(false);
        GuiScale.setContentScale(1);
        b = new ImageBackend(240, 320, 0);
        frames(2);
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
        assertTrue(v.thinBar);
        assertEquals(new GuideView.Rect(0, SiteHeader.H + GuideView.BAND - 3, b.guiWidth(), 3), v.bar); // 240 px wide: scale 2/3, 360x240 CSS px
        assertTrue(v.stripLabel.right() <= v.autoSwitch.x(), v.stripLabel + " / " + v.autoSwitch);
        assertEquals(List.of(), b.problems);
    }

    @Test
    void theStripLabelShowsWholeAtThe360CssPxWindow() {
        for (boolean auto : new boolean[] {false, true}) {
            boot(auto);
            GuiScale.setContentScale(1);
            b = new ImageBackend(240, 320, 0);
            for (var p : List.of(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, ""), new LoadProgress(LoadProgress.Stage.RESOURCES, 0.995f, ""),
                    new LoadProgress(LoadProgress.Stage.DONE, 1, ""))) {
                v.setProgress(p);
                frames(30);
                String label = v.labelText(v.targetFraction());
                Font body = SitePage.Fonts.of(b.scale, b.guiWidth()).body();
                assertEquals(360, b.guiWidth());
                assertTrue(v.thinBar);
                assertTrue(body.width(label) <= v.stripLabel.w(), "'" + label + "' (" + body.width(label) + ") fits " + v.stripLabel);
                assertTrue(v.stripLabel.right() <= v.autoSwitch.x(), v.stripLabel + " / " + v.autoSwitch);
                assertTrue(v.autoSwitch.x() >= SiteHeader.GUTTER && v.autoSwitch.right() <= b.guiWidth());
            }
        }
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
    }

    private static boolean overlaps(GuideView.Rect a, GuideView.Rect c) {
        return a.x() < c.right() && c.x() < a.right() && a.y() < c.bottom() && c.y() < a.bottom();
    }

    /** At 1920x1080 @1.0 and 2560x1440 @1.25 the free margin right of the rail is wide enough: the bubble covers neither the article nor the rail. */
    @Test
    void theBubbleStaysInTheMarginRightOfTheArticleAndItsRail() {
        for (float[] s : new float[][] {{1920, 1080, 1}, {2560, 1440, 1.25f}}) {
            for (String slug : List.of("guide/welcome", "dimension-overworld", "mods/waystones")) {
                GuiScale.setContentScale(s[2]);
                open();
                b = new ImageBackend((int) s[0], (int) s[1], 0);
                assertTrue(v.wiki.open(slug, null), slug);
                frames(3);
                String name = s[0] + "x" + s[1] + "@" + s[2] + " " + slug;
                SitePage p = v.wiki.page;
                assertTrue(p.rail, name + " has a rail");
                GuideView.Rect article = new GuideView.Rect(p.colX, SiteHeader.H, p.colW, b.guiHeight() - SiteHeader.H);
                GuideView.Rect rail = new GuideView.Rect(p.railX, SiteHeader.H, SitePage.RAIL_W, b.guiHeight() - SiteHeader.H);
                assertFalse(overlaps(v.bubble, article), name + " bubble " + v.bubble + " over the article " + article);
                assertFalse(overlaps(v.bubble, rail), name + " bubble " + v.bubble + " over the rail " + rail);
                assertFalse(overlaps(v.bubble, v.mascot), name + " bubble apart from her");
                assertTrue(v.bubble.right() <= b.guiWidth() - WikiPanel.SCROLL_W && v.bubble.y() >= SiteHeader.H, name + " " + v.bubble);
                assertTrue(v.bubbleChars() > 0 && !v.bubbleHidden, name);
            }
        }
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
    }

    /** A margin of 200 to the width of her and a narrow bubble: the bubble stands above her, still clear of the page. */
    @Test
    void aNarrowMarginPutsTheBubbleAboveHerAndAWindowWithNoMarginKeepsItBesideHer() {
        GuiScale.setContentScale(1);
        open();
        b = new ImageBackend(1600, 900, 0);
        assertTrue(v.wiki.open("dimension-overworld", null));
        frames(3);
        SitePage p = v.wiki.page;
        assertTrue(v.bubbleAbove, "1600 wide: room right of the rail, not beside her: " + v.bubble + " / " + v.mascot);
        assertTrue(v.bubble.x() >= p.railX + SitePage.RAIL_W && v.bubble.bottom() <= v.mascot.y() && v.bubble.right() <= b.guiWidth());
        b = new ImageBackend(1280, 720, 0);
        frames(3);
        assertFalse(v.bubbleAbove, "1280 wide: no margin, the bubble stays beside her");
        assertTrue(v.bubble.right() <= v.mascot.x());
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
    }

    /** Pixel art stays crisp at a fractional content scale: every art pixel of the mascot is a whole number of device pixels. */
    @Test
    void theWayfarerIsDrawnOnWholeDevicePixelsPerArtPixel() {
        Assets.Mascot m = Assets.get().mascot;
        for (float[] s : new float[][] {{1920, 1080, 1}, {2560, 1440, 1.25f}, {2560, 1440, 1}, {1280, 720, 0.9f}, {2560, 1440, 1.5f}}) {
            GuiScale.setContentScale(s[2]);
            open();
            b = new ImageBackend((int) s[0], (int) s[1], 0);
            frames(2);
            float[] drawn = b.lastBlit.get(GuideView.MASCOT);
            assertNotNull(drawn, "the mascot was drawn");
            float perArt = drawn[2] * b.scale / m.frameW();
            assertEquals(Math.round(perArt), perArt, 1e-3, s[0] + "x" + s[1] + " @" + s[2] + ": device px per art px " + perArt);
            assertEquals(drawn[3] * b.scale / m.frameH(), perArt, 1e-3, "square art pixels");
            assertTrue(perArt >= 1);
        }
    }

    @Test
    void theWayfarerStandsBottomRightWithHerBubbleToHerLeft() {
        open();
        v.wiki.open("waystones", null);
        frames(2);
        GuideView.Rect m = v.mascot, bubble = v.bubble;
        assertTrue(m.right() <= b.guiWidth() - WikiPanel.SCROLL_W && m.bottom() <= b.guiHeight(), "bottom right, clear of the scroll bar");
        assertTrue(m.y() >= SiteHeader.H, "never over the header");
        assertTrue(bubble.right() <= m.x(), "the bubble is to her left");
        assertTrue(bubble.y() >= SiteHeader.H && bubble.bottom() <= b.guiHeight());
        assertTrue(v.bubbleChars() > 0);
        // the smallest window: still under the header
        b = new ImageBackend(854, 480, 0);
        frames(1);
        assertTrue(v.mascot.y() >= SiteHeader.H && v.bubble.y() >= SiteHeader.H);
    }

    @Test
    void theBubbleHidesWhenThePageScrollsOrAfterAWhileAndHerClickBringsItBack() {
        open();
        assertTrue(v.wiki.open("dimension-overworld", null));
        frames(2);
        assertFalse(v.bubbleHidden, "a newly opened page shows its summary even though the page settled its scroll");
        assertTrue(v.mouseScrolled(b.guiWidth() / 2.0, b.guiHeight() / 2.0, -2));
        assertTrue(v.wiki.scroll > 0, "the wheel scrolls the page");
        frames(1);
        assertTrue(v.bubbleHidden, "scrolling hides the bubble");
        click(v.mascot);
        frames(1);
        assertFalse(v.bubbleHidden, "a click on her shows it again");
        frames((int) ((GuideView.BUBBLE_HIDE + 8) / 0.1f)); // the bubble types for a few seconds, then 10 s
        assertTrue(v.bubbleHidden, "it goes after a while");
        v.wiki.open("waystones", null);
        frames(1);
        assertFalse(v.bubbleHidden, "another page brings it back");
    }

    /** The bubble's own fill just inside its left edge at mid height (clear of the text and the rounded corners): whether the card is drawn. */
    private boolean bubbleDrawn() {
        v.render(b, -1, -1, 0);
        int px = Math.round((v.bubble.x() + 4) * b.scale), py = Math.round((v.bubble.y() + v.bubble.h() / 2f) * b.scale);
        return b.image.getRGB(px, py) == (WikiTheme.site().surface2() | 0xFF000000);
    }

    @Test
    void theBubbleHidesOnAClickOrAKeyAndIsNeverDrawnUnderADropdown() {
        open();
        v.wiki.open("waystones", null);
        frames(2);
        assertTrue(bubbleDrawn(), "the page's summary is in the card");
        assertTrue(v.mouseClicked(b.guiWidth() / 2.0, b.guiHeight() / 2.0, 0)); // on the page
        assertTrue(v.bubbleHidden, "any click hides it");
        click(v.mascot);
        assertFalse(v.bubbleHidden, "her own click shows it again");
        v.charTyped('a');
        assertTrue(v.bubbleHidden, "a typed character hides it");
        click(v.mascot);
        v.keyPressed(264, 0); // down
        assertTrue(v.bubbleHidden, "a key hides it");
        frames(1); // the page scrolled by the key: that was the last scroll seen
        click(v.mascot);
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
        boot(false);
        frames(30);
        SiteHeader.Action a = v.wikiAction();
        assertFalse(a.enabled());
        assertTrue(a.label().startsWith("Loading ") && a.label().endsWith("%"), a.label());
        assertTrue(a.fraction() > 0 && a.fraction() < 1);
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

    /** Every page and mod of the real bundle and every guide page: the bubble fits its text and is not empty. */
    @Test
    void everyBubbleFits() {
        navrelis.wayfarerswelcome.content.wiki.WikiIndex index = WikiPanel.bundle();
        List<String> slugs = new ArrayList<>();
        for (var page : index.pages()) slugs.add(page.slug());
        for (var mod : index.mods()) slugs.add("mods/" + mod.slug());
        assertTrue(slugs.size() > 500);
        for (var p : Content.load(config()).pages()) if (!p.wayfarer().isEmpty()) slugs.add(GuidePages.slug(p));
        List<String> problems = new ArrayList<>();
        for (float[] size : new float[][] {{1280, 720, 1}, {1280, 720, 1.5f}, {854, 480, 1}}) {
            v = new GuideView(GuideView.Mode.INGAME, Content.load(config()));
            GuiScale.setContentScale(size[2]);
            b = new ImageBackend((int) size[0], (int) size[1], 0);
            assertEquals(size[2], b.guiScale());
            frames(1);
            for (String slug : slugs) {
                if (!v.wiki.open(slug, null)) {
                    problems.add(slug + ": did not open");
                    continue;
                }
                frames(1);
                if (v.bubbleClipped()) problems.add(slug + " @" + size[0] + "s" + size[2] + ": bubble clipped");
                if (v.bubbleChars() == 0) problems.add(slug + " @" + size[0] + "s" + size[2] + ": empty bubble");
            }
        }
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
        assertEquals(List.of(), problems);
    }

    /** Prints what the guide pays for the wiki index (run alone for a cold JVM); no assertion. */
    @Test
    void printIndexLoadTime() {
        for (int i = 0; i < 3; i++) {
            long t = System.nanoTime();
            var index = navrelis.wayfarerswelcome.content.wiki.WikiIndex.load();
            System.out.printf("WikiIndex.load() #%d: %.1f ms, %d pages%n", i + 1, (System.nanoTime() - t) / 1e6, index.pages().size());
        }
    }
}
