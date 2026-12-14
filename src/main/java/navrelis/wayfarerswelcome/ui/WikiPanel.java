package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiLink;
import navrelis.wayfarerswelcome.content.wiki.WikiSearch;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The wiki reader over the whole window, laid out like the website (nytheria.pages.dev): the header bar ({@link SiteHeader}:
 * logo, section menus, back/forward, search, the settings gear, the ember button), and under it the page ({@link SitePage}) that
 * scrolls, with its dropdowns ({@link SiteList}) on top. History is {@link WikiNav}. Layout, input and drawing only: no
 * Minecraft classes. The guide view owns the mascot, the speech bubble and the sounds ({@link Listener}).
 */
final class WikiPanel {
    interface Listener {
        /** The gear was pressed: the guide toggles its settings card. */
        void settings();

        /** A page was opened (a click, a link, or history): the guide plays a sound and shows the summary in the bubble. */
        void opened(String slug, String title, String summary, boolean byHistory);

        /** An address for the browser. */
        void external(String url);

        /** What the ember button says (Close in game; Continue or the load progress at boot). */
        SiteHeader.Action action();

        /** The ember button was pressed while enabled. */
        void close();
    }

    /** A page the guide draws itself instead of a document: from "top" down, over the whole width. */
    interface Custom {
        void draw(RenderBackend b, SitePage.Fonts fonts, int top, int w, int h, int mx, int my);
    }

    private String customSlug;
    private Custom customPage;

    void custom(String slug, Custom page) {
        customSlug = slug;
        customPage = page;
    }

    static final String HOME = "index";
    static final int SEARCH_MAX = 30, SCROLL_W = 10, LINE = WikiLayout.LINE;
    private static final int SEARCH_LENGTH = 60, NO_MENU = Integer.MIN_VALUE;
    private static final int KEY_K = 75, CTRL = 2, ALT = 4;
    private static final List<SiteList.Row> PREPARING = List.of(new SiteList.Row(SiteList.Kind.INFO, "", "Loading the search index...", null, null, ""));
    private static WikiIndex bundle, custom;
    private static Path customDir;

    private final WikiIndex index;
    private final Listener listener;
    private final WikiNav nav = new WikiNav();
    /** The query; it has the focus exactly while the search modal is open. */
    final TextField field; // package-private for tests
    private final SiteSearchModal modal = new SiteSearchModal();
    final SiteHeader header; // package-private for tests
    private volatile WikiSearch search;
    private boolean searchStarted;
    private List<SiteList.Row> results = List.of();
    private String resultsFor;

    SitePage page; // package-private for tests
    int scroll; // package-private for tests
    /** Height (GUI px) of the guide's boot strip under the header, 0 in game; the page starts under it and its clicks are the guide's. */
    private int band;
    /** The section whose dropdown is open, -1 the folded "Menu", NO_MENU none; sectionMenu: the section bar's page list. */
    int openMenu = NO_MENU; // package-private for tests
    boolean sectionMenu; // package-private for tests
    private SiteDropdown dropdown;
    private String dropdownKey;
    private int width, height, measure;
    private float scale = -1;
    private SitePage.Fonts fonts;
    private int pendingScroll = -1;
    private String pendingAnchor;
    private boolean draggingThumb;

    /** search: null builds it on a background thread the first time it is needed. */
    WikiPanel(WikiIndex index, WikiSearch search, Listener listener) {
        this.index = index;
        this.search = search;
        this.listener = listener;
        field = new TextField(SEARCH_LENGTH, index.mods().isEmpty() ? "Search pages..." : "Search pages and mods...");
        List<String> names = new ArrayList<>();
        for (WikiIndex.Section s : index.sections()) names.add(s.name());
        header = new SiteHeader(names);
    }

    /**
     * The wiki the branding asks for ({@code "wiki"} in welcome.json): the bundle in the jar (loaded once), none (empty), or the
     * pack's own bundle in config/wayfarerswelcome/wiki/ (empty, as none, when its index is missing or broken).
     */
    static synchronized WikiIndex bundle() {
        Branding b = Branding.get();
        switch (b.wiki()) {
            case NONE:
                return WikiIndex.empty();
            case CUSTOM:
                if (custom == null || !b.wikiDir().equals(customDir)) {
                    custom = WikiIndex.load(Branding.CONFIG_PREFIX + "wiki/");
                    customDir = b.wikiDir();
                }
                return custom;
            default:
                if (bundle == null) bundle = WikiIndex.load();
                return bundle;
        }
    }

