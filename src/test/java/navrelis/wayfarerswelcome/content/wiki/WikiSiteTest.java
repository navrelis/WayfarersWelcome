package navrelis.wayfarerswelcome.content.wiki;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class WikiSiteTest {
    @Test
    void theBundledSiteHasTheHomeAndTheFooter() {
        WikiSite site = WikiIndex.load().site();
        assertNotNull(site.home());
        assertNotNull(site.footer());
        assertFalse(site.home().hero().pitch().isEmpty());
        assertEquals(5, site.home().numbers().size());
        assertInstanceOf(WikiSite.Plate.class, site.home().beats().get(1));
        assertInstanceOf(WikiSite.Trailer.class, site.home().beats().get(5));
        assertEquals(9, ((WikiSite.Story) site.home().beats().get(6)).images().size());
        assertEquals(2, site.footer().columns().size());
        assertEquals("Affiliate link", site.footer().columns().get(1).tags().get(2));
    }

    @Test
    void missingKeysGiveEmptyValues() {
        WikiSite site = WikiIndex.load("/wiki-site-sparse/").site();
        WikiSite.Hero hero = site.home().hero();
        assertEquals("Hello", hero.pitch());
        assertEquals(new WikiSite.Link("Go", "wiki:a", false), hero.primary());
        assertEquals("", hero.secondary().label());
        assertEquals("", hero.secondaryNote());
        assertNull(hero.image());
        assertNull(hero.logo());
        assertTrue(site.home().numbers().isEmpty());
        WikiSite.Story story = (WikiSite.Story) site.home().beats().get(0);
        assertEquals("T", story.title());
        assertEquals(List.of(new WikiIndex.Image("/wiki-site-sparse/img/x.png", 4, 2)), story.images(), "an image without a path is dropped");
        assertTrue(story.paragraphs().isEmpty() && story.steps().isEmpty() && story.links().isEmpty());
        assertNull(((WikiSite.Plate) site.home().beats().get(1)).image());
        WikiSite.Trailer trailer = (WikiSite.Trailer) site.home().beats().get(2);
        assertEquals("https://example.com/v", trailer.target());
        assertEquals("", trailer.label());
    }

    @Test
    void footerColumnsKeepTagsAndCreditsKeepLinks() {
        WikiSite.Footer f = WikiIndex.load("/wiki-site-sparse/").site().footer();
        assertEquals("Affiliate link", f.columns().get(0).tags().get(0));
        assertEquals("wiki:b", f.columns().get(0).links().get(0).target());
        assertEquals(List.of(new WikiSite.Run("x ", false, null), new WikiSite.Run("y", false, "wiki:credits")), f.credits());
        assertEquals("", f.tagline());
    }

    @Test
    void missingOrBrokenFileGivesAnEmptySite() {
        assertSame(WikiSite.NONE, WikiIndex.load("/no-such-wiki/").site());
        assertSame(WikiSite.NONE, WikiIndex.load("/wiki-fixture/").site(), "a bundle without site.json");
        WikiSite broken = WikiIndex.load("/wiki-site-broken/").site();
        assertNull(broken.home());
        assertNull(broken.footer());
    }
}
