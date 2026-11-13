package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class GuiScaleTest {
    @AfterEach
    void reset() {
        GuiScale.setPreferred(0);
    }

    @Test
    void autoIsTheLargestScaleThatFits() {
        assertEquals(2, GuiScale.pick(854, 480));
        assertEquals(3, GuiScale.pick(1280, 720));
        assertEquals(4, GuiScale.pick(1920, 1080));
        assertEquals(6, GuiScale.pick(2560, 1440));
        assertEquals(1, GuiScale.pick(300, 100));
        assertEquals(1, GuiScale.pick(0, 0));
        assertEquals(4, GuiScale.maxFor(1920, 1080));
        assertEquals(1, GuiScale.maxFor(10, 10));
    }

    @Test
    void preferenceNeverExceedsWhatFits() {
        GuiScale.setPreferred(3);
        assertEquals(3, GuiScale.pick(1920, 1080));
        assertEquals(2, GuiScale.pick(854, 480), "capped at the auto scale");
        assertEquals(1, GuiScale.pick(300, 100));
        GuiScale.setPreferred(1);
        assertEquals(1, GuiScale.pick(2560, 1440));
        assertEquals(6, GuiScale.maxFor(2560, 1440), "maxFor ignores the preference");
    }

    @Test
    void zeroAndNegativeMeanAuto() {
        GuiScale.setPreferred(3);
        GuiScale.setPreferred(0);
        assertEquals(4, GuiScale.pick(1920, 1080));
        GuiScale.setPreferred(-5);
        assertEquals(4, GuiScale.pick(1920, 1080));
    }

    @Test
    void remembersTheAutoScaleOfTheLastPick() {
        GuiScale.setPreferred(2);
        GuiScale.pick(1920, 1080);
        assertEquals(4, GuiScale.lastMax());
    }
}
