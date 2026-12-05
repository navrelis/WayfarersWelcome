package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The wiki's header bar, laid out like the website's: the pack's logo ({@link Branding}, Nytheria's by default) on the left, the section menus in the middle, then
 * back/forward, the search pill, the settings gear and the ember button (Close in game, Continue at boot). Narrow windows first
 * tighten the gaps and drop the arrows (mouse buttons 4/5 and Alt+arrows still navigate), then fold the menus into one "Menu",
 * then shrink the search to an icon and drop the wordmark. Pure layout plus drawing.
 */
final class SiteHeader {
    /** CSS px from the site's style.css: --header-h, --gutter, .icon-btn, .brand-mark; the wordmark 136 px wide (.brand-word). */
    static final int H = 64, GUTTER = 24, BUTTON_H = 40, ARROW_W = 28, SEARCH_W = 168, ICON = 40, LOGO = 38, WORDMARK_H = 25;
    /** .header-inner max-width 1400 (the bar's contents sit in it, centred); a menu item (.hub-nav a + .hub-trigger) is 36 high. */
    static final int WRAP = 1400, MENU_H = 36, TRIGGER_W = 28;
    /** The site's hub labels (generator HUB_LABELS) where they differ from the section names of the bundle. */
    private static final Map<String, String> HUB_LABELS = Map.of("Server", "Install & server");
    /**
     * The pack name drawn where the wordmark sits when a pack has its own logo but no wordmark image: the display face, its
     * capitals centred in the wordmark's height.
     */
    private static final float WORD_SIZE = 28;

    enum Part { NONE, LOGO, MENU_LABEL, MENU, BACK, FORWARD, SEARCH, SETTINGS, CLOSE }

    /**
     * A clickable part; index: the section of a MENU or MENU_LABEL part, -1 for the folded "Menu". A menu item is a MENU_LABEL
     * (a click opens the section's landing page, like the site's hub link) and a MENU part (the chevron: opens the dropdown) side
     * by side; the folded "Menu" is one MENU part. {@link #menuRect} is the whole item.
     */
    record Hit(Part part, int index, GuideView.Rect rect) {}

    /** What the right-hand ember button says and whether it can be pressed; fraction 0..1 fills it while loading, -1 none. */
    record Action(String label, boolean enabled, float fraction) {}

    final List<String> sections;
    final List<Hit> hits = new ArrayList<>();
    /**
     * 0: everything; 1: menus folded into "Menu"; 2: also the search as an icon and no wordmark; 3 (the site's phone bar):
     * also no back/forward arrows, a 34 px logo, 36 px buttons, tighter gaps and a short ember button.
     */
    int level;
    GuideView.Rect logo, search, back, forward, gear, close;
    private int width = -1;
    private float scale = -1;
    private String closeWidest = "";
    /** Level 0 to 2 with the gaps between logo, menus and tools shrunk from 24 to 8 px (tried before folding more). */
    private boolean tight;
    /** Level 0 with the back/forward arrows dropped (tried before folding the menus). */
    private boolean noArrows;
    /** Whether the back/forward arrows are shown and clickable in the current layout. */
    private boolean arrows;
    /** The site's compact hub nav (item padding 9, text 14.4 px): always below 1280 CSS px, a last try before folding above. */
    private Font menuNav;
    /** A menu item's side padding: 12 px, or 9 px in the compact hub nav. */
    private int pad = 12;

    SiteHeader(List<String> sections) {
        this.sections = sections;
    }

    /**
     * Lays the bar out for this window width (cheap when unchanged). closeWidest: the longest label the ember button will show.
     */
    void layout(int w, float guiScale, Font nav, Font body, String closeWidest) {
        if (w == width && guiScale == scale && closeWidest.equals(this.closeWidest)) return;
        width = w;
        scale = guiScale;
        this.closeWidest = closeWidest;
        for (level = 0; level < 3; level++) {
            // level 0: gaps 24, gaps 8, no arrows, no arrows + gaps 8, then (from 1280 up) the compact hub metrics with gaps 8 as a last try
            for (int step = 0; step < (level > 0 ? 2 : w < 1280 ? 4 : 5); step++) {
                tight = step % 2 == 1 || step == 4;
                noArrows = level == 0 && step >= 2;
                boolean compact = w < 1280 || step == 4;
                pad = compact ? 9 : 12;
                menuNav = step == 4 ? Assets.get().display(Assets.Display.NAV, 14.4f, guiScale) : nav;
                if (place(nav, body)) return;
            }
        }
        tight = false;
        noArrows = false;
        pad = w < 1280 ? 9 : 12;
        menuNav = nav;
        place(nav, body);
    }

