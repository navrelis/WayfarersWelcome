package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import navrelis.wayfarerswelcome.content.wiki.WikiBlock;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiLink;
import navrelis.wayfarerswelcome.content.wiki.WikiSearch;
import navrelis.wayfarerswelcome.content.wiki.WikiSpan;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

/** The real bundle in the jar: every page parses and lays out, every wiki link resolves, the search is fast enough. */
class WikiBundleTest {
    private static final WikiIndex INDEX = WikiPanel.bundle();

    @AfterAll
    static void reset() {
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
    }

    private static List<String> slugs() {
        List<String> out = new ArrayList<>();
        for (WikiIndex.PageInfo p : INDEX.pages()) out.add(p.slug());
        for (WikiIndex.Mod m : INDEX.mods()) out.add("mods/" + m.slug());
        return out;
    }

    @Test
    void bundleIsThere() {
        assertEquals(85, INDEX.pages().size(), "pages");
        assertEquals(427, INDEX.mods().size(), "mods");
        for (WikiIndex.Section s : INDEX.sections()) {
            for (String slug : s.pages()) assertNotNull(INDEX.page(slug), "section " + s.name() + " lists unknown page " + slug);
        }
    }

    @Test
    void everyPageParsesAndLaysOutInsideTheColumn() {
        List<String> problems = new ArrayList<>();
        for (String slug : slugs()) {
            WikiDoc doc = INDEX.document(slug);
            if (doc == null) {
                problems.add(slug + ": no document");
                continue;
            }
            for (int width : new int[] {160, 360}) {
                try {
                    WikiLayout l = new WikiLayout(doc, INDEX, WikiTheme.site());
                    l.layout(width, 3);
                    float slack = 0.5f / 3 + 1e-3f;
                    for (WikiLayout.Op op : l.ops) {
                        float[] b = bounds(op);
                        if (b[0] < -slack || b[2] > width + slack) {
                            problems.add(slug + "@" + width + ": " + op);
                            break;
                        }
                    }
                } catch (RuntimeException e) {
                    problems.add(slug + "@" + width + ": " + e);
                }
            }
        }
        assertEquals(List.of(), problems);
    }

    @Test
    void everyWikiLinkResolves() {
        Set<String> problems = new TreeSet<>();
        for (String slug : slugs()) {
            WikiDoc doc = INDEX.document(slug);
            for (String link : links(doc.blocks())) {
                WikiLink l = WikiLink.parse(link);
                if (l == null) {
                    problems.add(slug + ": unreadable link " + link);
                } else if (!l.external()) {
                    WikiDoc target = INDEX.document(l.slug());
                    if (target == null) {
                        problems.add(slug + ": unknown page " + link);
                    } else if (l.anchor() != null && target.headings().stream().noneMatch(h -> h.id().equals(l.anchor()))) {
                        problems.add(slug + ": unknown anchor " + link);
                    }
                }
            }
        }
        assertEquals(Set.of(), problems);
    }

    @Test
    void searchBuildsAndAnswersFast() {
        long t0 = System.nanoTime();
        WikiSearch search = WikiSearch.of(INDEX);
        double buildMs = (System.nanoTime() - t0) / 1e6;
        assertTrue(buildMs < 2000, "build " + buildMs + " ms");
        search.search("warm", 20);
        for (String q : new String[] {"way", "waystones", "how do i", "zzzz", "sodium"}) {
            long t = System.nanoTime();
            List<WikiSearch.Result> r = search.search(q, 30);
            double ms = (System.nanoTime() - t) / 1e6;
            assertTrue(ms < 40, "query '" + q + "' took " + ms + " ms");
            assertEquals(q.equals("zzzz"), r.isEmpty(), q);
        }
        assertFalse(search.search("way", 30).isEmpty());
    }

    // ---- helpers ----

    private static float[] bounds(WikiLayout.Op op) {
        return switch (op) {
            case WikiLayout.TextOp t -> new float[] {t.x(), t.y(), t.x() + t.font().width(t.text()), t.y() + WikiLayout.LINE};
            case WikiLayout.SpriteOp s -> new float[] {s.x(), s.y(), s.x() + s.w(), s.y() + s.h()};
            case WikiLayout.FillOp f -> new float[] {f.x(), f.y(), f.x() + f.w(), f.y() + f.h()};
            case WikiLayout.ImageOp i -> new float[] {i.x(), i.y(), i.x() + i.w(), i.y() + i.h()};
        };
    }

    private static List<String> links(List<WikiBlock> blocks) {
        List<String> out = new ArrayList<>();
        for (WikiBlock b : blocks) {
            switch (b) {
                case WikiBlock.Heading h -> spans(h.spans(), out);
                case WikiBlock.Paragraph p -> spans(p.spans(), out);
                case WikiBlock.ListBlock l -> l.items().forEach(i -> spans(i.spans(), out));
                case WikiBlock.Table t -> {
                    t.header().forEach(c -> spans(c, out));
                    t.rows().forEach(r -> r.forEach(c -> spans(c, out)));
                }
                case WikiBlock.Quote q -> out.addAll(links(q.blocks()));
                case WikiBlock.Callout c -> out.addAll(links(c.blocks()));
                default -> {}
            }
        }
        return out;
    }

    private static void spans(List<WikiSpan> spans, List<String> out) {
        for (WikiSpan s : spans) if (s.link() != null) out.add(s.link());
    }
}
