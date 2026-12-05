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
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.wiki.WikiParser;
import org.junit.jupiter.api.Test;

/** The Archivo display faces, WikiLayout.headings() and the SITE theme. */
class WikiThemeTest {
    private static final Assets A = Assets.get();

    private static final float[] SCALES = {0.75f, 1, 1.1f, 1.25f, 1.5f, 2};

    @Test
    void displayFacesLoadForEveryRoleAndScale() {
        for (Assets.Display d : Assets.Display.values()) {
            for (float s : SCALES) {
                Font f = A.display(d, s);
                assertNotSame(A.font, f, d + " " + s);
                assertEquals(s, f.texels, "atlas texels are device px: " + d + " " + s);
                assertEquals(Math.round(d.size * d.line), f.lineHeight, d + " " + s);
                assertTrue(f.width("Wayfarers") > 0);
            }
        }
    }

    @Test
    void sizesGrowFromLabelToTitle() {
        for (float s : SCALES) {
            float title = A.display(Assets.Display.TITLE, s).width("Quick facts"), h2 = A.display(Assets.Display.H2, s).width("Quick facts");
            float h3 = A.display(Assets.Display.H3, s).width("Quick facts"), nav = A.display(Assets.Display.NAV, s).width("Quick facts");
            assertTrue(title > h2 && h2 > h3 && h3 > nav, s + ": " + title + " " + h2 + " " + h3 + " " + nav);
            assertTrue(h2 > A.body(s).width("Quick facts"));
        }
    }

