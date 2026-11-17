package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Block;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Page;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.content.Span;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.render.RenderBackend;

/** The Wayfarer's Journal guide, drawn only through RenderBackend. */
public final class GuideView implements WelcomeView {
    public enum Mode { BOOT, INGAME }

    /** Window margin, book frame border, padding inside the page, the bottom strip's height, the speech bubble's tail. */
    private static final int MARGIN = 6, BORDER = 8, PAD = 4, STRIP_H = 56, TAIL = 5;
    private static final int BUBBLE_TEXT_X = 6; // text x inside the speech bubble
    /** Characters per page line the book is made for, and the sentence (from the default pages) that measures the average character. */
    private static final int MEASURE = 72;
    private static final String MEASURE_SAMPLE = "The Wayfarer was an old traveller. She mapped this land with campfires along the road and wrote it all down in a journal.";
    private static final int TAB_H = 16, TAB_PITCH = TAB_H + 2, BUTTON_H = 16, TAB_TEXT_X = 7, TAB_NOTCH = 6, CONTROLS_W = 142, LINE = PageLayout.LINE;
    private static final float TYPE_SPEED = 40; // characters per second
    private static final float ALMOST = 0.99f; // combined bar fraction from which the label says "Almost there..."
    /** Seconds the speech bubble stays in wiki mode after its text is typed. */
    static final float BUBBLE_HIDE = 6;
    private static final String WORDMARK = Assets.ROOT + "textures/wordmark.png";
    private static final String BACKGROUND = Assets.ROOT + "textures/background.png";
    static final String MASCOT = Assets.ROOT + "textures/mascot/wayfarer.png";
    static final String RANDOM_TIP = "random_tip", TIPS_PAGE = "ingame_tips";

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

    private final Mode mode;
    private final Content content;
    private final PlayerState state;
    private final Path stateFile;
    private final Assets assets = Assets.get();
    private final Random random = new Random();
    private Consumer<String> linkOpener = url -> {};
    /** The wiki page of the last clicked link, if it was one (the wiki screen opens it); null otherwise. */
    WikiLinks.Target pendingWikiTarget; // package-private for tests
    private LoadProgress progress = new LoadProgress(LoadProgress.Stage.EARLY, -1, "");
    private boolean close;
    private float shownFraction;
    private float time;
    private double mouseX = -1, mouseY = -1;

    private int pageIndex;
    private List<Span> tip;
    private List<Span> bubbleSpans = List.of();
    /** The wiki page text the bubble is showing (cut to fit the bubble each time it is laid out), or null for any other text. */
    private String wikiSummary;
    private PageLayout pageLayout, bubbleLayout;
    /** The width and GUI scale each layout was made for (body font widths depend on the scale). */
    private int pageLayoutWidth, bubbleLayoutWidth, pageLayoutScale, bubbleLayoutScale;
    int scroll, tabScroll; // package-private for tests
    float typed; // package-private for tests
    /** Non-space bubble characters already voiced (one blip per 3). */
    private int voiced;
    private boolean draggingThumb;
    private final VoiceLines voice = new VoiceLines();
    java.util.function.DoubleSupplier clock = () -> System.nanoTime() / 1e9; // seconds; package-private for tests
    /** Typing speed (characters per second) while a voice line is shown: it ends together with the audio. */
    float lineSpeed; // package-private for tests
    /** False while this view still has the launch intro to play (boot guide only, see {@link #withIntro}). */
    private boolean introOver = true;
    private final SettingsPanel settings;
    /** The wiki reader (made when the guide first opens it); it replaces the tab column and the page text while open. */
    WikiPanel wiki; // package-private for tests
    boolean wikiOpen; // package-private for tests
    java.util.function.Supplier<WikiIndex> wikiBundle = WikiPanel::bundle; // package-private for tests
    java.util.function.BooleanSupplier wikiPresent = WikiIndex::bundled; // package-private for tests
    /** Wiki mode: the bubble is hidden (scrolled, or idle for {@link #BUBBLE_HIDE}); seconds since it finished typing; the scroll last seen. */
    boolean bubbleHidden; // package-private for tests
    private float bubbleIdle;
    private int lastWikiScroll = SYNC;
    private boolean bubbleInWiki;
    private static final int SYNC = Integer.MIN_VALUE;
    private Boolean wikiListed;
    /** The settings panel replaces the page text while open (gear button). */
    private boolean settingsOpen;

    private String anim = "idle";
    private float animTime, blinkIn = 3;
    private boolean oneShot;

    private int lastW = -1, lastH = -1, lastScale = -1;
    /** Wordmark size factor: whole screen pixels per texel (k / GUI scale). */
    private float wordmarkScale;
    Rect wordmark, frame, inner, tabs, text, track, divider, mascot, bubble, label, bar, check, gear, prev, next, cont; // package-private for tests
    /** Wiki mode: the Wayfarer at the bottom right; the bubble's x and width to her left. */
    Rect wikiMascot, wikiBubble; // package-private for tests
    private Rect bookBubble;

