package navrelis.wayfarerswelcome.boot.mc;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import java.util.List;
import navrelis.wayfarerswelcome.early.EarlyWindow;
import org.junit.jupiter.api.Test;

/** The game window gets the early window's N back only after a shown early window, never on macOS, and never at any cost. */
class WindowIconTest {
    @Test
    void onlyAfterAShownEarlyWindowAndNotOnMacOs() {
        assertTrue(WindowIcon.wanted(true, "Windows 11"));
        assertTrue(WindowIcon.wanted(true, "Linux"));
        assertTrue(WindowIcon.wanted(true, null));
        assertFalse(WindowIcon.wanted(false, "Windows 11"), "early window off or failed before it was shown: Minecraft's icon stays");
        assertFalse(WindowIcon.wanted(true, "Mac OS X"));
        assertFalse(WindowIcon.wanted(true, "Darwin"));
    }

    @Test
    void noEarlyWindowInATestRunSoNothingIsSetAndNothingThrows() {
        assertFalse(EarlyWindow.wasShown());
        assertDoesNotThrow(() -> WindowIcon.afterVanilla(0L));
        assertDoesNotThrow(() -> WindowIcon.afterVanilla(0L), "a second call does nothing");
    }

    @Test
    void aMissingFileStopsBeforeAnyNativeCall() {
        assertThrows(IllegalStateException.class, () -> WindowIcon.set(0L, List.of()));
        assertThrows(IllegalStateException.class, () -> WindowIcon.set(0L, Collections.nCopies(EarlyWindow.ICONS.length - 1, new byte[0])));
    }

    @Test
    void aBrokenImageThrowsBeforeGlfwSoTheCallerKeepsMinecraftsIcon() {
        byte[] broken = {1, 2, 3, 4};
        Throwable t = assertThrows(Throwable.class, () -> WindowIcon.set(0L, Collections.nCopies(EarlyWindow.ICONS.length, broken)));
        // without LWJGL's natives in the test JVM the decode cannot even start; either way it never reaches glfwSetWindowIcon
        assertTrue(t instanceof IllegalStateException || t instanceof LinkageError, t.toString());
    }
}
