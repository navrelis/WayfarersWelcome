package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.content.wiki.WikiBlock;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiParser;
import navrelis.wayfarerswelcome.content.wiki.WikiSpan;
import org.junit.jupiter.api.Test;

class WikiLayoutTest {
    static final WikiIndex INDEX = WikiIndex.load("/wiki-fixture/");
    static final List<String> PAGES = List.of("guide-basics", "lists-and-tables", "callouts", "mods/test-mod");

    /** Left, top, right, bottom of an op. */
    private static float[] bounds(WikiLayout.Op op) {
        return switch (op) {
            case WikiLayout.TextOp t -> new float[] {t.x(), t.y(), t.x() + t.font().width(t.text()), t.y() + WikiLayout.LINE};
            case WikiLayout.SpriteOp s -> new float[] {s.x(), s.y(), s.x() + s.w(), s.y() + s.h()};
            case WikiLayout.FillOp f -> new float[] {f.x(), f.y(), f.x() + f.w(), f.y() + f.h()};
            case WikiLayout.ImageOp i -> new float[] {i.x(), i.y(), i.x() + i.w(), i.y() + i.h()};
        };
    }

    /** Problems of a layout: ops outside [0, width] (half a screen pixel of rounding allowed) or below the height. */
    private static List<String> problems(WikiLayout l, float width, int scale, String what) {
        List<String> out = new ArrayList<>();
        float slack = 0.5f / scale + 1e-3f;
        for (WikiLayout.Op op : l.ops) {
            float[] b = bounds(op);
            if (b[0] < -slack || b[2] > width + slack || b[3] > l.height() + 2) out.add(what + ": " + op);
        }
        return out;
    }

    private static void openAll(WikiLayout l) {
        for (int guard = 0; guard < 10; guard++) {
            boolean any = false;
            for (WikiLayout.Op op : List.copyOf(l.ops)) {
                if (op instanceof WikiLayout.TextOp t && t.text().contains("(click to show)")) {
                    any |= l.toggleAt(t.x(), t.y() + 2);
                    break;
                }
            }
            if (!any) return;
        }
    }

    @Test
    void nothingLeavesTheColumn() {
        List<String> problems = new ArrayList<>();
        for (String slug : PAGES) {
            for (int scale = 2; scale <= 4; scale++) {
                for (int width = 120; width <= 400; width += 7) {
                    WikiLayout l = new WikiLayout(INDEX.document(slug), INDEX, WikiTheme.site());
                    l.layout(width, scale);
                    problems.addAll(problems(l, width, scale, slug + " " + width + "@" + scale));
                    openAll(l);
                    problems.addAll(problems(l, width, scale, slug + " open " + width + "@" + scale));
                }
            }
        }
        assertEquals(List.of(), problems.stream().limit(20).toList());
    }

    @Test
    void narrowColumnsAndHugeTablesStayInside() {
        StringBuilder md = new StringBuilder("| a | b | c | d | e | f | g | h |\n|---|---|---|---|---|---|---|---|\n");
        for (int r = 0; r < 3; r++) md.append("| Supercalifragilistic | [[Ctrl]]+[[Shift]]+[[F3]] | `long_code_identifier` | x | y | z | w | v |\n");
        md.append("\n- level\n  - two\n    - three [[Page Down]] Supercalifragilisticexpialidocious\n");
        WikiLayout l = new WikiLayout(WikiParser.parse(md.toString()), INDEX, WikiTheme.site());
        for (int width : new int[] {120, 150, 200, 260}) {
            l.layout(width, 3);
            assertEquals(List.of(), problems(l, width, 3, "huge " + width));
        }
    }

    @Test
    void anchorsFollowHeadings() {
        WikiLayout l = new WikiLayout(INDEX.document("guide-basics"), INDEX, WikiTheme.site());
        l.layout(300, 3);
        float first = l.anchorY("first-steps"), keys = l.anchorY("keys"), code = l.anchorY("code");
        assertTrue(first > 0 && first < keys && keys < code && code < l.height(), first + " " + keys + " " + code);
        assertEquals(-1, l.anchorY("nope"));
        l.layout(150, 3);
        assertTrue(l.anchorY("code") > code, "a narrower column pushes the heading down");
    }

    @Test
    void linksAreHitWhereTheyAreDrawn() {
        WikiLayout l = new WikiLayout(INDEX.document("guide-basics"), INDEX, WikiTheme.site());
        l.layout(300, 2);
        List<String> found = new ArrayList<>();
        for (WikiLayout.Op op : l.ops) {
            if (op instanceof WikiLayout.TextOp t && t.link() != null) {
                assertEquals(t.link(), l.linkAt(t.x() + 1, t.y() + 6), t.toString());
                found.add(t.link());
            }
        }
        assertTrue(found.containsAll(List.of("wiki:lists-and-tables", "wiki:callouts#the-lore-box", "wiki:mods/test-mod",
                "https://nytheria.pages.dev", "https://fabricmc.net", "wiki:guide-basics#code")), found.toString());
        assertNull(l.linkAt(-5, -5));
        assertNull(l.linkAt(1, l.height() + 5));
    }

