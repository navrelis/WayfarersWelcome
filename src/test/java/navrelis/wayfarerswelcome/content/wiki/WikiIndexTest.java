package navrelis.wayfarerswelcome.content.wiki;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class WikiIndexTest {
    private final WikiIndex index = WikiIndex.load("/wiki-fixture/");

    @Test
    void sectionsPagesAndMods() {
        assertEquals(List.of("Guides", "Story & quests"), index.sections().stream().map(WikiIndex.Section::name).toList());
        assertEquals(List.of("guide-basics", "lists-and-tables"), index.sections().get(0).pages());
        assertEquals(3, index.pages().size());
        WikiIndex.PageInfo p = index.page("guide-basics");
        assertEquals("Guide Basics", p.title());
        assertEquals(new WikiIndex.Image("/wiki-fixture/img/shots/tiny.png", 32, 16), p.hero());
        assertNull(index.page("lists-and-tables").hero());
        WikiIndex.Mod m = index.mod("test-mod");
        assertEquals(List.of("Navrelis", "Someone Else"), m.authors());
        assertTrue(m.custom());
        assertNull(index.page("nope"));
        assertNull(index.mod("nope"));
    }

    @Test
    void modIdFileTagsLinksAndDescriptionAreReadAndOldBundlesStillLoad() {
        WikiIndex fields = WikiIndex.load("/wiki-mod-fields/");
        WikiIndex.Mod full = fields.mod("full");
        assertEquals("full_id", full.modId());
        assertEquals("full-1.0.jar", full.file());
        assertEquals(List.of("one", "two"), full.tags());
        assertEquals(List.of(new WikiIndex.Link("CurseForge", "https://example.org/cf"), new WikiIndex.Link("Source code", "https://example.org/src")),
                full.links(), "a link without an address is dropped");
        assertEquals("The mod's own words.", full.description());
        WikiIndex.Mod old = fields.mod("old");
        assertEquals("", old.modId() + old.file() + old.description());
        assertTrue(old.tags().isEmpty() && old.links().isEmpty());
        assertTrue(index.mod("test-mod").links().isEmpty(), "a bundle built before the fields were added");
    }

    @Test
    void groupsAreReadAndABundleWithoutThemHasOneUntitledGroup() {
        List<WikiIndex.Section> sections = WikiIndex.load("/wiki-mod-fields/").sections();
        assertEquals(List.of(new WikiIndex.Group("First", List.of("a")), new WikiIndex.Group("", List.of("b", "c"))), sections.get(0).groups());
        assertEquals(List.of(new WikiIndex.Group("", List.of("d", "e"))), sections.get(1).groups(), "no groups key: one untitled group");
        assertEquals(List.of(new WikiIndex.Group("", List.of("guide-basics", "lists-and-tables"))), index.sections().get(0).groups());
    }

    @Test
    void documentsAreCachedAndMissingOnesNull() {
        WikiDoc d = index.document("callouts");
        assertEquals("Callouts", d.title());
        assertSame(d, index.document("callouts"));
        assertNotNull(index.document("mods/test-mod"));
        assertNull(index.document("missing"));
        assertNull(index.document("../index"));
        assertEquals("/wiki-fixture/img/a.png", index.resolve("img/a.png"));
    }

    @Test
    void missingBundleIsEmpty() {
        WikiIndex none = WikiIndex.load("/no-such-wiki/");
        assertTrue(none.pages().isEmpty() && none.sections().isEmpty() && none.mods().isEmpty());
        assertNull(none.document("anything"));
    }

    @Test
    void links() {
        assertEquals(new WikiLink("getting-started", "keys", null), WikiLink.parse("wiki:getting-started#keys"));
        assertEquals(new WikiLink("mods/sodium", null, null), WikiLink.parse("wiki:mods/sodium"));
        assertTrue(WikiLink.parse("https://discord.gg/x").external());
        assertNull(WikiLink.parse("getting-started"));
        assertNull(WikiLink.parse("wiki:"));
        assertNull(WikiLink.parse(null));
    }
}