    /** True while a query waits for the search index to be built. */
    boolean searching() {
        return !field.text().isBlank() && search == null;
    }

    boolean available() {
        return !index.pages().isEmpty();
    }

    // ---- search ----

    List<SiteList.Row> results() {
        String q = field.text().strip();
        if (q.isEmpty()) return List.of();
        if (search == null) {
            startSearch();
            return PREPARING;
        }
        if (!q.equals(resultsFor)) {
            List<SiteList.Row> out = new ArrayList<>();
            for (WikiSearch.Result r : search.search(q, SEARCH_MAX)) {
                boolean mod = r.slug().startsWith("mods/"), section = r.heading() != null;
                out.add(new SiteList.Row(SiteList.Kind.RESULT, r.slug(), section ? r.heading() : r.title(), section ? r.title() + " > " + r.heading() : sectionOf(r.slug()),
                        r.anchor(), section ? "SECTION" : mod ? "MOD" : "PAGE"));
            }
            // like the site: title matches first, then pages, mods, sections (stable)
            out.sort(Comparator.comparingInt((SiteList.Row r) -> titleMatches(r.title(), q) ? 0 : 1).thenComparingInt(r -> List.of("PAGE", "MOD", "SECTION").indexOf(r.label())));
            results = out.isEmpty() ? List.of(new SiteList.Row(SiteList.Kind.INFO, "", "No results for \"" + q + "\".", "Check the spelling or try a shorter word.", null, "")) : out;
            resultsFor = q;
        }
        return results;
    }

    /** Whether a word of the query is the start of a word of the title (case-insensitive). */
    static boolean titleMatches(String title, String query) {
        String words = " " + title.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ") + " ";
        for (String w : query.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) if (!w.isEmpty() && words.contains(" " + w)) return true;
        return false;
    }

    private String sectionOf(String slug) {
        for (WikiIndex.Section s : index.sections()) if (s.pages().contains(slug)) return s.name();
        return slug.startsWith("mods/") ? "Mods" : null;
    }

    /** The search index reads every page: built once, off the render thread. */
    private void startSearch() {
        if (searchStarted) return;
        searchStarted = true;
        Thread t = new Thread(() -> search = WikiSearch.of(index), "wayfarerswelcome-wiki-search");
        t.setDaemon(true);
        t.start();
    }

    // ---- navigation ----

    String slug() {
        WikiNav.Entry e = nav.current();
        return e == null ? null : e.slug();
    }

    boolean canBack() {
        return nav.canBack();
    }

    boolean canForward() {
        return nav.canForward();
    }

    private boolean known(String slug) {
        return slug != null && index.document(slug) != null;
    }

    /** Opens a page (anchor: a heading id or null; slug empty or null: the page that is open); false when there is no such page. */
    boolean open(String slug, String anchor) {
        String target = slug == null || slug.isEmpty() ? slug() : slug;
        if (!known(target)) return false;
        String a = anchor == null || anchor.isEmpty() ? null : anchor;
        if (target.equals(slug()) && a != null && page != null) { // a heading of this page: no new history entry
            pendingAnchor = a;
            closeDropdowns();
            return true;
        }
        nav.visit(target, a, scroll);
        show(nav.current(), a, 0);
        listener.opened(target, title(target), summary(target), false);
        return true;
    }

    boolean back() {
        return restore(nav.back(scroll));
    }

    boolean forward() {
        return restore(nav.forward(scroll));
    }

    private boolean restore(WikiNav.Entry e) {
        if (e == null) return false;
        show(e, null, e.scroll());
        listener.opened(e.slug(), title(e.slug()), summary(e.slug()), true);
        return true;
    }

    private void show(WikiNav.Entry e, String anchor, int wantedScroll) {
        if (page == null || !e.slug().equals(page.slug)) page = null;
        pendingAnchor = anchor;
        pendingScroll = wantedScroll;
        closeDropdowns();
        field.setFocused(false);
    }

    private String title(String slug) {
        WikiIndex.PageInfo p = index.page(slug);
        if (p != null) return p.title();
        WikiIndex.Mod m = slug.startsWith("mods/") ? index.mod(slug.substring(5)) : null;
        if (m != null) return m.name();
        var d = index.document(slug);
        return d == null ? slug : d.title();
    }

    private String summary(String slug) {
        WikiIndex.PageInfo p = index.page(slug);
        if (p != null) return p.summary();
        WikiIndex.Mod m = slug.startsWith("mods/") ? index.mod(slug.substring(5)) : null;
        return m == null ? "" : m.summary();
    }

