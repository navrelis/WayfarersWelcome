package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Page;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.content.Span;
import navrelis.wayfarerswelcome.render.RenderBackend;

/** The Wayfarer's Journal guide, drawn only through RenderBackend. */
public final class GuideView implements WelcomeView {
    public enum Mode { BOOT, INGAME }

    private static final int MARGIN = 4, TAB_H = 13, BOTTOM_H = 56, BUTTON_H = 16;
    private static final float TYPE_SPEED = 40; // characters per second
    private static final String WORDMARK = Assets.ROOT + "textures/wordmark.png";
    private static final String BACKGROUND = Assets.ROOT + "textures/background.png";
    private static final String PORTRAIT = Assets.ROOT + "textures/portrait.png";
    private static final String MASCOT = Assets.ROOT + "textures/mascot/wayfarer.png";
    static final String RANDOM_TIP = "random_tip", TIPS_PAGE = "ingame_tips";

    private record Rect(float x, float y, float w, float h) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }

        float right() {
            return x + w;
        }

        float bottom() {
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
    private LoadProgress progress = new LoadProgress(LoadProgress.Stage.EARLY, -1, "");
    private boolean close;
    private float shownFraction;
    private float time, frameDt;
    private double mouseX = -1, mouseY = -1;

    private int pageIndex;
    private List<Span> tip;
    private List<Span> bubbleSpans = List.of();
    private PageLayout pageLayout, bubbleLayout;
    private float pageLayoutWidth, bubbleLayoutWidth;
    private float scroll, tabScroll, typed;
    private boolean draggingThumb;

    private String anim = "idle";
    private float animTime, blinkIn = 3;
    private boolean oneShot;

    private int lastW = -1, lastH = -1;
    private Rect wordmark, frame, inner, tabs, text, track, mascot, bubble, label, bar, check, prev, next, cont;

    private GuideView(Mode mode, Content content) {
        this.mode = mode;
        this.content = content;
        this.stateFile = content.dir().resolve("player_state.json");
        this.state = PlayerState.load(stateFile);
        boolean first = mode == Mode.BOOT && !state.firstLaunchSeen;
        state.firstLaunchSeen |= mode == Mode.BOOT;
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

    /** The boot guide (both stages share one). */
    public static GuideView boot() {
        return new GuideView(Mode.BOOT, Content.load());
    }

    /** A fresh guide for the in-game screen; reads the pages again. */
    public static GuideView inGame() {
        return new GuideView(Mode.INGAME, Content.load());
    }

    private List<Span> randomTip() {
        return content.tips().isEmpty() ? null : content.tips().get(random.nextInt(content.tips().size()));
    }

    private Page page() {
        return content.pages().get(pageIndex);
    }

    private void openPage(int index) {
        pageIndex = Math.floorMod(index, content.pages().size());
        Page p = page();
        scroll = 0;
        tip = randomTip();
        pageLayout = null;
        bubbleSpans = p.wayfarer();
        bubbleLayout = null;
        typed = 0;
        play(p.mascot());
        state.lastPage = p.id();
        state.save(stateFile);
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        mouseX = x;
        mouseY = y;
        if (button != 0 || lastW < 0) return false;
        for (int i = 0; i < content.pages().size(); i++) {
            if (tabs.contains(x, y) && tabRect(i).contains(x, y)) {
                if (i != pageIndex) openPage(i);
                return true;
            }
        }
        if (track.contains(x, y) && maxScroll() > 0) {
            draggingThumb = true;
            dragTo(y);
            return true;
        }
        if (text.contains(x, y) && pageLayout != null) {
            String link = pageLayout.linkAt((float) (x - text.x), (float) (y - text.y + scroll));
            if (link != null) {
                if (link.startsWith("https://") || link.startsWith("http://")) linkOpener.accept(link);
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
        if (prev.contains(x, y)) {
            openPage(pageIndex - 1);
            return true;
        }
        if (next.contains(x, y)) {
            openPage(pageIndex + 1);
            return true;
        }
        if (cont.contains(x, y) && continueEnabled()) {
            close = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        boolean was = draggingThumb;
        draggingThumb = false;
        return was;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        mouseX = x;
        mouseY = y;
        if (!draggingThumb) return false;
        dragTo(y);
        return true;
    }

    private void dragTo(double y) {
        float thumb = thumbHeight();
        float range = track.h - thumb;
        if (range > 0) scroll = clamp((float) (y - track.y - thumb / 2) / range * maxScroll(), 0, maxScroll());
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        if (lastW < 0) return false;
        if (tabs.contains(x, y)) {
            tabScroll = clamp(tabScroll - (float) amount * TAB_H, 0, Math.max(0, content.pages().size() * TAB_H - tabs.h));
        } else {
            scroll = clamp(scroll - (float) amount * PageLayout.LINE * 3, 0, maxScroll());
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int mods) {
        if (lastW < 0) return false;
        switch (key) {
            case 265 -> scroll = clamp(scroll - PageLayout.LINE, 0, maxScroll()); // up
            case 264 -> scroll = clamp(scroll + PageLayout.LINE, 0, maxScroll()); // down
            case 266 -> scroll = clamp(scroll - text.h + PageLayout.LINE, 0, maxScroll()); // page up
            case 267 -> scroll = clamp(scroll + text.h - PageLayout.LINE, 0, maxScroll()); // page down
            case 268 -> scroll = 0; // home
            case 269 -> scroll = maxScroll(); // end
            case 263 -> openPage(pageIndex - 1); // left
            case 262 -> openPage(pageIndex + 1); // right
            case 257, 335 -> { // enter
                if (!continueEnabled()) return false;
                close = true;
            }
            case 256 -> { // escape
                if (mode != Mode.INGAME) return false;
                close = true;
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public void setProgress(LoadProgress p) {
        boolean wasDone = progress.stage() == LoadProgress.Stage.DONE;
        progress = p;
        if (p.stage() == LoadProgress.Stage.DONE && !wasDone) {
            play("happy");
            if (state.autoContinue) close = true;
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

    private void layout(RenderBackend b, int w, int h) {
        lastW = w;
        lastH = h;
        RenderBackend.Texture wm = Assets.texture(b, WORDMARK);
        float wmW = wm != null ? wm.width() : assets.font.width("NYTHERIA") * 2 + 2, wmH = wm != null ? wm.height() : 2 * assets.font.lineHeight;
        float frameH = h - 4 - wmH - BOTTOM_H - 2;
        float wmScale = frameH - 16 >= content.pages().size() * TAB_H + 8 ? 1 : 0.5f;
        while (wmW * wmScale > w - 2 * MARGIN) wmScale /= 2;
        wordmark = new Rect((int) ((w - wmW * wmScale) / 2), 2, wmW * wmScale, wmH * wmScale);

        float fy = wordmark.bottom() + 2;
        frame = new Rect(MARGIN, fy, w - 2 * MARGIN, h - fy - BOTTOM_H - 2);
        inner = new Rect(frame.x + 8, frame.y + 8, frame.w - 16, frame.h - 16);
        float tabsW = clamp((int) (inner.w * 0.24f), 76, 112);
        tabs = new Rect(inner.x + 3, inner.y + 4, tabsW, inner.h - 8);
        track = new Rect(inner.right() - 9, inner.y + 4, 6, inner.h - 8);
        text = new Rect(tabs.right() + 8, inner.y + 5, track.x - 5 - (tabs.right() + 8), inner.h - 10);

        float bottom = h - BOTTOM_H;
        Assets.Mascot m = assets.mascot;
        float mw = m != null ? m.frameW() : 44, mh = m != null ? m.frameH() : 48;
        mascot = new Rect(MARGIN, h - 2 - mh, mw, mh);
        float ctrlW = clamp((int) (w * 0.36f), 140, 190);
        float ctrlX = w - MARGIN - ctrlW;
        bubble = new Rect(mascot.right() + 4, bottom + 1, Math.min(320, ctrlX - 8 - (mascot.right() + 4)), BOTTOM_H - 11);
        label = new Rect(ctrlX, bottom + 1, ctrlW, PageLayout.LINE);
        bar = new Rect(ctrlX, bottom + 13, ctrlW, 10);
        check = new Rect(ctrlX, bottom + 26, 10, 10);
        cont = new Rect(ctrlX + ctrlW - 64, h - 2 - BUTTON_H, 64, BUTTON_H);
        next = new Rect(cont.x - 20, cont.y, 18, BUTTON_H);
        prev = new Rect(next.x - 20, cont.y, 18, BUTTON_H);
        pageLayout = null;
        bubbleLayout = null;
    }

    private Rect tabRect(int i) {
        return new Rect(tabs.x, tabs.y + i * TAB_H - tabScroll, tabs.w, TAB_H - 1);
    }

    private Rect checkLabel() {
        return new Rect(check.right() + 3, check.y - 1, assets.font.width("Continue automatically"), PageLayout.LINE);
    }

    private float maxScroll() {
        return pageLayout == null || text == null ? 0 : Math.max(0, pageLayout.height - text.h);
    }

    private float thumbHeight() {
        return pageLayout == null || pageLayout.height <= 0 ? track.h : Math.max(10, track.h * Math.min(1, text.h / pageLayout.height));
    }

    // ---- drawing ----

    @Override
    public void render(RenderBackend b, int mx, int my, float dt) {
        dt = clamp(dt, 0, 0.1f);
        time += dt;
        frameDt = dt;
        if (!draggingThumb) {
            mouseX = mx;
            mouseY = my;
        }
        int w = b.guiWidth(), h = b.guiHeight();
        if (w != lastW || h != lastH) layout(b, w, h);
        Font font = assets.font;
        if (pageLayout == null || pageLayoutWidth != text.w) {
            pageLayout = PageLayout.page(font, page().blocks(), text.w, tip, content);
            pageLayoutWidth = text.w;
            scroll = clamp(scroll, 0, maxScroll());
        }
        float bubbleTextW = bubble.w - 38;
        if (bubbleLayout == null || bubbleLayoutWidth != bubbleTextW) {
            bubbleLayout = PageLayout.text(font, bubbleSpans, bubbleTextW, Palette.BODY);
            bubbleLayoutWidth = bubbleTextW;
        }
        typed = Math.min(typed + dt * TYPE_SPEED, Float.MAX_VALUE);
        boolean typing = typed < bubbleLayout.chars();
        updateMascot(dt, typing);

        drawBackground(b, w, h);
        if (!Draw.image(b, Assets.texture(b, WORDMARK), wordmark.x, wordmark.y, wordmark.w, wordmark.h)) {
            font.draw(b, "NYTHERIA", (w - font.width("NYTHERIA")) / 2f, wordmark.y + 4, Palette.GOLD, true, true);
        }
        Draw.sprite(b, "page", inner.x, inner.y, inner.w, inner.h);
        Draw.sprite(b, "frame", frame.x, frame.y, frame.w, frame.h);
        drawTabs(b, font);
        drawPage(b);
        drawMascot(b);
        if (!bubbleSpans.isEmpty()) drawBubble(b);
        drawControls(b, font);
    }

    private void drawBackground(RenderBackend b, int w, int h) {
        RenderBackend.Texture bg = Assets.texture(b, BACKGROUND);
        if (bg == null) {
            b.fill(0, 0, w, h, Palette.NAVY);
            return;
        }
        int s = (int) Math.ceil(Math.max(w / (float) bg.width(), h / (float) bg.height()));
        float bw = bg.width() * s, bh = bg.height() * s;
        b.blit(bg, (int) ((w - bw) / 2), (int) ((h - bh) / 2), bw, bh, 0, 0, 1, 1, Palette.WHITE);
    }

    private void drawTabs(RenderBackend b, Font font) {
        b.pushScissor((int) tabs.x, (int) tabs.y, (int) tabs.w, (int) tabs.h);
        for (int i = 0; i < content.pages().size(); i++) {
            Rect r = tabRect(i);
            if (r.bottom() < tabs.y || r.y > tabs.bottom()) continue;
            boolean selected = i == pageIndex;
            boolean hover = !selected && tabs.contains(mouseX, mouseY) && r.contains(mouseX, mouseY);
            Draw.sprite(b, selected ? "tab_selected" : hover ? "tab_hover" : "tab", r.x, r.y, selected ? r.w : r.w - 4, r.h);
            String name = fit(font, content.pages().get(i).tab(), r.w - 14);
            font.draw(b, name, r.x + (selected ? 6 : 4), r.y + 1, selected ? Palette.BODY : Palette.CREAM, false, !selected);
        }
        b.popScissor();
    }

    private void drawPage(RenderBackend b) {
        String hovered = text.contains(mouseX, mouseY) ? pageLayout.linkAt((float) (mouseX - text.x), (float) (mouseY - text.y + scroll)) : null;
        b.pushScissor((int) text.x - 2, (int) text.y, (int) text.w + 4, (int) text.h);
        pageLayout.draw(b, text.x, text.y - scroll, Integer.MAX_VALUE, hovered, text.y, text.bottom());
        b.popScissor();
        if (maxScroll() > 0) {
            Draw.sprite(b, "scroll_track", track.x, track.y, track.w, track.h);
            float th = thumbHeight();
            Draw.sprite(b, "scroll_thumb", track.x, track.y + (track.h - th) * scroll / maxScroll(), track.w, th);
        }
    }

    private void drawBubble(RenderBackend b) {
        Draw.sprite(b, "speech", bubble.x, bubble.y, bubble.w, bubble.h);
        RenderBackend.Texture tail = Draw.texture(b, "speech_tail");
        float tw = tail != null ? tail.width() : 6, th = tail != null ? tail.height() : 6;
        Draw.sprite(b, "speech_tail", bubble.x + 4, bubble.bottom() - 1, tw, th);
        RenderBackend.Texture portrait = Assets.texture(b, PORTRAIT);
        if (portrait != null) {
            int s = Math.max(1, (int) Math.ceil(portrait.height() / 24f));
            b.blit(portrait, bubble.x + 5, bubble.y + 5, portrait.width() / (float) s, portrait.height() / (float) s, 0, 0, 1, 1, Palette.WHITE);
        } else {
            b.fill(bubble.x + 5, bubble.y + 5, 24, 24, Palette.PLUM);
        }
        float tx = bubble.x + 33, ty = bubble.y + 5;
        b.pushScissor((int) tx, (int) ty - 1, (int) bubbleLayoutWidth + 2, (int) bubble.h - 8);
        bubbleLayout.draw(b, tx, ty, (int) Math.min(typed, Integer.MAX_VALUE), null, ty, bubble.bottom());
        b.popScissor();
    }

    private void drawControls(RenderBackend b, Font font) {
        if (mode == Mode.BOOT) {
            float target = targetFraction();
            if (target >= 0) shownFraction = Math.max(shownFraction, shownFraction + (target - shownFraction) * Math.min(1, frameDt * 5));
            String text = labelText(target);
            font.draw(b, fit(font, text, label.w), label.x, label.y, Palette.CREAM, false, true);
            Draw.sprite(b, "progress_frame", bar.x, bar.y, bar.w, bar.h);
            float fw = bar.w - 4;
            if (target < 0) {
                float chunk = fw / 4, pos = (time * 0.6f % 1.25f - 0.25f) * fw;
                float x0 = Math.max(0, pos), x1 = Math.min(fw, pos + chunk);
                if (x1 > x0) Draw.sprite(b, "progress_fill", bar.x + 2 + x0, bar.y + 2, x1 - x0, bar.h - 4);
            } else {
                Draw.sprite(b, "progress_fill", bar.x + 2, bar.y + 2, fw * clamp(shownFraction, 0, 1), bar.h - 4);
            }
            Draw.sprite(b, state.autoContinue ? "checkbox_checked" : "checkbox", check.x, check.y, check.w, check.h);
            font.draw(b, "Continue automatically", check.right() + 3, check.y - 1, Palette.CREAM, false, true);
        }
        button(b, font, prev, "<", true);
        button(b, font, next, ">", true);
        button(b, font, cont, mode == Mode.INGAME ? "Close" : "Continue", continueEnabled());
    }

    private void button(RenderBackend b, Font font, Rect r, String label, boolean enabled) {
        boolean hover = enabled && r.contains(mouseX, mouseY);
        Draw.sprite(b, !enabled ? "button_disabled" : hover ? "button_hover" : "button", r.x, r.y, r.w, r.h);
        font.draw(b, label, r.x + (r.w - font.width(label)) / 2f, r.y + (r.h - PageLayout.LINE) / 2f, enabled ? Palette.CREAM : Palette.CREAM_DISABLED, false, enabled);
    }

    /** Combined bar: stage 1 estimated, stage 2 real; -1 = indeterminate. */
    private float targetFraction() {
        float early = BootTiming.earlyWeight();
        return switch (progress.stage()) {
            case EARLY -> progress.fraction() < 0 ? -1 : early * progress.fraction();
            case RESOURCES -> early + (1 - early) * Math.max(0, progress.fraction());
            case DONE -> 1;
        };
    }

    private String labelText(float target) {
        if (progress.stage() == LoadProgress.Stage.DONE) return state.autoContinue ? "Ready." : "Ready. Press Continue.";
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

    private void drawMascot(RenderBackend b) {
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

    private String frameName(Assets.Mascot m) {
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

    private static String fit(Font font, String s, float width) {
        if (font.width(s) <= width) return s;
        while (!s.isEmpty() && font.width(s + "..") > width) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
