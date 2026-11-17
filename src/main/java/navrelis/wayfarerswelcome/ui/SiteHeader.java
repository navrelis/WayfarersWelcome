package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The wiki's header bar, laid out like the website's: the Nytheria logo on the left, the section menus in the middle, then
 * back/forward, the search pill, the settings gear and the ember button (Close in game, Continue at boot). Narrow windows first
 * fold the menus into one "Menu", then shrink the search to an icon and drop the wordmark. Pure layout plus drawing.
 */
final class SiteHeader {
    static final int H = 24, GUTTER = 8, BUTTON_H = 16, ARROW_W = 12, SEARCH_W = 84, ICON = 16, LOGO = 14, WORDMARK_H = 9;
    private static final String ICON_PATH = "/assets/wayfarerswelcome/icon.png", WORDMARK = Assets.ROOT + "textures/wordmark.png";
    private static final int WORDMARK_W = Math.round(WORDMARK_H * 319 / 59f);

    enum Part { NONE, LOGO, MENU, BACK, FORWARD, SEARCH, SETTINGS, CLOSE }

    /** A clickable part; index: the section of a MENU part, -1 for the folded "Menu". */
    record Hit(Part part, int index, GuideView.Rect rect) {}

    /** What the right-hand ember button says and whether it can be pressed; fraction 0..1 fills it while loading, -1 none. */
    record Action(String label, boolean enabled, float fraction) {}

    final List<String> sections;
    final List<Hit> hits = new ArrayList<>();
    /** 0: everything; 1: menus folded into "Menu"; 2: also the search as an icon and no wordmark. */
    int level;
    /** Level 2 with the search field focused: the field takes the room of the menu and the arrows. */
    boolean searchWide;
    GuideView.Rect logo, search, back, forward, gear, close;
    private int width = -1, scale = -1;
    private String closeWidest = "";
    private boolean searchOpen;

    SiteHeader(List<String> sections) {
        this.sections = sections;
    }

    /**
     * Lays the bar out for this window width (cheap when unchanged). closeWidest: the longest label the ember button will show.
     * searchOpen: the search field has focus (a level 2 bar then widens the icon into the field).
     */
    void layout(int w, int guiScale, Font nav, Font body, String closeWidest, boolean searchOpen) {
        if (w == width && guiScale == scale && closeWidest.equals(this.closeWidest) && searchOpen == this.searchOpen) return;
        width = w;
        scale = guiScale;
        this.closeWidest = closeWidest;
        this.searchOpen = searchOpen;
        for (level = 0; level < 2; level++) if (place(nav, body)) return;
        place(nav, body);
    }

    /** One try at the current level: true if everything fits. */
    private boolean place(Font nav, Font body) {
        hits.clear();
        int y = (H - BUTTON_H) / 2;
        int x = GUTTER;
        int logoW = LOGO + (level < 2 ? 4 + WORDMARK_W : 0);
        logo = new GuideView.Rect(x, (H - LOGO) / 2, logoW, LOGO);
        hits.add(new Hit(Part.LOGO, 0, logo));

        int right = width - GUTTER;
        int closeW = (int) Math.ceil(nav.width(closeWidest)) + 16;
        close = new GuideView.Rect(right - closeW, y, closeW, BUTTON_H);
        gear = new GuideView.Rect(close.x() - 4 - BUTTON_H, y, BUTTON_H, BUTTON_H);
        int searchW = level < 2 ? SEARCH_W : ICON;
        search = new GuideView.Rect(gear.x() - 6 - searchW, y, searchW, BUTTON_H);
        forward = new GuideView.Rect(search.x() - 4 - ARROW_W, y, ARROW_W, BUTTON_H);
        back = new GuideView.Rect(forward.x() - ARROW_W, y, ARROW_W, BUTTON_H);
        searchWide = level == 2 && searchOpen;
        if (searchWide) {
            int from = logo.right() + 8;
            search = new GuideView.Rect(from, y, gear.x() - 6 - from, BUTTON_H);
        } else {
            hits.add(new Hit(Part.BACK, 0, back));
            hits.add(new Hit(Part.FORWARD, 0, forward));
        }
        hits.add(new Hit(Part.SEARCH, 0, search));
        hits.add(new Hit(Part.SETTINGS, 0, gear));
        hits.add(new Hit(Part.CLOSE, 0, close));

        // the menus, centred in the room between the logo and the tools (like the site's hub nav)
        int from = logo.right() + 8, to = back.x() - 6;
        List<Integer> widths = new ArrayList<>();
        List<String> labels = searchWide ? List.of() : level == 0 ? sections : List.of("Menu");
        int total = 0;
        for (String s : labels) {
            int iw = itemWidth(nav, s);
            widths.add(iw);
            total += iw;
        }
        total += Math.max(0, labels.size() - 1);
        if (total > to - from && level < 2) return false;
        int mx = from + Math.max(0, (to - from - total) / 2);
        for (int i = 0; i < labels.size(); i++) {
            hits.add(new Hit(Part.MENU, level == 0 ? i : -1, new GuideView.Rect(mx, y, widths.get(i), BUTTON_H)));
            mx += widths.get(i) + 1;
        }
        return level == 2 || logo.right() <= back.x();
    }

