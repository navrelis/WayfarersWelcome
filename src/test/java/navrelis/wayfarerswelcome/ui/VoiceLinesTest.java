package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VoiceLinesTest {
    @BeforeEach
    void fresh() {
        VoiceLines.resetRun();
    }

    @Test
    void greetingOnceAtTheStartAndNotAgainForTheNextView() {
        assertEquals(VoiceLines.Line.GREETING, new VoiceLines().due(true, true, false));
        assertNull(new VoiceLines().due(true, true, false), "a fresh view after the early window handoff does not repeat it");
    }

    @Test
    void readyOnceWhenLoadingIsDone() {
        VoiceLines v = new VoiceLines();
        v.due(true, true, false);
        assertNull(v.due(true, true, false));
        assertEquals(VoiceLines.Line.READY, v.due(true, true, true));
        assertNull(v.due(true, true, true));
    }

    @Test
    void doneAtTheFirstCheckOnlyTheReadyLineIsDue() {
        VoiceLines v = new VoiceLines();
        assertEquals(VoiceLines.Line.READY, v.due(true, true, true));
        assertNull(v.due(true, true, true));
    }

    @Test
    void offOrInGameMeansNoLinesAndTheLinesAreUsedUp() {
        VoiceLines v = new VoiceLines();
        assertNull(v.due(false, true, false), "voice off");
        assertNull(v.due(true, true, false), "switching it on later does not play a stale greeting");
        assertNull(new VoiceLines().due(true, false, true), "the in-game guide never speaks");
    }

    @Test
    void activeLineFinishesOnceAndCanBeStopped() {
        VoiceLines v = new VoiceLines();
        v.begin(VoiceLines.Line.GREETING, 100, 10);
        assertFalse(v.finished(109.9));
        assertEquals(VoiceLines.Line.GREETING, v.active());
        assertTrue(v.finished(110));
        assertFalse(v.finished(111));
        v.begin(VoiceLines.Line.READY, 0, 5);
        assertTrue(v.stop());
        assertNull(v.active());
        assertFalse(v.stop());
    }

    @Test
    void partsFollowEachOtherAndTypingEndsWithTheAudio() {
        VoiceLines v = new VoiceLines();
        v.begin(VoiceLines.Line.GREETING, 0, 10.68);
        assertTrue(v.text().startsWith("Welcome to Nytheria"));
        assertTrue(v.nextPart());
        assertTrue(v.text().startsWith("Have a look"));
        assertFalse(v.nextPart());
        VoiceLines.Line l = VoiceLines.Line.GREETING;
        float speed = VoiceLines.charsPerSecond(l.chars(), 10.68);
        assertEquals(10.68, l.chars() / speed, 1e-3, "all characters typed exactly when the audio ends");
        assertEquals(40f, VoiceLines.charsPerSecond(80, 2), 1e-6f);
    }
}
