package navrelis.wayfarerswelcome.content.wiki;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class WikiParserTest {
    private static List<WikiBlock> body(String md) {
        return WikiParser.parse("---\ntitle: T\n---\n" + md).blocks();
    }

    private static WikiSpan only(List<WikiSpan> spans, String text) {
        return spans.stream().filter(s -> s.text().equals(text)).findFirst().orElseThrow(() -> new AssertionError(text + " in " + spans));
    }

    @Test
    void frontMatterTitle() {
        WikiDoc d = WikiParser.parse("---\ntitle: \"Tips & Tricks\"\nslug: tips\n---\nText.");
        assertEquals("Tips & Tricks", d.title());
        assertEquals(1, d.blocks().size());
        assertEquals("", WikiParser.parse("No front matter.").title());
    }

    @Test
    void headingsWithIdsAndLevels() {
        List<WikiBlock> b = body("## First steps {#first}\n### Keys\n#### Small {#s}\n# Clamped\n###### Deep");
        WikiBlock.Heading h = (WikiBlock.Heading) b.get(0);
        assertEquals(2, h.level());
        assertEquals("first", h.id());
        assertEquals("First steps", WikiDoc.plain(h.spans()));
        assertEquals("keys", ((WikiBlock.Heading) b.get(1)).id());
        assertEquals(4, ((WikiBlock.Heading) b.get(2)).level());
        assertEquals(2, ((WikiBlock.Heading) b.get(3)).level());
        assertEquals(4, ((WikiBlock.Heading) b.get(4)).level());
    }

    @Test
    void paragraphsJoinLinesAndHardBreak() {
        List<WikiBlock> b = body("one\ntwo\\\nthree\n\nnext");
        assertEquals(2, b.size());
        List<WikiSpan> s = ((WikiBlock.Paragraph) b.get(0)).spans();
        assertEquals("one two", s.get(0).text());
        assertTrue(s.get(1).isBreak());
        assertEquals("three", s.get(2).text());
    }

    @Test
    void inlineStyles() {
        List<WikiSpan> s = WikiParser.inline("**bold**, *italic*, ~~gone~~ and `co*de*` plus ***both***");
        assertEquals(WikiSpan.BOLD, only(s, "bold").flags());
        assertEquals(WikiSpan.ITALIC, only(s, "italic").flags());
        assertEquals(WikiSpan.STRIKE, only(s, "gone").flags());
        assertEquals(WikiSpan.CODE, only(s, "co*de*").flags());
        assertTrue(only(s, "both").is(WikiSpan.BOLD) && only(s, "both").is(WikiSpan.ITALIC));
    }

    @Test
    void codeSpanRunsAndLoneBacktick() {
        assertEquals("a`b", only(WikiParser.inline("x ``a`b`` y"), "a`b").text());
        List<WikiSpan> s = WikiParser.inline("a lone ` backtick");
        assertEquals(1, s.size());
        assertEquals("a lone ` backtick", s.get(0).text());
    }

    @Test
    void keys() {
        List<WikiSpan> s = WikiParser.inline("press [[Ctrl]]+[[K]], [[+]] or [[`]] or [[Page Up]]");
        assertTrue(only(s, "Ctrl").is(WikiSpan.KEY));
        assertTrue(only(s, "K").is(WikiSpan.KEY));
        assertTrue(s.stream().anyMatch(x -> x.text().equals("+") && x.is(WikiSpan.KEY)));
        assertTrue(only(s, "+").flags() == 0, "the + between two keys is text");
        assertTrue(only(s, "`").is(WikiSpan.KEY));
        assertTrue(only(s, "Page Up").is(WikiSpan.KEY));
    }

    @Test
    void linksAndBareUrls() {
        List<WikiSpan> s = WikiParser.inline("[a page](wiki:getting-started#keys), [**bold link**](wiki:mods/sodium) and https://fabricmc.net.");
        assertEquals("wiki:getting-started#keys", only(s, "a page").link());
        assertEquals("wiki:mods/sodium", only(s, "bold link").link());
        assertTrue(only(s, "bold link").is(WikiSpan.BOLD));
        assertEquals("https://fabricmc.net", only(s, "https://fabricmc.net").link());
        assertEquals(".", s.get(s.size() - 1).text());
        assertNull(only(WikiParser.inline("[not a link] (x)"), "[not a link] (x)").link());
    }

    @Test
    void escapes() {
        List<WikiSpan> s = WikiParser.inline("\\*not italic\\* \\[x\\] \\\\ a\\|b");
        assertEquals(1, s.size());
        assertEquals("*not italic* [x] \\ a|b", s.get(0).text());
    }

    @Test
    void listsNestedOrderedAndTasks() {
        WikiBlock.ListBlock l = (WikiBlock.ListBlock) body("""
                - a
                  - b
                    - c
                      - d
                  - e
                    continued
                - [ ] open
                - [x] done
                """).get(0);
        assertEquals(List.of(0, 1, 2, 2, 1, 0, 0), l.items().stream().map(WikiBlock.Item::depth).toList());
        assertEquals("e continued", WikiDoc.plain(l.items().get(4).spans()));
        assertEquals(0, l.items().get(5).task());
        assertEquals(1, l.items().get(6).task());
        assertEquals("done", WikiDoc.plain(l.items().get(6).spans()));

        WikiBlock.ListBlock o = (WikiBlock.ListBlock) body("3. three\n7. four\n   1. sub\n   1. sub two\n9. five").get(0);
        assertEquals(List.of(3, 4, 1, 2, 5), o.items().stream().map(WikiBlock.Item::number).toList());
        assertTrue(o.items().get(0).ordered());
    }

    @Test
    void listEndsAtBlankLineAndBlocks() {
        List<WikiBlock> b = body("- a\n- b\n## Next\n- c\n\n1. new");
        assertEquals(4, b.size());
        assertInstanceOf(WikiBlock.Heading.class, b.get(1));
        assertEquals(1, ((WikiBlock.ListBlock) b.get(3)).items().get(0).number());
    }

    @Test
    void tables() {
        WikiBlock.Table t = (WikiBlock.Table) body("""
                | Setting | Value | Note |
                |:--------|:-----:|-----:|
                | Keys | [[Ctrl]]+[[K]] | a \\| b |
                | `a|b` | | |
                | Short |
                | 1 | 2 | 3 | 4 |
                """).get(0);
        assertEquals(List.of(WikiBlock.Align.LEFT, WikiBlock.Align.CENTER, WikiBlock.Align.RIGHT), t.align());
        assertEquals("Setting", WikiDoc.plain(t.header().get(0)));
        assertEquals(4, t.rows().size());
        assertEquals("a | b", WikiDoc.plain(t.rows().get(0).get(2)));
        assertEquals("a|b", t.rows().get(1).get(0).get(0).text());
        assertTrue(t.rows().get(1).get(1).isEmpty());
        assertEquals(3, t.rows().get(2).size());
        assertEquals(3, t.rows().get(3).size());
    }

    @Test
    void quoteCodeRuleImage() {
        List<WikiBlock> b = body("""
                > A quote
                > on two lines.

                ```json
                { "a": 1 }
                  indented
                ```

                ---

                ![Alt text](img/shots/a.png =640x360 "The caption")

                ![No caption](img/b.png =32x16)

                ![No size](img/c.png)
                """);
        WikiBlock.Quote q = (WikiBlock.Quote) b.get(0);
        assertEquals("A quote on two lines.", WikiDoc.plain(((WikiBlock.Paragraph) q.blocks().get(0)).spans()));
        assertEquals("{ \"a\": 1 }\n  indented", ((WikiBlock.Code) b.get(1)).text());
        assertInstanceOf(WikiBlock.Rule.class, b.get(2));
        assertEquals(new WikiBlock.Image("img/shots/a.png", 640, 360, "Alt text", "The caption"), b.get(3));
        assertEquals("", ((WikiBlock.Image) b.get(4)).caption());
        assertInstanceOf(WikiBlock.Paragraph.class, b.get(5), "an image without a size stays text");
    }

    @Test
    void calloutsNestedWithDefaultsAndUnknownKinds() {
        List<WikiBlock> b = body("""
                :::tip
                A tip.
                :::

                :::spoiler Where is it?
                Hidden.

                :::note Inner
                - one
                :::
                ```
                :::
                ```
                :::

                :::banner
                Unknown.
                :::

                :::lore
                Unclosed lore.
                """);
        WikiBlock.Callout tip = (WikiBlock.Callout) b.get(0);
        assertEquals("tip", tip.kind());
        assertEquals("Tip", tip.title());
        WikiBlock.Callout spoiler = (WikiBlock.Callout) b.get(1);
        assertEquals("Where is it?", spoiler.title());
        assertEquals(3, spoiler.blocks().size());
        assertEquals("Inner", ((WikiBlock.Callout) spoiler.blocks().get(1)).title());
        assertEquals(":::", ((WikiBlock.Code) spoiler.blocks().get(2)).text());
        assertEquals("note", ((WikiBlock.Callout) b.get(2)).kind());
        WikiBlock.Callout lore = (WikiBlock.Callout) b.get(3);
        assertEquals("From the Lamplighter's Journal", lore.title());
        assertEquals(1, lore.blocks().size());
    }

    @Test
    void unknownConstructsStayText() {
        List<WikiBlock> b = body("{{mod:leftover}} and :::banner and <b>html</b>\n:::");
        assertEquals(1, b.size());
        assertEquals("{{mod:leftover}} and :::banner and <b>html</b> :::", WikiDoc.plain(((WikiBlock.Paragraph) b.get(0)).spans()));
    }

    @Test
    void headingsAndPlainText() {
        WikiDoc d = WikiParser.parse("## A {#a}\ntext\n:::note\n### B {#b}\n:::\n");
        assertEquals(List.of("a", "b"), d.headings().stream().map(WikiBlock.Heading::id).toList());
        assertTrue(d.plainText().contains("text"));
    }

    @Test
    void neverThrowsOnGarbage() {
        Random r = new Random(7);
        String alphabet = "#*_~`[]()!|:->\\ \nab1{}=x\"";
        for (int n = 0; n < 2000; n++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 80; i++) sb.append(alphabet.charAt(r.nextInt(alphabet.length())));
            assertNotNull(WikiParser.parse(sb.toString()));
        }
    }

    @Test
    void fixturePagesParse() {
        WikiIndex index = WikiIndex.load("/wiki-fixture/");
        for (String slug : List.of("guide-basics", "lists-and-tables", "callouts", "mods/test-mod")) {
            WikiDoc d = index.document(slug);
            assertNotNull(d, slug);
            assertTrue(d.blocks().size() > 2, slug);
        }
    }
}