    /** The site's label of a section in the menu bar ("Server" is "Install & server"). */
    static String label(String section) {
        return HUB_LABELS.getOrDefault(section, section);
    }

    /** The ember button's text while loading: the room is that of "Continue", so "Loading 45%" shows as "45%". */
    private String shortLabel(String label) {
        return label.startsWith("Loading") ? label.substring("Loading".length()).strip() : label;
    }

    /** One try at the current level: true if everything fits. */
    private boolean place(Font nav, Font body) {
        hits.clear();
        boolean phone = level >= 3;
        int btn = phone ? ICON - 4 : BUTTON_H, mark = phone ? LOGO - 4 : LOGO, gap = phone ? 10 : tight ? 8 : 24, tools = phone ? 2 : 6;
        int y = (H - btn) / 2;
        int x = Math.max(GUTTER, (width - WRAP) / 2 + GUTTER);
        int logoW = mark + (level < 2 ? 10 + wordmarkWidth(Branding.get()) : 0);
        logo = new GuideView.Rect(x, (H - mark) / 2, logoW, mark);
        hits.add(new Hit(Part.LOGO, 0, logo));

        int right = width - x;
        int closeW = (int) Math.ceil(nav.width(closeWidest.startsWith("Loading") ? "Continue" : closeWidest)) + (phone ? 24 : 36);
        close = new GuideView.Rect(right - closeW, y, closeW, btn);
        gear = new GuideView.Rect(close.x() - tools - btn, y, btn, btn);
        int searchW = level < 2 ? SEARCH_W : btn;
        search = new GuideView.Rect(gear.x() - tools - searchW, y, searchW, btn);
        arrows = !phone && !noArrows;
        forward = new GuideView.Rect(search.x() - tools - ARROW_W, y, ARROW_W, btn);
        back = new GuideView.Rect(forward.x() - ARROW_W, y, ARROW_W, btn);
        if (arrows) {
            hits.add(new Hit(Part.BACK, 0, back));
            hits.add(new Hit(Part.FORWARD, 0, forward));
        }
        hits.add(new Hit(Part.SEARCH, 0, search));
        hits.add(new Hit(Part.SETTINGS, 0, gear));
        hits.add(new Hit(Part.CLOSE, 0, close));

        // the menus, centred in the room between the logo and the tools (like the site's hub nav)
        int toolsLeft = arrows ? back.x() : search.x(), from = logo.right() + gap, to = toolsLeft - gap;
        List<Integer> widths = new ArrayList<>();
        List<String> labels = level == 0 ? sections.stream().map(SiteHeader::label).toList() : List.of("Menu");
        int total = 0;
        for (String s : labels) {
            int iw = itemWidth(menuNav, s);
            widths.add(iw);
            total += iw;
        }
        total += 2 * Math.max(0, labels.size() - 1);
        if (total > to - from && !phone) return false;
        int my = (H - MENU_H) / 2, mx = from + Math.max(0, (to - from - total) / 2);
        for (int i = 0; i < labels.size(); i++) {
            if (level == 0) {
                hits.add(new Hit(Part.MENU_LABEL, i, new GuideView.Rect(mx, my, widths.get(i) - TRIGGER_W, MENU_H)));
                hits.add(new Hit(Part.MENU, i, new GuideView.Rect(mx + widths.get(i) - TRIGGER_W, my, TRIGGER_W, MENU_H)));
            } else {
                hits.add(new Hit(Part.MENU, -1, new GuideView.Rect(mx, my, widths.get(i), MENU_H)));
            }
            mx += widths.get(i) + 2;
        }
        return phone || logo.right() <= toolsLeft;
    }

    /** The wordmark's width: the image at the wordmark height, or the pack name in the display face. */
    private int wordmarkWidth(Branding brand) {
        if (brand.wordmark() != null) return Math.round(WORDMARK_H * brand.wordmarkAspect());
        return (int) Math.ceil(wordmarkFont(scale).width(brand.packName()));
    }

    private static Font wordmarkFont(float guiScale) {
        return Assets.get().display(Assets.Display.H2, WORD_SIZE, guiScale);
    }

    private int itemWidth(Font nav, String label) {
        return (int) Math.ceil(nav.width(label)) + pad + 2 + TRIGGER_W; // .hub-nav a padding | label | 4 - 2 | .hub-trigger 28
    }

