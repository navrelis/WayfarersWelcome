package navrelis.wayfarerswelcome.content.wiki;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class WikiSearchTest {
    private static WikiSearch.Entry page(String slug, String title, String summary, String body) {
        return WikiSearch.entry(slug, title, summary, WikiParser.parse(body));
    }

    private static final WikiSearch SEARCH = new WikiSearch(List.of(
            page("travel", "Exploration & Travel", "Maps, compasses and roads.", "Intro text.\n## Waystones {#waystones}\nActivate a waystone to travel."),
            page("waystones", "Waystones", "Fast travel between shrines.", "## Recipes {#recipes}\nA Warp Stone first."),
            page("tips", "Tips & Tricks", "Short tips.", "## Travel {#travel}\nUse a waystone near home. Waystones everywhere.\n:::spoiler Secret\nThe dragon hides here.\n:::"),
            page("mods/waystones", "Waystones (mod)", "Teleport shrines. BlayTheNinth Exploration", "")));

    private static List<String> slugs(String query) {
        return SEARCH.search(query, 10).stream().map(WikiSearch.Result::slug).toList();
    }

    @Test
    void titleBeatsHeadingBeatsBody() {
        assertEquals(List.of("waystones", "mods/waystones", "travel", "tips"), slugs("waystones"));
    }

    @Test
    void caseInsensitivePrefixAndAllTerms() {
        assertEquals(slugs("waystones"), slugs("WAYSTO"));
        assertEquals(List.of("waystones"), slugs("warp sto"));
        assertEquals(List.of(), slugs("warp dragon"));
        assertEquals(List.of(), slugs("   "));
    }

    @Test
    void spoilersAreNotSearched() {
        assertEquals(List.of(), slugs("dragon"));
    }

    @Test
    void sectionAnchorAndSnippet() {
        WikiSearch.Result r = SEARCH.search("activate", 5).get(0);
        assertEquals("travel", r.slug());
        assertEquals("waystones", r.anchor());
        assertEquals("Waystones", r.heading());
        assertTrue(r.snippet().contains("Activate a waystone"), r.snippet());
        WikiSearch.Result title = SEARCH.search("tricks", 5).get(0);
        assertNull(title.anchor());
        assertEquals("Short tips.", title.snippet());
    }

    @Test
    void aTitleWithTheQueryWordAsPrefixIsAPageHitEvenIfAHeadingMatchesBetter() {
        WikiSearch s = new WikiSearch(List.of(page("waystones", "Waystones", "Shrines.", "## Warp Stone and waystones {#warp}\nWay way way. Waystones waystones.")));
        WikiSearch.Result r = s.search("way", 5).get(0);
        assertNull(r.heading(), "the title matches: the page itself");
        assertNull(r.anchor());
        assertEquals("warp", s.search("warp", 5).get(0).anchor(), "a word only the heading has is still a section hit");
    }

    @Test
    void maxResults() {
        assertEquals(2, SEARCH.search("waystone", 2).size());
    }

    @Test
    void fixtureBundle() {
        WikiSearch s = WikiSearch.of(WikiIndex.load("/wiki-fixture/"));
        assertEquals("lists-and-tables", s.search("tables", 5).get(0).slug());
        assertEquals("mods/test-mod", s.search("navrelis", 5).get(0).slug());
        assertEquals("callouts", s.search("lore box", 5).get(0).slug());
    }

    @Test
    void fastOnFiveHundredPages() {
        Random r = new Random(3);
        String[] words = "fire road journal waystone boss nether dragon farm quest map key table spruce lantern ember coin".split(" ");
        List<WikiSearch.Entry> entries = new ArrayList<>();
        for (int p = 0; p < 500; p++) {
            StringBuilder md = new StringBuilder();
            for (int h = 0; h < 8; h++) {
                md.append("## Heading ").append(words[r.nextInt(words.length)]).append(" ").append(h).append("\n");
                for (int w = 0; w < 250; w++) md.append(words[r.nextInt(words.length)]).append(w % 17 == 0 ? ".\n" : " ");
                md.append("\n\n");
            }
            entries.add(page("p" + p, "Page " + words[r.nextInt(words.length)] + " " + p, "Summary " + words[r.nextInt(words.length)], md.toString()));
        }
        WikiSearch big = new WikiSearch(entries);
        String[] keystrokes = {"w", "wa", "way", "ways", "wayst", "waysto", "waystone", "waystone b", "waystone bo", "waystone boss"};
        for (String k : keystrokes) big.search(k, 20); // warm up
        long start = System.nanoTime();
        for (String k : keystrokes) assertTrue(big.search(k, 20).size() <= 20);
        long perKeystroke = (System.nanoTime() - start) / keystrokes.length / 1_000_000;
        assertTrue(perKeystroke < 40, perKeystroke + " ms per keystroke");
    }
}
