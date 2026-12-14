package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Block;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.PackChoice;
import navrelis.wayfarerswelcome.content.Page;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.content.Span;
import navrelis.wayfarerswelcome.render.RenderBackend;
import org.slf4j.LoggerFactory;

/**
 * The Wayfarer's guide as the website: the owner's pages as the "Guide" section in front of the wiki ({@link GuidePages},
 * {@link WikiPanel}), the Wayfarer at the bottom right with her speech bubble, at boot a strip under the header with the
 * load progress and the auto-continue switch, and the settings card under the header's gear. Drawn only through RenderBackend.
 */
public final class GuideView implements WelcomeView {
    public enum Mode { BOOT, INGAME }

    /** CSS px: the bubble's height a wiki summary is cut to, the tallest bubble, its tail, the text's x and y inside it, its widths. */
    private static final int STRIP_H = 136, BUBBLE_MAX = 190, TAIL = 13, BUBBLE_TEXT_X = 16, BUBBLE_TEXT_Y = 10, BUBBLE_MIN_W = 160, BUBBLE_W = 360;
    /** CSS px per mascot art pixel (about; drawn at a whole number of device px each). */
    static final float MASCOT_ART = 2.67f;
    /** The boot strip under the header: height, the progress track's height, the narrowest track before it becomes a line. */
    static final int BAND = 44;
    /** CSS px: the free margin right of the page from which the bubble goes into it, and the gap it keeps to the page. */
    private static final int MARGIN_MIN = 200, MARGIN_GAP = 12;
    private static final int TRACK_H = 8, MIN_TRACK = 120, THIN_H = 3;
    private static final String AUTO = "Continue automatically", AUTO_SHORT = "Auto", LABEL_SAMPLE = "Loading resources... 100%";
    /** The article column's width, the site's 740 px. */
    static final int MEASURE = 740;
    private static final float TYPE_SPEED = 40; // characters per second
    private static final float ALMOST = 0.99f; // combined bar fraction from which the label says "Almost there..."
    /** The early window's last line before the hand-over: the longest that fits the strip. */
    static final String[] HANDOVER = {"The game window opens next. The screen may stay dark for a moment. That is normal.",
            "The game window opens next. It may stay dark for a moment. That is normal.", "The game window opens next. It may stay dark. That is normal.",
            "The game window opens next. It may stay dark."};
    /** Seconds the speech bubble stays after its text is typed. */
    static final float BUBBLE_HIDE = 6;
    private static final String BACKGROUND = Assets.ROOT + "textures/background.png";
    static final String MASCOT = Assets.ROOT + "textures/mascot/wayfarer.png";
    static final String RANDOM_TIP = "random_tip", TIPS_PAGE = "ingame_tips", WELCOME = "welcome";
    private static final int SYNC = Integer.MIN_VALUE;

