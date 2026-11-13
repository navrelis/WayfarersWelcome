package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Page;
import navrelis.wayfarerswelcome.content.Span;
import navrelis.wayfarerswelcome.content.WelcomeConfig;
import org.junit.jupiter.api.Test;

class GuideLayoutTest {
    private static final Font FONT = Assets.get().font;
    private static final List<Span> SPANS = List.of(Span.plain("Type "), new Span("/ftbteams party create", false, false, true, null), Span.plain(" now."));

    private static List<PageLayout.SpriteOp> keycaps(PageLayout l) {
        return l.ops.stream().filter(o -> o instanceof PageLayout.SpriteOp s && s.name().equals("keycap")).map(o -> (PageLayout.SpriteOp) o).toList();
    }

    private static List<String> keyTexts(PageLayout l) {
        return l.ops.stream().filter(o -> o instanceof PageLayout.TextOp t && t.color() == Palette.CREAM).map(o -> ((PageLayout.TextOp) o).text()).toList();
    }

    @Test
    void fontLoadsFromItsOwnFolder() {
        assertTrue(FONT.has('A') && FONT.has('•'));
    }

    @Test
    void keySpanStaysOneKeycapWhenItFits() {
        PageLayout l = PageLayout.text(FONT, SPANS, 400, Palette.BODY);
        assertEquals(List.of("/ftbteams party create"), keyTexts(l));
        assertEquals(FONT.width("/ftbteams party create") + 6, keycaps(l).get(0).w());
        assertEquals(PageLayout.LINE, l.height);
    }

    @Test
    void longKeySpanWrapsIntoSeveralKeycaps() {
        float width = FONT.width("Type /ftbteams") + 10;
        PageLayout l = PageLayout.text(FONT, SPANS, width, Palette.BODY);
        List<String> keys = keyTexts(l);
        assertTrue(keys.size() > 1, keys.toString());
        assertEquals("/ftbteams party create", String.join(" ", keys));
        for (PageLayout.SpriteOp cap : keycaps(l)) assertTrue(cap.x() + cap.w() <= width, cap.toString());
        assertTrue(l.height > PageLayout.LINE);
    }

    private static float textY(PageLayout l, String text) {
        return l.ops.stream().filter(o -> o instanceof PageLayout.TextOp t && t.text().equals(text)).map(o -> ((PageLayout.TextOp) o).y()).findFirst().orElseThrow();
    }

    @Test
    void numberStaysWithItsUnit() {
        for (String unit : List.of("GB", "ms", "%", "chunks")) {
            List<Span> spans = List.of(Span.plain("Give it 6 to 7 " + unit + "."));
            // "6 to 7" fits on the first line, the unit would not
            float width = FONT.width("Give it 6 to 7") + 2;
            PageLayout l = PageLayout.text(FONT, spans, width, Palette.BODY);
            assertEquals(textY(l, "7"), textY(l, unit + "."), unit);
            assertEquals(2 * PageLayout.LINE, l.height, unit);
        }
        // a plain word after a number still wraps on its own
        PageLayout l = PageLayout.text(FONT, List.of(Span.plain("Give it 6 to 7 more")), FONT.width("Give it 6 to 7") + 2, Palette.BODY);
        assertTrue(textY(l, "more") > textY(l, "7"));
    }

    @Test
    void startPage() {
        List<Page> pages = List.of(page("welcome"), page("about"), page("ingame_tips"));
        Content c = new Content(Path.of("."), WelcomeConfig.defaults(), Map.of(), pages, List.of());
        assertEquals(1, GuideView.startPage(c, "about"));
        assertEquals(2, GuideView.startPage(c, "random_tip"));
        assertEquals(0, GuideView.startPage(c, "no_such_page"));
        assertEquals(0, GuideView.startPage(c, ""));
        assertEquals(0, GuideView.startPage(c, null));
        Content other = new Content(Path.of("."), new WelcomeConfig(true, "about", "random_tip", Map.of()), Map.of(), pages, List.of());
        assertEquals(1, GuideView.startPage(other, "no_such_page"));
        Content noTips = new Content(Path.of("."), other.config(), Map.of(), pages.subList(0, 2), List.of());
        assertEquals(1, GuideView.startPage(noTips, "random_tip"));
    }

    private static Page page(String id) {
        return new Page(id, id, id, 0, List.of(), "idle", List.of());
    }
}
