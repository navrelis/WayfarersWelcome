package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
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
}
