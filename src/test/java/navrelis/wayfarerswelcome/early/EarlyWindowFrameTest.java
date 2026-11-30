package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** W1: which software frames of the early window go to the screen. */
class EarlyWindowFrameTest {
    @Test
    void anUnchangedFrameIsNotShownAgain() {
        assertFalse(EarlyWindow.mustShow(false, () -> true));
    }

    @Test
    void aChangedFrameIsShown() {
        assertTrue(EarlyWindow.mustShow(false, () -> false));
    }

    @Test
    void aRepaintShowsTheFrameWithoutComparing() {
        AtomicInteger compared = new AtomicInteger();
        assertTrue(EarlyWindow.mustShow(true, () -> {
            compared.incrementAndGet();
            return true;
        }));
        assertTrue(compared.get() == 0, "no compare when Windows asked for a repaint, on the first frame or after a failed BitBlt");
    }
}