    /** One or two sentences of a summary for the speech bubble: whole sentences up to about {@code max} characters, else cut at a word (trailing punctuation dropped) and "...". */
    static String bubbleText(String summary, int max) {
        String s = summary == null ? "" : summary.strip();
        if (s.length() <= max) return s;
        int end = -1;
        for (int i = 0; i < Math.min(s.length() - 1, max); i++) {
            if (".!?".indexOf(s.charAt(i)) >= 0 && s.charAt(i + 1) == ' ') end = i + 1;
        }
        if (end > 0) return s.substring(0, end);
        int cut = s.lastIndexOf(' ', max - 3);
        String head = s.substring(0, cut > 0 ? cut : max - 3);
        int end2 = head.length();
        while (end2 > 0 && ",;:- ".indexOf(head.charAt(end2 - 1)) >= 0) end2--; // no ",..."
        return head.substring(0, end2) + "...";
    }

    // ---- layout ----

    /**
     * Lays the header and the current page out for a window (CSS px) and applies a wanted scroll (an anchor, or where the
     * history left it). measure: the article column's width (the guide's line length). Called by {@link #render}.
     */
    void prepare(int w, int h, float guiScale, int measure) {
        String slug = slug();
        if (guiScale != scale || w != width) fonts = SitePage.Fonts.of(guiScale, w);
        width = w;
        height = h;
        scale = guiScale;
        this.measure = measure;
        SiteHeader.Action action = listener.action();
        header.layout(w, guiScale, fonts.nav(), fonts.body(), "Close".equals(action.label()) ? "Close" : "Loading 100%");
        if (slug == null) return;
        if (page == null) page = new SitePage(index, slug, index.document(slug));
        page.arrange(w, viewH(), guiScale, fonts, measure);
        if (pendingAnchor != null) {
            int y = page.anchorScroll(pendingAnchor);
            scroll = Math.max(0, y);
        } else if (pendingScroll >= 0) {
            scroll = pendingScroll;
        }
        pendingAnchor = null;
        pendingScroll = -1;
        scroll = clamp(scroll, 0, maxScroll());
    }

    /** The boot strip's height under the header (GUI px); 0 in game. */
    void setBand(int band) {
        this.band = Math.max(0, band);
    }

    /** Where the page starts: under the header and the band. */
    private int top() {
        return SiteHeader.H + band;
    }

    int viewH() {
        return Math.max(0, height - top());
    }

    int maxScroll() {
        return page == null ? 0 : page.maxScroll();
    }

    /** The dropdown that is open (a header menu or the section bar's list), or null; none while the search modal is. */
    SiteDropdown dropdown() {
        if (fonts == null || field.focused()) return null;
        String key;
        List<SiteList.Row> rows;
        GuideView.Rect under;
        if (openMenu != NO_MENU) {
            rows = menuRows(openMenu);
            key = "menu:" + openMenu;
            under = header.menuRect(openMenu);
            if (under == null) { // the bar folded or unfolded its menus
                openMenu = NO_MENU;
                return dropdown();
            }
        } else if (sectionMenu && page != null && page.section != null) {
            rows = groupedRows(page.section);
            key = "section:" + page.section.name();
            under = null;
        } else {
            dropdown = null;
            dropdownKey = null;
            return null;
        }
        key += "@" + width + "x" + height + "s" + scale + (under == null ? ":" + scroll : "");
        if (!key.equals(dropdownKey)) {
            int w = Math.min(Math.max(300, SiteList.width(rows, fonts.body(), fonts.label())), width - 2 * SiteHeader.GUTTER);
            GuideView.Rect at;
            boolean panel = openMenu >= 0 && under != null; // a section menu: the site's full-width panel
            if (under != null) {
                at = header.dropdownBox(under, w);
            } else {
                GuideView.Rect bar = page.sectionMenuRect();
                int y = top() + bar.bottom() - scroll + 2;
                at = new GuideView.Rect(Math.max(SiteHeader.GUTTER, Math.min(bar.x(), width - SiteHeader.GUTTER - w)), y, w, 0);
            }
            int maxH = Math.max(SiteList.ROW * 3, height - at.y() - 8);
            int keep = dropdown == null || dropdownKey == null || !dropdownKey.startsWith(key.substring(0, key.indexOf('@'))) ? -1 : dropdown.scroll();
            dropdown = panel ? SiteMenuPanel.of(rows, width, SiteHeader.H, Math.max(SiteList.ROW * 3, height - 80), scale)
                    : new SiteList(rows, at.x(), at.y(), w, maxH);
            if (keep >= 0) dropdown.scrollTo(Math.min(keep, dropdown.maxScroll()));
            else if (page != null) dropdown.reveal(page.slug);
            dropdownKey = key;
        }
        return dropdown;
    }