    GuideView(Mode mode, Content content) {
        this.mode = mode;
        this.content = content;
        this.stateFile = content.dir().resolve("player_state.json");
        this.state = PlayerState.load(stateFile);
        boolean first = mode == Mode.BOOT && !state.firstLaunchSeen;
        state.firstLaunchSeen |= mode == Mode.BOOT;
        this.settings = new SettingsPanel(state, stateFile);
        SettingsPanel.apply(state);
        openPage(startPage(content, mode == Mode.INGAME ? state.lastPage : first ? null : content.config().returningPage()));
    }

    /**
     * The page to open: wanted = a page id, "random_tip" (the tips page, whose ::tip:: shows a random tip) or null for
     * first_launch_page. Unknown ids fall back to first_launch_page, then to the first page.
     */
    static int startPage(Content content, String wanted) {
        int i = content.indexOf(RANDOM_TIP.equals(wanted) ? TIPS_PAGE : wanted == null ? "" : wanted);
        if (i < 0) i = content.indexOf(content.config().firstLaunchPage());
        return Math.max(0, i);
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
        if (voice.active() != null) lineSpeed = VoiceLines.charsPerSecond(voice.active().chars(), voice.left(now));
        if (progress.stage() == LoadProgress.Stage.DONE && state.autoContinue) requestClose();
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

    int pageIndex() { // package-private for tests
        return pageIndex;
    }

    private Page page() {
        return content.pages().get(pageIndex);
    }

    private void openPage(int index) {
        pageIndex = Math.floorMod(index, content.pages().size());
        settingsOpen = false;
        Page p = page();
        scroll = 0;
        tip = randomTip();
        pageLayout = null;
        if (voice.active() == null) showPageBubble();
        revealTab();
        if (tip != null && p.blocks().stream().anyMatch(b -> b instanceof Block.Tip)) Sfx.tip();
        play(p.mascot());
        state.lastPage = p.id();
        state.save(stateFile);
    }

    private void showPageBubble() {
        wikiSummary = null;
        bubbleSpans = page().wayfarer();
        bubbleLayout = null;
        typed = 0;
        voiced = 0;
    }

    /** The boot guide's spoken lines: start the one that is due, move through the parts, go back to the page's text at the end. */
    private void updateVoice(double now) {
        // the greeting starts with the intro; the ready line waits for its end
        VoiceLines.Line due = voice.due(state.voiceLines, mode == Mode.BOOT, progress.stage() == LoadProgress.Stage.DONE && introOver);
        if (due != null) {
            float seconds = Sfx.lineSeconds(due.sound);
            if (seconds > 0) {
                Sfx.line(due.sound);
                voice.begin(due, now, seconds);
                lineSpeed = VoiceLines.charsPerSecond(due.chars(), seconds);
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
        bubbleSpans = List.of(Span.plain(voice.text()));
        bubbleLayout = null;
        typed = 0;
    }

    /** The player pressed Continue (or auto-continue fired): the guide is going away, so is the voice. */
    private void requestClose() {
        close = true;
        voice.stop();
        Sfx.stopLine();
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        mouseX = x;
        mouseY = y;
        if (lastW >= 0 && introRunning()) { // any click skips the intro and presses nothing
            Intro.skip();
            return true;
        }
        if (lastW < 0) return false;
        if (wikiOpen) return wikiClicked(x, y, button);
        if (button != 0) return false;
        for (int i = 0; i < tabCount(); i++) {
            if (tabs.contains(x, y) && tabRect(i).contains(x, y)) {
                if (i == content.pages().size()) {
                    openWiki(null);
                } else if (i != pageIndex || settingsOpen) {
                    openPage(i);
                    Sfx.tab();
                }
                return true;
            }
        }
        if (settingsOpen) {
            if (settings.mouseClicked(x, y)) return true;
            if (text.contains(x, y) || track.contains(x, y)) return true; // the page text is hidden
        }
        if (track.contains(x, y) && maxScroll() > 0) {
            draggingThumb = true;
            dragTo(y);
            return true;
        }
        if (text.contains(x, y) && pageLayout != null) {
            String link = pageLayout.linkAt((float) (x - text.x), (float) (y - text.y + scroll));
            if (link != null) {
                pendingWikiTarget = WikiLinks.route(link).orElse(null);
                boolean web = link.startsWith("https://") || link.startsWith("http://");
                WikiLinks.Target t = pendingWikiTarget;
                if (t != null && !t.samePage() && openWiki(t)) return true;
                if (web) linkOpener.accept(link); // other addresses, and wiki addresses the bundle does not have
                return true;
            }
        }
        if (bubble != null && bubble.contains(x, y)) {
            typed = Float.MAX_VALUE;
            return true;
        }
        if (mode == Mode.BOOT && (check.contains(x, y) || checkLabel().contains(x, y))) {
            state.autoContinue = !state.autoContinue;
            state.save(stateFile);
            return true;
        }
        if (gear.contains(x, y)) {
            settingsOpen = !settingsOpen;
            Sfx.tab();
            return true;
        }
        if (prev.contains(x, y)) {
            turnPage(-1);
            return true;
        }
        if (next.contains(x, y)) {
            turnPage(1);
            return true;
        }
        if (cont.contains(x, y) && continueEnabled()) {
            requestClose();
            return true;
        }
        return false;
    }

    /** Wiki mode: the Wayfarer brings her bubble back, a click on the bubble finishes its typing, any other click hides it and is the wiki's. */
    private boolean wikiClicked(double x, double y, int button) {
        if (button == 0 && wikiMascot.contains(x, y)) {
            bubbleHidden = false;
            bubbleIdle = 0;
            return true;
        }
        if (button == 0 && !bubbleHidden && !bubbleSpans.isEmpty() && bubble.contains(x, y)) {
            typed = Float.MAX_VALUE;
            return true;
        }
        bubbleHidden = true;
        return wiki.mouseClicked(x, y, button);
    }

    private void turnPage(int by) {
        openPage(pageIndex + by);
        Sfx.page();
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (wiki != null && wiki.mouseReleased()) return true;
        boolean was = draggingThumb | settings.mouseReleased();
        draggingThumb = false;
        return was;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        mouseX = x;
        mouseY = y;
        if (wikiOpen) return wiki.mouseDragged(y);
        if (settings.mouseDragged(x, y)) return true;
        if (!draggingThumb) return false;
        dragTo(y);
        return true;
    }

    private void dragTo(double y) {
        int thumb = thumbHeight();
        int range = track.h - thumb;
        if (range > 0) setScroll(clamp((int) Math.round((y - track.y - thumb / 2.0) / range * maxScroll()), 0, maxScroll()));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        if (lastW < 0) return false;
        if (introRunning()) return true; // the guide is not shown yet
        if (wikiOpen) {
            wiki.mouseScrolled(x, y, amount);
        } else if (tabs.contains(x, y)) {
            tabScroll = clamp(tabScroll - (int) Math.round(amount * TAB_PITCH), 0, maxTabScroll());
        } else if (settingsOpen) {
            settings.mouseScrolled(x, y, amount); // the hidden page text does not scroll
        } else {
            setScroll(clamp(getScroll() - (int) Math.round(amount * LINE * 3), 0, maxScroll()));
        }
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
        if (wikiOpen) {
            bubbleHidden = true;
            if (wiki.keyPressed(key, mods)) return true;
            // Escape with nothing left to close in the wiki: the in-game screen closes; Enter: Continue, as in the book
            if (key == 256 && mode == Mode.INGAME) requestClose();
            else if ((key == 257 || key == 335) && continueEnabled()) requestClose();
            else return false;
            return true;
        }
        switch (key) {
            case 265 -> setScroll(clamp(getScroll() - LINE, 0, maxScroll())); // up
            case 264 -> setScroll(clamp(getScroll() + LINE, 0, maxScroll())); // down
            case 266 -> setScroll(clamp(getScroll() - text.h + LINE, 0, maxScroll())); // page up
            case 267 -> setScroll(clamp(getScroll() + text.h - LINE, 0, maxScroll())); // page down
            case 268 -> setScroll(0); // home
            case 269 -> setScroll(maxScroll()); // end
            case 263 -> turnPage(-1); // left
            case 262 -> turnPage(1); // right
            case 257, 335 -> { // enter
                if (!continueEnabled()) return false;
                requestClose();
            }
            case 256 -> { // escape: the settings panel first
                if (settingsOpen) {
                    settingsOpen = false;
                    return true;
                }
                if (mode != Mode.INGAME) return false;
                requestClose();
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(int codepoint) {
        if (wikiOpen) bubbleHidden = true;
        return wikiOpen && wiki.charTyped(codepoint);
    }

    @Override
    public boolean paste(String text) {
        if (wikiOpen) bubbleHidden = true;
        return wikiOpen && wiki.paste(text);
    }

    @Override
    public void setProgress(LoadProgress p) {
        boolean wasDone = progress.stage() == LoadProgress.Stage.DONE;
        progress = p;
        if (p.stage() == LoadProgress.Stage.DONE && !wasDone) {
            play("happy");
            if (state.autoContinue && introOver) requestClose(); // else when the intro ends
        }
    }

    @Override
    public void setLinkOpener(Consumer<String> opener) {
        linkOpener = opener;
    }

    @Override
    public boolean wantsToClose() {
        return close;
    }

    private boolean continueEnabled() {
        return mode == Mode.INGAME || progress.stage() == LoadProgress.Stage.DONE;
    }

    // ---- layout ----

    /**
     * Fit-to-window grid: wordmark centred under the top margin, the book frame below it filling the rest down to the
     * bottom margin and centred, at most as wide as {@link #frameWidth} (a comfortable line length). Inside the page: tabs left, text and scrollbar right, a divider, then the bottom strip with the mascot,
     * its speech bubble and the controls.
     */
    private void layout(RenderBackend b, int w, int h) {
        lastW = w;
        lastH = h;
        lastScale = b.guiScale();
        Font font = assets.font;
        int s = Math.max(1, b.guiScale());
        RenderBackend.Texture wm = Assets.texture(b, WORDMARK);
        if (wm != null) {
            // as many whole screen pixels per texel as fit in a sixth of the height
            int k = Math.max(1, Math.min(h / 6 * s / wm.height(), (w - 2 * MARGIN) * s / wm.width()));
            wordmarkScale = k / (float) s;
            int ww = (int) Math.ceil(wm.width() * wordmarkScale), wh = (int) Math.ceil(wm.height() * wordmarkScale);
            wordmark = new Rect((w - ww) / 2, MARGIN, ww, wh);
        } else {
            int ww = (int) font.width("NYTHERIA");
            wordmark = new Rect((w - ww) / 2, MARGIN, ww, LINE);
        }

        Assets.Mascot m = assets.mascot;
        int mw = m != null ? m.frameW() : 44, mh = m != null ? m.frameH() : 48;
        int fy = wordmark.bottom() + 2;
        int fw = Math.min(w - 2 * MARGIN, frameWidth(assets.body(s), mw));
        frame = new Rect((w - fw) / 2, fy, fw, h - MARGIN - fy);
        inner = new Rect(frame.x + BORDER, frame.y + BORDER, frame.w - 2 * BORDER, frame.h - 2 * BORDER);
        int left = inner.x + PAD, right = inner.right() - PAD;
        int stripY = inner.bottom() - PAD - STRIP_H;
        divider = new Rect(left, stripY - 8, right - left, 5);
        int top = inner.y + PAD, bottom = divider.y - 3;
        tabs = new Rect(left, top, clamp(inner.w * 24 / 100, 76, 112), bottom - top);
        track = new Rect(right - 6, top, 6, bottom - top);
        int tx = tabs.right() + 8;
        text = new Rect(tx, top + 1, track.x - 5 - tx, bottom - top - 1);

        mascot = new Rect(left, stripY + STRIP_H - mh, mw, mh);
        int ctrlX = right - CONTROLS_W;
        int bx = mascot.right() + TAIL + 2;
        bookBubble = new Rect(bx, stripY, Math.min(260, ctrlX - 8 - bx), STRIP_H);
        bubble = bookBubble;
        label = new Rect(ctrlX, stripY, CONTROLS_W, LINE);
        bar = new Rect(ctrlX, stripY + 13, CONTROLS_W, 10);
        check = new Rect(ctrlX, stripY + 27, 10, 10);
        cont = new Rect(right - 64, stripY + STRIP_H - BUTTON_H, 64, BUTTON_H);
        next = new Rect(cont.x - 20, cont.y, 18, BUTTON_H);
        prev = new Rect(next.x - 20, cont.y, 18, BUTTON_H);
        gear = new Rect(prev.x - 18, cont.y, BUTTON_H, BUTTON_H);
        pageLayout = null;
        bubbleLayout = null;
        // wiki mode: the Wayfarer at the bottom right beside the scroll bar (never over the header), her bubble to her left
        wikiMascot = new Rect(w - mw - 6 - WikiPanel.SCROLL_W, Math.max(SiteHeader.H + 2, h - mh - 4), mw, mh);
        int wbw = Math.max(60, Math.min(200, wikiMascot.x - TAIL - 2 - 8));
        wikiBubble = new Rect(wikiMascot.x - TAIL - 2 - wbw, 0, wbw, STRIP_H);
        tabScroll = clamp(tabScroll, 0, maxTabScroll());
        revealTab();
    }

    /**
     * The book width that gives the text column {@link #MEASURE} body characters per line (average character width of a
     * sample sentence), but at least what the bottom strip needs: mascot, tail, a bubble of 120, gap and controls.
     */
    /** The width (GUI px) of a column with {@link #MEASURE} body characters per line (the average character of a sample sentence). */
    static int measure(Font body) {
        return (int) Math.ceil(MEASURE * body.width(MEASURE_SAMPLE) / MEASURE_SAMPLE.length());
    }

    private static int frameWidth(Font body, int mascotW) {
        int measure = measure(body);
        int iw = 2 * PAD + mascotW + TAIL + 2 + 120 + 8 + CONTROLS_W; // inner width of the narrowest strip
        // text column = inner - 2 PAD - tabs - 8 gap - 6 track - 5 gap; the tab width follows the inner width
        while (iw - 2 * PAD - 19 - clamp(iw * 24 / 100, 76, 112) < measure) iw++;
        return iw + 2 * BORDER;
    }

    /** The page tabs, and the Wiki tab after them when the jar has a wiki bundle. */
    private int tabCount() {
        return content.pages().size() + (wikiAvailable() ? 1 : 0);
    }

    /** The Wiki tab shows when the jar has a bundle; the index itself is only parsed when the wiki is first opened (every host lays out first). */
    private boolean wikiAvailable() {
        if (wiki != null) return wiki.available();
        if (wikiListed == null) wikiListed = wikiPresent.getAsBoolean();
        return wikiListed;
    }

    private WikiPanel wikiPanel() {
        if (wiki == null) {
            wiki = new WikiPanel(wikiBundle.get(), null, new WikiPanel.Listener() {
                @Override
                public void settings() {
                    closeWiki();
                }

                @Override
                public void opened(String slug, String title, String summary, boolean byHistory) {
                    wikiOpened(title, summary, byHistory);
                }

                @Override
                public void external(String url) {
                    linkOpener.accept(url);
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
        }
        return wiki;
    }

    /** Opens the wiki reader at a page (null: where it was left, or its home); false when the bundle has no such page. */
    boolean openWiki(WikiLinks.Target target) {
        WikiPanel w = wikiPanel();
        if (!w.available()) return false;
        boolean was = wikiOpen;
        wikiOpen = true;
        settingsOpen = false;
        if (target == null) {
            if (!was) {
                WikiIndex index = wikiBundle.get();
                w.open(w.slug() != null ? w.slug() : index.page(WikiPanel.HOME) != null ? WikiPanel.HOME : index.pages().get(0).slug(), null);
            }
            return true;
        }
        if (w.open(target.slug(), target.anchor())) return true;
        wikiOpen = was;
        return false;
    }

    private void closeWiki() {
        wikiOpen = false;
        wiki.field.setFocused(false);
        if (voice.active() == null) showPageBubble();
        Sfx.tab();
    }

    /** A wiki page was opened: its summary in the bubble (unless the Wayfarer is speaking) and the sound. */
    private void wikiOpened(String title, String summary, boolean byHistory) {
        settingsOpen = false;
        wikiOpen = true;
        if (voice.active() == null) {
            wikiSummary = summary == null || summary.isBlank() ? title : summary.strip();
            bubbleSpans = List.of(Span.plain(wikiSummary)); // cut to fit when it is laid out
            bubbleLayout = null;
            typed = 0;
            voiced = 0;
        }
        bubbleHidden = false;
        bubbleIdle = 0;
        lastWikiScroll = SYNC;
        if (byHistory) Sfx.page();
        else Sfx.tab();
    }

    int getScroll() {
        return wikiOpen ? wiki.scroll : scroll;
    }

    private void setScroll(int v) {
        scroll = v;
    }

    private float contentHeight() {
        return pageLayout == null ? 0 : pageLayout.height;
    }

    /** What the wiki header's ember button says: Close in game; at boot Continue once loaded, else the load progress. */
    SiteHeader.Action wikiAction() {
        if (mode == Mode.INGAME) return new SiteHeader.Action("Close", true, -1);
        if (continueEnabled()) return new SiteHeader.Action("Continue", true, 1);
        float target = targetFraction();
        return new SiteHeader.Action(target < 0 ? "Loading..." : "Loading " + (int) (shownFraction * 100) + "%", false, Math.max(0, shownFraction));
    }

    private boolean tabsOverflow() {
        return tabCount() * TAB_PITCH - 2 > tabs.h;
    }

    private int maxTabScroll() {
        return Math.max(0, tabCount() * TAB_PITCH - 2 - tabs.h);
    }

    /** Scrolls the tab column so the selected tab is fully visible. */
    private void revealTab() {
        if (tabs == null) return;
        int top = pageIndex * TAB_PITCH;
        tabScroll = clamp(clamp(tabScroll, top + TAB_H - tabs.h, top), 0, maxTabScroll());
    }

    private Rect tabRect(int i) {
        return new Rect(tabs.x, tabs.y + i * TAB_PITCH - tabScroll, tabsOverflow() ? tabs.w - 7 : tabs.w, TAB_H);
    }

    private Rect checkLabel() {
        return new Rect(check.right() + 3, check.y - 2, (int) Math.ceil(assets.body(lastScale).width("Continue automatically")), LINE);
    }

    private int maxScroll() {
        return text == null ? 0 : Math.max(0, (int) Math.ceil(contentHeight()) - text.h);
    }

    private int thumbHeight() {
        return contentHeight() <= 0 ? track.h : Math.max(10, (int) (track.h * Math.min(1, text.h / contentHeight())));
    }

    // ---- drawing ----

    @Override
    public void render(RenderBackend b, int mx, int my, float dt) {
        dt = Math.max(0, Math.min(dt, 0.1f));
        time += dt;
        if (!draggingThumb) {
            mouseX = mx;
            mouseY = my;
        }
        int w = b.guiWidth(), h = b.guiHeight();
        if (w != lastW || h != lastH || b.guiScale() != lastScale) layout(b, w, h);
        Font font = assets.font, body = assets.body(lastScale);
        if (pageLayout == null || pageLayoutWidth != text.w || pageLayoutScale != lastScale) {
            pageLayout = PageLayout.page(font, body, page().blocks(), text.w, tip, content);
            pageLayoutWidth = text.w;
            pageLayoutScale = lastScale;
            scroll = clamp(scroll, 0, maxScroll());
        }
        double now = clock.getAsDouble();
        float intro = introOver ? Intro.LENGTH : Intro.time(now);
        updateVoice(now);
        if (!introOver && intro >= Intro.LENGTH) endIntro(now);
        Rect base = wikiOpen ? wikiBubble : bookBubble, her = wikiOpen ? wikiMascot : mascot;
        int bubbleTextW = base.w - BUBBLE_TEXT_X - 5;
        if (bubbleLayout == null || bubbleLayoutWidth != bubbleTextW || bubbleLayoutScale != lastScale || bubbleInWiki != wikiOpen) {
            bubbleInWiki = wikiOpen;
            if (wikiSummary != null) bubbleSpans = List.of(Span.plain(fitSummary(body, bubbleTextW)));
            bubbleLayout = PageLayout.text(body, bubbleSpans, bubbleTextW, wikiOpen ? WikiTheme.SITE.text() : Palette.BODY);
            bubbleLayoutWidth = bubbleTextW;
            bubbleLayoutScale = lastScale;
            // as tall as its text (at least room for the tail), centred in the strip
            int bh = Math.max(Math.min(STRIP_H, (int) Math.ceil(bubbleLayout.height) + 8), 24);
            bubble = new Rect(base.x, Math.max(wikiOpen ? SiteHeader.H + 2 : 0, her.bottom() - STRIP_H + (STRIP_H - bh) / 2), base.w, bh);
        }
        boolean line = voice.active() != null;
        if (introOver) typed = Math.min(typed + dt * (line ? lineSpeed : TYPE_SPEED), Float.MAX_VALUE); // the bubble waits for the guide
        boolean typing = typed < bubbleLayout.chars();
        if (typing && !line) { // no blips under a voice line
            voiced = blips(voiced, bubbleLayout.nonSpace((int) typed), state.mascotSounds, Sfx::voice);
        }
        updateMascot(dt, typing);
        if (mode == Mode.BOOT) {
            float target = targetFraction();
            if (target >= 0) shownFraction = Math.max(shownFraction, shownFraction + (target - shownFraction) * Math.min(1, dt * 5));
        }
        if (wikiOpen) {
            renderWiki(b, mx, my, dt, body, typing || line);
            return;
        }

        drawBackground(b, w, h, Palette.WHITE);
        float guideIn = introOver ? 1 : Intro.guide(intro);
        if (guideIn > 0) drawGuide(b, font, body);
        if (!introOver) {
            // the guide fades in under a fading copy of the background; the Wayfarer and her ribbon stay on top
            if (guideIn > 0 && guideIn < 1) drawBackground(b, w, h, Intro.alpha(1 - guideIn) << 24 | 0xFFFFFF);
            Intro.draw(b, intro, mascot, font);
        }
    }

    /**
     * Wiki mode: the wiki over the whole window (no book), the Wayfarer at the bottom right and her bubble to her left. The
     * bubble goes when the page scrolls, on a click or a key, or {@link #BUBBLE_HIDE} seconds after it is typed (not under a
     * voice line); a click on her brings it back, and it is not drawn while a dropdown is open. busy: the bubble is typing or a voice line is on.
     */
    private void renderWiki(RenderBackend b, int mx, int my, float dt, Font body, boolean busy) {
        // drawn after the page and header, under an open dropdown
        wiki.render(b, mx, my, dt, measure(body), () -> {
            boolean line = voice.active() != null;
            if (lastWikiScroll != SYNC && wiki.scroll != lastWikiScroll && !line) bubbleHidden = true;
            lastWikiScroll = wiki.scroll;
            bubbleIdle = busy ? 0 : bubbleIdle + dt;
            if (bubbleIdle > BUBBLE_HIDE && !line) bubbleHidden = true;
            if (!introOver) return;
            drawMascot(b, wikiMascot);
            if (bubbleHidden || bubbleSpans.isEmpty() || wiki.dropdown() != null) return; // never over a dropdown
            // the site's look: a dark rounded card with a hairline border, the tail on its right towards her
            WikiTheme t = WikiTheme.SITE;
            int border = SiteDraw.over(SiteList.lineStrong(t), t.surface2());
            SiteDraw.framed(b, bubble.x, bubble.y, bubble.w, bubble.h, 4, t.surface2(), border);
            siteTail(b, bubble.right(), Math.max(bubble.y + 7, Math.min(wikiMascot.y + 14, bubble.bottom() - 8)), t.surface2(), border);
            drawBubbleText(b);
        });
    }

    /** The wiki bubble's tail: a triangle of TAIL GUI px out of the right edge x, centred on cy, outlined by one screen pixel. */
    private static void siteTail(RenderBackend b, int x, int cy, int fill, int border) {
        int s = Math.max(1, b.guiScale()), n = TAIL * s;
        float px = 1f / s;
        for (int j = 0; j < n; j++) {
            int half = n - 1 - j;
            float col = x - px + j * px; // the first column opens the card's border
            b.fill(col, cy - (half + 1) * px, px, (2 * half + 3) * px, border);
            b.fill(col, cy - half * px, px, (2 * half + 1) * px, fill);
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
            if (max <= 4 || Math.ceil(PageLayout.text(body, List.of(Span.plain(text)), width, Palette.BODY).height) + 8 <= STRIP_H) return text;
            max = Math.min(max - 1, text.length() - 1);
        }
    }

    /** Everything above the background; her own mascot and bubble wait until the intro is over. */
    private void drawGuide(RenderBackend b, Font font, Font body) {
        RenderBackend.Texture wm = Assets.texture(b, WORDMARK);
        if (!Draw.image(b, wm, wordmark.x, wordmark.y, wm == null ? 0 : wm.width() * wordmarkScale, wm == null ? 0 : wm.height() * wordmarkScale)) {
            font.draw(b, "NYTHERIA", wordmark.x, wordmark.y, Palette.GOLD, true);
        }
        Draw.sprite(b, "page", inner.x, inner.y, inner.w, inner.h);
        Draw.sprite(b, "frame", frame.x, frame.y, frame.w, frame.h);
        drawTabs(b, font);
        drawPage(b, font, body);
        Draw.sprite(b, "divider", divider.x, divider.y, divider.w, divider.h);
        if (introOver) {
            drawMascot(b, mascot);
            if (!bubbleSpans.isEmpty()) drawBubble(b);
        }
        drawControls(b, font, body);
    }

    /** argb: the tint (white = as is; the intro fades the guide in under a see-through copy). */
    private void drawBackground(RenderBackend b, int w, int h, int argb) {
        RenderBackend.Texture bg = Assets.texture(b, BACKGROUND);
        if (bg == null) {
            b.fill(0, 0, w, h, argb & 0xFF000000 | Palette.NAVY & 0xFFFFFF);
            return;
        }
        int s = (int) Math.ceil(Math.max(w / (float) bg.width(), h / (float) bg.height()));
        int bw = bg.width() * s, bh = bg.height() * s;
        b.blit(bg, (w - bw) / 2, (h - bh) / 2, bw, bh, 0, 0, 1, 1, argb);
    }

    private void drawTabs(RenderBackend b, Font font) {
        b.pushScissor(tabs.x, tabs.y, tabs.w, tabs.h);
        for (int i = 0; i < tabCount(); i++) {
            Rect r = tabRect(i);
            if (r.bottom() <= tabs.y || r.y >= tabs.bottom()) continue;
            boolean selected = i == pageIndex;
            boolean hover = !selected && tabs.contains(mouseX, mouseY) && r.contains(mouseX, mouseY);
            // selected: light ribbon reaching into the page, ink text; hover: light ribbon, white; normal: dark ribbon, cream
            int rw = selected ? r.w : r.w - 4;
            Draw.sprite(b, selected ? "tab_selected" : hover ? "tab_hover" : "tab", r.x, r.y, rw, r.h);
            // the label starts at one fixed inset (clear of the selected tab's gold bar) in every state and is centred vertically
            String name = fit(font, i < content.pages().size() ? content.pages().get(i).tab() : "Wiki", r.w - 4 - TAB_NOTCH - TAB_TEXT_X - 2);
            font.drawLeft(b, name, r.x + TAB_TEXT_X, r.y + 1, r.h - 2, selected ? Palette.INK : hover ? Palette.WHITE : Palette.CREAM);
        }
        b.popScissor();
        if (tabsOverflow()) {
            // a thin scrollbar shows that more tabs exist
            int x = tabs.right() - 4, thumb = Math.max(8, tabs.h * tabs.h / (maxTabScroll() + tabs.h));
            Draw.sprite(b, "scroll_track", x, tabs.y, 4, tabs.h);
            Draw.sprite(b, "scroll_thumb", x, tabs.y + (tabs.h - thumb) * tabScroll / maxTabScroll(), 4, thumb);
        }
    }

    private void drawPage(RenderBackend b, Font font, Font body) {
        if (settingsOpen) {
            settings.draw(b, font, body, text.x, text.y, text.w, text.h, GuiScale.lastMax(), (int) mouseX, (int) mouseY);
            return;
        }
        String hovered = text.contains(mouseX, mouseY) ? pageLayout.linkAt((float) (mouseX - text.x), (float) (mouseY - text.y + scroll)) : null;
        b.pushScissor(text.x - 2, text.y, text.w + 4, text.h);
        pageLayout.draw(b, text.x, text.y - scroll, Integer.MAX_VALUE, hovered, text.y, text.bottom());
        b.popScissor();
        if (maxScroll() > 0) {
            Draw.sprite(b, "scroll_track", track.x, track.y, track.w, track.h);
            int th = thumbHeight();
            Draw.sprite(b, "scroll_thumb", track.x, track.y + (track.h - th) * getScroll() / maxScroll(), track.w, th);
        }
    }

    private void drawBubble(RenderBackend b) {
        Draw.sprite(b, "speech", bubble.x, bubble.y, bubble.w, bubble.h);
        drawTail(b, bubble.x, Math.max(bubble.y + 7, Math.min(mascot.y + 14, bubble.bottom() - 8)));
        drawBubbleText(b);
    }

    private void drawBubbleText(RenderBackend b) {
        int tx = bubble.x + BUBBLE_TEXT_X, ty = bubble.y + 4;
        b.pushScissor(tx, ty, bubbleLayoutWidth + 2, bubble.h - 6);
        bubbleLayout.draw(b, tx, ty, (int) Math.min(typed, Integer.MAX_VALUE), null, ty, bubble.bottom());
        b.popScissor();
    }

    /** The bubble's tail: a small stepped triangle on its left edge (x), pointing left at the mascot, centred on cy. */
    private static void drawTail(RenderBackend b, int x, int cy) {
        for (int j = 0; j < TAIL; j++) {
            int half = TAIL - 1 - j;
            b.fill(x - 1 - j, cy - half - 1, 1, 2 * half + 3, Palette.OUTLINE);
            b.fill(x - 1 - j, cy - half, 1, 2 * half + 1, Palette.CREAM);
        }
        b.fill(x, cy - TAIL + 1, 2, 2 * TAIL - 1, Palette.CREAM);
    }

    /** font: the pixel font (button labels); body: the body font (loading and checkbox labels). */
    private void drawControls(RenderBackend b, Font font, Font body) {
        if (mode == Mode.BOOT) {
            float target = targetFraction();
            body.draw(b, fit(body, labelText(target), label.w), label.x, label.y, Palette.INK, false);
            Draw.sprite(b, "progress_frame", bar.x, bar.y, bar.w, bar.h);
            int fw = bar.w - 4;
            if (target < 0) {
                int chunk = fw / 4, pos = (int) ((time * 0.6f % 1.25f - 0.25f) * fw);
                int x0 = Math.max(0, pos), x1 = Math.min(fw, pos + chunk);
                if (x1 > x0) Draw.sprite(b, "progress_fill", bar.x + 2 + x0, bar.y + 2, x1 - x0, bar.h - 4);
            } else {
                int filled = (int) (fw * Math.max(0, Math.min(shownFraction, 1)));
                Draw.sprite(b, "progress_fill", bar.x + 2, bar.y + 2, filled, bar.h - 4);
                if (stalled(target)) sheen(b, bar.x + 2, bar.y + 2, filled, bar.h - 4);
            }
            Draw.sprite(b, state.autoContinue ? "checkbox_checked" : "checkbox", check.x, check.y, check.w, check.h);
            Rect cl = checkLabel();
            body.draw(b, "Continue automatically", cl.x, cl.y, Palette.INK, false);
        }
        boolean gearHover = settingsOpen || gear.contains(mouseX, mouseY);
        Draw.sprite(b, gearHover ? "button_hover" : "button", gear.x, gear.y, gear.w, gear.h);
        RenderBackend.Texture gt = Draw.texture(b, "gear");
        Draw.imageCentred(b, gt, gear.x, gear.y, gear.w, gear.h);
        button(b, font, prev, "<", true);
        button(b, font, next, ">", true);
        button(b, font, cont, mode == Mode.INGAME ? "Close" : "Continue", continueEnabled());
    }

    /** A light band sliding over the filled part every two seconds, so a bar waiting at 99 % visibly lives. */
    private void sheen(RenderBackend b, int x, int y, int filled, int h) {
        int band = Math.max(1, Math.min(16, filled / 4));
        int from = (int) (time / 2 % 1 * (filled + band)) - band;
        int x0 = Math.max(0, from), x1 = Math.min(filled, from + band);
        if (x1 > x0) b.fill(x + x0, y, x1 - x0, h, 0x80FFF0B0);
    }

    private void button(RenderBackend b, Font font, Rect r, String label, boolean enabled) {
        boolean hover = enabled && r.contains(mouseX, mouseY);
        Draw.sprite(b, !enabled ? "button_disabled" : hover ? "button_hover" : "button", r.x, r.y, r.w, r.h);
        font.drawCentred(b, label, r.x, r.y, r.w, r.h, enabled ? Palette.CREAM : Palette.CREAM_DISABLED, enabled);
    }

    /** Combined bar: stage 1 estimated, stage 2 real; -1 = indeterminate. */
    float targetFraction() {
        float early = BootTiming.earlyWeight();
        return switch (progress.stage()) {
            case EARLY -> progress.fraction() < 0 ? -1 : early * progress.fraction();
            case RESOURCES -> early + (1 - early) * Math.max(0, progress.fraction());
            case DONE -> 1;
        };
    }

    /** The bar sits at its last percent while the final reload steps (shader packs and the like) run for tens of seconds. */
    private boolean stalled(float target) {
        return target >= ALMOST && progress.stage() != LoadProgress.Stage.DONE;
    }

    String labelText(float target) {
        if (progress.stage() == LoadProgress.Stage.DONE) return state.autoContinue ? "Ready." : "Ready. Press Continue.";
        if (stalled(target)) return "Almost there...";
        String base = !progress.label().isEmpty() ? progress.label()
                : progress.stage() == LoadProgress.Stage.EARLY ? "Starting " + content.variables().getOrDefault("pack_name", "the game") + "..." : "Loading resources...";
        return target < 0 ? base : base + " " + (int) (shownFraction * 100) + "%";
    }

    // ---- mascot ----

    private void play(String name) {
        Assets.Mascot m = assets.mascot;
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
        Assets.Mascot m = assets.mascot;
        if (m == null) return;
        animTime += dt * 1000;
        Assets.Anim a = m.anims().get(anim);
        if (oneShot && a != null && animTime < total(a)) return;
        oneShot = false;
        Assets.Anim pageAnim = m.anims().get(page().mascot());
        // talk only while the bubble types; a page's other looping animation (read) stays on
        boolean pageLoop = pageAnim != null && pageAnim.loop() && !page().mascot().equals("talk");
        String steady = typing && m.anims().containsKey("talk") ? "talk" : pageLoop ? page().mascot() : "idle";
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
        Assets.Mascot m = assets.mascot;
        RenderBackend.Texture sheet = m == null ? null : Assets.texture(b, MASCOT);
        if (sheet == null) {
            b.fill(mascot.x + 12, mascot.y + 16, 20, 32, Palette.PLUM);
            b.fill(mascot.x + 14, mascot.y + 4, 16, 14, Palette.PARCHMENT);
            return;
        }
        int[] f = m.frames().get(frameName(m));
        if (f == null) return;
        float sw = sheet.width(), sh = sheet.height();
        b.blit(sheet, mascot.x, mascot.y, m.frameW(), m.frameH(), f[0] / sw, f[1] / sh, (f[0] + m.frameW()) / sw, (f[1] + m.frameH()) / sh, Palette.WHITE);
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

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
