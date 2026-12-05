package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.ui.SiteSettings.Control;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SiteSettingsTest {
    @TempDir
    Path dir;
    private Path file;
    private PlayerState state;
    private SiteSettings card;
    private GuideView.Rect rect;

    @BeforeEach
    void setUp() {
        file = dir.resolve("player_state.json");
        state = new PlayerState();
        state.sfxVolume = 0.5f;
        card = new SiteSettings(state, file);
        lay(1280, 1, false);
    }

    @AfterEach
    void reset() {
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
        Sfx.setPlayerVolume(1f, false);
    }

    private GuideView.Rect lay(int windowW, float scale, boolean boot) {
        return rect = card.layout(windowW - SiteHeader.GUTTER, SiteHeader.H + 6, SitePage.Fonts.of(scale, windowW), boot);
    }

    private double cx(Control c) {
        GuideView.Rect r = card.box(c);
        return r.x() + r.w() / 2.0;
    }

    private double cy(Control c) {
        GuideView.Rect r = card.box(c);
        return r.y() + r.h() / 2.0;
    }

    private boolean click(Control c) {
        return card.mouseClicked(cx(c), cy(c));
    }

    // ---- slider maths ----

    @Test
    void percentIsClampedAndTheKnobStaysInsideTheTrack() {
        assertEquals(0, SiteSettings.percentAt(-50, 100, 72));
        assertEquals(100, SiteSettings.percentAt(5000, 100, 72));
        assertEquals(50, SiteSettings.percentAt(160, 100, 120));
        assertEquals(0, SiteSettings.percentAt(136, 100, 4), "a track too short for a knob");
        for (int p = 0; p <= 100; p++) {
            int knob = SiteSettings.knobX(p, 100, 120);
            assertTrue(knob >= 100 && knob + SiteSettings.KNOB <= 100 + 120, "knob inside the track at " + p);
            assertEquals(p, SiteSettings.percentAt(knob + SiteSettings.KNOB / 2.0, 100, 120), "round trip at " + p);
        }
        assertEquals(55, SiteSettings.wheelPercent(50, 1));
        assertEquals(0, SiteSettings.wheelPercent(2, -1));
        assertEquals(100, SiteSettings.wheelPercent(98, 3));
    }

    @Test
    void sizeCyclesAutoDownToOneAndBackToAuto() {
        int pref = GuiScale.AUTO;
        StringBuilder down = new StringBuilder(SiteSettings.sizeLabel(pref));
        while (SiteSettings.canShrink(pref)) {
            pref = SiteSettings.smaller(pref);
            down.append(", ").append(SiteSettings.sizeLabel(pref));
        }
        assertEquals("Auto, 90%, 75%", down.toString());
        StringBuilder up = new StringBuilder(SiteSettings.sizeLabel(pref));
        while (SiteSettings.canGrow(pref)) {
            pref = SiteSettings.larger(pref);
            up.append(", ").append(SiteSettings.sizeLabel(pref));
        }
        assertEquals("75%, 90%, Auto, 110%, 125%, 150%", up.toString());
        assertEquals("Auto", SiteSettings.sizeLabel(3), "an old integer scale is auto");
        assertEquals("125%", SiteSettings.sizeLabel(123), "snaps to the nearest step");
    }

    // ---- layout ----

    @Test
    void theCardFitsAtEveryWindowWidthAndScale() {
        for (float scale : new float[] {0.75f, 1, 1.25f, 2}) {
            for (int w : new int[] {480, 640, 854, 1280}) {
                for (boolean boot : new boolean[] {false, true}) {
                    GuideView.Rect r = lay(w, scale, boot);
                    String at = w + " wide, scale " + scale + ", boot " + boot + ": " + r;
                    assertTrue(r.x() >= SiteHeader.GUTTER, "left gutter, " + at);
                    assertEquals(w - SiteHeader.GUTTER, r.right(), "top-right corner at the right edge, " + at);
                    assertTrue(r.w() <= w - 2 * SiteHeader.GUTTER, at);
                    for (Control c : Control.values()) {
                        GuideView.Rect b = card.box(c);
                        if (b == null) continue;
                        assertTrue(b.x() >= r.x() && b.right() <= r.right() && b.y() >= r.y() && b.bottom() <= r.bottom(), c + " inside, " + at);
                    }
                }
            }
        }
    }

    @Test
    void theContinueRowIsOnlyThereAtBoot() {
        lay(1280, 1, false);
        assertNull(card.box(Control.AUTO));
        int inGame = rect.h();
        lay(1280, 1, true);
        assertNotNull(card.box(Control.AUTO));
        assertEquals(inGame + SiteSettings.ROW_H + SiteSettings.ROW_GAP, rect.h());
        lay(1280, 1, false);
        assertNull(card.box(Control.AUTO), "a later in-game layout drops it again");
    }

    @Test
    void rowsAreInOrderInOneColumnWithoutOverlap() {
        lay(1280, 1, true);
        List<Control> order = List.of(Control.SLIDER, Control.MINUS, Control.MASCOT, Control.VOICE, Control.AUTO);
        for (int i = 1; i < order.size(); i++) {
            assertTrue(card.box(order.get(i - 1)).bottom() <= card.box(order.get(i)).y(), order.get(i) + " below " + order.get(i - 1));
        }
        assertEquals(card.box(Control.MUTE).x(), card.box(Control.MINUS).x());
        assertEquals(card.box(Control.MUTE).x(), card.box(Control.VOICE).x());
        assertTrue(card.box(Control.MUTE).right() <= card.box(Control.SLIDER).x());
        assertTrue(card.box(Control.MINUS).right() <= card.box(Control.PLUS).x());
    }

    @Test
    void containsIsTheCardRect() {
        assertTrue(card.contains(rect.x(), rect.y()));
        assertTrue(card.contains(rect.right() - 1, rect.bottom() - 1));
        assertFalse(card.contains(rect.x() - 1, rect.y() + 5));
        assertFalse(card.contains(rect.right(), rect.y() + 5));
        assertFalse(card.contains(rect.x() + 5, rect.bottom()));
        assertFalse(card.contains(rect.x() + 5, rect.y() - 1));
    }

    // ---- input ----

    @Test
    void muteClickTogglesAppliesAndSaves() {
        assertFalse(Files.exists(file));
        assertTrue(click(Control.MUTE));
        assertTrue(state.sfxMuted);
        assertTrue(PlayerState.load(file).sfxMuted);
        assertTrue(click(Control.MUTE));
        assertFalse(PlayerState.load(file).sfxMuted);
    }

    @Test
    void sliderDragAppliesAtOnceButSavesOnlyOnRelease() {
        GuideView.Rect s = card.box(Control.SLIDER);
        double y = s.y() + s.h() / 2.0;
        assertTrue(card.mouseClicked(s.x() + s.w() / 2.0, y));
        assertTrue(card.dragging());
        assertEquals(50, card.percent());
        assertTrue(card.mouseDragged(s.x() + 5000, y + 80), "the drag follows the mouse off the card");
        assertEquals(100, card.percent());
        assertEquals(1f, state.sfxVolume);
        assertFalse(Files.exists(file), "nothing written while dragging");
        assertTrue(card.mouseReleased());
        assertFalse(card.dragging());
        assertEquals(1f, PlayerState.load(file).sfxVolume);
        assertFalse(card.mouseReleased(), "a release without a drag is not ours");
        assertFalse(card.mouseDragged(0, 0));
    }

    @Test
    void wheelOverTheSoundRowChangesTheVolumeAndSaves() {
        assertTrue(card.mouseScrolled(cx(Control.SLIDER), cy(Control.SLIDER), 1));
        assertEquals(55, card.percent());
        assertEquals(0.55f, PlayerState.load(file).sfxVolume, 1e-6f);
        assertTrue(card.mouseScrolled(rect.x() + SiteSettings.PAD + 1, cy(Control.SLIDER), -1), "the label counts too");
        assertEquals(50, card.percent());
        assertFalse(card.mouseScrolled(cx(Control.MINUS), cy(Control.MINUS), 1), "not over the sound row");
        assertFalse(card.mouseScrolled(cx(Control.SLIDER), cy(Control.SLIDER), 0));
        assertEquals(50, card.percent());
    }

    @Test
    void sizeButtonsStepThroughTheScalesAndSave() {
        state.guideScale = GuiScale.AUTO;
        assertTrue(click(Control.MINUS));
        assertEquals(90, state.guideScale);
        assertEquals(0.9f, GuiScale.pick(1920, 1080), 1e-6f, "applied at once");
        assertEquals(90, PlayerState.load(file).guideScale);
        click(Control.MINUS);
        assertEquals(75, state.guideScale);
        assertTrue(click(Control.MINUS), "a disabled - is swallowed");
        assertEquals(75, state.guideScale, "minus stops at the smallest");
        for (int i = 0; i < 7; i++) click(Control.PLUS);
        assertEquals(150, state.guideScale, "plus stops at the largest");
        assertEquals(150, PlayerState.load(file).guideScale);
    }

    @Test
    void everySwitchFlipsOnlyItselfAndSaves() {
        boolean[] start = {state.mascotSounds, state.voiceLines, state.autoContinue};
        lay(1280, 1, true);
        assertTrue(click(Control.MASCOT));
        assertEquals(!start[0], PlayerState.load(file).mascotSounds);
        assertEquals(start[1], PlayerState.load(file).voiceLines);
        assertEquals(start[2], PlayerState.load(file).autoContinue);
        assertTrue(click(Control.VOICE));
        assertEquals(!start[1], PlayerState.load(file).voiceLines);
        assertTrue(click(Control.AUTO));
        assertTrue(state.autoContinue);
        assertTrue(PlayerState.load(file).autoContinue);
        assertEquals(!start[0], PlayerState.load(file).mascotSounds);
        assertTrue(click(Control.AUTO));
        assertFalse(PlayerState.load(file).autoContinue);
    }

    @Test
    void aSwitchAnswersOnItsWholeRow() {
        GuideView.Rect pill = card.box(Control.VOICE);
        assertTrue(card.mouseClicked(rect.x() + SiteSettings.PAD + 2, pill.y() + pill.h() / 2.0), "on its label");
        assertFalse(state.voiceLines);
    }

    @Test
    void clicksOnTheCardBetweenControlsAreTakenButChangeNothing() {
        assertTrue(card.mouseClicked(rect.x() + 2, rect.y() + 2), "the card's corner");
        assertTrue(card.mouseClicked(cx(Control.MINUS) + 20, cy(Control.MINUS)), "the size value");
        assertFalse(card.mouseClicked(rect.x() - 5, rect.y() + 5), "outside");
        assertFalse(card.mouseClicked(rect.right() + 5, rect.bottom() + 5));
        assertFalse(Files.exists(file));
    }

    @Test
    void applyPutsTheSavedStateToWork() {
        PlayerState s = new PlayerState();
        s.guideScale = 125;
        SiteSettings.apply(s);
        assertEquals(1.25f, GuiScale.pick(1920, 1080), 1e-6f);
    }

    @Test
    void theCardFitsInsideTheWindowWithAGutterFrom360To440CssPx() {
        for (boolean boot : new boolean[] {false, true}) {
            for (int w = 360; w <= 440; w += 10) {
                Font body = SitePage.Fonts.of(1, w).body();
                GuideView.Rect r = lay(w, 1, boot);
                String name = w + (boot ? " boot " : " game ") + r;
                assertTrue(r.x() >= SiteHeader.GUTTER && r.right() <= w - SiteHeader.GUTTER, name + ": card inside the window with a gutter");
                for (Control c : Control.values()) {
                    GuideView.Rect box = card.box(c);
                    if (box == null) continue;
                    assertTrue(box.x() >= r.x() + SiteSettings.PAD && box.right() <= r.right() - SiteSettings.PAD, name + ": " + c + " " + box);
                }
                // nothing runs into its neighbour: the labels end before their controls, the volume value before the card's edge
                GuideView.Rect mute = card.box(Control.MUTE), slider = card.box(Control.SLIDER);
                int labelsEnd = mute.x() - SiteSettings.NARROW_LABEL_GAP;
                for (String label : new String[] {"Guide sounds", "Guide size", "Mascot sounds", "Voice lines"}) {
                    assertTrue(r.x() + SiteSettings.PAD + body.width(label) <= labelsEnd, name + ": " + label);
                }
                if (boot) assertTrue(r.x() + SiteSettings.PAD + body.width(card.autoLabel) <= labelsEnd, name + ": " + card.autoLabel);
                assertTrue(slider.right() + SiteSettings.GAP + body.width("100%") <= r.right() - SiteSettings.PAD + 1, name + ": the value " + slider + " " + body.width("100%") + " " + mute);
                assertTrue(slider.w() >= SiteSettings.NARROW_MIN_SLIDER, name + ": slider " + slider.w());
            }
        }
    }

    // ---- drawing ----

    @Test
    void drawsOnWholeScreenPixelsAtEveryScale() {
        for (int[] s : new int[][] {{240, 320, 100}, {1280, 720, 100}, {1920, 1080, 125}, {2560, 1440, 100}}) {
            for (boolean boot : new boolean[] {false, true}) {
                GuiScale.setContentScale(s[2] / 100f);
                ImageBackend b = new ImageBackend(s[0], s[1], 0);
                b.raster = false;
                SiteSettings c = new SiteSettings(new PlayerState(), dir.resolve("x.json"));
                GuideView.Rect r = c.layout(b.width - SiteHeader.GUTTER, SiteHeader.H + 6, SitePage.Fonts.of(b.scale, b.width), boot);
                c.draw(b, WikiTheme.site(), r.x() + 20, r.y() + 30);
                assertEquals(List.of(), b.problems, s[0] + "x" + s[1] + " boot " + boot);
            }
        }
    }
}
