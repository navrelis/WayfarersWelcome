package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.content.wiki.WikiBlock;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiLink;
import navrelis.wayfarerswelcome.content.wiki.WikiSearch;
import navrelis.wayfarerswelcome.content.wiki.WikiSpan;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The wiki reader inside the guide's book: the left column (a "< Guide" button, the search field, then the sections with
 * their pages, the mods A-Z, or the search results) and the page area (a {@link WikiLayout} of the current page with its
 * hero image and title on top). History is {@link WikiNav}. Layout, input and drawing only: no Minecraft classes. The
 * guide view owns the rectangles, the sounds and the speech bubble ({@link Listener}).
 */
final class WikiPanel {
    interface Listener {
        void toGuide();

        /** A page was opened (a click, a link, or history): the guide plays a sound and shows the summary in the bubble. */
        void opened(String title, String summary, boolean byHistory);

        /** An address for the browser. */
        void external(String url);
    }

    enum Kind { HEADER, PAGE, MOD, RESULT, INFO }

    /** One line of the column. sub: a result's section heading (or null). */
    record Row(Kind kind, String slug, String title, String sub, String anchor) {
        int height() {
            return switch (kind) {
                case HEADER, INFO -> HEADER_H;
                case PAGE, MOD -> PITCH;
                case RESULT -> RESULT_H;
            };
        }

        boolean clickable() {
            return kind == Kind.PAGE || kind == Kind.MOD || kind == Kind.RESULT;
        }
    }

    static final String HOME = "index", TITLE_ID = "wiki-page-title";
    static final int BUTTON_H = 16, ROW_H = 16, PITCH = 18, HEADER_H = 14, RESULT_H = 28, HERO_MIN = 28, HERO_MAX = 72, SEARCH_MAX = 30, GAP = 2;
    private static final int TEXT_X = 7, NOTCH = 6, SEARCH_LENGTH = 60;
    private static final List<Row> PREPARING = List.of(new Row(Kind.INFO, "", "Preparing the search...", null, null));
    private static final List<Row> NOTHING = List.of(new Row(Kind.INFO, "", "Nothing found.", null, null));
    private static WikiIndex bundle;

    private final WikiIndex index;
    private final Listener listener;
    private final WikiNav nav = new WikiNav();
    final TextField field = new TextField(SEARCH_LENGTH, "Search the wiki"); // package-private for tests
    private final List<Row> browse;
    private volatile WikiSearch search;
    private boolean searchStarted;

    private List<Row> results = NOTHING, offsetsFor;
    private String resultsFor;
    private int[] offsets = new int[0];
    int navScroll, scroll; // package-private for tests
    private GuideView.Rect navColumn = new GuideView.Rect(0, 0, 0, 0), back, searchBox, list, text = new GuideView.Rect(0, 0, 0, 0);

    private WikiLayout layout;
    private String layoutSlug;
    private int layoutScale = -1, layoutHero, pendingScroll;
    private String pendingAnchor;
    private boolean reveal;

    /** search: null builds it on a background thread the first time it is needed. */
    WikiPanel(WikiIndex index, WikiSearch search, Listener listener) {
        this.index = index;
        this.search = search;
        this.listener = listener;
        this.browse = browseRows(index);
        field.setChangeListener(s -> navScroll = 0);
    }

    /** The bundle in the jar, loaded once. */
    static synchronized WikiIndex bundle() {
        if (bundle == null) bundle = WikiIndex.load();
        return bundle;
    }

    /** True while a query waits for the search index to be built. */
    boolean searching() {
        return !field.text().isBlank() && search == null;
    }

    boolean available() {
        return !index.pages().isEmpty();
    }

    // ---- rows ----

    /** Home, then each section as a header with its pages; the section that has the mods list also gets the mods A-Z. */
    static List<Row> browseRows(WikiIndex index) {
        List<Row> rows = new ArrayList<>();
        if (index.page(HOME) != null) rows.add(new Row(Kind.PAGE, HOME, "Home", null, null));
        for (WikiIndex.Section s : index.sections()) {
            rows.add(new Row(Kind.HEADER, "", s.name(), null, null));
            for (String slug : s.pages()) {
                WikiIndex.PageInfo p = index.page(slug);
                if (p != null) rows.add(new Row(Kind.PAGE, slug, p.title(), null, null));
            }
            if (s.pages().contains("mods")) {
                char letter = 0;
                for (WikiIndex.Mod m : index.mods()) {
                    char first = m.name().isEmpty() ? '#' : Character.toUpperCase(m.name().charAt(0));
                    if (!Character.isLetter(first)) first = '#';
                    if (first != letter) {
                        letter = first;
                        rows.add(new Row(Kind.HEADER, "", String.valueOf(letter), null, null));
                    }
                    rows.add(new Row(Kind.MOD, "mods/" + m.slug(), m.name(), null, null));
                }
            }
        }
        return rows;
    }

