package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** One early window at a time: the AWT one from the language adapter, else the OpenGL one at Minecraft's main. */
class EarlyStateTest {
    private final Thread a = new Thread(() -> {}), b = new Thread(() -> {});

    @AfterEach
    void reset() {
        EarlyState.reset();
    }

    @Test
    void theAwtWindowsFirstFrameCountsAsShown() {
        assertFalse(EarlyWindow.wasShown(), "nothing shown yet");
        assertEquals(-1, EarlyState.awtShownAt());
        EarlyState.markAwtShown(1000);
        EarlyState.markAwtShown(2000);
        assertEquals(1000, EarlyState.awtShownAt(), "the first frame's time stays");
        assertTrue(EarlyWindow.wasShown(), "the pack icon is set after the hand-over of an AWT window too");
        EarlyState.takeAwt();
        assertTrue(EarlyWindow.wasShown(), "also after the hand-over");
    }

    @Test
    void theAwtWindowKeepsMainFromOpeningAnother() {
        assertTrue(EarlyState.claimAwt(a));
        assertFalse(EarlyState.claimAwt(b), "only one AWT window");
        assertTrue(EarlyState.reachMain(), "Minecraft's main sees it running and opens nothing");
        assertSame(a, EarlyState.takeAwt());
        assertTrue(EarlyState.awtStopped());
        assertNull(EarlyState.takeAwt());
    }

    @Test
    void aFailureBeforeMainLeavesTheWindowToMain() {
        assertTrue(EarlyState.claimAwt(a));
        assertFalse(EarlyState.releaseAwt(a), "Minecraft's main still comes and opens the OpenGL window");
        assertFalse(EarlyState.reachMain());
    }

    @Test
    void aFailureAfterMainOpensTheOpenGlWindowNow() {
        assertTrue(EarlyState.claimAwt(a));
        EarlyState.reachMain();
        assertTrue(EarlyState.releaseAwt(a));
        assertFalse(EarlyState.releaseAwt(a), "only once");
    }

    @Test
    void noOpeningAfterTheHandOverOrMain() {
        EarlyState.reachMain();
        assertFalse(EarlyState.claimAwt(a), "too late after Minecraft's main");
        EarlyState.reset();
        assertTrue(EarlyState.claimAwt(a));
        EarlyState.reachMain();
        assertSame(a, EarlyState.takeAwt());
        assertFalse(EarlyState.releaseAwt(a), "handed over: nothing opens");
        assertFalse(EarlyState.claimAwt(b));
    }

    @Test
    void theGuideWaitsForPreLaunch() {
        assertFalse(EarlyState.guideAllowed());
        EarlyState.allowGuide();
        assertEquals(true, EarlyState.guideAllowed());
    }
}