    static int itemWidth(Font nav, String label) {
        return (int) Math.ceil(nav.width(label)) + 5 + 3 + 5 + 4;
    }

    /** The part under a point (the logo, a menu, a button), or a NONE hit. */
    Hit hitAt(double x, double y) {
        if (y < 0 || y >= H) return new Hit(Part.NONE, 0, null);
        for (Hit h : hits) if (h.rect().contains(x, y)) return h;
        return new Hit(Part.NONE, 0, null);
    }

    GuideView.Rect menuRect(int index) {
        for (Hit h : hits) if (h.part() == Part.MENU && h.index() == index) return h.rect();
        return null;
    }

    /**
     * openMenu: the section index whose dropdown is open, -1 the folded "Menu", Integer.MIN_VALUE none. active: the section of
     * the page that is shown (underlined), or -1.
     */
    void draw(RenderBackend b, WikiTheme t, Font nav, Font body, Font label, int openMenu, int active, boolean canBack, boolean canForward,
            TextField field, Action action, int mx, int my, float dt) {
        b.fill(0, 0, width, H, SiteDraw.over(0xD60B0E1F, t.background()));
        SiteDraw.hline(b, 0, H - 1f / b.guiScale(), width, SiteDraw.over(t.line(), t.background()));

        RenderBackend.Texture icon = Assets.texture(b, ICON_PATH, LOGO * b.guiScale(), LOGO * b.guiScale());
        if (icon != null) b.blit(icon, logo.x(), logo.y(), LOGO, LOGO, 0, 0, 1, 1, Palette.WHITE);
        if (level < 2) {
            RenderBackend.Texture wm = Assets.texture(b, WORDMARK, WORDMARK_W * b.guiScale(), WORDMARK_H * b.guiScale());
            if (wm != null) b.blit(wm, logo.x() + LOGO + 4, (H - WORDMARK_H) / 2, WORDMARK_W, WORDMARK_H, 0, 0, 1, 1, Palette.WHITE);
        }

        for (Hit h : hits) {
            if (h.part() != Part.MENU) continue;
            GuideView.Rect r = h.rect();
            boolean open = openMenu == h.index(), hover = r.contains(mx, my);
            if (open || hover) SiteDraw.rounded(b, r.x(), r.y(), r.w(), r.h(), r.h() / 2f, t.surface2());
            String s = h.index() < 0 ? "Menu" : sections.get(h.index());
            int ink = open || hover || h.index() == active ? t.heading() : t.text2();
            nav.drawLeft(b, s, r.x() + 5, r.y(), r.h(), ink);
            float cw = nav.width(s);
            SiteDraw.chevron(b, r.x() + 5 + cw + 3 + 2, r.y() + r.h() / 2f + (open ? -0.5f : 0.5f), 4, open ? 'u' : 'd', ink);
            if (h.index() >= 0 && h.index() == active) {
                b.fill(r.x() + 5, r.bottom() - 1, (float) Math.ceil(cw), 1, t.accent());
            }
        }

        if (!searchWide) {
            arrow(b, t, back, 'l', canBack, mx, my);
            arrow(b, t, forward, 'r', canForward, mx, my);
        }
        drawSearch(b, t, body, label, field, mx, my, dt);

        // the settings gear: a ghost button
        boolean gh = gear.contains(mx, my);
        SiteDraw.framed(b, gear.x(), gear.y(), gear.w(), gear.h(), 4, gh ? t.surface2() : SiteDraw.over(0xD60B0E1F, t.background()),
                SiteDraw.over(gh ? t.accent() : SiteList.lineStrong(t), t.background()));
        gearIcon(b, gear.x() + gear.w() / 2, gear.y() + gear.h() / 2, gh ? t.heading() : t.text2());

        // the ember pill: Close, Continue, or the loading progress
        boolean ch = action.enabled() && close.contains(mx, my);
        if (action.enabled()) {
            SiteDraw.rounded(b, close.x(), close.y(), close.w(), close.h(), 4, ch ? SiteDraw.EMBER_HOVER : t.ember());
            b.fill(close.x() + 3, close.bottom() - 1, close.w() - 6, 1, SiteDraw.alpha(0xFF923214, 0.45f));
        } else {
            SiteDraw.rounded(b, close.x(), close.y(), close.w(), close.h(), 4, t.surface3());
            if (action.fraction() > 0) {
                int fw = Math.round((close.w() - 2) * Math.min(1, action.fraction()));
                b.pushScissor(close.x(), close.y(), 1 + fw, close.h());
                SiteDraw.rounded(b, close.x(), close.y(), close.w(), close.h(), 4, SiteDraw.alpha(t.ember(), 0.35f));
                b.popScissor();
            }
        }
        nav.drawCentred(b, action.label(), close.x(), close.y(), close.w(), close.h(), action.enabled() ? SiteDraw.EMBER_TEXT : t.text2(), false);
    }