    private List<Row> rows() {
        String q = field.text().strip();
        if (q.isEmpty()) return browse;
        if (search == null) {
            startSearch();
            return PREPARING;
        }
        if (!q.equals(resultsFor)) {
            List<Row> out = new ArrayList<>();
            for (WikiSearch.Result r : search.search(q, SEARCH_MAX)) out.add(new Row(Kind.RESULT, r.slug(), r.title(), r.heading(), r.anchor()));
            results = out.isEmpty() ? NOTHING : out;
            resultsFor = q;
        }
        return results;
    }

    /** The search index reads every page: built once, off the render thread. */
    private void startSearch() {
        if (searchStarted) return;
        searchStarted = true;
        Thread t = new Thread(() -> search = WikiSearch.of(index), "wayfarerswelcome-wiki-search");
        t.setDaemon(true);
        t.start();
    }

    private int[] offsets(List<Row> rows) {
        if (rows != offsetsFor) {
            offsets = new int[rows.size() + 1];
            for (int i = 0; i < rows.size(); i++) offsets[i + 1] = offsets[i] + rows.get(i).height();
            offsetsFor = rows;
        }
        return offsets;
    }

    private int maxNavScroll(List<Row> rows) {
        return Math.max(0, offsets(rows)[rows.size()] - 2 - list.h());
    }

    private Row rowAt(double y) {
        List<Row> rows = rows();
        int[] o = offsets(rows);
        int rel = (int) Math.floor(y - list.y() + navScroll);
        for (int i = 0; i < rows.size(); i++) {
            if (rel >= o[i] && rel < o[i + 1]) return rows.get(i);
        }
        return null;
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
        nav.visit(target, a, scroll);
        show(nav.current(), a, 0);
        listener.opened(title(target), summary(target), false);
        return true;
    }

    /** Shows the wiki again after the guide: the page that was open, or the home page the first time. */
    void enter() {
        if (nav.current() == null) {
            if (!open(HOME, null) && !index.pages().isEmpty()) open(index.pages().get(0).slug(), null);
        } else {
            reveal = true;
            listener.opened(title(slug()), summary(slug()), false);
        }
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
        listener.opened(title(e.slug()), summary(e.slug()), true);
        return true;
    }

    private void show(WikiNav.Entry e, String anchor, int wantedScroll) {
        if (!e.slug().equals(layoutSlug)) layout = null;
        pendingAnchor = anchor;
        pendingScroll = wantedScroll;
        reveal = true;
    }

