package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class GuiScaleTest {
    @AfterEach
    void reset() {
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
    }

    @Test
    void autoIsTheDisplayScaleOrHeightOver1080() {
        assertEquals(1f, GuiScale.pick(1920, 1080));
        assertEquals(1f, GuiScale.pick(1280, 720), "never below 1 without a content scale");
        assertEquals(4 / 3f, GuiScale.pick(2560, 1440), 1e-6);
        GuiScale.setContentScale(1.25f);
        assertEquals(1.25f, GuiScale.pick(2560, 1440), "Windows 125 %: the browser's DPR");
        assertEquals(2048, GuiScale.size(2560, 1.25f));
        assertEquals(1152, GuiScale.size(1440, 1.25f));
    }

    @Test
    void neverLessThan360x240LayoutPixels() {
        assertEquals(240 / 240f, GuiScale.pick(360, 240));
        assertEquals(320 / 360f, GuiScale.pick(320, 240), 1e-6);
        GuiScale.setContentScale(2);
        assertEquals(1.5f, GuiScale.pick(1280, 360), "the height caps it");
    }

    @Test
    void zoomStepsMultiplyAuto() {
        GuiScale.setContentScale(1.25f);
        GuiScale.setZoom(150);
        assertEquals(1.875f, GuiScale.pick(2560, 1440), 1e-6);
        GuiScale.setZoom(75);
        assertEquals(0.9375f, GuiScale.pick(2560, 1440), 1e-6);
    }

    @Test
    void snapMapsOldIntegerScalesToAuto() {
        for (int old = 0; old <= 10; old++) assertEquals(GuiScale.AUTO, GuiScale.snap(old));
        assertEquals(110, GuiScale.snap(112));
        assertEquals(150, GuiScale.snap(150));
        assertEquals(GuiScale.AUTO, GuiScale.snap(400));
    }

    @Test
    void artIsAWholeNumberOfDevicePixels() {
        for (float s : new float[] {0.75f, 1, 1.1f, 1.25f, 4 / 3f, 1.5f, 1.875f, 2}) {
            float k = GuiScale.art(s, 2.67f) * s;
            assertEquals(Math.round(k), k, 1e-4, "scale " + s);
        }
        assertEquals(3, GuiScale.art(1, 2.67f));
        assertEquals(1, GuiScale.art(0.25f, 2) * 0.25f, 1e-6, "at least one device px");
    }
}
