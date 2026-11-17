package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import navrelis.wayfarerswelcome.content.wiki.WikiParser;
import org.junit.jupiter.api.Test;

/** The Archivo display faces, WikiLayout.headings() and the SITE theme. */
class WikiThemeTest {
    private static final Assets A = Assets.get();

    @Test
    void displayFacesLoadForEveryRoleAndScale() {
        for (Assets.Display d : Assets.Display.values()) {
            assertSame(A.font, A.display(d, 1), "scale 1 keeps the pixel font: " + d);
            for (int s = Assets.DISPLAY_MIN_SCALE; s <= Assets.DISPLAY_MAX_SCALE; s++) {
                Font f = A.display(d, s);
                assertNotSame(A.font, f, d + " " + s);
                assertEquals(s, f.texels, "one texel per screen pixel: " + d + " " + s);
                assertTrue(f.lineHeight > 0 && f.width("Wayfarers") > 0);
            }
            assertSame(A.display(d, Assets.DISPLAY_MAX_SCALE), A.display(d, Assets.DISPLAY_MAX_SCALE + 4), "above the largest face, the largest face");
        }
    }

    @Test
    void sizesGrowFromLabelToTitle() {
        for (int s = 2; s <= 6; s++) {
            int title = A.display(Assets.Display.TITLE, s).lineHeight, h2 = A.display(Assets.Display.H2, s).lineHeight;
            int h3 = A.display(Assets.Display.H3, s).lineHeight, nav = A.display(Assets.Display.NAV, s).lineHeight;
            int label = A.display(Assets.Display.LABEL, s).lineHeight;
            assertTrue(title > h2 && h2 > h3 && h3 >= nav && nav >= label, s + ": " + title + " " + h2 + " " + h3 + " " + nav + " " + label);
            assertTrue(A.display(Assets.Display.H2, s).width("Quick facts") > A.body(s).width("Quick facts"));
        }
    }

    @Test
    void everyFaceHasTheHeadingCharactersInsideItsLine() {
        for (Assets.Display d : Assets.Display.values()) {
            for (int s = 2; s <= 6; s++) {
                Font f = A.display(d, s);
                for (char c = 0x21; c <= 0x7E; c++) assertTrue(f.has(c), d + " " + s + " has " + c);
                for (char c : "–—‘’“”•…éÜ".toCharArray()) assertTrue(f.has(c), d + " " + s + " has " + (int) c);
                JsonObject face = Assets.json(Assets.FONT_ROOT + "display/" + d.name().toLowerCase() + "_" + s + ".json");
                int line = face.get("line_height").getAsInt();
                assertEquals(0, line % s, "a whole number of GUI pixels");
                for (Map.Entry<String, JsonElement> e : face.getAsJsonObject("glyphs").entrySet()) {
                    if (e.getKey().charAt(0) > 0x7E) continue;
                    JsonObject g = e.getValue().getAsJsonObject();
                    int top = g.get("yoff").getAsInt();
                    assertTrue(top >= 0 && top + g.get("h").getAsInt() <= line, d + " " + s + " glyph " + e.getKey() + " inside the line");
                }
            }
        }
    }

    @Test
    void labelFaceDrawsCapitalsWithLetterSpacing() {
        Font label = A.display(Assets.Display.LABEL, 3), nav = A.display(Assets.Display.NAV, 3);
        assertEquals(label.width("A"), label.width("a"), 0);
        assertArrayEquals(label.ink("Quick facts"), label.ink("QUICK FACTS"), 0);
        assertTrue(label.width("Quick facts") > nav.width("Quick facts") * 0.7f, "tracked wider than the same size without spacing");
    }

    @Test
    void headingsListLevelsTwoAndThreeInPageOrder() {
        WikiLayout book = new WikiLayout(WikiLayoutTest.INDEX.document("guide-basics"), WikiLayoutTest.INDEX);
        book.layout(300, 3);
        assertTrue(book.headings().size() >= 3, book.headings().toString());
        float last = -1;
        for (WikiLayout.Heading h : book.headings()) {
            assertTrue(h.level() == 2 || h.level() == 3);
            assertEquals(book.anchorY(h.id()), h.y(), 0, h.id());
            assertTrue(h.y() > last, "in page order");
            assertTrue(!h.text().isBlank());
            last = h.y();
        }
        WikiLayout site = new WikiLayout(WikiLayoutTest.INDEX.document("guide-basics"), WikiLayoutTest.INDEX, WikiTheme.SITE);
        site.layout(300, 3);
        assertEquals(book.headings().stream().map(WikiLayout.Heading::id).toList(), site.headings().stream().map(WikiLayout.Heading::id).toList());
        assertEquals(book.headings().stream().map(WikiLayout.Heading::text).toList(), site.headings().stream().map(WikiLayout.Heading::text).toList());
        assertThrows(UnsupportedOperationException.class, () -> site.headings().clear());
    }

    @Test
    void headingsSkipLevelFourAndFollowTheText() {
        WikiLayout l = new WikiLayout(WikiParser.parse("## One **bold** {#one}\n\ntext\n\n### Two {#two}\n\n#### Small {#small}\n\ntext\n\n## Three {#three}\n"),
                WikiLayoutTest.INDEX, WikiTheme.SITE);
        l.layout(300, 2);
        assertEquals(List.of("one", "two", "three"), l.headings().stream().map(WikiLayout.Heading::id).toList());
        assertEquals("One bold", l.headings().get(0).text());
        assertEquals(List.of(2, 3, 2), l.headings().stream().map(WikiLayout.Heading::level).toList());
        l.layout(150, 2);
        assertTrue(l.headings().get(2).y() > 0, "relayout refreshes the list");
    }

    @Test
    void siteThemeStaysInsideTheColumn() {
        List<String> problems = new ArrayList<>();
        for (String slug : WikiLayoutTest.PAGES) {
            for (int scale = 1; scale <= 4; scale++) {
                for (int width = 120; width <= 400; width += 13) {
                    WikiLayout l = new WikiLayout(WikiLayoutTest.INDEX.document(slug), WikiLayoutTest.INDEX, WikiTheme.SITE);
                    l.layout(width, scale);
                    float slack = 0.5f / scale + 1e-3f;
                    for (WikiLayout.Op op : l.ops) {
                        float[] b = switch (op) {
                            case WikiLayout.TextOp t -> new float[] {t.x(), t.y(), t.x() + t.font().width(t.text()), t.y() + t.font().lineHeight};
                            case WikiLayout.SpriteOp s -> new float[] {s.x(), s.y(), s.x() + s.w(), s.y() + s.h()};
                            case WikiLayout.FillOp f -> new float[] {f.x(), f.y(), f.x() + f.w(), f.y() + f.h()};
                            case WikiLayout.ImageOp i -> new float[] {i.x(), i.y(), i.x() + i.w(), i.y() + i.h()};
                        };
                        if (b[0] < -slack || b[2] > width + slack || b[3] > l.height() + 2) problems.add(slug + " " + width + "@" + scale + ": " + op);
                    }
                }
            }
        }
        assertEquals(List.of(), problems.stream().limit(10).toList());
    }

    @Test
    void themesCarryTheWebsiteTokens() {
        WikiTheme s = WikiTheme.SITE;
        assertEquals(0xFF0B0E1F, s.background());
        assertEquals(0xFFFFC861, s.link());
        assertEquals(0xFFFFF6DE, s.heading());
        assertEquals(Palette.PARCHMENT, WikiTheme.BOOK.background());
        assertEquals(Palette.LINK, WikiTheme.BOOK.link());
    }
}
