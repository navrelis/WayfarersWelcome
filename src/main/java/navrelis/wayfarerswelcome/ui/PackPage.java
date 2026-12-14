package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.PackChoice;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The resource pack choice (welcome.json "pack_choice") as a page of the guide: title, one line, the options side by side
 * (stacked when narrow) with the picture of the current scene, the scene buttons, and "Use &lt;name&gt;" along the bottom.
 * A pick is stored in player_state.json and left as pending for the game's selected packs ({@link PackChoice#setPending}).
 */
final class PackPage {
    static final String SLUG = GuidePages.PREFIX + "pack-choice", TITLE = "Choose your look";
    static final int GOLD = 0xFFE8B84B;
    private static final int PAD = 16, GAP = 12, CARD_PAD = 10, MIN_COL = 180, FOOT = 48, BUTTON_H = 36, CHIP_H = 28, FRAME = 3, BADGE = 20;

    final PackChoice choice;
    private final Path configDir, gameDir;
    private final PlayerState state;
    private final Path stateFile;
    private final boolean inGame;
    /** Applies a pending pick at once (the in-game screen); else the host applies it after loading. */
    Runnable apply = () -> {};
    int highlight, scene;
    private int active, scroll, maxScroll;

    // the last layout, in window coordinates; package-private for tests
    final List<GuideView.Rect> cards = new ArrayList<>(), pictures = new ArrayList<>(), chips = new ArrayList<>();
    GuideView.Rect button = new GuideView.Rect(0, 0, 0, 0), view = button;
    private boolean followHighlight; // only after the arrow keys: the page opens at its title

    PackPage(PackChoice choice, Path configDir, Path gameDir, PlayerState state, Path stateFile, boolean inGame, boolean newPlayer) {
        this.choice = choice;
        this.configDir = configDir;
        this.gameDir = gameDir;
        this.state = state;
        this.stateFile = stateFile;
        this.inGame = inGame;
        active = choice.activeIndex(selected());
        highlight = active >= 0 && !(newPlayer && !answered()) ? active : choice.defaultIndex();
    }

    /** The game's selected packs, with a pick that is still pending put in. */
    private List<String> selected() {
        List<String> list = PackChoice.readSelected(gameDir);
        String pending = PackChoice.pending(configDir);
        return pending == null ? list : choice.apply(list, pending);
    }

    boolean answered() {
        return choice.id().equals(state.packChoiceId);
    }

    /** The player chose option i. */
    void pick(int i) {
        highlight = i;
        active = i;
        store(choice.options().get(i).pack());
        PackChoice.setPending(configDir, choice.options().get(i).pack());
        apply.run();
    }

    /** The player continued past the page without a click: a new player gets the preselected one, else nothing changes. */
    void passed(boolean newPlayer) {
        if (answered()) return;
        if (newPlayer) pick(choice.defaultIndex());
        else store(active < 0 ? "" : choice.options().get(active).pack());
    }

    private void store(String pack) {
        state.packChoiceId = choice.id();
        state.packChoice = pack;
        state.save(stateFile);
    }

    /** In game the option that is in use cannot be picked again. */
    private boolean buttonEnabled() {
        return !inGame || highlight != active;
    }

    void move(int by) {
        highlight = Math.floorMod(highlight + by, choice.options().size());
        followHighlight = true;
    }

    void scene(int by) {
        if (!choice.scenes().isEmpty()) scene = Math.floorMod(scene + by, choice.scenes().size());
    }

