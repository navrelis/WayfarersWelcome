package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.Page;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SitePageTest {
    @TempDir
    Path dir;

    @Test
    void guidePageHeroShowsTheDocumentTitleWhileMenusKeepTheTab() {
        Defaults.copyIfMissing(dir, Defaults.ROOT);
        Content content = Content.load(dir);
        WikiIndex index = GuidePages.index(content, WikiPanel.bundle(), null);
        boolean differs = false;
        for (Page p : content.pages()) {
            String slug = GuidePages.slug(p);
            SitePage page = new SitePage(index, slug, index.document(slug));
            page.arrange(1600, 900, 1, SitePage.Fonts.of(1, 1600), GuideView.MEASURE);
            String doc = index.document(slug).title();
            assertEquals(doc, String.join(" ", page.titleLines), slug);
            assertEquals(p.tab(), page.title, "crumbs, section bar and search keep the page's tab: " + slug);
            differs |= !doc.equals(p.tab());
        }
        assertEquals(true, differs, "at least one default page has a heading that is not its tab");
    }

    @Test
    void wikiPageHeroKeepsThePageInfoTitle() {
        WikiIndex index = WikiLayoutTest.INDEX;
        SitePage page = new SitePage(index, "guide-basics", index.document("guide-basics"));
        page.arrange(1600, 900, 1, SitePage.Fonts.of(1, 1600), GuideView.MEASURE);
        assertEquals(index.page("guide-basics").title(), String.join(" ", page.titleLines));
    }

    private static SitePage mod(int width, String slug) {
        WikiIndex index = WikiPanel.bundle();
        SitePage page = new SitePage(index, slug, index.document(slug));
        page.arrange(width, 1080, 1, SitePage.Fonts.of(1, width), GuideView.MEASURE);
        return page;
    }

    @Test
    void modPageHasTheSitesCrumbsRailAndExternalButtons() {
        SitePage p = mod(1920, "mods/sodium");
        assertTrue(p.rail);
        assertEquals(280, p.railW, "the mod rail is 280 wide");
        assertEquals(414, p.colX, "740 + 72 + 280 centred in 1920");
        assertEquals(List.of("TYPE", "RUNS ON", "VERSION", "MOD ID", "FILE", "TAGS"), p.details.facts.stream().map(f -> f.label()).toList());
        assertEquals(List.of("CurseForge", "Wiki / Docs", "Source code"), p.details.buttons.stream().map(b -> b.label()).toList());
        assertEquals(659, p.details.height, 30, "the site's card is 659.2 high; the file name fits one line in our proportional code face (the site's monospace wraps it)");
        SitePage.Hit crumb = p.hitAt(414 + 5, 48 + 8 + SiteHeader.H, SiteHeader.H, 0);
        assertEquals(SitePage.Kind.PAGE, crumb.kind());
        assertEquals(WikiPanel.HOME, crumb.slug());
        boolean category = false;
        for (int x = 414; x < 414 + 300; x += 3) {
            SitePage.Hit h = p.hitAt(x, 48 + 8 + SiteHeader.H, SiteHeader.H, 0);
            category |= h != null && h.kind() == SitePage.Kind.LINK && "wiki:mods#performance".equals(h.slug());
        }
        assertTrue(category, "the category crumb links to its section of the mod list");
        int ry = p.railScreenY(SiteHeader.H, 0);
        var cf = p.details.buttons.get(0).rect();
        SitePage.Hit hit = p.hitAt(p.railX + cf.x() + 10, ry + cf.y() + 10, SiteHeader.H, 0);
        assertNotNull(hit);
        assertEquals(SitePage.Kind.LINK, hit.kind());
        assertEquals("https://www.curseforge.com/minecraft/mc-mods/sodium", hit.slug());
    }

    @Test
    void modArticleDropsMentionsAndLinksWhichTheBottomSectionsAndCardShow() {
        SitePage p = mod(1920, "mods/sodium");
        assertTrue(p.layout.headings().stream().noneMatch(h -> List.of("mentioned-in", "links").contains(h.id())));
        List<WikiIndex.Mod> related = SiteModBody.related(WikiPanel.bundle(), p.mod);
        assertEquals(6, related.size());
        assertTrue(related.stream().allMatch(m -> m.category().equals("Performance") && !m.slug().equals("sodium")));
        assertEquals(33, SiteModBody.inCategory(WikiPanel.bundle(), p.mod));
        long hits = 0;
        for (int y = 0; y < p.docH; y += 10) {
            for (int x = p.colX; x < p.colX + p.colW; x += 10) {
                SitePage.Hit h = p.hitAt(x, y + SiteHeader.H, SiteHeader.H, 0);
                if (h != null && h.kind() == SitePage.Kind.LINK && h.slug().startsWith("wiki:mods/")) hits++;
            }
        }
        assertTrue(hits > 0, "the related cards open mod pages");
    }

    @Test
    void everyCategoryHasASectionOnTheModList() {
        WikiIndex index = WikiPanel.bundle();
        var ids = index.document("mods").blocks().stream().filter(b -> b instanceof navrelis.wayfarerswelcome.content.wiki.WikiBlock.Heading)
                .map(b -> ((navrelis.wayfarerswelcome.content.wiki.WikiBlock.Heading) b).id()).toList();
        for (WikiIndex.Mod m : index.mods()) {
            String link = SiteChip.categoryLink(m.category());
            assertTrue(ids.contains(link.substring("wiki:mods#".length())), m.category() + " -> " + link);
        }
    }

    @Test
    void narrowWindowShowsTheDetailsCardInTheColumn() {
        SitePage p = mod(800, "mods/sodium");
        assertFalse(p.rail);
        assertTrue(p.articleTop > 0);
        long links = 0;
        for (int y = 0; y < p.articleTop; y += 6) {
            SitePage.Hit h = p.hitAt(p.colX + 60, y + SiteHeader.H, SiteHeader.H, 0);
            if (h != null && h.kind() == SitePage.Kind.LINK && h.slug().startsWith("https://")) links++;
        }
        assertTrue(links > 0, "the buttons are clickable above the article");
    }
}
