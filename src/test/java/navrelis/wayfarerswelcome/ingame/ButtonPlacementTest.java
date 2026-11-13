package navrelis.wayfarerswelcome.ingame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import navrelis.wayfarerswelcome.ingame.ButtonPlacement.Box;
import navrelis.wayfarerswelcome.ingame.ButtonPlacement.Result;
import org.junit.jupiter.api.Test;

class ButtonPlacementTest {
    private static Box b(int x, int y, int w, int h) {
        return new Box(x, y, w, h);
    }

    private static void assertClear(Result r, List<Box> widgets, int w, int h) {
        for (Box o : widgets) assertFalse(r.box().overlaps(o), r + " overlaps " + o);
        assertTrue(r.box().x() >= 0 && r.box().y() >= 0 && r.box().right() <= w && r.box().bottom() <= h, r + " inside the screen");
    }

    /** Minecraft 1.21.1 title screen: menu buttons, language and accessibility squares, copyright text. */
    private static List<Box> vanillaTitle(int w, int h) {
        int y = h / 4 + 48;
        return List.of(b(w / 2 - 100, y, 200, 20), b(w / 2 - 100, y + 24, 200, 20), b(w / 2 - 100, y + 48, 200, 20),
                b(w / 2 - 100, y + 84, 98, 20), b(w / 2 + 2, y + 84, 98, 20),
                b(w / 2 - 124, y + 84, 20, 20), b(w / 2 + 104, y + 84, 20, 20), b(w - 128, h - 10, 126, 9));
    }

    @Test
    void vanillaTitleKeepsTheDefaultSpotAtTheBottom() {
        List<Box> widgets = vanillaTitle(854, 480);
        Result r = ButtonPlacement.place(widgets, 854, 480);
        assertEquals(b(327, 448, 200, 20), r.box());
        assertFalse(r.icon());
        assertClear(r, widgets, 854, 480);
    }

    @Test
    void vanillaTitleAtGuiScaleThreeFindsFreeSpot() {
        List<Box> widgets = vanillaTitle(427, 240); // the default spot would cut into the options row
        Result r = ButtonPlacement.place(widgets, 427, 240);
        assertFalse(r.icon());
        assertClear(r, widgets, 427, 240);
    }

    @Test
    void vanillaPauseGoesUnderTheLowestButtonAndMatchesItsWidth() {
        // 204 wide buttons, half-width pairs in the middle, Save and Quit last
        List<Box> widgets = List.of(b(325, 120, 204, 20), b(325, 144, 98, 20), b(431, 144, 98, 20), b(325, 168, 204, 20),
                b(325, 192, 98, 20), b(431, 192, 98, 20), b(325, 216, 204, 20), b(325, 252, 204, 20));
        Result r = ButtonPlacement.place(widgets, 854, 480);
        assertEquals(b(325, 276, 204, 20), r.box());
        assertFalse(r.icon());
        assertClear(r, widgets, 854, 480);
    }

    /** The pack's FancyMenu title at 1280x720, gui scale 3 (426x240): the icon row sits where the default spot is. */
    @Test
    void packTitleAddsASquareIconAtTheEndOfTheIconRow() {
        List<Box> widgets = List.of(b(113, 80, 200, 20), b(113, 104, 200, 20), b(113, 129, 200, 20), b(113, 153, 200, 20),
                b(113, 180, 96, 20), b(216, 180, 97, 20),
                b(179, 207, 20, 20), b(203, 207, 20, 20), b(227, 207, 20, 20));
        Result r = ButtonPlacement.place(widgets, 426, 240);
        assertTrue(r.icon());
        assertEquals(b(251, 207, 20, 20), r.box(), "same size, same gap (4), right of the last icon");
        assertClear(r, widgets, 426, 240);
    }

    private static final int[][] GUI_SIZES = {{320, 240}, {427, 241}, {480, 270}, {640, 360}, {683, 384}, {960, 540}, {1280, 720}};

    /** The pack's FancyMenu pause_screen_layout: 204/98 wide buttons, config gear, Discord/Wiki/Bug icon row under them. */
    private static List<Box> packPause(int w, int h) {
        int l = (w - 204) / 2, y = (h - 196) / 2 + 56;
        return List.of(b(l, y, 204, 20), b(l, y + 24, 98, 20), b(l + 106, y + 24, 98, 20), b(l, y + 48, 204, 20),
                b(l, y + 72, 98, 20), b(l + 106, y + 72, 74, 20), b(l + 184, y + 72, 20, 20), b(l, y + 96, 204, 20),
                b(l + 56, y + 120, 20, 20), b(l + 80, y + 120, 20, 20), b(l + 104, y + 120, 20, 20));
    }