    private static void arrow(RenderBackend b, WikiTheme t, GuideView.Rect r, char dir, boolean enabled, int mx, int my) {
        boolean hover = enabled && r.contains(mx, my);
        if (hover) SiteDraw.rounded(b, r.x(), r.y() + 2, r.w(), r.h() - 4, 6, t.surface2());
        int ink = enabled ? hover ? t.heading() : t.text2() : SiteDraw.alpha(t.text2(), 0.28f);
        SiteDraw.chevron(b, r.x() + r.w() / 2f + (dir == 'l' ? -0.5f : 0.5f), r.y() + r.h() / 2f, 5, dir, ink);
    }

    private void drawSearch(RenderBackend b, WikiTheme t, Font body, Font label, TextField field, int mx, int my, float dt) {
        GuideView.Rect r = search;
        boolean hover = r.contains(mx, my) || field.focused();
        int bg = field.focused() ? t.surface() : SiteDraw.over(0xD60B0E1F, t.background());
        SiteDraw.framed(b, r.x(), r.y(), r.w(), r.h(), r.h() / 2f, hover && !field.focused() ? t.surface2() : bg,
                SiteDraw.over(field.focused() ? t.accent() : SiteList.lineStrong(t), t.background()));
        boolean icon = level == 2 && !searchWide;
        magnifier(b, r.x() + (icon ? (r.w() - 5) / 2 : 6), r.y() + (r.h() - 5) / 2, field.focused() ? t.accent() : t.muted(), bg);
        if (icon) return;
        if (field.focused() || !field.text().isEmpty()) {
            field.renderText(b, body, r.x() + 9, r.y(), r.w() - 11, r.h(), dt, t.text(), t.muted());
            return;
        }
        body.drawLeft(b, "Search", r.x() + 14, r.y(), r.h(), t.muted());
        String key = "Ctrl K";
        int kw = (int) Math.ceil(label.width(key)) + 6;
        int kx = r.right() - 4 - kw;
        SiteDraw.framed(b, kx, r.y() + 4, kw, r.h() - 8, 1.5f, bg, SiteDraw.over(0x4DBBCEF3, bg));
        label.drawCentred(b, key, kx, r.y() + 4, kw, r.h() - 8, 0xFFA9B1D6, false);
    }

    /** A gear centred on a GUI px point, drawn per screen pixel: 8 teeth round a ring with a hole, about 9 GUI px across. */
    static void gearIcon(RenderBackend b, float cx, float cy, int ink) {
        int s = b.guiScale();
        float px = 1f / s, body = 3.3f * s, tip = 4.6f * s, hole = 1.6f * s, tooth = 0.95f * s;
        int r = (int) Math.ceil(tip);
        for (int j = -r; j < r; j++) {
            int from = Integer.MIN_VALUE;
            for (int i = -r; i <= r; i++) {
                boolean on = i < r && gearPixel(i + 0.5f, j + 0.5f, body, tip, hole, tooth);
                if (on && from == Integer.MIN_VALUE) from = i;
                if (!on && from != Integer.MIN_VALUE) {
                    b.fill(cx + from * px, cy + j * px, (i - from) * px, px, ink);
                    from = Integer.MIN_VALUE;
                }
            }
        }
    }

    /** Whether the screen pixel centre (dx, dy from the gear's centre) is part of the gear. */
    static boolean gearPixel(float dx, float dy, float body, float tip, float hole, float tooth) {
        float d = (float) Math.hypot(dx, dy);
        if (d <= hole || d > tip) return false;
        if (d <= body) return true;
        double step = Math.PI / 4, a = Math.atan2(dy, dx);
        double off = Math.abs(a - Math.round(a / step) * step); // to the nearest of the 8 tooth axes
        return d * Math.sin(off) <= tooth;
    }

    /** A small magnifying glass: a ring of 5 GUI px and a short handle. */
    private static void magnifier(RenderBackend b, float x, float y, int ink, int bg) {
        float px = 1f / b.guiScale();
        int t = Math.max(1, Math.round(b.guiScale() * 0.6f));
        SiteDraw.rounded(b, x, y, 4, 4, 2, ink);
        SiteDraw.rounded(b, x + t * px, y + t * px, 4 - 2 * t * px, 4 - 2 * t * px, 2, bg);
        for (int i = 1; i <= Math.max(2, b.guiScale()); i++) b.fill(x + 3 + i * px, y + 3 + i * px, t * px, t * px, ink);
    }

    /** The box for a dropdown under a header part: left-aligned with it (kept inside the window), right-aligned for the search. */
    GuideView.Rect dropdownBox(GuideView.Rect under, int w, boolean alignRight) {
        int x = alignRight ? under.right() - w : under.x();
        x = Math.max(GUTTER, Math.min(x, width - GUTTER - w));
        return new GuideView.Rect(x, H + 2, w, 0);
    }
}