    /** GUI pixels; every layout position is a whole GUI pixel so the pixel font stays even. */
    record Rect(int x, int y, int w, int h) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }

        int right() {
            return x + w;
        }

        int bottom() {
            return y + h;
        }
    }

    /** The page last opened in this run of the game (the in-game guide opens there again); package-private for tests. */
    static String lastSlug;

    private final Mode mode;
    private final Content content;
    private final PlayerState state;
    private final Path stateFile;
    private final Assets assets = Assets.get();
    /** This run's mascot (the Wayfarer, the pack's own), or null: no figure, bubble, blips or voice lines. Package-private for tests. */
    final Assets.Mascot figure = Assets.mascot();
    private final Random random = new Random();
    private Consumer<String> clipboard = url -> {};
    final LinkNotice linkNotice = new LinkNotice(); // package-private for tests
    /** A clipboard failure is logged once per run. */
    private static boolean copyFailed;
    /** Plays a page sound by name ("tip", "page", "tab"); package-private so tests can listen. */
    static Consumer<String> sound = name -> {
        switch (name) {
            case "tip" -> Sfx.tip();
            case "page" -> Sfx.page();
            default -> Sfx.tab();
        }
    };
    private LoadProgress progress = new LoadProgress(LoadProgress.Stage.EARLY, -1, "");
    private boolean close;
    private float shownFraction;
    /** True from shortly before the early window hands over: the strip says the game window may stay dark. Tests replace it. */
    java.util.function.BooleanSupplier handoverSoon = BootTiming::warnHandover;
    private boolean laidWarning;
    private float time;
    private double mouseX = -1, mouseY = -1;

    /** The tip of this view: the Tips page's tip box and its bubble show the same one. */
    private final List<Span> tip;
    /** What the bubble says for the open page: the guide page's Wayfarer text, or (wiki pages) the summary, cut to fit. */
    private List<Span> pageSpans;
    private String pageSummary;
    private String pageMascot = "idle";
    private List<Span> bubbleSpans = List.of();
    /** The wiki page text the bubble is showing (cut to fit the bubble each time it is laid out), or null for any other text. */
    private String wikiSummary;
    private BubbleText bubbleLayout;
    /** The width and GUI scale the bubble's layout was made for (body font widths depend on the scale). */
    private int bubbleLayoutWidth;
    private float bubbleLayoutScale;
    float typed; // package-private for tests
    /** Non-space bubble characters already voiced (one blip per 3). */
    private int voiced;
    private final VoiceLines voice = new VoiceLines();
    java.util.function.DoubleSupplier clock = () -> System.nanoTime() / 1e9; // seconds; package-private for tests
    /** Typing speed (characters per second) while a voice line is shown: it ends together with the audio. */
    float lineSpeed; // package-private for tests
    /** False while this view still has the launch intro to play (boot guide only, see {@link #withIntro}). */
    private boolean introOver = true;
    final WikiPanel wiki; // package-private for tests
    /** The bubble is hidden (scrolled, a click or key, or idle for {@link #BUBBLE_HIDE}); seconds since it finished typing; the scroll last seen. */
    boolean bubbleHidden; // package-private for tests
    private float bubbleIdle;
    private int lastWikiScroll = SYNC;
    /** False until the first page is open (it opens without a page sound). */
    private boolean started;
    final SiteSettings settings; // package-private for tests
    /** The settings card under the header's gear is open: it takes the mouse first, the bubble is hidden. */
    boolean settingsOpen; // package-private for tests

    private String anim = "idle";
    private float animTime, blinkIn = 3;
    private boolean oneShot;

    /** The pack choice (welcome.json "pack_choice" with at least two of its packs there), or null. Package-private for tests. */
    final PackPage packs;
    /** A first launch happened in this run of the game (also for the view that replaces the early window's); tests reset it. */
    static boolean newPlayer;

    private int lastW = -1, lastH = -1;
    private float lastScale = -1;
    private SitePage.Fonts fonts;
    /** The Wayfarer at the bottom right; the bubble (x and width to her left; y and height follow its text); the settings card. */
    Rect mascot, bubbleBase, bubble, card; // package-private for tests
    /** The bubble stands above the Wayfarer (tail down) because the free margin right of the page is too narrow for it beside her. */
    boolean bubbleAbove; // package-private for tests
    /** The boot strip: its label, the progress track (a 2 px line along the strip's bottom when narrow), the auto-continue switch. */
    Rect stripLabel, bar, autoSwitch; // package-private for tests
    boolean thinBar; // package-private for tests
    /** What the strip's switch says: "Continue automatically", or "Auto" when the track is a thin line. */
    private String autoText = AUTO;

    GuideView(Mode mode, Content content) {
        this.mode = mode;
        this.content = content;
        this.stateFile = content.dir().resolve("player_state.json");
        this.state = PlayerState.load(stateFile);
        boolean first = mode == Mode.BOOT && !state.firstLaunchSeen;
        newPlayer |= first;
        state.firstLaunchSeen |= mode == Mode.BOOT;
        state.save(stateFile);
        this.settings = new SiteSettings(state, stateFile);
        SiteSettings.apply(state);
        settings.mascotRows(figure != null, figure != null && !figure.voices().isEmpty());
        this.tip = randomTip();
        this.packs = packPage(content, state, stateFile, mode);
        this.wiki = new WikiPanel(GuidePages.index(content, WikiPanel.bundle(), tip,
                packs == null ? null : packs.choice.title().isBlank() ? PackPage.TITLE : packs.choice.title()), null, new WikiPanel.Listener() {
            @Override
            public void settings() {
                settingsOpen = !settingsOpen;
                Sfx.tab();
            }

            @Override
            public void opened(String slug, String title, String summary, boolean byHistory) {
                pageOpened(slug, title, summary, byHistory);
            }

            @Override
            public void external(String url) {
                copyLink(url);
            }

            @Override
            public SiteHeader.Action action() {
                return wikiAction();
            }

            @Override
            public void close() {
                requestClose();
            }
        });
        wiki.setBand(mode == Mode.BOOT ? BAND : 0);
        if (packs != null) wiki.custom(PackPage.SLUG, packs::draw);
        String last = lastSlug != null ? lastSlug : state.lastPage.isEmpty() ? null : state.lastPage;
        if (choiceWaiting()) wiki.open(PackPage.SLUG, null);
        else if (!wiki.open(startSlug(content, mode, first, last), null)) wiki.open(startSlug(content, mode, first, null), null);
        started = true;
    }

    /**
     * The page to open: in game the one last opened (last: this run's, else the saved last_page), else Welcome; at boot first_launch_page on the first
     * launch, else returning_page ("random_tip": the Tips page). Unknown pages fall back to first_launch_page, then to the
     * first page; null without pages.
     */
    static String startSlug(Content content, Mode mode, boolean first, String last) {
        if (mode == Mode.INGAME && last != null) return last;
        String wanted = mode == Mode.INGAME ? WELCOME : first ? null : content.config().returningPage();
        int i = content.indexOf(RANDOM_TIP.equals(wanted) ? TIPS_PAGE : wanted == null ? "" : wanted);
        if (i < 0) i = content.indexOf(content.config().firstLaunchPage());
        return content.pages().isEmpty() ? null : GuidePages.slug(content.pages().get(Math.max(0, i)));
    }

    private static PackPage packPage(Content content, PlayerState state, Path stateFile, Mode mode) {
        PackChoice block = content.config().packChoice();
        if (block == null) return null;
        Path config = content.dir().toAbsolutePath(), gameDir = config.getParent() == null ? null : config.getParent().getParent();
        PackChoice offered = gameDir == null ? null : block.offered(gameDir);
        return offered == null ? null : new PackPage(offered, config, gameDir, state, stateFile, mode == Mode.INGAME, newPlayer);
    }

    /** The host applies a picked pack at once (in game). */
    public void setPackApply(Runnable apply) {
        if (packs != null) packs.apply = apply;
    }

    /** The boot guide asked for a pack and has no answer yet: it does not continue by itself. */
    boolean choiceWaiting() {
        return mode == Mode.BOOT && packs != null && !packs.answered();
    }

    /** The pack choice page is open and nothing lies over it. */
    private boolean onPacks() {
        return packs != null && PackPage.SLUG.equals(wiki.slug()) && wiki.modal() == null && wiki.dropdown() == null;
    }

    /** "Use ..." was pressed: at boot the guide moves on (continues when loaded, else opens the start page). */
    private void confirmed() {
        if (mode != Mode.BOOT) return;
        if (continueEnabled()) requestClose();
        else wiki.open(startSlug(content, mode, newPlayer, null), null);
    }

    /** A pick by a click continues a loaded guide that waits only for it. */
    private void closeIfPicked(boolean waited) {
        if (waited && !choiceWaiting() && state.autoContinue && progress.stage() == LoadProgress.Stage.DONE) requestClose();
    }

    /** The boot guide (both stages share one), with the launch intro. */
    public static GuideView boot() {
        return new GuideView(Mode.BOOT, Content.load()).withIntro();
    }

    /** Plays the launch intro first (boot guide only; once per run, see {@link Intro}). Package-private for tests. */
    GuideView withIntro() {
        introOver = mode != Mode.BOOT;
        return this;
    }

    /** True while the intro covers the guide: input only skips it. */
    boolean introRunning() { // package-private for tests
        return !introOver && Intro.time(clock.getAsDouble()) < Intro.LENGTH;
    }

    /** The intro has ended (or was over already): the voice line types in the time the audio has left, a finished load may close. */
    private void endIntro(double now) {
        introOver = true;
        if (voice.active() != null) lineSpeed = VoiceLines.charsPerSecond(voice.chars(), voice.left(now));
        if (progress.stage() == LoadProgress.Stage.DONE && state.autoContinue && !choiceWaiting()) requestClose();
    }

    /** A fresh guide for the in-game screen; reads the pages again. */
    public static GuideView inGame() {
        return new GuideView(Mode.INGAME, Content.load());
    }

    private List<Span> randomTip() {
        return content.tips().isEmpty() ? null : content.tips().get(random.nextInt(content.tips().size()));
    }

    boolean speaking() { // package-private for tests
        return voice.active() != null;
    }

    VoiceLines.Line voiceLine() { // package-private for tests
        return voice.active();
    }

    /** True if the speech bubble's text is taller than the bubble. */
    boolean bubbleClipped() {
        return bubbleLayout != null && bubbleLayout.height + 8 > bubble.h;
    }

    /** Characters in the speech bubble's laid-out text (0 before the first layout). */
    int bubbleChars() { // package-private for tests
        return bubbleLayout == null ? 0 : bubbleLayout.chars();
    }

    /** The bubble's spans (a wiki summary already cut to fit once laid out). */
    List<Span> bubbleSpans() { // package-private for tests
        return bubbleSpans;
    }

    /** The guide page a slug names, or null (a wiki page). */
    private Page guidePage(String slug) {
        if (slug == null || !slug.startsWith(GuidePages.PREFIX)) return null;
        int i = content.indexOf(slug.substring(GuidePages.PREFIX.length()));
        return i < 0 ? null : content.pages().get(i);
    }

    /** A page was opened: its text in the bubble (unless the Wayfarer is speaking), her pose and the sound. */
    private void pageOpened(String slug, String title, String summary, boolean byHistory) {
        lastSlug = slug;
        if (started && !slug.equals(state.lastPage)) { // the start page opened by the constructor is not "read"
            state.lastPage = slug;
            state.save(stateFile);
        }
        Page p = guidePage(slug);
        boolean tipPage = p != null && tip != null && p.blocks().stream().anyMatch(b -> b instanceof Block.Tip);
        pageSpans = p == null ? null : tipPage ? tip : p.wayfarer();
        pageSummary = p != null ? null : summary == null || summary.isBlank() ? title : summary.strip();
        pageMascot = p == null ? "idle" : p.mascot();
        if (voice.active() == null) showPageBubble();
        bubbleHidden = false;
        bubbleIdle = 0;
        lastWikiScroll = SYNC;
        if (p != null) play(p.mascot());
        if (started) sound.accept(tipPage ? "tip" : byHistory ? "page" : "tab"); // the start page opened by the constructor is silent
    }

    private void showPageBubble() {
        wikiSummary = pageSummary;
        bubbleSpans = pageSpans != null ? pageSpans : pageSummary != null ? List.of(Span.plain(pageSummary)) : List.of(); // a summary is cut to fit when laid out
        bubbleLayout = null;
        typed = 0;
        voiced = 0;
    }

    /** The boot guide's spoken lines: start the one that is due, move through the parts, go back to the page's text at the end. */
    private void updateVoice(double now) {
        // the greeting starts with the intro; the ready line waits for its end
        VoiceLines.Line due = voice.due(state.voiceLines && figure != null, mode == Mode.BOOT, progress.stage() == LoadProgress.Stage.DONE && introOver);
        if (due != null) {
            Assets.Voice spoken = figure.voices().get(due); // a pack mascot may have no file for this line
            float seconds = spoken == null ? 0 : Sfx.lineSeconds(spoken.sound());
            if (seconds > 0) {
                Sfx.line(spoken.sound());
                voice.begin(due, spoken.parts(), now, seconds);
                lineSpeed = VoiceLines.charsPerSecond(VoiceLines.chars(spoken.parts()), seconds);
                showLinePart();
            }
        } else if (voice.finished(now)) {
            showPageBubble();
        } else if (voice.active() != null && bubbleLayout != null && typed >= bubbleLayout.chars() && voice.nextPart()) {
            showLinePart();
        }
    }

    private void showLinePart() {
        bubbleHidden = false;
        bubbleIdle = 0;
        wikiSummary = null;
        bubbleSpans = voice.text().isEmpty() ? List.of() : List.of(Span.plain(voice.text())); // a line without text: no bubble while it plays
        bubbleLayout = null;
        typed = 0;
    }

    /** The player pressed Continue (or auto-continue fired): the guide is going away, so is the voice. */
    private void requestClose() {
        if (choiceWaiting()) packs.passed(newPlayer);
        close = true;
        voice.stop();
        Sfx.stopLine();
    }

    // ---- input ----

    /**
     * The settings card takes the mouse first (a click outside closes it and does nothing else); then the Wayfarer brings her
     * bubble back, a click on the bubble finishes its typing, the boot strip's switch toggles auto-continue; any other
     * click hides the bubble and is the site's.
     */
    @Override
    public boolean mouseClicked(double x, double y, int button) {
        mouseX = x;
        mouseY = y;
        if (lastW >= 0 && introRunning()) { // any click skips the intro and presses nothing
            Intro.skip();
            return true;
        }
        if (lastW < 0) return false;
        if (settingsOpen) {
            if (!settings.mouseClicked(x, y)) settingsOpen = false;
            return true;
        }
        if (button == 0 && wiki.dropdown() == null && wiki.modal() == null) { // the search modal owns the clicks
            if (mascot != null && mascot.contains(x, y) && !onPacks()) {
                bubbleHidden = false;
                bubbleIdle = 0;
                return true;
            }
            if (!onPacks() && !bubbleHidden && !bubbleSpans.isEmpty() && bubble != null && bubble.contains(x, y)) {
                typed = Float.MAX_VALUE;
                return true;
            }
            if (mode == Mode.BOOT && autoSwitch.contains(x, y)) {
                state.autoContinue = !state.autoContinue;
                state.save(stateFile);
                return true;
            }
        }
        bubbleHidden = true;
        if (button == 0 && onPacks() && y >= SiteHeader.H + (mode == Mode.BOOT ? BAND : 0)) {
            boolean waited = choiceWaiting();
            if (packs.click(x, y)) confirmed();
            else closeIfPicked(waited);
            return true;
        }
        return wiki.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return wiki.mouseReleased() | settings.mouseReleased();
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        mouseX = x;
        mouseY = y;
        if (settings.mouseDragged(x, y)) return true;
        return wiki.mouseDragged(y);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        if (lastW < 0) return false;
        if (introRunning()) return true; // the guide is not shown yet
        if (settingsOpen && card.contains(x, y)) {
            settings.mouseScrolled(x, y, amount); // the page under the card does not scroll
            return true;
        }
        if (onPacks() && y >= SiteHeader.H) {
            packs.scrollBy(amount);
            return true;
        }
        wiki.mouseScrolled(x, y, amount);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int mods) {
        if (lastW < 0) return false;
        if (introRunning()) { // Space, Enter or Esc skips the intro and does nothing else; other keys wait for the guide
            if (key != 32 && key != 257 && key != 335 && key != 256) return false;
            Intro.skip();
            return true;
        }
        if (settingsOpen && key == 256) { // escape: the settings card first
            settingsOpen = false;
            return true;
        }
        bubbleHidden = true;
        if (onPacks() && !settingsOpen && mods == 0) {
            switch (key) {
                case 263 -> packs.move(-1);
                case 262 -> packs.move(1);
                case 265 -> packs.scene(-1);
                case 264 -> packs.scene(1);
                case 257, 335 -> {
                    packs.pick(packs.highlight);
                    confirmed();
                }
                default -> {
                    return otherKey(key, mods);
                }
            }
            return true;
        }
        return otherKey(key, mods);
    }

    private boolean otherKey(int key, int mods) {
        if (wiki.keyPressed(key, mods)) return true;
        // Escape with nothing left to close on the site: the in-game screen closes; Enter: Continue
        if (key == 256 && mode == Mode.INGAME) requestClose();
        else if ((key == 257 || key == 335) && continueEnabled()) requestClose();
        else return false;
        return true;
    }

    @Override
    public boolean charTyped(int codepoint) {
        bubbleHidden = true;
        return wiki.charTyped(codepoint);
    }

    @Override
    public boolean paste(String text) {
        bubbleHidden = true;
        return wiki.paste(text);
    }

    @Override
    public void setProgress(LoadProgress p) {
        boolean wasDone = progress.stage() == LoadProgress.Stage.DONE;
        progress = p;
        if (p.stage() == LoadProgress.Stage.DONE && !wasDone) {
            play("happy");
            if (state.autoContinue && introOver && !choiceWaiting()) requestClose(); // else when the intro ends, or after the pack choice
        }
    }

    @Override
    public void setClipboard(Consumer<String> copy) {
        clipboard = copy;
    }

    /**
     * A click on a web link: an http/https url is copied to the clipboard (never opened) and the notice shows; package-private
     * for tests.
     */
    void copyLink(String url) {
        if (!LinkNotice.isCopyableLink(url)) return;
        try {
            clipboard.accept(url);
        } catch (Throwable t) {
            if (!copyFailed) {
                copyFailed = true;
                LoggerFactory.getLogger("wayfarerswelcome").warn("Could not copy a link to the clipboard", t);
            }
            return;
        }
        linkNotice.show(clock.getAsDouble());
    }

    @Override
    public boolean wantsToClose() {
        return close;
    }

    private boolean continueEnabled() {
        return mode == Mode.INGAME || progress.stage() == LoadProgress.Stage.DONE;
    }

    /** What the header's ember button says: Close in game; at boot Continue once loaded, else the load progress. */
    SiteHeader.Action wikiAction() {
        if (mode == Mode.INGAME) return new SiteHeader.Action("Close", true, -1);
        if (continueEnabled()) return new SiteHeader.Action("Continue", true, 1);
        float target = targetFraction();
        return new SiteHeader.Action(target < 0 ? "Loading..." : "Loading " + (int) (shownFraction * 100) + "%", false, Math.max(0, shownFraction));
    }

    // ---- layout ----

    /**
     * The Wayfarer at the bottom right beside the scroll bar (never over the header or the strip), her bubble to her left;
     * at boot the strip under the header: label left, track in the middle, switch right; the settings card under the gear.
     */
    private void layout(RenderBackend b, int w, int h) {
        lastW = w;
        lastH = h;
        lastScale = b.guiScale();
        fonts = SitePage.Fonts.of(lastScale, w);
        Assets.Mascot m = figure;
        float k = GuiScale.art(lastScale, MASCOT_ART);
        int mw = (int) Math.ceil((m != null ? m.frameW() : 44) * k), mh = (int) Math.ceil((m != null ? m.frameH() : 48) * k);
        int band = mode == Mode.BOOT ? BAND : 0;
        mascot = m == null ? null : new Rect(w - mw - 16 - WikiPanel.SCROLL_W, Math.max(SiteHeader.H + band + 6, h - mh - 10), mw, mh);
        bubbleLayout = null; // placeBubble follows with the next layout of the text
        if (mode == Mode.BOOT) {
            Font body = fonts.body();
            int y = SiteHeader.H, g = SiteHeader.GUTTER;
            int sw = (int) Math.ceil(body.width(AUTO)) + 16 + SiteSettings.PILL_W;
            autoSwitch = new Rect(w - g - sw, y, sw, BAND);
            int labelW = Math.max((int) Math.ceil(body.width(LABEL_SAMPLE)), (autoSwitch.x - g) / 3);
            int tx = g + labelW + 24, tr = autoSwitch.x - 32;
            boolean narrow = tr - tx < MIN_TRACK;
            laidWarning = warning();
            thinBar = narrow || laidWarning; // the hand-over line takes the track's room, the bar runs along the strip's bottom
            autoText = AUTO;
            if (thinBar) {
                if (narrow) {
                    // a narrow window: the switch says "Auto", so the label keeps room for its whole text ("Ready. Press Continue.")
                    autoText = AUTO_SHORT;
                    sw = (int) Math.ceil(body.width(AUTO_SHORT)) + 16 + SiteSettings.PILL_W;
                    autoSwitch = new Rect(w - g - sw, y, sw, BAND);
                }
                stripLabel = new Rect(g, y, Math.max(0, autoSwitch.x - 20 - g), BAND - THIN_H);
                bar = new Rect(0, y + BAND - THIN_H, w, THIN_H);
            } else {
                stripLabel = new Rect(g, y, labelW, BAND);
                bar = new Rect(tx, y + (BAND - TRACK_H) / 2, tr - tx, TRACK_H);
            }
        } else {
            autoSwitch = stripLabel = bar = new Rect(0, 0, 0, 0);
        }
        card = settings.layout(w - SiteHeader.GUTTER, SiteHeader.H + 6, fonts, mode == Mode.BOOT);
    }

    /**
     * The bubble's x and width (y and height follow its text). When the free margin right of the page (its rail, else its
     * column) is at least {@link #MARGIN_MIN}, it stays inside that margin: left of her, or above her when the margin is
     * too narrow for both; otherwise it sits left of her as it always did (over the page).
     */
    private void placeBubble(int w, int h) {
        wiki.prepare(w, h, lastScale, MEASURE); // the page's columns, also on the first frame and after a page opened
        SitePage p = wiki.page;
        int pageRight = p == null ? w : p.rail ? p.railX + p.railW : p.colX + p.colW;
        bubbleAbove = false;
        int bw = Math.max(BUBBLE_MIN_W, Math.min(BUBBLE_W, mascot.x - TAIL - 6 - 20));
        int x = mascot.x - TAIL - 6 - bw;
        if (w - WikiPanel.SCROLL_W - pageRight >= MARGIN_MIN) {
            int room = mascot.x - TAIL - 6 - (pageRight + MARGIN_GAP);
            if (room >= BUBBLE_MIN_W) {
                bw = Math.min(BUBBLE_W, room);
                x = mascot.x - TAIL - 6 - bw;
            } else {
                bubbleAbove = true;
                bw = Math.min(BUBBLE_W, mascot.right() - (pageRight + MARGIN_GAP));
                x = mascot.right() - bw;
            }
        }
        bubbleBase = new Rect(x, 0, bw, STRIP_H);
    }

    // ---- drawing ----

    @Override
    public void render(RenderBackend b, int mx, int my, float dt) {
        dt = Math.max(0, Math.min(dt, 0.1f));
        time += dt;
        mouseX = mx;
        mouseY = my;
        int w = b.guiWidth(), h = b.guiHeight();
        if (w != lastW || h != lastH || b.guiScale() != lastScale || warning() != laidWarning) layout(b, w, h);
        Font body = fonts.body();
        double now = clock.getAsDouble();
        float intro = introOver ? Intro.LENGTH : Intro.time(now);
        updateVoice(now);
        if (!introOver && intro >= Intro.LENGTH) endIntro(now);
        boolean line = voice.active() != null, typing = false;
        boolean packPage = packs != null && PackPage.SLUG.equals(wiki.slug());
        if (figure != null && !packPage) { // no mascot: no bubble, no blips
            if (bubbleLayout == null) placeBubble(w, h);
            int textW = bubbleBase.w - 2 * BUBBLE_TEXT_X;
            if (bubbleLayout == null || bubbleLayoutWidth != textW || bubbleLayoutScale != lastScale) {
                if (wikiSummary != null) bubbleSpans = List.of(Span.plain(fitSummary(body, textW)));
                bubbleLayout = BubbleText.text(body, bubbleSpans, textW);
                bubbleLayoutWidth = textW;
                bubbleLayoutScale = lastScale;
                // as tall as its text (at least room for the tail), centred beside her, inside the window under the header
                int bh = Math.max(Math.min(BUBBLE_MAX, (int) Math.ceil(bubbleLayout.height) + 2 * BUBBLE_TEXT_Y), 64);
                int by = bubbleAbove ? mascot.y - TAIL - 2 - bh : Math.min(mascot.y + mascot.h * 2 / 5 - bh / 2, lastH - 10 - bh);
                bubble = new Rect(bubbleBase.x, Math.max(SiteHeader.H + (mode == Mode.BOOT ? BAND : 0) + 6, by), bubbleBase.w, bh);
            }
            if (introOver) typed = Math.min(typed + dt * (line ? lineSpeed : TYPE_SPEED), Float.MAX_VALUE); // the bubble waits for the guide
            typing = typed < bubbleLayout.chars();
            if (typing && !line) { // no blips under a voice line
                voiced = blips(voiced, bubbleLayout.nonSpace((int) typed), state.mascotSounds, Sfx::voice);
            }
            updateMascot(dt, typing);
        }
        if (mode == Mode.BOOT) {
            float target = targetFraction();
            if (target >= 0) shownFraction = Math.max(shownFraction, shownFraction + (target - shownFraction) * Math.min(1, dt * 5));
        }
        float guideIn = introOver ? 1 : Intro.guide(intro);
        if (guideIn > 0) renderSite(b, mx, my, dt, body, typing || line);
        if (!introOver) {
            // the site fades in under a fading copy of the background; the Wayfarer and her caption stay on top
            if (guideIn < 1) drawBackground(b, w, h, Intro.alpha(1 - guideIn) << 24 | 0xFFFFFF);
            if (figure != null) Intro.draw(b, intro, mascot, fonts.nav(), figure);
            else Intro.drawLogo(b, intro, wiki.header.logo, fonts.nav());
        }
        linkNotice.draw(b, w, h, now);
    }

    /**
     * The site over the whole window with the guide's overlay: the boot strip, the Wayfarer and her bubble, the settings
     * card. The bubble goes when the page scrolls, on a click or a key, or {@link #BUBBLE_HIDE} seconds after it is typed
     * (not under a voice line); a click on her brings it back; it is not drawn while a dropdown or the settings card is open.
     * busy: the bubble is typing or a voice line is on.
     */
    private void renderSite(RenderBackend b, int mx, int my, float dt, Font body, boolean busy) {
        // drawn after the page and header, under an open dropdown
        wiki.render(b, mx, my, dt, MEASURE, () -> {
            boolean line = voice.active() != null;
            if (lastWikiScroll != SYNC && wiki.scroll != lastWikiScroll && !line) bubbleHidden = true;
            lastWikiScroll = wiki.scroll;
            bubbleIdle = busy ? 0 : bubbleIdle + dt;
            if (bubbleIdle > BUBBLE_HIDE && !line) bubbleHidden = true;
            if (mode == Mode.BOOT) drawStrip(b, body);
            if (!introOver) return;
            boolean packPage = packs != null && PackPage.SLUG.equals(wiki.slug()); // the choice needs the whole page
            if (figure != null && !packPage) drawMascot(b, mascot);
            if (settingsOpen) {
                settings.draw(b, WikiTheme.site(), mx, my);
                return;
            }
            if (figure == null || packPage || bubbleHidden || bubbleSpans.isEmpty() || wiki.dropdown() != null || wiki.modal() != null) return; // never over a dropdown or the search
            // the site's look: a dark rounded card with a hairline border, the tail on its right towards her
            WikiTheme t = WikiTheme.site();
            int border = SiteDraw.over(SiteList.lineStrong(t), t.surface2());
            SiteDraw.framed(b, bubble.x, bubble.y, bubble.w, bubble.h, 12, t.surface2(), border);
            if (bubbleAbove) tailDown(b, Math.max(bubble.x + 20, Math.min(mascot.x + mascot.w / 2, bubble.right() - 20)), bubble.bottom(), t.surface2(), border);
            else tail(b, bubble.right(), Math.max(bubble.y + 20, Math.min(mascot.y + mascot.h * 2 / 5, bubble.bottom() - 20)), t.surface2(), border);
            int tx = bubble.x + BUBBLE_TEXT_X, ty = bubble.y + BUBBLE_TEXT_Y;
            b.pushScissor(tx, ty, bubbleLayoutWidth + 2, bubble.h - 2 * BUBBLE_TEXT_Y + 4);
            bubbleLayout.draw(b, tx, ty, (int) Math.min(typed, Integer.MAX_VALUE), ty, bubble.bottom());
            b.popScissor();
        });
    }

    /** The bubble's tail: a triangle of TAIL CSS px out of the right edge x, centred on cy, outlined by one screen pixel. */
    private static void tail(RenderBackend b, int x, int cy, int fill, int border) {
        float s = b.guiScale();
        int n = Math.max(1, Math.round(TAIL * s));
        float px = 1f / s;
        for (int j = 0; j < n; j++) {
            int half = n - 1 - j;
            float col = x - px + j * px; // the first column opens the card's border
            b.fill(col, cy - (half + 1) * px, px, (2 * half + 3) * px, border);
            b.fill(col, cy - half * px, px, (2 * half + 1) * px, fill);
        }
    }

    /** The same tail out of the bottom edge y, centred on cx, pointing down (the bubble stands above her). */
    private static void tailDown(RenderBackend b, int cx, int y, int fill, int border) {
        float s = b.guiScale();
        int n = Math.max(1, Math.round(TAIL * s));
        float px = 1f / s;
        for (int j = 0; j < n; j++) {
            int half = n - 1 - j;
            float row = y - px + j * px;
            b.fill(cx - (half + 1) * px, row, (2 * half + 3) * px, px, border);
            b.fill(cx - half * px, row, (2 * half + 1) * px, px, fill);
        }
    }

    /**
     * The wiki summary shortened until it fits the bubble at this width and scale: whole sentences first, else a word and
     * "..." ({@link WikiPanel#bubbleText}).
     */
    private String fitSummary(Font body, int width) {
        int max = wikiSummary.length();
        while (true) {
            String text = WikiPanel.bubbleText(wikiSummary, max);
            if (max <= 4 || Math.ceil(BubbleText.text(body, List.of(Span.plain(text)), width).height) + 2 * BUBBLE_TEXT_Y <= STRIP_H) return text;
            max = Math.min(max - 1, text.length() - 1);
        }
    }

    /** argb: the tint (white = as is; the intro fades the site in under a see-through copy). */
    private void drawBackground(RenderBackend b, int w, int h, int argb) {
        RenderBackend.Texture bg = Assets.texture(b, BACKGROUND);
        if (bg == null) {
            b.fill(0, 0, w, h, argb & 0xFF000000 | Palette.window() & 0xFFFFFF);
            return;
        }
        float sc = b.guiScale(); // whole device px per texel, covering the window
        float s = (float) Math.ceil(Math.max(w * sc / bg.width(), h * sc / bg.height())) / sc;
        float bw = bg.width() * s, bh = bg.height() * s;
        b.blit(bg, (w - bw) / 2, (h - bh) / 2, bw, bh, 0, 0, 1, 1, argb);
    }

    /** The boot strip under the header: the load label, the progress track and the "Continue automatically" switch. */
    private void drawStrip(RenderBackend b, Font body) {
        WikiTheme t = WikiTheme.site();
        int y = SiteHeader.H;
        b.fill(0, y, lastW, BAND, t.backgroundAlt());
        SiteDraw.hline(b, 0, y + BAND - 1f / b.guiScale(), lastW, t.line());
        float target = targetFraction();
        boolean warn = warning();
        body.drawLeft(b, fit(body, warn ? handoverLine(body, stripLabel.w) : labelText(target), stripLabel.w), stripLabel.x, stripLabel.y, stripLabel.h,
                warn ? t.heading() : t.text2());
        int track = SiteDraw.over(SiteList.lineStrong(t), t.surface2());
        float r = thinBar ? 0 : bar.h / 2f;
        if (thinBar) b.fill(bar.x, bar.y, bar.w, bar.h, t.surface2());
        else SiteDraw.framed(b, bar.x, bar.y, bar.w, bar.h, r, t.surface2(), track);
        if (target < 0) { // indeterminate: a chunk slides along
            int chunk = bar.w / 4, pos = (int) ((time * 0.6f % 1.25f - 0.25f) * bar.w);
            int x0 = Math.max(0, pos), x1 = Math.min(bar.w, pos + chunk);
            if (x1 > x0) SiteDraw.rounded(b, bar.x + x0, bar.y, x1 - x0, bar.h, Math.min(r, (x1 - x0) / 2f), t.accent());
        } else {
            int filled = Math.round(bar.w * Math.max(0, Math.min(shownFraction, 1)));
            if (filled > 0) SiteDraw.rounded(b, bar.x, bar.y, Math.max(filled, (int) Math.ceil(2 * r)), bar.h, r, t.accent());
            if (stalled(target)) sheen(b, bar.x, bar.y, filled, bar.h);
        }
        boolean on = state.autoContinue, hover = autoSwitch.contains(mouseX, mouseY) && wiki.dropdown() == null && wiki.modal() == null && !settingsOpen;
        body.drawLeft(b, autoText, autoSwitch.x, y, BAND, hover ? t.heading() : t.text2());
        int pw = SiteSettings.PILL_W, ph = SiteSettings.PILL_H, knob = SiteSettings.PILL_KNOB;
        int px = autoSwitch.right() - pw, py = y + (BAND - ph) / 2;
        int fill = on ? t.accentSoft() : hover ? t.surface3() : t.surface2();
        int border = on ? SiteDraw.over(SiteDraw.alpha(t.accent(), hover ? 1f : 0.7f), fill) : SiteDraw.over(hover ? t.text2() : SiteList.lineStrong(t), fill);
        SiteDraw.framed(b, px, py, pw, ph, ph / 2f, fill, border);
        int inset = (ph - knob) / 2;
        SiteDraw.rounded(b, on ? px + pw - inset - knob : px + inset, py + inset, knob, knob, knob / 2f, on ? t.accent() : t.muted());
    }

    /** A light band sliding over the filled part every two seconds, so a bar waiting at 99 % visibly lives. */
    private void sheen(RenderBackend b, int x, int y, int filled, int h) {
        int band = Math.max(1, Math.min(40, filled / 4));
        int from = (int) (time / 2 % 1 * (filled + band)) - band;
        int x0 = Math.max(0, from), x1 = Math.min(filled, from + band);
        if (x1 > x0) b.fill(x + x0, y, x1 - x0, h, SiteDraw.alpha(WikiTheme.site().heading(), 0.45f));
    }

    /** The early window's hand-over is near: the strip says the game window may stay dark for a moment. */
    boolean warning() {
        return mode == Mode.BOOT && progress.stage() == LoadProgress.Stage.EARLY && handoverSoon.getAsBoolean();
    }

    static String handoverLine(Font body, float width) {
        for (String s : HANDOVER) if (body.width(s) <= width) return s;
        return HANDOVER[HANDOVER.length - 1];
    }

    /** The whole bar: the early window's fraction is already the whole bar's (estimated), the game window's maps Minecraft's real progress; -1 = indeterminate. */
    float targetFraction() {
        return switch (progress.stage()) {
            case EARLY -> progress.fraction() < 0 ? -1 : progress.fraction();
            case RESOURCES -> BootTiming.gameFraction(Math.max(0, progress.fraction()));
            case DONE -> 1;
        };
    }

    /** The bar sits at its last percent while the final reload steps (shader packs and the like) run for tens of seconds. */
    private boolean stalled(float target) {
        return target >= ALMOST && progress.stage() != LoadProgress.Stage.DONE;
    }

    String labelText(float target) {
        if (progress.stage() == LoadProgress.Stage.DONE) return state.autoContinue && !choiceWaiting() ? "Ready." : "Ready. Press Continue.";
        if (stalled(target)) return "Almost there...";
        String base = !progress.label().isEmpty() ? progress.label()
                : progress.stage() == LoadProgress.Stage.EARLY ? "Starting " + content.variables().getOrDefault("pack_name", "the game") + "..." : thinBar ? "Loading..." : "Loading resources...";
        return target < 0 ? base : base + " " + (int) (shownFraction * 100) + "%";
    }

    // ---- mascot ----

    private void play(String name) {
        Assets.Mascot m = figure;
        if (m == null || !m.anims().containsKey(name)) return;
        anim = name;
        animTime = 0;
        oneShot = !m.anims().get(name).loop();
    }

    /** One blip per 3 typed characters; the count advances even when the blips are off, so switching them on mid-bubble does not burst. */
    static int blips(int voiced, int nonSpace, boolean on, Runnable blip) {
        for (; voiced + 3 <= nonSpace; voiced += 3) if (on) blip.run();
        return voiced;
    }

    private void updateMascot(float dt, boolean typing) {
        Assets.Mascot m = figure;
        if (m == null) return;
        animTime += dt * 1000;
        Assets.Anim a = m.anims().get(anim);
        if (oneShot && a != null && animTime < total(a)) return;
        oneShot = false;
        Assets.Anim pageAnim = m.anims().get(pageMascot);
        // talk only while the bubble types; a page's other looping animation (read) stays on
        boolean pageLoop = pageAnim != null && pageAnim.loop() && !pageMascot.equals("talk");
        String steady = typing && m.anims().containsKey("talk") ? "talk" : pageLoop ? pageMascot : "idle";
        if (!steady.equals(anim)) {
            anim = steady;
            animTime = 0;
        }
        // blink frames are drawn on the idle_0 pose (idle_1 moves the head), so wait for idle_0 or idle_2
        if (anim.equals("idle") && (blinkIn -= dt) <= 0 && (frameName(m).equals("idle_0") || frameName(m).equals("idle_2"))) {
            blinkIn = 2.5f + random.nextFloat() * 4;
            play("blink");
        }
    }

    private static int total(Assets.Anim a) {
        int t = 0;
        for (int ms : a.ms()) t += ms;
        return t;
    }

    private void drawMascot(RenderBackend b, Rect mascot) {
        Assets.Mascot m = figure;
        RenderBackend.Texture sheet = m == null ? null : Assets.texture(b, m.sheet());
        float k = GuiScale.art(b.guiScale(), MASCOT_ART);
        if (sheet == null) {
            b.fill(mascot.x + 12 * k, mascot.y + 16 * k, 20 * k, 32 * k, Palette.PLUM);
            b.fill(mascot.x + 14 * k, mascot.y + 4 * k, 16 * k, 14 * k, Palette.PARCHMENT);
            return;
        }
        int[] f = m.frames().get(frameName(m));
        if (f == null) return;
        float sw = sheet.width(), sh = sheet.height();
        b.blit(sheet, mascot.x, mascot.y, m.frameW() * k, m.frameH() * k, f[0] / sw, f[1] / sh, (f[0] + m.frameW()) / sw, (f[1] + m.frameH()) / sh, Palette.WHITE);
    }

    String frameName(Assets.Mascot m) { // package-private for tests
        Assets.Anim a = m.anims().getOrDefault(anim, m.anims().get("idle"));
        if (a == null || a.frames().isEmpty()) return m.frames().keySet().stream().sorted().findFirst().orElse("");
        int total = total(a);
        float t = a.loop() ? animTime % total : Math.min(animTime, total - 1);
        for (int i = 0; i < a.frames().size(); i++) {
            t -= a.ms()[i];
            if (t < 0) return a.frames().get(i);
        }
        return a.frames().get(a.frames().size() - 1);
    }

    // ---- helpers ----

    static String fit(Font font, String s, float width) {
        if (font.width(s) <= width) return s;
        while (!s.isEmpty() && font.width(s + "..") > width) s = s.substring(0, s.length() - 1);
        return s + "..";
    }
}