    @Test
    void packPauseHasTheGuideIconCentredWithTheOtherThreeAtEveryGuiSize() {
        for (int[] s : GUI_SIZES) {
            List<Box> widgets = packPause(s[0], s[1]);
            Box bug = widgets.get(10);
            Result r = ButtonPlacement.place(widgets, s[0], s[1]);
            String at = s[0] + "x" + s[1];
            assertTrue(r.icon(), at);
            assertEquals(b(bug.right() + 4, bug.y(), 20, 20), r.box(), at);
            double centre = (widgets.get(8).x() + r.box().right()) / 2.0;
            assertTrue(Math.abs(centre - s[0] / 2.0) <= 1, at + " centre " + centre);
            assertClear(r, widgets, s[0], s[1]);
        }
    }

    /** The pack's FancyMenu title_screen_layout (menu buttons, Discord/Wiki/Bug icon row, copyright) for a GUI size. */
    private static List<Box> packTitle(int w, int h) {
        int c = w / 2, m = Math.min(h / 2, h - 124);
        return List.of(b(c - 100, m - 36, 200, 20), b(c - 100, m - 12, 200, 20), b(c - 100, m + 12, 200, 20),
                b(c - 100, m + 36, 200, 20), b(c - 100, m + 64, 98, 20), b(c + 2, m + 64, 98, 20),
                b(c - 46, m + 90, 20, 20), b(c - 22, m + 90, 20, 20), b(c + 2, m + 90, 20, 20), b(w - 198, h - 10, 196, 10));
    }

    @Test
    void packTitleHasTheGuideIconCentredWithTheOtherThreeAtEveryGuiSize() {
        for (int[] s : GUI_SIZES) {
            List<Box> widgets = packTitle(s[0], s[1]);
            Box bug = widgets.get(8);
            Result r = ButtonPlacement.place(widgets, s[0], s[1]);
            String at = s[0] + "x" + s[1];
            assertTrue(r.icon(), at);
            assertEquals(b(bug.right() + 4, bug.y(), 20, 20), r.box(), at);
            double centre = (widgets.get(6).x() + r.box().right()) / 2.0;
            assertTrue(Math.abs(centre - s[0] / 2.0) <= 1, at + " centre " + centre);
            assertClear(r, widgets, s[0], s[1]);
        }
    }

    @Test
    void theLowestIconRowWinsAndFarApartSquaresAreNoRow() {
        List<Box> widgets = List.of(b(10, 10, 20, 20), b(34, 10, 20, 20), b(100, 100, 20, 20), b(130, 100, 20, 20), // gap 10: not a row
                b(10, 60, 20, 20), b(34, 60, 20, 20), b(58, 60, 20, 20), b(10, 150, 16, 16), b(30, 151, 16, 16));
        Result r = ButtonPlacement.place(widgets, 300, 200);
        assertTrue(r.icon());
        assertEquals(b(82, 60, 20, 20), r.box());
    }

    @Test
    void iconRowAtTheScreenEdgeTakesTheLeftEnd() {
        List<Box> widgets = List.of(b(65, 100, 200, 20), b(250, 208, 20, 20), b(274, 208, 20, 20), b(298, 208, 20, 20));
        Result r = ButtonPlacement.place(widgets, 330, 240); // no room right of the last icon
        assertTrue(r.icon());
        assertEquals(b(226, 208, 20, 20), r.box());
        assertClear(r, widgets, 330, 240);
    }

    @Test
    void anOverlappedTextButtonRowMovesToTheNearestFreeSpot() {
        // two half-width buttons at the bottom: not icons, so the guide button goes under or above instead
        List<Box> widgets = List.of(b(113, 100, 200, 20), b(113, 200, 96, 20), b(216, 200, 97, 20));
        Result r = ButtonPlacement.place(widgets, 426, 260);
        assertFalse(r.icon());
        assertClear(r, widgets, 426, 260);
        assertEquals(b(113, 224, 200, 20), r.box());
    }

    @Test
    void aFullScreenKeepsTheDefault() {
        List<Box> widgets = List.of(b(0, 0, 300, 200));
        Result r = ButtonPlacement.place(widgets, 300, 200);
        assertFalse(r.icon());
        assertEquals(b(0, 168, 300, 20), r.box());
    }
}