    /** The part under a point (the logo, a menu, a button), or a NONE hit. */
    Hit hitAt(double x, double y) {
        if (y < 0 || y >= H) return new Hit(Part.NONE, 0, null);
        for (Hit h : hits) if (h.rect().contains(x, y)) return h;
        return new Hit(Part.NONE, 0, null);
    }

    /** The whole menu item of a section (-1: the folded "Menu"): its label and chevron together, or null. */
    GuideView.Rect menuRect(int index) {
        GuideView.Rect item = null;
        for (Hit h : hits) {
            if ((h.part() != Part.MENU && h.part() != Part.MENU_LABEL) || h.index() != index) continue;
            GuideView.Rect r = h.rect();
            item = item == null ? r : new GuideView.Rect(Math.min(item.x(), r.x()), item.y(), item.w() + r.w(), item.h());
        }
        return item;
    }

    /**
     * openMenu: the section index whose dropdown is open, -1 the folded "Menu", Integer.MIN_VALUE none. active: the section of
     * the page that is shown (underlined), or -1.
     */
    void draw(RenderBackend b, WikiTheme t, Font nav, Font body, Font label, int openMenu, int active, boolean canBack, boolean canForward,
            Action action, int mx, int my) {
        b.fill(0, 0, width, H, SiteDraw.over(WikiTheme.alpha(t.background(), 0xD6), t.background()));
        SiteDraw.hline(b, 0, H - 1f / b.guiScale(), width, SiteDraw.over(t.line(), t.background()));

        Branding brand = Branding.get();
        RenderBackend.Texture icon = Assets.texture(b, brand.logo(), Math.round(LOGO * b.guiScale()), Math.round(LOGO * b.guiScale()));
        if (icon != null) b.blit(icon, logo.x(), logo.y(), LOGO, LOGO, 0, 0, 1, 1, Palette.WHITE);
        if (level < 2) {
            int ww = wordmarkWidth(brand);
            if (brand.wordmark() == null) {
                wordmarkFont(b.guiScale()).drawLeft(b, brand.packName(), logo.x() + LOGO + 10, (H - WORDMARK_H) / 2f, WORDMARK_H, t.heading());
            } else {
                RenderBackend.Texture wm = Assets.texture(b, brand.wordmark(), Math.round(ww * b.guiScale()), Math.round(WORDMARK_H * b.guiScale()));
                if (wm != null) b.blit(wm, logo.x() + LOGO + 10, (H - WORDMARK_H) / 2f, ww, WORDMARK_H, 0, 0, 1, 1, Palette.WHITE);
            }
        }

        for (Hit h : hits) {
            if (h.part() != Part.MENU) continue;
            GuideView.Rect r = menuRect(h.index());
            boolean open = openMenu == h.index(), hover = r.contains(mx, my);
            if (open || hover) SiteDraw.rounded(b, r.x(), r.y(), r.w(), r.h(), r.h() / 2f, t.surface2());
            String s = h.index() < 0 ? "Menu" : label(sections.get(h.index()));
            int ink = open || hover || h.index() == active ? t.heading() : t.text2();
            menuNav.drawLeft(b, s, r.x() + pad, r.y(), r.h(), ink);
            float cw = menuNav.width(s);
            SiteDraw.chevron(b, r.x() + pad + cw + 2 + 13, r.y() + r.h() / 2f + (open ? -1.5f : 1.5f), 8, open ? 'u' : 'd', ink);
            if (h.index() >= 0 && h.index() == active) {
                SiteDraw.rounded(b, r.x() + pad, r.bottom() - 5, (float) Math.ceil(cw), 2, 1, t.accent());
            }
        }

        if (arrows) {
            arrow(b, t, back, 'l', canBack, mx, my);
            arrow(b, t, forward, 'r', canForward, mx, my);
        }
        drawSearch(b, t, label, mx, my);

        // the settings gear: a ghost button
        boolean gh = gear.contains(mx, my);
        SiteDraw.framed(b, gear.x(), gear.y(), gear.w(), gear.h(), gear.h() / 2f, gh ? t.surface2() : SiteDraw.over(WikiTheme.alpha(t.background(), 0xD6), t.background()),
                SiteDraw.over(gh ? t.accent() : SiteList.lineStrong(t), t.background()));
        gearIcon(b, gear.x() + gear.w() / 2, gear.y() + gear.h() / 2, gh ? t.heading() : t.text2());

        // the ember pill: Close, Continue, or the loading progress
        boolean ch = action.enabled() && close.contains(mx, my);
        if (action.enabled()) {
            SiteDraw.rounded(b, close.x(), close.y(), close.w(), close.h(), close.h() / 2f, ch ? t.emberHover() : t.ember());
            b.fill(close.x() + close.h() / 2f, close.bottom() - 1, close.w() - close.h(), 1, SiteDraw.alpha(t.emberShade(), 0.45f));
        } else {
            SiteDraw.rounded(b, close.x(), close.y(), close.w(), close.h(), close.h() / 2f, t.surface3());
            if (action.fraction() > 0) {
                int fw = Math.round((close.w() - 2) * Math.min(1, action.fraction()));
                b.pushScissor(close.x(), close.y(), 1 + fw, close.h());
                SiteDraw.rounded(b, close.x(), close.y(), close.w(), close.h(), close.h() / 2f, SiteDraw.alpha(t.ember(), 0.35f));
                b.popScissor();
            }
        }
        nav.drawCentred(b, shortLabel(action.label()), close.x(), close.y(), close.w(), close.h(), action.enabled() ? t.emberText() : t.text2(), false);
    }