    void scrollBy(double amount) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.round(amount * 40)));
    }

    /** A left click in the page; true when it confirmed the pick (the button). */
    boolean click(double x, double y) {
        if (button.contains(x, y)) {
            if (!buttonEnabled()) return false;
            pick(highlight);
            return true;
        }
        if (!view.contains(x, y)) return false;
        for (int i = 0; i < chips.size(); i++) {
            if (chips.get(i).contains(x, y)) {
                scene = i;
                return false;
            }
        }
        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i).contains(x, y)) {
                pick(i);
                return false;
            }
        }
        return false;
    }

    // ---- layout and drawing ----

    void draw(RenderBackend b, SitePage.Fonts fonts, int top, int w, int h, int mx, int my) {
        WikiTheme t = WikiTheme.site();
        Font body = fonts.body(), small = fonts.small(), nav = fonts.nav();
        view = new GuideView.Rect(0, top, w, Math.max(0, h - top - FOOT));
        int inner = w - 2 * PAD, n = choice.options().size();
        boolean compact = h < 640;
        int pad = compact ? 8 : CARD_PAD;
        int cols = (inner - (n - 1) * GAP) / n >= MIN_COL ? n : (inner - GAP) / 2 >= MIN_COL && n == 4 ? 2 : 1;
        int colW = Math.min(520, (inner - (cols - 1) * GAP) / cols);
        int gridX = (w - cols * colW - (cols - 1) * GAP) / 2;

        String heading = choice.title().isBlank() ? TITLE : choice.title();
        Font big = compact ? Assets.get().display(Assets.Display.H2, b.guiScale()) : fonts.title();
        if (big.width(heading) > inner) big = nav;
        List<String> titleLines = SiteDraw.wrap(big, heading, inner, 2);
        List<String> textLines = choice.text().isBlank() ? List.of() : SiteDraw.wrap(body, choice.text(), inner, 3);
        List<int[]> chipBoxes = chipBoxes(small, w, inner);
        int chipsH = chipBoxes.isEmpty() ? 0 : chipBoxes.get(chipBoxes.size() - 1)[1] + CHIP_H + GAP;
        int headH = 6 + titleLines.size() * big.lineHeight + textLines.size() * body.lineHeight + 4 + chipsH;

        int descLines = 1;
        for (PackChoice.Option o : choice.options()) descLines = Math.max(descLines, SiteDraw.wrap(small, o.text(), colW - 2 * pad, 3).size());
        // "In use" stands left of the name; where a name leaves no room for it, it gets a line under the name
        float widest = 0;
        for (PackChoice.Option o : choice.options()) widest = Math.max(widest, nav.width(o.name()));
        int useLine = widest + 2 * small.width("In use") + 8 > colW - 2 * pad ? small.lineHeight : 0;
        int overhead = 2 * pad + nav.lineHeight + useLine + descLines * small.lineHeight + 6;
        int picW = colW - 2 * pad, picH = picW * 9 / 16;
        if (cols == n) picH = Math.max(Math.min(picH, view.h() - headH - overhead - 8), Math.min(picH, 90)); // side by side fits without scrolling when it can
        int cardH = overhead + picH;
        int rows = (n + cols - 1) / cols;
        int total = headH + rows * cardH + (rows - 1) * GAP + 8;
        maxScroll = Math.max(0, total - view.h());
        if (followHighlight && maxScroll > 0 && highlight / cols > 0) scroll = headH + highlight / cols * (cardH + GAP) - GAP;
        else if (followHighlight) scroll = 0;
        followHighlight = false;
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        int spare = Math.max(0, view.h() - total) / 3; // room left over goes mostly below

        b.fill(0, top, w, h - top, t.background());
        b.pushScissor(0, view.y(), w, view.h());
        int y = top + 6 + spare - scroll;
        for (String line : titleLines) {
            big.drawCentred(b, line, 0, y, w, big.lineHeight, t.heading(), false);
            y += big.lineHeight;
        }
        for (String line : textLines) {
            body.drawCentred(b, line, 0, y, w, body.lineHeight, t.text2(), false);
            y += body.lineHeight;
        }
        y += 4;
        chips.clear();
        for (int i = 0; i < chipBoxes.size(); i++) {
            int[] c = chipBoxes.get(i);
            GuideView.Rect r = new GuideView.Rect(c[0], y + c[1], c[2], CHIP_H);
            chips.add(r);
            boolean on = i == scene, hover = r.contains(mx, my) && view.contains(mx, my);
            SiteDraw.framed(b, r.x(), r.y(), r.w(), r.h(), CHIP_H / 2f, on ? t.accentSoft() : hover ? t.surface3() : t.surface2(),
                    on ? t.accent() : SiteList.lineStrong(t));
            small.drawCentred(b, choice.scenes().get(i).name(), r.x(), r.y(), r.w(), r.h(), on ? t.heading() : t.text2(), false);
        }
        y += chipsH;
        cards.clear();
        pictures.clear();
        for (int i = 0; i < n; i++) {
            PackChoice.Option o = choice.options().get(i);
            GuideView.Rect r = new GuideView.Rect(gridX + i % cols * (colW + GAP), y + i / cols * (cardH + GAP), colW, cardH);
            cards.add(r);
            boolean chosen = i == highlight, hover = r.contains(mx, my) && view.contains(mx, my);
            if (chosen) SiteDraw.framed(b, r.x(), r.y(), r.w(), r.h(), 12, GOLD, GOLD);
            SiteDraw.framed(b, r.x() + (chosen ? FRAME : 0), r.y() + (chosen ? FRAME : 0), r.w() - (chosen ? 2 * FRAME : 0), r.h() - (chosen ? 2 * FRAME : 0), 10,
                    hover ? t.surface3() : t.surface2(), chosen ? GOLD : SiteList.lineStrong(t));
            int cy = r.y() + pad, tw = colW - 2 * pad;
            nav.drawCentred(b, GuideView.fit(nav, o.name(), tw - 2 * BADGE), r.x(), cy, r.w(), nav.lineHeight, t.heading(), false);
            if (chosen) badge(b, r.right() - pad - BADGE, cy + (nav.lineHeight - BADGE) / 2, t.surface2());
            cy += nav.lineHeight;
            if (i == active && (inGame || answered())) {
                if (useLine == 0) small.drawLeft(b, "In use", r.x() + pad, cy - nav.lineHeight, nav.lineHeight, GOLD);
                else small.drawCentred(b, "In use", r.x(), cy, r.w(), useLine, GOLD, false);
            }
            cy += useLine;
            for (String line : SiteDraw.wrap(small, o.text(), tw, 3)) {
                small.drawCentred(b, line, r.x(), cy, r.w(), small.lineHeight, t.text2(), false);
                cy += small.lineHeight;
            }
            GuideView.Rect pic = new GuideView.Rect(r.x() + pad, r.bottom() - pad - picH, picW, picH);
            pictures.add(pic);
            picture(b, t, o, pic);
        }
        b.popScissor();
        if (maxScroll > 0) {
            int th = Math.max(24, view.h() * view.h() / total);
            SiteDraw.rounded(b, w - 6, view.y() + (view.h() - th) * scroll / maxScroll, 4, th, 2, SiteList.lineStrong(t));
        }

        String name = choice.options().get(highlight).name();
        boolean enabled = buttonEnabled();
        String label = enabled ? "Use " + name : name + " is in use";
        int bw = Math.min(inner, Math.max(200, (int) Math.ceil(nav.width(label)) + 40));
        button = new GuideView.Rect((w - bw) / 2, h - FOOT + (FOOT - BUTTON_H) / 2, bw, BUTTON_H);
        boolean hover = enabled && button.contains(mx, my);
        SiteDraw.hline(b, 0, h - FOOT, w, t.line());
        SiteDraw.framed(b, button.x(), button.y(), button.w(), button.h(), 8, !enabled ? t.surface2() : hover ? t.emberHover() : t.ember(),
                !enabled ? SiteList.lineStrong(t) : hover ? t.emberHover() : t.ember());
        nav.drawCentred(b, GuideView.fit(nav, label, bw - 16), button.x(), button.y(), button.w(), button.h(), enabled ? t.emberText() : t.muted(), false);
    }

    /** The scene buttons as centred rows: x, row offset and width of each. */
    private List<int[]> chipBoxes(Font font, int w, int inner) {
        List<int[]> out = new ArrayList<>();
        int row = 0, width = 0, first = 0;
        for (PackChoice.Scene s : choice.scenes()) {
            int cw = Math.min(inner, (int) Math.ceil(font.width(s.name())) + 24);
            if (width > 0 && width + 8 + cw > inner) {
                centre(out, first, w, width);
                first = out.size();
                row += CHIP_H + 6;
                width = 0;
            }
            out.add(new int[] {width > 0 ? width + 8 : 0, row, cw});
            width += (width > 0 ? 8 : 0) + cw;
        }
        centre(out, first, w, width);
        return out;
    }

    private static void centre(List<int[]> boxes, int first, int w, int width) {
        for (int i = first; i < boxes.size(); i++) boxes.get(i)[0] += (w - width) / 2;
    }

    /** A gold disc with a check mark, BADGE px. */
    private static void badge(RenderBackend b, int x, int y, int ink) {
        SiteDraw.rounded(b, x, y, BADGE, BADGE, BADGE / 2f, GOLD);
        float s = b.guiScale(), px = 1f / s;
        int size = Math.round(BADGE * s), stroke = Math.max(2, Math.round(size * 0.13f));
        float x0 = size * 0.24f, x1 = size * 0.43f, x2 = size * 0.77f, y0 = size * 0.50f, y1 = size * 0.69f, y2 = size * 0.33f;
        for (int i = Math.round(x0); i <= Math.round(x2); i++) {
            float at = i < x1 ? y0 + (y1 - y0) * (i - x0) / (x1 - x0) : y1 + (y2 - y1) * (i - x1) / (x2 - x1);
            b.fill(x + i * px, y + Math.round(at - stroke / 2f) * px, px, stroke * px, ink);
        }
    }

    /**
     * The scene's picture, centred in its box on whole screen pixels: enlarged by a whole number when there is room, else
     * reduced with the area filter; a missing picture leaves the framed card.
     */
    private void picture(RenderBackend b, WikiTheme t, PackChoice.Option o, GuideView.Rect box) {
        RenderBackend.Texture tex = null;
        if (!choice.scenes().isEmpty() && !o.pictures().isEmpty()) {
            tex = Assets.texture(b, Branding.CONFIG_PREFIX + "pictures/" + o.pictures() + "/" + choice.scenes().get(scene).file());
        }
        if (tex == null) {
            SiteDraw.framed(b, box.x(), box.y(), box.w(), box.h(), 4, t.background(), SiteList.lineStrong(t));
            return;
        }
        float s = b.guiScale();
        int bw = (int) (box.w() * s), bh = (int) (box.h() * s);
        int k = Math.min(bw / tex.width(), bh / tex.height()), dw, dh;
        if (k >= 1) {
            dw = tex.width() * k;
            dh = tex.height() * k;
        } else {
            float f = Math.min(bw / (float) tex.width(), bh / (float) tex.height());
            dw = Math.max(1, Math.round(tex.width() * f));
            dh = Math.max(1, Math.round(tex.height() * f));
            String path = Branding.CONFIG_PREFIX + "pictures/" + o.pictures() + "/" + choice.scenes().get(scene).file();
            tex = Assets.texture(b, path, dw, dh);
        }
        float x = Math.round(box.x() * s + (bw - dw) / 2f) / s, y = Math.round(box.y() * s + (bh - dh) / 2f) / s;
        b.blit(tex, x, y, dw / s, dh / s, 0, 0, 1, 1, Palette.WHITE);
    }
}