    private String title(String slug) {
        WikiIndex.PageInfo p = index.page(slug);
        if (p != null) return p.title();
        WikiIndex.Mod m = slug.startsWith("mods/") ? index.mod(slug.substring(5)) : null;
        if (m != null) return m.name();
        WikiDoc d = index.document(slug);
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

    // ---- page ----

    /** Sets the column and page rectangles; call before {@link #prepare} each frame. */
    void place(GuideView.Rect navCol, GuideView.Rect textArea) {
        navColumn = navCol;
        text = textArea;
        back = new GuideView.Rect(navCol.x(), navCol.y(), navCol.w(), BUTTON_H);
        searchBox = new GuideView.Rect(navCol.x(), navCol.y() + BUTTON_H + GAP, navCol.w(), BUTTON_H);
        int top = searchBox.y() + BUTTON_H + GAP + 2;
        list = new GuideView.Rect(navCol.x(), top, navCol.w(), Math.max(0, navCol.bottom() - top));
    }

    /** Lays the current page out for the page area and applies a wanted scroll (an anchor, or where the history left it). */
    void prepare(int guiScale) {
        String slug = slug();
        if (slug == null) return;
        int hero = heroHeight();
        if (layout == null || layoutScale != guiScale || layoutHero != hero || !slug.equals(layoutSlug)) {
            layout = new WikiLayout(withTitle(slug, guiScale, hero), index);
            layoutSlug = slug;
            layoutScale = guiScale;
            layoutHero = hero;
        }
        layout.layout(text.w(), guiScale);
        if (pendingAnchor != null) {
            float y = layout.anchorY(pendingAnchor);
            scroll = y >= 0 ? (int) y : 0;
        } else if (pendingScroll >= 0) {
            scroll = pendingScroll;
        }
        pendingAnchor = null;
        pendingScroll = -1;
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        if (reveal) revealRow();
    }

    /** The page with its hero image and title on top (the title is a level 2 heading: pixel font, wrapped, with the divider). */
    /** About a third of the page area (a small window gets a small hero), within HERO_MIN..HERO_MAX. */
    private int heroHeight() {
        return Math.max(HERO_MIN, Math.min(HERO_MAX, text.h() / 3));
    }

    private WikiDoc withTitle(String slug, int guiScale, int heroH) {
        WikiDoc doc = index.document(slug);
        List<WikiBlock> blocks = new ArrayList<>();
        WikiIndex.PageInfo info = index.page(slug);
        if (info != null && info.hero() != null && info.hero().w() > 0 && info.hero().h() > 0) {
            WikiIndex.Image hero = info.hero();
            int guiW = Math.round(heroH * hero.w() / (float) hero.h());
            String path = hero.path().startsWith(index.root()) ? hero.path().substring(index.root().length()) : hero.path();
            blocks.add(new WikiBlock.Image(path, guiW * guiScale, heroH * guiScale, "", ""));
        }
        blocks.add(new WikiBlock.Heading(2, TITLE_ID, List.of(new WikiSpan(title(slug), 0, null))));
        blocks.addAll(doc.blocks());
        return new WikiDoc(doc.title(), blocks);
    }

    int contentHeight() {
        return layout == null ? 0 : (int) Math.ceil(layout.height());
    }

    int maxScroll() {
        return Math.max(0, contentHeight() - text.h());
    }

    private void revealRow() {
        reveal = false;
        List<Row> rows = rows();
        int[] o = offsets(rows);
        String slug = slug();
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            if (r.clickable() && r.kind() != Kind.RESULT && r.slug().equals(slug)) {
                int top = o[i], bottom = top + ROW_H;
                if (top < navScroll) navScroll = top;
                else if (bottom > navScroll + list.h()) navScroll = bottom - list.h();
                navScroll = Math.max(0, Math.min(navScroll, maxNavScroll(rows)));
                return;
            }
        }
    }

    // ---- input ----