    private static void arrow(RenderBackend b, WikiTheme t, GuideView.Rect r, char dir, boolean enabled, int mx, int my) {
        boolean hover = enabled && r.contains(mx, my);
        if (hover) SiteDraw.rounded(b, r.x(), r.y(), r.w(), r.h(), r.h() / 2f, t.surface2());
        int ink = enabled ? hover ? t.heading() : t.text2() : SiteDraw.alpha(t.text2(), 0.28f);
        SiteDraw.chevron(b, r.x() + r.w() / 2f + (dir == 'l' ? -1.5f : 1.5f), r.y() + r.h() / 2f, 10, dir, ink);
    }

    /** The pill that opens the search modal: "Search" and Ctrl K, or only the magnifier from level 2. */
    private void drawSearch(RenderBackend b, WikiTheme t, Font label, int mx, int my) {
        Font body = Assets.get().body(14.4f, 14.4f * 1.3f, b.guiScale()); // .icon-btn .9rem
        GuideView.Rect r = search;
        int bg = SiteDraw.over(WikiTheme.alpha(t.background(), 0xD6), t.background());
        SiteDraw.framed(b, r.x(), r.y(), r.w(), r.h(), r.h() / 2f, r.contains(mx, my) ? t.surface2() : bg, SiteDraw.over(SiteList.lineStrong(t), t.background()));
        boolean icon = level >= 2;
        magnifier(b, r.x() + (icon ? (r.w() - 14) / 2f : 14), r.y() + (r.h() - 14) / 2f, t.muted(), bg);
        if (icon) return;
        body.drawLeft(b, "Search", r.x() + 38, r.y(), r.h(), t.muted());
        String key = "Ctrl K";
        int kw = (int) Math.ceil(label.width(key)) + 14;
        int kx = r.right() - 8 - kw;
        SiteDraw.framed(b, kx, r.y() + 8, kw, r.h() - 16, 5, bg, SiteDraw.over(WikiTheme.alpha(t.line(), 0x4D), bg));
        label.drawCentred(b, key, kx, r.y() + 8, kw, r.h() - 16, t.keyText(), false);
    }

    /** A gear centred on a GUI px point, drawn per screen pixel: 8 teeth round a ring with a hole, about 20 px across. */
    static void gearIcon(RenderBackend b, float cx, float cy, int ink) {
        float s = b.guiScale();
        float px = 1f / s, body = 7.3f * s, tip = 10f * s, hole = 3.5f * s, tooth = 2.1f * s;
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

    /** A magnifying glass of 14 px: a ring of 10 px and a short handle. */
    private static void magnifier(RenderBackend b, float x, float y, int ink, int bg) {
        float s = b.guiScale(), px = 1f / s;
        int t = Math.max(1, Math.round(s * 1.8f));
        SiteDraw.rounded(b, x, y, 10, 10, 5, ink);
        SiteDraw.rounded(b, x + t * px, y + t * px, 10 - 2 * t * px, 10 - 2 * t * px, 5, bg);
        for (int i = 0, n = Math.round(4.5f * s); i < n; i++) b.fill(x + 8.5f + i * px, y + 8.5f + i * px, t * px, t * px, ink);
    }

    /** The box for a dropdown under a header part: left-aligned with it, kept inside the window. */
    GuideView.Rect dropdownBox(GuideView.Rect under, int w) {
        int x = Math.max(GUTTER, Math.min(under.x(), width - GUTTER - w));
        return new GuideView.Rect(x, H + 4, w, 0);
    }
}