    @Test
    void everyFaceHasTheHeadingCharacters() {
        for (Assets.Display d : Assets.Display.values()) {
            Font f = A.display(d, 1.25f);
            for (char c = 0x21; c <= 0x7E; c++) assertTrue(f.has(c), d + " has " + c);
            for (char c : "–—‘’“”•…éÜ".toCharArray()) assertTrue(f.has(c), d + " has " + (int) c);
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
        WikiLayout site = new WikiLayout(WikiLayoutTest.INDEX.document("guide-basics"), WikiLayoutTest.INDEX, WikiTheme.site());
        site.layout(300, 3);
        assertTrue(site.headings().size() >= 3, site.headings().toString());
        float last = -1;
        for (WikiLayout.Heading h : site.headings()) {
            assertTrue(h.level() == 2 || h.level() == 3);
            assertEquals(site.anchorY(h.id()), h.y(), 0, h.id());
            assertTrue(h.y() > last, "in page order");
            assertTrue(!h.text().isBlank());
            last = h.y();
        }
        assertThrows(UnsupportedOperationException.class, () -> site.headings().clear());
    }

    @Test
    void headingsSkipLevelFourAndFollowTheText() {
        WikiLayout l = new WikiLayout(WikiParser.parse("## One **bold** {#one}\n\ntext\n\n### Two {#two}\n\n#### Small {#small}\n\ntext\n\n## Three {#three}\n"),
                WikiLayoutTest.INDEX, WikiTheme.site());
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
                    WikiLayout l = new WikiLayout(WikiLayoutTest.INDEX.document(slug), WikiLayoutTest.INDEX, WikiTheme.site());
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

    /** Callouts, code blocks, tables and the lore box have the site's radius (8, lore 4): the corner pixel is the page, the middle of the edge the box. */
    @Test
    void boxesHaveRoundCorners() {
        String md = ":::tip\ntext\n:::\n\n```\ncode\n```\n\n| a | b |\n|---|---|\n| 1 | 2 |\n| 3 | 4 |\n";
        for (float scale : new float[] {1, 1.25f}) {
            GuiScale.setContentScale(scale);
            ImageBackend b = new ImageBackend(1920, 1080, 0);
            WikiLayout l = new WikiLayout(WikiParser.parse(md), WikiLayoutTest.INDEX, WikiTheme.site());
            l.layout(740, b.scale);
            List<WikiLayout.FillOp> boxes = l.ops.stream().filter(o -> o instanceof WikiLayout.FillOp f && f.radius() > 0).map(o -> (WikiLayout.FillOp) o).toList();
            assertTrue(boxes.size() >= 3, "callout bar and tint, code block and table: " + boxes.size());
            for (WikiLayout.FillOp f : boxes) assertTrue(f.radius() >= 7 && f.radius() <= 8, "radius 8, the table header 7: " + f);
            b.fill(0, 0, b.width, b.height, WikiTheme.site().background());
            l.draw(b, 20, 20, 0, 1e6f, null);
            for (WikiLayout.FillOp f : boxes) {
                int cx = Math.round((20 + f.x()) * b.scale), cy = Math.round((20 + f.y()) * b.scale);
                assertEquals(WikiTheme.site().background() | 0xFF000000, b.image.getRGB(cx, cy), "the corner of " + f + " is cut round at " + scale);
                int mid = Math.round((20 + f.x() + f.w() / 2) * b.scale);
                assertTrue(b.image.getRGB(mid, cy + 1) != (WikiTheme.site().background() | 0xFF000000), "the middle of its top edge is the box at " + scale);
            }
            assertEquals(List.of(), b.problems);
        }
        GuiScale.setContentScale(0);
    }

    @Test
    void themesCarryTheWebsiteTokens() {
        WikiTheme s = WikiTheme.site();
        assertEquals(0xFF0B0E1F, s.background());
        assertEquals(0xFFFFC861, s.link());
        assertEquals(0xFFFFF6DE, s.heading());
    }

    /** Without overrides every colour is the website's literal of before the tokens (the Nytheria look, pixel for pixel). */
    @Test
    void theDefaultsAreTheSiteLiterals() {
        assertEquals(new WikiTheme(
                0xFF0B0E1F, 0xFF151A36, 0xFF1B2145, 0xFF232A55, 0x1FBBCEF3, 0xFFE8EBF7, 0xFFC3C9E5, 0xFF949DC6, 0xFFFFF6DE, 0xFFFFC861, 0xFFFFE29A,
                0xFFE0A324, 0xFFFF9A3C,
                0xFFFFF6DE, 0xFFC3C9E5, 0x42BBCEF3, 0xFF070915, 0xFFE9ECF8, 0xFF232A55, 0xFF8EE3BF, 0xFF12292A, 0xFFA9C8F5, 0xFF16234A, 0xFFFFB68A, 0xFF33191A,
                0xFFE8B6F0, 0xFF2A1C44, 0xFFBC71C2,
                0xFF11152E, 0xFF090B1A, 0xFFFFD852, 0xFF2A2546, 0xFF6B5310, 0xFFFFAD5C, 0xFFE2622B, 0xFFFFF2B8, 0xFF923214, 0xFF2A1206,
                0xFFAEB5DA, 0xFFA9B1D6, 0xFFC9D0EE, 0xFF8890B8, 0xFF8A7A60, 0xB8040610, 0xFF1B2340), WikiTheme.of(Branding.defaults()));
        assertSame(WikiTheme.site(), WikiTheme.site(), "built once per branding");
        assertEquals(Palette.NAVY, Palette.window());
    }

    private static Branding with(Map<String, Integer> colors) {
        Branding d = Branding.defaults();
        return new Branding(null, d.windowTitle(), d.packName(), d.icons(), d.logo(), d.wordmark(), d.wordmarkAspect(), d.mascot(), null, null, null, null,
                d.wiki(), null, colors);
    }

    @Test
    void overridesApplyAndRecolourTheirShades() {
        WikiTheme d = WikiTheme.of(Branding.defaults());
        WikiTheme t = WikiTheme.of(with(Map.of("background", 0xFF0F2A2A, "accent", 0xFF3FC7A8, "ember", 0xFF2FD39A, "line", 0x2690E0D0, "text_soft", 0xFFB0D8D0)));
        assertEquals(0xFF0F2A2A, t.background());
        assertEquals(0xFF0F2A2A, t.window(), "the game window's first paint follows the background");
        assertEquals(0xFF3FC7A8, t.accent());
        assertEquals(WikiTheme.mix(0xFF3FC7A8, 0xFFFFFFFF, 0.35f), t.accentHi());
        assertEquals(0xFF2FD39A, t.ember());
        assertTrue((t.emberText() & 0xFF) < (t.ember() & 0xFF) && (t.emberText() >> 8 & 0xFF) < 0x30, "dark text on the ember button");
        assertEquals(0x2690E0D0, t.line());
        assertEquals(0x4290E0D0, t.lineStrong());
        assertEquals(0xFFB0D8D0, t.keyText());
        assertEquals(0xFFB0D8D0, t.textSoft());
        // untouched tokens keep the site's values
        assertEquals(d.surface(), t.surface());
        assertEquals(d.link(), t.link());
        assertEquals(d.linkHover(), t.linkHover());
        assertEquals(d.textDim(), t.textDim());
        assertEquals(d.dim(), t.dim());
    }

    @Test
    void aReloadedBrandingGivesItsTheme(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        java.nio.file.Files.writeString(dir.resolve("welcome.json"), "{\"colors\": {\"heading\": \"#E0FFF4\", \"no_such_colour\": \"#FF0000\"}}");
        try {
            Branding.reload(dir);
            assertEquals(0xFFE0FFF4, WikiTheme.site().heading());
            assertEquals(0xFFE0FFF4, WikiTheme.site().strong());
            assertEquals(WikiTheme.of(with(Map.of("heading", 0xFFE0FFF4))), WikiTheme.site(), "the unknown name changes nothing");
        } finally {
            Branding.reload();
        }
        assertEquals(0xFFFFF6DE, WikiTheme.site().heading());
    }
}