    @Test
    void spoilerOpensAndClosesOnClick() {
        WikiLayout l = new WikiLayout(INDEX.document("callouts"), INDEX, WikiTheme.site());
        l.layout(260, 3);
        float closed = l.height();
        WikiLayout.TextOp title = (WikiLayout.TextOp) l.ops.stream()
                .filter(op -> op instanceof WikiLayout.TextOp t && t.text().startsWith("Where")).findFirst().orElseThrow();
        assertFalse(texts(l).contains("collapsed"), "spoiler text hidden while closed");
        assertNull(l.linkAt(title.x(), title.y() + 40));
        assertFalse(l.toggleAt(1, 1), "a tip is not a toggle");
        assertTrue(l.toggleAt(title.x() + 2, title.y() + 4));
        assertTrue(l.height() > closed);
        assertTrue(texts(l).contains("collapsed"));
        assertTrue(texts(l).contains("Nested"), "a nested callout shows inside the open spoiler");
        l.layout(200, 3);
        assertTrue(texts(l).contains("collapsed"), "stays open after a relayout");
        WikiLayout.TextOp again = (WikiLayout.TextOp) l.ops.stream()
                .filter(op -> op instanceof WikiLayout.TextOp t && t.text().startsWith("Where")).findFirst().orElseThrow();
        assertTrue(l.toggleAt(again.x() + 2, again.y() + 4));
        assertFalse(texts(l).contains("collapsed"));
    }

    @Test
    void imagesNeverDrawLargerThanOneToOne() {
        WikiLayout l = new WikiLayout(WikiParser.parse("![a](img/big.png =800x400)\n\n![b](img/shots/tiny.png =32x16)"), INDEX, WikiTheme.site());
        for (int scale = 2; scale <= 4; scale++) {
            l.layout(300, scale);
            List<WikiLayout.ImageOp> images = l.ops.stream().filter(o -> o instanceof WikiLayout.ImageOp).map(o -> (WikiLayout.ImageOp) o).toList();
            assertEquals(Math.min(300f, 800f / scale), images.get(0).w(), 1e-3);
            assertEquals(images.get(0).w() / 2, images.get(0).h(), 1f / scale);
            assertEquals(32f / scale, images.get(1).w(), 1e-3);
            assertEquals("/wiki-fixture/img/shots/tiny.png", images.get(1).path());
        }
    }

    @Test
    void tableColumnsKeepTheirAlignment() {
        WikiLayout l = new WikiLayout(WikiParser.parse("| Left | Mid | Right |\n|:--|:-:|--:|\n| a | b | c |\n| aaaaaa | bbbbbb | cccccc |"), INDEX, WikiTheme.site());
        l.layout(300, 2);
        WikiLayout.TextOp a = text(l, "a"), aa = text(l, "aaaaaa"), c = text(l, "c"), cc = text(l, "cccccc");
        assertEquals(a.x(), aa.x(), 1e-3);
        assertEquals(c.x() + c.font().width("c"), cc.x() + cc.font().width("cccccc"), 1.01);
    }

    private static WikiLayout.TextOp text(WikiLayout l, String s) {
        return (WikiLayout.TextOp) l.ops.stream().filter(o -> o instanceof WikiLayout.TextOp t && t.text().equals(s)).findFirst().orElseThrow();
    }

@Test
    void calloutWithoutTitleHasNoTitleRow() {
        WikiLayout titled = untitledCallout("note", "Heads up"), plain = untitledCallout("note", "");
        titled.layout(260, 3);
        plain.layout(260, 3);
        assertFalse(texts(plain).contains("Heads up"));
        assertEquals("body ", texts(plain));
        assertTrue(plain.height() < titled.height(), plain.height() + " vs " + titled.height());
        // a spoiler keeps its title row (and its Show hint) whatever the title says
        WikiLayout spoiler = untitledCallout("spoiler", "");
        spoiler.layout(260, 3);
        assertTrue(texts(spoiler).contains("Show"), texts(spoiler));
    }

    private static WikiLayout untitledCallout(String kind, String title) {
        WikiBlock.Callout c = new WikiBlock.Callout(kind, title, List.of(new WikiBlock.Paragraph(List.of(new WikiSpan("body", 0, null)))));
        return new WikiLayout(new WikiDoc("t", List.of(c)), INDEX, WikiTheme.site());
    }

    private static String texts(WikiLayout l) {
        StringBuilder sb = new StringBuilder();
        for (WikiLayout.Op op : l.ops) if (op instanceof WikiLayout.TextOp t) sb.append(t.text()).append(' ');
        return sb.toString();
    }
}