    /** A click: the column (button, search field, rows) is handled here; anywhere else only takes the focus off the field. */
    boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return false;
        if (field.mouseClicked(x, y, button)) return true;
        if (!navColumn.contains(x, y)) return false;
        if (back.contains(x, y)) {
            listener.toGuide();
        } else if (list.contains(x, y)) {
            Row r = rowAt(y);
            if (r != null && r.clickable()) open(r.slug(), r.anchor());
        }
        return true;
    }

    /** A click in the page area: follows a link or opens/closes a spoiler; false when it hit neither. */
    boolean pageClicked(double x, double y) {
        if (layout == null || !text.contains(x, y)) return false;
        float lx = (float) (x - text.x()), ly = (float) (y - text.y() + scroll);
        String link = layout.linkAt(lx, ly);
        if (link != null) {
            follow(link);
            return true;
        }
        if (layout.toggleAt(lx, ly)) {
            scroll = Math.max(0, Math.min(scroll, maxScroll()));
            return true;
        }
        return false;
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

    boolean mouseScrolled(double x, double y, double amount) {
        if (!navColumn.contains(x, y)) return false;
        navScroll = Math.max(0, Math.min(navScroll - (int) Math.round(amount * PITCH), maxNavScroll(rows())));
        return true;
    }

    /** Alt+Left/Right and Backspace (not while typing) go back and forward; Enter in the field opens the first result. */
    boolean keyPressed(int key, int mods) {
        if (field.keyPressed(key, mods)) return true;
        boolean alt = (mods & 4) != 0;
        if (alt && key == 263) { back(); return true; }
        if (alt && key == 262) { forward(); return true; }
        if (!field.focused() && key == 259) { back(); return true; }
        if (field.focused() && (key == 257 || key == 335)) {
            for (Row r : rows()) {
                if (r.kind() == Kind.RESULT) {
                    open(r.slug(), r.anchor());
                    return true;
                }
            }
            return true;
        }
        return false;
    }

    boolean charTyped(int codepoint) {
        return field.charTyped(codepoint);
    }

    boolean paste(String s) {
        return field.paste(s);
    }

    // ---- drawing ----

    /** The left column. font: the pixel font; body: the body font. */
    void drawNav(RenderBackend b, Font font, Font body, int mx, int my, float dt) {
        button(b, font, back, "< Guide", mx, my);
        field.render(b, body, searchBox.x(), searchBox.y(), searchBox.w(), searchBox.h(), dt);
        List<Row> rows = rows();
        int[] o = offsets(rows);
        navScroll = Math.max(0, Math.min(navScroll, maxNavScroll(rows)));
        boolean overflow = maxNavScroll(rows) > 0;
        int w = overflow ? list.w() - 7 : list.w();
        String current = slug();
        b.pushScissor(list.x(), list.y(), list.w(), list.h());
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int y = list.y() + o[i] - navScroll;
            if (y + r.height() <= list.y() || y >= list.bottom()) continue;
            switch (r.kind()) {
                case HEADER -> font.draw(b, GuideView.fit(font, r.title(), w - 2), list.x() + 2, y + 1, Palette.HEADING);
                case INFO -> body.draw(b, GuideView.fit(body, r.title(), w - 2), list.x() + 2, y, Palette.INK, false);
                default -> {
                    boolean selected = r.kind() != Kind.RESULT && r.slug().equals(current);
                    boolean hover = !selected && list.contains(mx, my) && my >= y && my < y + r.height() - GAP;
                    ribbon(b, font, body, list.x(), y, w, r.height() - GAP, r, selected, hover);
                }
            }
        }
        b.popScissor();
        if (overflow) {
            int x = list.right() - 4, thumb = Math.max(8, list.h() * list.h() / (maxNavScroll(rows) + list.h()));
            Draw.sprite(b, "scroll_track", x, list.y(), 4, list.h());
            Draw.sprite(b, "scroll_thumb", x, list.y() + (list.h() - thumb) * navScroll / maxNavScroll(rows), 4, thumb);
        }
    }

    private static void ribbon(RenderBackend b, Font font, Font body, int x, int y, int w, int h, Row r, boolean selected, boolean hover) {
        Draw.sprite(b, selected ? "tab_selected" : hover ? "tab_hover" : "tab", x, y, selected ? w : w - 4, h);
        int ink = selected ? Palette.INK : hover ? Palette.WHITE : Palette.CREAM;
        int labelW = w - 4 - NOTCH - TEXT_X - 2;
        if (r.kind() == Kind.RESULT) {
            if (r.sub() == null) font.drawLeft(b, GuideView.fit(font, r.title(), labelW), x + TEXT_X, y + 1, h - 2, ink);
            else font.draw(b, GuideView.fit(font, r.title(), labelW), x + TEXT_X, y + 2, ink);
            if (r.sub() != null) body.draw(b, GuideView.fit(body, r.sub(), labelW), x + TEXT_X, y + 13, selected ? Palette.INK : Palette.CREAM_DISABLED, false);
        } else {
            font.drawLeft(b, GuideView.fit(font, r.title(), labelW), x + TEXT_X, y + 1, h - 2, ink);
        }
    }

    private static void button(RenderBackend b, Font font, GuideView.Rect r, String label, int mx, int my) {
        Draw.sprite(b, r.contains(mx, my) ? "button_hover" : "button", r.x(), r.y(), r.w(), r.h());
        font.drawCentred(b, label, r.x(), r.y(), r.w(), r.h(), Palette.CREAM, true);
    }

    /** The page text in the page area (the caller draws the scroll bar). */
    void drawPage(RenderBackend b, int mx, int my) {
        if (layout == null) return;
        String hovered = text.contains(mx, my) ? layout.linkAt((float) (mx - text.x()), (float) (my - text.y() + scroll)) : null;
        b.pushScissor(text.x() - 2, text.y(), text.w() + 4, text.h());
        layout.draw(b, text.x(), text.y() - scroll, text.y(), text.bottom(), hovered);
        b.popScissor();
    }
}
