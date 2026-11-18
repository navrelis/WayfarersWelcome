package navrelis.wayfarerswelcome.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import navrelis.wayfarerswelcome.content.wiki.WikiBlock;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSite;
import navrelis.wayfarerswelcome.content.wiki.WikiSpan;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * One wiki page laid out like the website for one window size: the hero band (the page's screenshot cover-cropped and
 * darkened, breadcrumb, section label, title, summary) or a mod page's header (icon, MOD, title, authors, chips), the
 * section bar (previous / page n of m / next), the article column ({@link WikiLayout} in the site theme) and the right
 * column (a mod's DETAILS card, then "On this page"). Positions are document coordinates: y 0 is the top of the page under
 * the header; {@link #draw} shifts by the scroll.
 */
final class SitePage {
    /**
     * CSS px from the site's style.css: --gutter, .page gap, --toc-w, --wrap, .section-menu-inner, .page-band-inner padding,
     * .mod-icon-lg, .page padding-top; the "On this page" column shows from a 1280 px wide window (the site's breakpoint).
     */
    static final int GUTTER = 24, GAP = 72, RAIL_W = 220, MIN_ARTICLE = 200, WRAP = 1240, BAR_H = 52, HERO_PAD = 40, ICON_BOX = 112, PAGE_TOP = 48;
    static final int RAIL_FROM = 1280;
    /** A photo band is clamp(300px, 34vw, 440px) high. */
    static final float HERO_MIN = 300, HERO_VW = 0.34f, HERO_MAX = 440;
    /** How far under the top of the view a heading counts as reached (anchors scroll it to 20, the site's scroll-padding). */
    static final int ACTIVE_TOP = 64;

    /**
     * The fonts of one device scale and window width (CSS px), sized like the site's style.css: body, .page-title
     * clamp(2.2rem, 1.4rem + 3vw, 3.8rem), .hub-nav a (.9rem under 1280 px), labels, and small text (.toc, .breadcrumbs).
     */
    record Fonts(Font body, Font title, Font nav, Font label, Font small) {
        static Fonts of(float guiScale, int width) {
            Assets a = Assets.get();
            float title = Math.max(35.2f, Math.min(60.8f, 22.4f + 0.03f * width));
            return new Fonts(a.body(guiScale), a.display(Assets.Display.TITLE, title, guiScale),
                    a.display(Assets.Display.NAV, width < 1280 ? 14.4f : 15.2f, guiScale), a.display(Assets.Display.LABEL, guiScale),
                    a.body(13.92f, 13.92f * 1.4f, guiScale));
        }
    }

    enum Kind { PAGE, ANCHOR, PREV, NEXT, SECTION_MENU, LINK }

    /**
     * Something clickable in the page chrome: a page (breadcrumb, prev/next), a heading of this page, the section menu, or a
     * link of the home page, footer and next-page cards (slug: the link target, "wiki:slug" or an https address).
     */
    record Hit(Kind kind, String slug, String anchor, GuideView.Rect rect) {}

    record Fact(String label, List<String> lines) {}

    record TocEntry(WikiLayout.Heading heading, List<String> lines, int y, int h) {}

    final String slug;
    private final WikiIndex index;
    final WikiLayout layout;
    final WikiIndex.PageInfo info;
    final WikiIndex.Mod mod;
    final WikiIndex.Section section;
    final String title, summary;
    /** The hero headline: a guide page shows its own heading, everything else its page title (crumbs, section bar, menus and search keep `title`). */
    private final String heroTitle;
    /** prev/next in the section (null at the ends); position: 1-based place in the section. */
    final String prev, next;
    final int position;
    final List<Fact> facts = new ArrayList<>();
    private final List<String[]> factSource = new ArrayList<>();

    // ---- arrangement ----
    int width, viewH;
    float scale = -1;
    /** The site's --wrap column (photo band, section bar): left edge and width. */
    int wrapX, wrapW;
    int colX, colW, railX;
    boolean rail;
    /** Hero band height (0 for a mod page), section bar top (or -1 when there is none), article top, document height. */
    int heroH, barY = -1, articleTop, docH;
    private Fonts fonts;
    /** The hero or mod header title as wrapped lines (read by tests). */
    List<String> titleLines = List.of();
    private List<String> summaryLines = List.of();
    private final List<Hit> hits = new ArrayList<>();
    /** The home page, the next-page cards and the footer (null when the page has none) with their links. */
    private SiteHome home;
    private SiteNextCard card;
    private SiteFooter footer;
    private final List<Hit> blockHits = new ArrayList<>();
    /** Where the article ends (document y): the right column does not run past it. */
    private int articleEnd;
    private final List<TocEntry> toc = new ArrayList<>();
    private int tocTop, tocH, detailsH;
    private int crumbRight;
    private int crumbY, labelY, titleY, summaryY, authorsY, chipsY;
    private GuideView.Rect icon;

    SitePage(WikiIndex index, String slug, WikiDoc doc) {
        this.slug = slug;
        this.index = index;
        info = index.page(slug);
        mod = slug.startsWith("mods/") ? index.mod(slug.substring(5)) : null;
        title = info != null ? info.title() : mod != null ? mod.name() : doc.title();
        summary = info != null ? info.summary() : mod != null ? mod.summary() : "";
        heroTitle = slug.startsWith(GuidePages.PREFIX) && !doc.title().isBlank() ? doc.title() : title;
        WikiIndex.Section in = null;
        if (info != null) for (WikiIndex.Section s : index.sections()) if (s.pages().contains(slug)) in = s;
        section = in;
        int at = in == null ? -1 : in.pages().indexOf(slug);
        prev = at > 0 ? in.pages().get(at - 1) : null;
        next = at >= 0 && at < in.pages().size() - 1 ? in.pages().get(at + 1) : null;
        position = at + 1;
        layout = new WikiLayout(mod == null ? doc : withoutFacts(doc), index, WikiTheme.SITE);
        WikiSite.Home site = slug.equals(WikiPanel.HOME) ? index.site().home() : null;
        if (site != null) home = new SiteHome(site);
    }

    /** A mod page starts with the summary and a table of facts: the header and the DETAILS card show those instead. */
    private WikiDoc withoutFacts(WikiDoc doc) {
        List<WikiBlock> blocks = doc.blocks();
        int from = 0;
        if (!blocks.isEmpty() && blocks.get(0) instanceof WikiBlock.Paragraph) from = 1;
        if (blocks.size() > from && blocks.get(from) instanceof WikiBlock.Table t) {
            for (List<List<WikiSpan>> row : t.rows()) {
                if (row.size() >= 2) factSource.add(new String[] {plain(row.get(0)), plain(row.get(1))});
            }
            from++;
        }
        return new WikiDoc(doc.title(), blocks.subList(from, blocks.size()));
    }

    static String plain(List<WikiSpan> spans) {
        StringBuilder sb = new StringBuilder();
        for (WikiSpan s : spans) sb.append(WikiSpan.BREAK.equals(s.text()) ? " " : s.text());
        return sb.toString().strip();
    }

    /** "Client & Server", "Client", "Server", or "" when unknown. */
    static String runsOn(String environment) {
        return switch (environment == null ? "" : environment) {
            case "both" -> "Client & Server";
            case "client" -> "Client";
            case "server" -> "Server";
            default -> "";
        };
    }

    static String typeName(String type) {
        return switch (type == null ? "" : type) {
            case "resourcepack" -> "Resource pack";
            case "datapack" -> "Data pack";
            case "shader" -> "Shader";
            default -> "Mod";
        };
    }

    /** Lays out for a window width, the height of the view under the header and a GUI scale (cheap when unchanged). */
    void arrange(int w, int viewHeight, float guiScale, Fonts f, int measure) {
        if (w == width && viewHeight == viewH && guiScale == scale) return;
        width = w;
        viewH = viewHeight;
        scale = guiScale;
        fonts = f;
        hits.clear();
        // columns: the article at the guide's measure, the right column beside it while the window has room
        int room = w - 2 * GUTTER;
        rail = w >= RAIL_FROM && room >= MIN_ARTICLE + GAP + RAIL_W;
        wrapW = Math.min(room, WRAP - 2 * GUTTER);
        wrapX = (w - wrapW) / 2;
        colW = Math.min(measure, rail ? room - GAP - RAIL_W : room);
        int total = colW + (rail ? GAP + RAIL_W : 0);
        colX = (w - total) / 2;
        railX = colX + colW + GAP;

        if (home != null) {
            rail = false;
            titleLines = List.of();
            summaryLines = List.of();
            heroH = 0;
            barY = -1;
            home.arrange(w, viewHeight, guiScale);
            articleTop = articleEnd = home.bottom;
            relayout();
            return;
        }
        if (mod != null) arrangeMod(f);
        else arrangeHero(f, viewHeight);
        relayout();
    }

    /** Lays the article out again (a spoiler opened or closed): the document height and the "On this page" entries follow. */
    void relayout() {
        blockHits.clear();
        if (home != null) {
            blockHits.addAll(home.hits);
            docH = footer(home.bottom);
            return;
        }
        layout.layout(colW, scale);
        articleEnd = articleTop + (int) Math.ceil(layout.height());
        int y = articleEnd;
        card = null;
        List<SiteNextCard.Card> cards = new ArrayList<>();
        if (prev != null) cards.add(new SiteNextCard.Card("Previous in " + section.name(), "wiki:" + prev, titleOf(prev)));
        if (next != null) cards.add(new SiteNextCard.Card("Next in " + section.name(), "wiki:" + next, titleOf(next)));
        if (!cards.isEmpty()) {
            card = new SiteNextCard(cards);
            card.arrange(colX, colW, y + 56, scale);
            blockHits.addAll(card.hits);
            y = card.bottom;
        }
        docH = footer(y + 88); // the site's padding
        arrangeRail(fonts);
    }

    /** The footer from document y y (with room for the Wayfarer at the bottom); without site data, just that room. Returns the document height. */
    private int footer(int y) {
        footer = null;
        WikiSite.Footer data = index.site().footer();
        if (data == null) return y + 60;
        footer = new SiteFooter(data);
        footer.arrange(width, scale, y, 60);
        blockHits.addAll(footer.hits);
        return footer.bottom;
    }

    private String titleOf(String slug) {
        WikiIndex.PageInfo p = index.page(slug);
        return p == null ? slug : p.title();
    }

    /** The section bar's page menu (document coordinates), or null when the page has no section bar. */
    GuideView.Rect sectionMenuRect() {
        for (Hit h : hits) if (h.kind() == Kind.SECTION_MENU) return h.rect();
        return null;
    }

    private void arrangeHero(Fonts f, int viewHeight) {
        // .page-title max-width 22ch, .lead 62ch
        titleLines = SiteDraw.wrap(f.title(), heroTitle, Math.min(wrapW, f.title().width("0") * 22), 3);
        summaryLines = summary.isBlank() ? List.of() : SiteDraw.wrap(lead(f), summary, Math.min(wrapW, lead(f).width("0") * 62), 4);
        boolean home = section == null && (info == null || info.section().isEmpty());
        int content = (home ? 0 : f.small().lineHeight + 18 + f.label().lineHeight + 10) + titleLines.size() * f.title().lineHeight
                + (summaryLines.isEmpty() ? 0 : 16 + summaryLines.size() * lead(f).lineHeight);
        boolean image = hero() != null;
        heroH = content + 2 * HERO_PAD + (image ? 32 : 0);
        if (image) heroH = Math.max(heroH, (int) Math.min(HERO_MAX, Math.max(HERO_MIN, width * HERO_VW)));
        int y = heroH - HERO_PAD - content;
        if (!home) {
            crumbY = y;
            crumbRight = wrapX + wrapW;
            int x = wrapX;
            List<String[]> crumbs = new ArrayList<>();
            crumbs.add(new String[] {"Home", WikiPanel.HOME});
            if (section != null) crumbs.add(new String[] {section.name(), section.pages().get(0)});
            for (String[] c : crumbs) {
                int cw = (int) Math.ceil(f.small().width(c[0]));
                hits.add(new Hit(Kind.PAGE, c[1], null, new GuideView.Rect(x, y, cw, f.small().lineHeight)));
                x += cw + (int) Math.ceil(f.small().width(" / "));
            }
            y += f.small().lineHeight + 18;
            labelY = y;
            y += f.label().lineHeight + 10;
        }
        titleY = y;
        y += titleLines.size() * f.title().lineHeight + 16;
        summaryY = y;
        if (section != null) {
            barY = heroH;
            arrangeBar(f);
            articleTop = barY + BAR_H + PAGE_TOP;
        } else {
            barY = -1;
            articleTop = heroH + PAGE_TOP;
        }
    }

    private void arrangeBar(Fonts f) {
        // .section-menu-inner: hub label (margin 10), gaps of 6, 40 px steps, the 44 px "current page" pill, the count
        int x = wrapX;
        x += (int) Math.ceil(f.label().width(upper(section.name()))) + 16;
        hits.add(new Hit(Kind.PREV, prev, null, new GuideView.Rect(x, barY + 6, 40, 40)));
        x += 46;
        int tw = (int) Math.ceil(f.body().width(title)) + 14 + 10 + 8 + 14;
        hits.add(new Hit(Kind.SECTION_MENU, null, null, new GuideView.Rect(x, barY + 4, tw, 44)));
        x += tw + 6;
        String count = count();
        if (x + f.small().width(count) + 52 <= wrapX + wrapW) x += (int) Math.ceil(f.small().width(count)) + 6;
        hits.add(new Hit(Kind.NEXT, next, null, new GuideView.Rect(x, barY + 6, 40, 40)));
    }

    private void arrangeMod(Fonts f) {
        heroH = 0;
        barY = -1;
        int y = PAGE_TOP;
        crumbY = y;
        crumbRight = colX + colW;
        int x = colX;
        for (String[] c : List.of(new String[] {"Home", WikiPanel.HOME}, new String[] {"Mods", "mods"})) {
            int cw = (int) Math.ceil(f.small().width(c[0]));
            hits.add(new Hit(Kind.PAGE, c[1], null, new GuideView.Rect(x, y, cw, f.small().lineHeight)));
            x += cw + (int) Math.ceil(f.small().width(" / "));
        }
        y += f.small().lineHeight + 18;
        icon = new GuideView.Rect(colX, y, ICON_BOX, ICON_BOX);
        int tx = colX + ICON_BOX + 22;
        titleLines = SiteDraw.wrap(f.title(), title, colX + colW - tx, 2);
        labelY = y;
        titleY = labelY + f.label().lineHeight + 10;
        authorsY = titleY + titleLines.size() * f.title().lineHeight + 8;
        chipsY = authorsY + (mod.authors().isEmpty() ? 0 : f.body().lineHeight + 8);
        int bottom = Math.max(icon.bottom(), chipsY + chipH(f));
        summaryLines = mod.summary().isBlank() ? List.of() : SiteDraw.wrap(f.body(), mod.summary(), colW, 5);
        summaryY = bottom + 16;
        articleTop = summaryY + summaryLines.size() * f.body().lineHeight + 32;
    }

    private static int chipH(Fonts f) {
        return f.label().lineHeight + 8;
    }

    /** The DETAILS card (mod pages) and the "On this page" entries, top to bottom in the right column. */
    private void arrangeRail(Fonts f) {
        toc.clear();
        facts.clear();
        detailsH = 0;
        if (!rail) return;
        int inner = RAIL_W - 40;
        if (mod != null) {
            List<String[]> source = new ArrayList<>(factSource);
            if (source.isEmpty()) {
                source.add(new String[] {"Type", typeName(mod.type())});
                if (!runsOn(mod.environment()).isEmpty()) source.add(new String[] {"Runs on", runsOn(mod.environment())});
                if (!mod.version().isEmpty()) source.add(new String[] {"Version", mod.version()});
                source.add(new String[] {"Category", mod.category()});
                if (!mod.authors().isEmpty()) source.add(new String[] {"Authors", String.join(", ", mod.authors())});
            }
            int h = 20 + f.label().lineHeight + 10;
            for (String[] s : source) {
                String label = s[0].equals("Environment") ? "Runs on" : s[0];
                List<String> lines = SiteDraw.wrap(f.small(), s[1], inner, 3);
                facts.add(new Fact(upper(label), lines));
                h += 8 + f.label().lineHeight + lines.size() * f.small().lineHeight + 6;
            }
            detailsH = h + 14;
        }
        int y = mod != null ? detailsH + 24 : 0;
        List<WikiLayout.Heading> headings = layout.headings();
        if (!headings.isEmpty()) {
            tocTop = y;
            y += f.label().lineHeight + 10;
            for (WikiLayout.Heading h : headings) {
                int indent = h.level() >= 3 ? 28 : 14; // .toc li a padding-left
                List<String> lines = SiteDraw.wrap(f.small(), h.text(), RAIL_W - indent, 2);
                int eh = lines.size() * f.small().lineHeight + 10; // padding 5 + 5
                toc.add(new TocEntry(h, lines, y, eh));
                y += eh;
            }
        }
        tocH = y;
    }

    /** The band's .lead text: 1.18rem/1.55. */
    private static Font lead(Fonts f) {
        return Assets.get().body(18.88f, 18.88f * 1.55f, f.body().texels);
    }

    static String upper(String s) {
        return s.toUpperCase(Locale.ROOT);
    }

    String count() {
        return position + " of " + section.pages().size() + " pages in " + section.name();
    }

    WikiIndex.Image hero() {
        return info == null || info.hero() == null || info.hero().w() <= 0 || info.hero().h() <= 0 ? null : info.hero();
    }

    int maxScroll() {
        return Math.max(0, docH - viewH);
    }

    /** The scroll that shows a heading near the top of the view, or -1 when the page has no such heading. */
    int anchorScroll(String id) {
        if (home != null) return -1;
        float y = layout.anchorY(id);
        return y < 0 ? -1 : Math.max(0, (int) y + articleTop - 6);
    }

    /**
     * The heading the reader is at: the last one that has reached the top of the view (where a click in "On this page"
     * puts it), or null above the first. At the end of the page, where the last headings cannot reach the top, the last
     * one in the upper half.
     */
    WikiLayout.Heading activeHeading(int scroll) {
        if (home != null) return null;
        float line = scroll > 0 && scroll >= maxScroll() ? viewH / 2f : ACTIVE_TOP;
        WikiLayout.Heading active = null;
        for (WikiLayout.Heading h : layout.headings()) {
            if (articleTop + h.y() - scroll <= line) active = h;
        }
        return active;
    }

    /** The right column's top in screen y: with the page until it reaches the header, then it stays (sticky). */
    int railScreenY(int top, int scroll) {
        int y = Math.max(top + articleTop - scroll, top + 10);
        int room = viewH - 20;
        if (tocH > room) {
            // too tall to stay whole: slide it so the current heading stays in view
            WikiLayout.Heading a = activeHeading(scroll);
            int at = 0;
            for (TocEntry e : toc) if (e.heading() == a) at = e.y();
            y -= Math.max(0, Math.min(tocH - room, at - room / 2));
        }
        return Math.max(top + articleTop - scroll, Math.min(y, top + articleEnd - scroll - tocH)); // it stops where the article ends
    }

    /** The clickable chrome under a screen point (top: the screen y of document y 0). */
    Hit hitAt(double x, double y, int top, int scroll) {
        for (Hit h : hits) {
            GuideView.Rect r = h.rect();
            if (r.contains(x, y - top + scroll)) return h;
        }
        for (Hit h : blockHits) {
            if (h.rect().contains(x, y - top + scroll)) return h;
        }
        if (rail && x >= railX && x < railX + RAIL_W) {
            int ry = railScreenY(top, scroll);
            for (TocEntry e : toc) {
                if (y >= ry + e.y() && y < ry + e.y() + e.h()) return new Hit(Kind.ANCHOR, slug, e.heading().id(), null);
            }
        }
        return null;
    }

    /** Whether a screen point is over the article column (link and spoiler clicks go to the layout). */
    boolean inArticle(double x, double y, int top, int scroll) {
        double dy = y - top + scroll;
        return x >= colX - 2 && x < colX + colW + 2 && dy >= articleTop;
    }

    // ---- drawing ----

    /** Draws the page under the header: top is the screen y of the view's top, the caller has set the scissor to the view. */
    void draw(RenderBackend b, WikiTheme t, int top, int scroll, int mx, int my, String hoveredLink, String sectionMenuOpen) {
        Fonts f = fonts;
        int oy = top - scroll; // screen y of document y 0
        b.fill(0, top, width, viewH, t.background());
        if (home != null) {
            home.draw(b, oy, scroll, scroll + viewH, mx, my);
            if (footer != null) footer.draw(b, oy, scroll, scroll + viewH, mx, my);
            return;
        }
        if (mod != null) drawModHeader(b, t, f, oy, mx, my);
        else drawHero(b, t, f, oy, mx, my);
        if (barY >= 0) drawBar(b, t, f, oy + barY, mx, my, sectionMenuOpen != null);
        layout.draw(b, colX, oy + articleTop, top, top + viewH, hoveredLink);
        if (rail) drawRail(b, t, f, top, scroll, mx, my);
        if (card != null) card.draw(b, oy, scroll, scroll + viewH, mx, my);
        if (footer != null) footer.draw(b, oy, scroll, scroll + viewH, mx, my);
    }

    private void drawHero(RenderBackend b, WikiTheme t, Fonts f, int oy, int mx, int my) {
        if (oy + heroH <= 0) return;
        WikiIndex.Image img = hero();
        boolean photo = img != null;
        if (photo) {
            float s = b.guiScale();
            int pw = Math.round(width * s), ph = Math.round(heroH * s);
            float k = Math.max(pw / (float) img.w(), ph / (float) img.h());
            int tw = Math.round(img.w() * k), th = Math.round(img.h() * k);
            RenderBackend.Texture tex = Assets.texture(b, img.path(), tw, th);
            b.fill(0, oy, width, heroH, SiteDraw.INK);
            if (tex != null) {
                float fu = pw / (float) tw, fv = ph / (float) th, u0 = (1 - fu) * 0.5f, v0 = (1 - fv) * 0.55f;
                b.blit(tex, 0, oy, width, heroH, u0, v0, u0 + fu, v0 + fv, Palette.WHITE);
            }
            // the site's two gradients: darker to the bottom, and from the left where the text is
            SiteDraw.vgradient(b, 0, oy, width, oy + heroH * 0.45f, SiteDraw.INK, 0.3f, 0.55f);
            SiteDraw.vgradient(b, 0, oy + heroH * 0.45f, width, oy + heroH, SiteDraw.INK, 0.55f, 0.92f);
            SiteDraw.hgradient(b, 0, oy, width * 0.55f, heroH, SiteDraw.INK, 0.78f, 0.5f);
            SiteDraw.hgradient(b, width * 0.55f, oy, width * 0.85f, heroH, SiteDraw.INK, 0.5f, 0);
        } else {
            b.fill(0, oy, width, heroH, 0xFF11152E); // the site's bg-2
            SiteDraw.hline(b, 0, oy + heroH - 1f / b.guiScale(), width, SiteDraw.over(t.line(), 0xFF11152E));
        }
        int crumbInk = photo ? SiteDraw.alpha(t.text(), 0.8f) : t.muted();
        boolean home = section == null && (info == null || info.section().isEmpty());
        if (!home) {
            drawCrumbs(b, t, f, oy, crumbInk, mx, my);
            f.label().draw(b, upper(section != null ? section.name() : info.section()), wrapX, oy + labelY, photo ? SiteDraw.BRASS_HI : t.accent());
        }
        int y = oy + titleY;
        for (String line : titleLines) {
            f.title().draw(b, line, wrapX, y, photo ? Palette.WHITE : t.heading());
            y += f.title().lineHeight;
        }
        y = oy + summaryY;
        for (String line : summaryLines) {
            lead(f).draw(b, line, wrapX, y, photo ? 0xEBFFF6DE : t.text2());
            y += lead(f).lineHeight;
        }
    }

    private void drawCrumbs(RenderBackend b, WikiTheme t, Fonts f, int oy, int ink, int mx, int my) {
        float x = colX;
        for (Hit h : hits) {
            if (h.kind() != Kind.PAGE) continue;
            String text = h.slug().equals(WikiPanel.HOME) ? "Home" : h.slug().equals("mods") && mod != null ? "Mods" : section.name();
            boolean hover = h.rect().contains(mx, my - oy);
            f.small().draw(b, text, h.rect().x(), oy + crumbY, hover ? t.linkHover() : ink);
            x = h.rect().right();
            f.small().draw(b, " / ", x, oy + crumbY, SiteDraw.alpha(ink, 0.6f));
            x += (int) Math.ceil(f.small().width(" / "));
        }
        f.small().draw(b, GuideView.fit(f.small(), title, crumbRight - x), x, oy + crumbY, mod != null ? t.text() : SiteDraw.alpha(t.text(), 0.95f));
    }

    private void drawBar(RenderBackend b, WikiTheme t, Fonts f, int y, int mx, int my, boolean open) {
        b.fill(0, y, width, BAR_H, 0xFF11152E);
        SiteDraw.hline(b, 0, y + BAR_H - 1f / b.guiScale(), width, SiteDraw.over(t.line(), 0xFF11152E));
        f.label().drawLeft(b, upper(section.name()), wrapX, y, BAR_H, t.accent());
        for (Hit h : hits) {
            GuideView.Rect r = h.rect();
            if (r == null || h.kind() == Kind.PAGE) continue;
            boolean enabled = h.kind() == Kind.SECTION_MENU || h.slug() != null;
            boolean hover = enabled && r.contains(mx, my - (y - barY));
            int ry = r.y() - barY + y;
            if (hover || h.kind() == Kind.SECTION_MENU && open) SiteDraw.rounded(b, r.x(), ry, r.w(), r.h(), r.h() / 2f, t.surface3());
            int ink = !enabled ? SiteDraw.alpha(t.text2(), 0.28f) : hover ? t.heading() : t.text2();
            switch (h.kind()) {
                case PREV -> SiteDraw.chevron(b, r.x() + r.w() / 2f - 1.5f, ry + r.h() / 2f, 9, 'l', ink);
                case NEXT -> SiteDraw.chevron(b, r.x() + r.w() / 2f + 1.5f, ry + r.h() / 2f, 9, 'r', ink);
                case SECTION_MENU -> {
                    f.body().drawLeft(b, title, r.x() + 14, ry, r.h(), t.heading());
                    SiteDraw.chevron(b, r.right() - 18, ry + r.h() / 2f + (open ? -1.5f : 1.5f), 8, open ? 'u' : 'd', t.heading());
                    String count = count();
                    float cx = r.right() + 6;
                    GuideView.Rect next = hits.stream().filter(n -> n.kind() == Kind.NEXT).findFirst().map(Hit::rect).orElse(null);
                    if (next != null && next.x() - cx >= f.small().width(count)) f.small().drawLeft(b, count, cx, ry, r.h(), t.muted());
                }
                default -> {}
            }
        }
    }

    private void drawModHeader(RenderBackend b, WikiTheme t, Fonts f, int oy, int mx, int my) {
        drawCrumbs(b, t, f, oy, t.muted(), mx, my);
        int iy = oy + icon.y();
        SiteDraw.framed(b, icon.x(), iy, icon.w(), icon.h(), 22, t.surface(), SiteDraw.over(t.line(), t.background()));
        RenderBackend.Texture tex = mod.icon() == null ? null : Assets.texture(b, mod.icon().path());
        if (tex != null) {
            b.blit(tex, icon.x() + 10, iy + 10, icon.w() - 20, icon.h() - 20, 0, 0, 1, 1, Palette.WHITE);
        } else {
            f.title().drawCentred(b, mod.name().isEmpty() ? "?" : mod.name().substring(0, 1).toUpperCase(Locale.ROOT), icon.x(), iy, icon.w(), icon.h(), t.accent(), false);
        }
        int tx = icon.right() + 8;
        f.label().draw(b, upper(typeName(mod.type())), tx, oy + labelY, t.accent());
        int y = oy + titleY;
        for (String line : titleLines) {
            f.title().draw(b, line, tx, y, t.heading());
            y += f.title().lineHeight;
        }
        if (!mod.authors().isEmpty()) {
            f.body().draw(b, GuideView.fit(f.body(), "by " + String.join(", ", mod.authors()), colX + colW - tx), tx, oy + authorsY, t.muted());
        }
        float cx = tx;
        int ch = chipH(f), cy = oy + chipsY;
        List<String[]> chips = new ArrayList<>();
        if (!mod.category().isBlank()) chips.add(new String[] {mod.category(), "cat"});
        chips.add(new String[] {typeName(mod.type()), ""});
        if (!runsOn(mod.environment()).isEmpty()) chips.add(new String[] {runsOn(mod.environment()), mod.environment()});
        for (String[] c : chips) {
            int cw = (int) Math.ceil(f.label().width(c[0])) + 20;
            if (cx + cw > colX + colW) break;
            boolean cat = c[1].equals("cat");
            int bg = cat ? SiteDraw.ACCENT_SOFT : t.surface2();
            SiteDraw.framed(b, cx, cy, cw, ch, ch / 2f, bg, cat ? bg : SiteDraw.over(t.line(), t.background()));
            int ink = cat ? t.heading() : c[1].equals("client") ? 0xFFA9C8F5 : c[1].equals("server") ? 0xFFFFB68A : t.text2();
            f.label().drawCentred(b, c[0], cx, cy, cw, ch, ink, false);
            cx += cw + 8;
        }
        y = oy + summaryY;
        for (String line : summaryLines) {
            f.body().draw(b, line, colX, y, t.text2());
            y += f.body().lineHeight;
        }
    }

    private void drawRail(RenderBackend b, WikiTheme t, Fonts f, int top, int scroll, int mx, int my) {
        int y0 = railScreenY(top, scroll);
        if (detailsH > 0) {
            int y = y0;
            SiteDraw.framed(b, railX, y, RAIL_W, detailsH, 12, t.surface(), SiteDraw.over(t.line(), t.background()));
            y += 20;
            f.label().draw(b, "DETAILS", railX + 20, y, t.accent());
            y += f.label().lineHeight + 10;
            for (int i = 0; i < facts.size(); i++) {
                Fact fact = facts.get(i);
                y += 8;
                f.label().draw(b, fact.label(), railX + 20, y, t.muted());
                y += f.label().lineHeight;
                for (String line : fact.lines()) {
                    f.small().draw(b, line, railX + 20, y, t.text());
                    y += f.small().lineHeight;
                }
                y += 6;
                if (i < facts.size() - 1) SiteDraw.hline(b, railX + 20, y - 1, RAIL_W - 40, SiteDraw.over(t.line(), t.surface()));
            }
        }
        if (toc.isEmpty()) return;
        f.label().draw(b, "ON THIS PAGE", railX, y0 + tocTop, t.accent());
        int listTop = y0 + tocTop + f.label().lineHeight + 10;
        int listBottom = y0 + tocH;
        SiteDraw.vline(b, railX, listTop, listBottom - listTop, SiteDraw.over(SiteList.lineStrong(t), t.background()));
        WikiLayout.Heading active = activeHeading(scroll);
        for (TocEntry e : toc) {
            int ey = y0 + e.y();
            if (ey + e.h() <= top || ey >= top + viewH) continue;
            boolean on = e.heading() == active, hover = mx >= railX && mx < railX + RAIL_W && my >= ey && my < ey + e.h();
            if (on) b.fill(railX - 1, ey, 2, e.h(), t.accent());
            int x = railX + (e.heading().level() >= 3 ? 28 : 14);
            int ly = ey + 5;
            for (String line : e.lines()) {
                f.small().draw(b, line, x, ly, on || hover ? t.heading() : t.muted());
                ly += f.small().lineHeight;
            }
        }
    }
}