    /** The search modal with the rows of the current query, laid out for the window; null while the search is closed. */
    SiteSearchModal modal() {
        if (!field.focused()) return null;
        modal.setRows(results(), field.text().strip());
        modal.layout(width, height);
        return modal;
    }

    private String iconPath(String slug) {
        WikiIndex.Mod m = slug.startsWith("mods/") ? index.mod(slug.substring(5)) : null;
        return m == null || m.icon() == null ? null : m.icon().path();
    }

    private void closeSearch() {
        field.setText("");
        field.setFocused(false);
    }

    /** A clicked or entered result: its page opens and the search closes. */
    private void openResult(SiteList.Row r) {
        if (open(r.slug(), r.anchor())) closeSearch();
    }

    /** A click while the modal is open: a row opens, the dim and the Esc chip close it, the input sets the caret. */
    private boolean searchClicked(double x, double y) {
        SiteSearchModal m = modal();
        SiteList.Row r = m.click(x, y);
        if (r != null) openResult(r);
        else if (m.onEsc(x, y) || m.outside(x, y)) closeSearch();
        else if (field.contains(x, y)) field.mouseClicked(x, y, 0);
        return true;
    }

    /** A section's pages; the folded "Menu" (-1): Home, then every section as a group with its pages. */
    private List<SiteList.Row> menuRows(int menu) {
        if (menu >= 0) return groupedRows(index.sections().get(menu));
        List<SiteList.Row> rows = new ArrayList<>();
        if (index.page(HOME) != null) rows.add(SiteList.Row.page(HOME, "Home"));
        for (WikiIndex.Section s : index.sections()) {
            rows.add(new SiteList.Row(SiteList.Kind.GROUP, "", SitePage.upper(s.name()), null, null, ""));
            rows.addAll(sectionRows(s.pages()));
        }
        return rows;
    }

    /** A section's pages under the titles of its groups (the site's hub menu); an untitled group has no heading. */
    private List<SiteList.Row> groupedRows(WikiIndex.Section s) {
        List<SiteList.Row> rows = new ArrayList<>();
        for (WikiIndex.Group g : s.groups()) {
            List<SiteList.Row> pages = sectionRows(g.pages());
            if (pages.isEmpty()) continue;
            if (!g.title().isEmpty()) rows.add(new SiteList.Row(SiteList.Kind.GROUP, "", SitePage.upper(g.title()), null, null, ""));
            rows.addAll(pages);
        }
        return rows;
    }

    private List<SiteList.Row> sectionRows(List<String> slugs) {
        List<SiteList.Row> rows = new ArrayList<>();
        for (String slug : slugs) {
            WikiIndex.PageInfo p = index.page(slug);
            if (p != null) rows.add(SiteList.Row.page(slug, p.title()));
        }
        return rows;
    }

    private void closeDropdowns() {
        openMenu = NO_MENU;
        sectionMenu = false;
    }

    /** The index of the section the open page belongs to, or -1. */
    int activeSection() {
        if (page == null) return -1;
        if (page.mod != null) { // a mod page belongs to the Mods menu
            for (int i = 0; i < index.sections().size(); i++) if (index.sections().get(i).name().equalsIgnoreCase("Mods")) return i;
        }
        return page.section == null ? -1 : index.sections().indexOf(page.section);
    }

    // ---- input ----

