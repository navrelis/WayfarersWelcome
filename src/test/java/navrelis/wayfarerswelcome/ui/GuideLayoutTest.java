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

    private static List<BubbleText.SpriteOp> keycaps(BubbleText l) {
        return l.ops.stream().filter(o -> o instanceof BubbleText.SpriteOp s && s.name().equals("keycap")).map(o -> (BubbleText.SpriteOp) o).toList();
    }

    private static List<String> keyTexts(BubbleText l) {
        return l.ops.stream().filter(o -> o instanceof BubbleText.TextOp t && t.color() == WikiTheme.site().heading()).map(o -> ((BubbleText.TextOp) o).text()).toList();
    }

    @Test
    void fontLoadsFromItsOwnFolder() {
        assertTrue(FONT.has('A') && FONT.has('•'));
    }

    @Test
    void keySpanStaysOneKeycapWhenItFits() {
        BubbleText l = BubbleText.text(FONT, SPANS, 400);
        assertEquals(List.of("/ftbteams party create"), keyTexts(l));
        assertEquals(Math.ceil(FONT.width("/ftbteams party create")) + 12, // KEY_PAD 6 each side
                 keycaps(l).get(0).w());
        assertEquals(BubbleText.LINE, l.height);
    }

    @Test
    void longKeySpanWrapsIntoSeveralKeycaps() {
        float width = FONT.width("Type /ftbteams") + 10;
        BubbleText l = BubbleText.text(FONT, SPANS, width);
        List<String> keys = keyTexts(l);
        assertTrue(keys.size() > 1, keys.toString());
        assertEquals("/ftbteams party create", String.join(" ", keys));
        for (BubbleText.SpriteOp cap : keycaps(l)) assertTrue(cap.x() + cap.w() <= width, cap.toString());
        assertTrue(l.height > BubbleText.LINE);
    }

    private static float textY(BubbleText l, String text) {
        return l.ops.stream().filter(o -> o instanceof BubbleText.TextOp t && t.text().equals(text)).map(o -> ((BubbleText.TextOp) o).y()).findFirst().orElseThrow();
    }

    @Test
    void numberStaysWithItsUnit() {
        for (String unit : List.of("GB", "ms", "%", "chunks")) {
            List<Span> spans = List.of(Span.plain("Give it 6 to 7 " + unit + "."));
            // "6 to 7" fits on the first line, the unit would not
            float width = FONT.width("Give it 6 to 7") + 2;
            BubbleText l = BubbleText.text(FONT, spans, width);
            assertEquals(textY(l, "7"), textY(l, unit + "."), unit);
            assertEquals(2 * BubbleText.LINE, l.height, unit);
        }
        // a plain word after a number still wraps on its own
        BubbleText l = BubbleText.text(FONT, List.of(Span.plain("Give it 6 to 7 more")), FONT.width("Give it 6 to 7") + 2);
        assertTrue(textY(l, "more") > textY(l, "7"));
    }

    @Test
    void startSlug() {
        List<Page> pages = List.of(page("about"), page("welcome"), page("ingame_tips"));
        Content c = new Content(Path.of("."), new WelcomeConfig(true, "about", "random_tip", Map.of()), Map.of(), pages, List.of());
        GuideView.Mode boot = GuideView.Mode.BOOT, game = GuideView.Mode.INGAME;
        // boot: first_launch_page on the first launch, later returning_page ("random_tip": the Tips page)
        assertEquals("guide/about", GuideView.startSlug(c, boot, true, null));
        assertEquals("guide/ingame_tips", GuideView.startSlug(c, boot, false, null));
        assertEquals("guide/ingame_tips", GuideView.startSlug(c, boot, false, "mods/create"), "boot ignores the last page");
        // in game: the page last opened in this run, else Welcome
        assertEquals("guide/welcome", GuideView.startSlug(c, game, false, null));
        assertEquals("mods/create", GuideView.startSlug(c, game, false, "mods/create"));
        // unknown pages fall back to first_launch_page, then to the first page
        Content other = new Content(Path.of("."), new WelcomeConfig(true, "about", "no_such_page", Map.of()), Map.of(), pages, List.of());
        assertEquals("guide/about", GuideView.startSlug(other, boot, false, null));
        Content noTips = new Content(Path.of("."), c.config(), Map.of(), pages.subList(0, 2), List.of());
        assertEquals("guide/about", GuideView.startSlug(noTips, boot, false, null));
        Content lost = new Content(Path.of("."), new WelcomeConfig(true, "gone", "gone", Map.of()), Map.of(), pages.subList(2, 3), List.of());
        assertEquals("guide/ingame_tips", GuideView.startSlug(lost, boot, true, null));
        Content empty = new Content(Path.of("."), c.config(), Map.of(), List.of(), List.of());
        assertEquals(null, GuideView.startSlug(empty, game, false, null));
    }

    private static Page page(String id) {
        return new Page(id, id, id, 0, List.of(), "idle", List.of());
    }
}
