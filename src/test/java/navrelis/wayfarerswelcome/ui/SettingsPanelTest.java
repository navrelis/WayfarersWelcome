package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsPanelTest {
    private static final int AX = 130, AY = 60, AW = 250, AH = 120;

    @TempDir
    Path dir;
    private Path file;
    private PlayerState state;
    private SettingsPanel panel;
    private final Font font = Assets.get().font;

    @BeforeEach
    void setUp() {
        file = dir.resolve("player_state.json");
        state = new PlayerState();
        state.sfxVolume = 0f; // tests click a lot: keep the feedback sound silent
        panel = new SettingsPanel(state, file);
        drawn(4);
    }

    @AfterEach
    void reset() {
        GuiScale.setPreferred(0);
        Sfx.setPlayerVolume(1f, false);
    }

    private SettingsPanel.Layout drawn(int max) {
        ImageBackend b = new ImageBackend(1920, 1080, 6);
        b.raster = false;
        panel.draw(b, font, font, AX, AY, AW, AH, max, -1, -1);
        return SettingsPanel.layout(font, AX, AY, AW, AH, max);
    }

    private static double cx(SettingsPanel.Box b) {
        return b.x() + b.w() / 2.0;
    }

    private static double cy(SettingsPanel.Box b) {
        return b.y() + b.h() / 2.0;
    }

    // ---- slider maths ----

    @Test
    void percentIsClampedAndTheKnobStaysInsideTheTrack() {
        assertEquals(0, SettingsPanel.percentAt(-50, 100, 120));
        assertEquals(0, SettingsPanel.percentAt(100, 100, 120));
        assertEquals(100, SettingsPanel.percentAt(5000, 100, 120));
        assertEquals(50, SettingsPanel.percentAt(160, 100, 120));
        assertEquals(0, SettingsPanel.percentAt(160, 100, 4), "a track too short for a knob");
        for (int p = 0; p <= 100; p++) {
            int knob = SettingsPanel.knobX(p, 100, 120);
            assertTrue(knob >= 100 + 2 && knob + SettingsPanel.KNOB_W <= 100 + 120 - 2, "knob inside the track at " + p);
            assertEquals(p, SettingsPanel.percentAt(knob + SettingsPanel.KNOB_W / 2.0, 100, 120), "round trip at " + p);
        }
    }

    @Test
    void wheelMovesFivePercentAndStopsAtTheEnds() {
        assertEquals(55, SettingsPanel.wheelPercent(50, 1));
        assertEquals(45, SettingsPanel.wheelPercent(50, -1));
        assertEquals(55, SettingsPanel.wheelPercent(50, 0.2), "any amount is one notch");
        assertEquals(100, SettingsPanel.wheelPercent(98, 3));
        assertEquals(0, SettingsPanel.wheelPercent(2, -1));
        assertEquals(50, SettingsPanel.wheelPercent(50, 0));
    }

    // ---- size cycling ----

    @Test
    void sizeCyclesAutoDownToOneAndBackToAuto() {
        int pref = 0;
        StringBuilder down = new StringBuilder(SettingsPanel.sizeLabel(pref, 4));
        while (SettingsPanel.canShrink(pref, 4)) {
            pref = SettingsPanel.smaller(pref, 4);
            down.append(", ").append(SettingsPanel.sizeLabel(pref, 4));
        }
        assertEquals("Auto (4x), 3x, 2x, 1x", down.toString());
        assertEquals(1, SettingsPanel.smaller(1, 4), "stays at 1");
        StringBuilder up = new StringBuilder(SettingsPanel.sizeLabel(pref, 4));
        while (SettingsPanel.canGrow(pref)) {
            pref = SettingsPanel.larger(pref, 4);
            up.append(", ").append(SettingsPanel.sizeLabel(pref, 4));
        }
        assertEquals("1x, 2x, 3x, Auto (4x)", up.toString());
        assertEquals(0, SettingsPanel.larger(0, 4), "Auto stays Auto");
    }

    @Test
    void sizeWhenTheWindowOffersLittleOrMore() {
        assertFalse(SettingsPanel.canShrink(0, 1), "only 1x fits");
        assertEquals("Auto (1x)", SettingsPanel.sizeLabel(0, 1));
        assertEquals("2x", SettingsPanel.sizeLabel(3, 2), "saved 3x in a window that only fits 2x");
        assertEquals(1, SettingsPanel.smaller(3, 2));
        assertEquals(0, SettingsPanel.larger(3, 2), "the largest that fits is Auto");
        assertEquals("3x", SettingsPanel.sizeLabel(3, 6));
        assertEquals(4, SettingsPanel.larger(3, 6));
        assertEquals(2, SettingsPanel.smaller(3, 6));
        assertEquals(0, SettingsPanel.larger(5, 6), "from max-1 to Auto");
    }

    // ---- layout and hit tests ----

    @Test
    void controlsAreInsideTheAreaInOrderAndDoNotOverlap() {
        for (int max : new int[] {1, 2, 4, 6}) {
            SettingsPanel.Layout l = SettingsPanel.layout(font, AX, AY, AW, AH, max);
            List<SettingsPanel.Box> row1 = List.of(l.soundLabel(), l.mute(), l.slider(), l.value());
            List<SettingsPanel.Box> row2 = List.of(l.sizeLabel(), l.minus(), l.sizeValue(), l.plus());
            List<SettingsPanel.Box> row3 = List.of(l.mascotLabel(), l.mascot(), l.mascotValue());
            List<SettingsPanel.Box> row4 = List.of(l.voiceLabel(), l.voice(), l.voiceValue());
            for (List<SettingsPanel.Box> row : List.of(row1, row2, row3, row4)) {
                for (int i = 0; i < row.size(); i++) {
                    SettingsPanel.Box a = row.get(i);
                    assertTrue(a.x() >= AX && a.x() + a.w() <= AX + AW && a.y() >= AY && a.y() + a.h() <= AY + AH, "inside " + a + " max " + max);
                    if (i > 0) assertTrue(row.get(i - 1).x() + row.get(i - 1).w() <= a.x(), "left to right, no overlap " + a);
                }
            }
            assertTrue(l.divider().y() + l.divider().h() <= l.mute().y(), "heading above the first row");
            assertTrue(l.mute().y() + l.mute().h() <= l.minus().y(), "rows do not overlap");
            assertTrue(l.minus().y() + l.minus().h() <= l.mascot().y(), "rows do not overlap");
            assertTrue(l.mascot().y() + l.mascot().h() <= l.voice().y(), "rows do not overlap");
            assertEquals(l.mute().x(), l.minus().x(), "controls in one column");
            assertEquals(l.mute().x(), l.mascot().x(), "controls in one column");
            assertEquals(l.mute().x(), l.voice().x(), "controls in one column");
        }
    }

    @Test
    void muteClickTogglesAppliesAndSaves() {
        SettingsPanel.Layout l = drawn(4);
        assertFalse(Files.exists(file));
        assertTrue(panel.mouseClicked(cx(l.mute()), cy(l.mute())));
        assertTrue(state.sfxMuted);
        assertTrue(PlayerState.load(file).sfxMuted);
        assertTrue(panel.mouseClicked(cx(l.mute()), cy(l.mute())));
        assertFalse(state.sfxMuted);
        assertFalse(PlayerState.load(file).sfxMuted);
    }

    @Test
    void sliderDragAppliesAtOnceButSavesOnlyOnRelease() {
        SettingsPanel.Layout l = drawn(4);
        SettingsPanel.Box s = l.slider();
        assertTrue(panel.mouseClicked(s.x() + s.w() / 2.0, cy(s)));
        assertTrue(panel.dragging());
        assertEquals(50, panel.percent());
        assertTrue(panel.mouseDragged(s.x() + s.w() * 3 / 4.0 + 1000, cy(s) + 80), "the drag follows the mouse off the slider");
        assertEquals(100, panel.percent());
        assertEquals(1f, state.sfxVolume);
        assertFalse(Files.exists(file), "nothing written while dragging");
        assertTrue(panel.mouseReleased());
        assertFalse(panel.dragging());
        assertEquals(1f, PlayerState.load(file).sfxVolume);
        assertFalse(panel.mouseReleased(), "a release without a drag is not ours");
        assertFalse(panel.mouseDragged(0, 0));
    }

    @Test
    void wheelOverTheSoundRowChangesTheVolume() {
        SettingsPanel.Layout l = drawn(4);
        state.sfxVolume = 0.5f;
        assertTrue(panel.mouseScrolled(cx(l.slider()), cy(l.slider()), 1));
        assertEquals(55, panel.percent());
        assertTrue(panel.mouseScrolled(l.soundLabel().x() + 1, cy(l.slider()), -1), "the label counts too");
        assertEquals(50, panel.percent());
        assertEquals(0.5f, PlayerState.load(file).sfxVolume, 1e-6f);
        assertFalse(panel.mouseScrolled(cx(l.minus()), cy(l.minus()), 1), "not over the sound row");
        assertEquals(50, panel.percent());
    }

    @Test
    void sizeButtonsStepThroughTheScalesAndSet() {
        SettingsPanel.Layout l = drawn(4);
        state.guideScale = 0; // start from Auto (the default is 4)
        assertFalse(SettingsPanel.canGrow(state.guideScale));
        assertTrue(panel.mouseClicked(cx(l.plus()), cy(l.plus())), "disabled + is swallowed");
        assertEquals(0, state.guideScale);
        assertTrue(panel.mouseClicked(cx(l.minus()), cy(l.minus())));
        assertEquals(3, state.guideScale);
        assertEquals(3, GuiScale.pick(1920, 1080), "applied at once");
        assertEquals(3, PlayerState.load(file).guideScale);
        panel.mouseClicked(cx(l.minus()), cy(l.minus()));
        panel.mouseClicked(cx(l.minus()), cy(l.minus()));
        panel.mouseClicked(cx(l.minus()), cy(l.minus()));
        assertEquals(1, state.guideScale, "minus stops at 1");
        panel.mouseClicked(cx(l.plus()), cy(l.plus()));
        panel.mouseClicked(cx(l.plus()), cy(l.plus()));
        panel.mouseClicked(cx(l.plus()), cy(l.plus()));
        assertEquals(0, state.guideScale, "plus from max-1 goes back to Auto");
        assertEquals(4, GuiScale.pick(1920, 1080));
    }

    @Test
    void voiceToggleFlipsOnlyVoiceLinesAndSaves() {
        SettingsPanel.Layout l = drawn(4);
        assertTrue(state.voiceLines);
        assertTrue(panel.mouseClicked(cx(l.voice()), cy(l.voice())));
        assertFalse(state.voiceLines);
        assertTrue(state.mascotSounds);
        assertFalse(PlayerState.load(file).voiceLines);
        assertTrue(PlayerState.load(file).mascotSounds);
        assertTrue(panel.mouseClicked(cx(l.voice()), cy(l.voice())));
        assertTrue(PlayerState.load(file).voiceLines);
    }

    @Test
    void mascotToggleFlipsOnlyMascotSoundsAndSaves() {
        SettingsPanel.Layout l = drawn(4);
        assertTrue(state.mascotSounds);
        assertTrue(panel.mouseClicked(cx(l.mascot()), cy(l.mascot())));
        assertFalse(state.mascotSounds);
        assertTrue(state.voiceLines);
        assertFalse(PlayerState.load(file).mascotSounds);
        assertTrue(PlayerState.load(file).voiceLines);
        assertTrue(panel.mouseClicked(cx(l.mascot()), cy(l.mascot())));
        assertTrue(PlayerState.load(file).mascotSounds);
    }

    @Test
    void clicksOutsideTheControlsAreNotTaken() {
        SettingsPanel.Layout l = drawn(4);
        assertFalse(panel.mouseClicked(AX + 1, l.divider().y() + 20));
        assertFalse(panel.mouseClicked(cx(l.sizeValue()), cy(l.sizeValue())));
        assertFalse(panel.mouseClicked(AX - 20, AY - 20));
        assertFalse(Files.exists(file));
    }

    @Test
    void applyPutsTheSavedStateToWork() {
        PlayerState s = new PlayerState();
        s.guideScale = 2;
        SettingsPanel.apply(s);
        assertEquals(2, GuiScale.pick(1920, 1080));
    }

    // ---- drawing ----

    @Test
    void drawsOnWholePixelsInsideTheAreaAtAllSizes() throws Exception {
        Path out = Path.of("build", "settings-panel");
        Files.createDirectories(out);
        int[][] sizes = {{854, 480}, {1280, 720}, {1920, 1080}, {2560, 1440}};
        for (int[] size : sizes) {
            for (boolean muted : new boolean[] {false, true}) {
                PlayerState s = new PlayerState();
                s.sfxVolume = 0.65f;
                s.sfxMuted = muted;
                SettingsPanel p = new SettingsPanel(s, dir.resolve("x.json"));
                ImageBackend b = new ImageBackend(size[0], size[1], 0);
                int gw = b.width, gh = b.height;
                b.fill(0, 0, gw, gh, Palette.NAVY);
                Draw.sprite(b, "page", 20, 20, gw - 40, gh - 40);
                int w = Math.min(260, gw - 60);
                p.draw(b, font, Assets.get().body(b.scale), 30, 30, w, 120, GuiScale.maxFor(size[0], size[1]), gw / 2, 50);
                assertEquals(List.of(), b.problems, size[0] + "x" + size[1]);
                ImageIO.write(b.image, "png", out.resolve("panel_" + size[0] + "x" + size[1] + (muted ? "_muted" : "") + ".png").toFile());
            }
        }
    }
}