    /** Any click in the window (the wiki owns it all while open). Buttons 3 and 4 (the mouse's side buttons) go back and forward. */
    boolean mouseClicked(double x, double y, int button) {
        if (button == 3) return back() || true;
        if (button == 4) return forward() || true;
        if (button != 0 || fonts == null) return false;
        if (field.focused()) return searchClicked(x, y);
        SiteDropdown list = dropdown();
        if (list != null && list.box().contains(x, y)) {
            SiteList.Row r = list.rowAt(x, y);
            if (r != null && r.clickable()) {
                if (!open(r.slug(), r.anchor())) return true;
                field.setText("");
                field.setFocused(false);
                closeDropdowns();
            }
            return true;
        }
        if (y < SiteHeader.H) return headerClicked(x, y);
        if (y < top()) return false; // the guide's strip
        boolean hadMenu = openMenu != NO_MENU || sectionMenu;
        if (scrollTrack().contains(x, y) && maxScroll() > 0) {
            closeDropdowns();
            draggingThumb = true;
            dragTo(y);
            return true;
        }
        if (page == null) return true;
        SitePage.Hit hit = page.hitAt(x, y, top(), scroll);
        if (hit != null) {
            switch (hit.kind()) {
                case SECTION_MENU -> {
                    boolean was = sectionMenu;
                    closeDropdowns();
                    sectionMenu = !was;
                }
                case ANCHOR -> {
                    closeDropdowns();
                    scroll = clamp(page.anchorScroll(hit.anchor()), 0, maxScroll());
                }
                case LINK -> { closeDropdowns(); follow(hit.slug()); }
                default -> {
                    closeDropdowns();
                    if (hit.slug() != null) open(hit.slug(), null);
                }
            }
            return true;
        }
        closeDropdowns();
        if (hadMenu) return true; // the click only closed the menu
        if (page.inArticle(x, y, top(), scroll)) {
            float lx = (float) (x - page.colX), ly = (float) (y - top() + scroll - page.articleTop);
            String link = page.layout.linkAt(lx, ly);
            if (link != null) {
                follow(link);
                return true;
            }
            if (page.layout.toggleAt(lx, ly)) {
                page.relayout();
                scroll = clamp(scroll, 0, maxScroll());
            }
        }
        return true;
    }

    private boolean headerClicked(double x, double y) {
        SiteHeader.Hit hit = header.hitAt(x, y);
        int wasMenu = openMenu;
        closeDropdowns();
        switch (hit.part()) {
            case LOGO -> {
                if (!open(HOME, null) && !index.pages().isEmpty()) open(index.pages().get(0).slug(), null);
            }
            case MENU_LABEL -> {
                List<String> pages = index.sections().get(hit.index()).pages();
                if (!pages.isEmpty()) open(pages.get(0), null);
            }
            case MENU -> openMenu = wasMenu == hit.index() ? NO_MENU : hit.index();
            case BACK -> back();
            case FORWARD -> forward();
            case SEARCH -> field.setFocused(true);
            case SETTINGS -> listener.settings();
            case CLOSE -> {
                if (listener.action().enabled()) listener.close();
            }
            default -> {}
        }
        return true;
    }

    /** A link target of a page: another wiki page (or a site address of one), else an address for the browser. */
    void follow(String link) {
        WikiLink l = WikiLink.parse(link);
        if (l == null) return;
        if (!l.external()) {
            open(l.slug(), l.anchor());
            return;
        }
        var site = WikiLinks.route(l.url());
        if (site.isEmpty() || !open(site.get().slug(), site.get().anchor())) listener.external(l.url());
    }

    boolean mouseReleased() {
        boolean was = draggingThumb;
        draggingThumb = false;
        return was;
    }

    boolean mouseDragged(double y) {
        if (!draggingThumb) return false;
        dragTo(y);
        return true;
    }

    /** The wheel scrolls an open dropdown under the pointer first, else the page. */
    boolean mouseScrolled(double x, double y, double amount) {
        if (field.focused()) {
            modal().scrollBy(amount);
            return true;
        }
        SiteDropdown list = dropdown();
        if (list != null && list.box().contains(x, y)) {
            list.scrollBy(amount);
            return true;
        }
        if (sectionMenu) sectionMenu = false; // it hangs under the bar, which moves
        setScroll(scroll - (int) Math.round(amount * LINE * 3));
        return true;
    }

    /**
     * Ctrl+K: the search modal (again: closes it). In it: Escape closes, Up/Down select, Enter opens the selected result.
     * Escape also closes an open menu.
     * Alt+Left/Right and Backspace (not while typing): history. Arrows, Page Up/Down, Home, End: the page.
     */
    boolean keyPressed(int key, int mods) {
        if (key == KEY_K && (mods & CTRL) != 0) {
            closeDropdowns();
            if (field.focused()) closeSearch();
            else field.setFocused(true);
            return true;
        }
        if (key == 256 && (openMenu != NO_MENU || sectionMenu)) {
            closeDropdowns();
            return true;
        }
        if (field.focused() && (key == 256 || key == 257 || key == 335 || key == 264 || key == 265)) {
            SiteSearchModal m = modal();
            switch (key) {
                case 256 -> closeSearch();
                case 264 -> m.move(1);
                case 265 -> m.move(-1);
                default -> {
                    SiteList.Row r = m.selectedRow();
                    if (r != null) openResult(r);
                }
            }
            return true;
        }
        if (field.keyPressed(key, mods)) return true;
        boolean alt = (mods & ALT) != 0;
        if (alt && key == 263) return back() || true;
        if (alt && key == 262) return forward() || true;
        if (field.focused()) return false;
        int page = Math.max(LINE, viewH() - 3 * LINE);
        switch (key) {
            case 259 -> back();
            case 265 -> setScroll(scroll - LINE * 2); // up
            case 264 -> setScroll(scroll + LINE * 2); // down
            case 266 -> setScroll(scroll - page); // page up
            case 267, 32 -> setScroll(scroll + page); // page down, space
            case 268 -> setScroll(0); // home
            case 269 -> setScroll(maxScroll()); // end
            default -> {
                return false;
            }
        }
        return true;
    }

    boolean charTyped(int codepoint) {
        return field.charTyped(codepoint);
    }

    boolean paste(String s) {
        return field.paste(s);
    }

    private void setScroll(int v) {
        scroll = clamp(v, 0, maxScroll());
    }

    // ---- scroll bar ----

    /** The scroll bar's track: the window's right edge under the header and the band. */
    GuideView.Rect scrollTrack() {
        return new GuideView.Rect(width - SCROLL_W - 2, top() + 2, SCROLL_W, Math.max(0, viewH() - 4));
    }

    private int thumbHeight() {
        GuideView.Rect t = scrollTrack();
        int doc = page == null ? 1 : page.docH;
        return Math.min(t.h(), Math.max(32, t.h() * viewH() / Math.max(1, Math.max(viewH(), doc))));
    }

    private void dragTo(double y) {
        GuideView.Rect t = scrollTrack();
        int thumb = thumbHeight(), range = t.h() - thumb;
        if (range > 0) setScroll((int) Math.round((y - t.y() - thumb / 2.0) / range * maxScroll()));
    }

    // ---- drawing ----

    /** The whole window: the page under the header, the scroll bar, the header, the guide's overlay (the Wayfarer), then a dropdown. */
    void render(RenderBackend b, int mx, int my, float dt, int measure, Runnable overlay) {
        prepare(b.guiWidth(), b.guiHeight(), b.guiScale(), measure);
        WikiTheme t = WikiTheme.site();
        SiteDropdown list = dropdown();
        boolean searchOpen = field.focused();
        boolean overList = searchOpen || list != null && list.box().contains(mx, my);
        int pmx = overList || my < top() ? -1 : mx, pmy = overList || my < top() ? -1 : my;
        b.fill(0, 0, width, height, t.background());
        if (page != null && page.slug.equals(customSlug)) {
            customPage.draw(b, fonts, top(), width, height, pmx, pmy);
        } else if (page != null) {
            String hovered = null;
            if (page.inArticle(pmx, pmy, top(), scroll)) {
                hovered = page.layout.linkAt((float) (pmx - page.colX), (float) (pmy - top() + scroll - page.articleTop));
            }
            b.pushScissor(0, top(), width, viewH());
            page.draw(b, t, top(), scroll, pmx, pmy, hovered, sectionMenu ? "open" : null);
            b.popScissor();
            if (maxScroll() > 0) {
                GuideView.Rect tr = scrollTrack();
                int th = thumbHeight();
                int ty = tr.y() + (tr.h() - th) * scroll / maxScroll();
                boolean hot = draggingThumb || tr.contains(mx, my);
                SiteDraw.rounded(b, tr.x() + 2, ty, tr.w() - 2, th, (tr.w() - 2) / 2f, hot ? SiteList.lineStrong(t) : SiteDraw.alpha(SiteList.lineStrong(t), 0.7f));
            }
        }
        SiteHeader.Action action = listener.action();
        header.draw(b, t, fonts.nav(), fonts.body(), fonts.label(), openMenu, activeSection(), canBack(), canForward(), action,
                list != null || searchOpen ? -1 : mx, list != null || searchOpen ? -1 : my);
        overlay.run();
        if (searchOpen) {
            SiteSearchModal m = modal();
            m.pointer(mx, my);
            m.draw(b, t, field, this::iconPath, dt, mx, my);
        }
        if (list != null) list.draw(b, t, fonts.body(), fonts.label(), page == null ? null : page.slug, mx, my);
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
