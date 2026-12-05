package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** The guide is built ahead on its own daemon thread; a failure there stays on that thread. */
class EarlyPrepareTest {
    @Test
    void runsTheWorkOnADaemonThread() throws InterruptedException {
        AtomicReference<Thread> ranOn = new AtomicReference<>();
        Thread t = EarlyWindow.inBackground(() -> ranOn.set(Thread.currentThread()));
        t.join(5_000);
        assertFalse(t.isAlive());
        assertTrue(t.isDaemon(), "never keeps the game alive");
        assertNotSame(Thread.currentThread(), ranOn.get());
        assertEquals("Wayfarers Welcome early prepare", ranOn.get().getName());
    }

    @Test
    void aFailureEndsOnlyThatThread() throws InterruptedException {
        AtomicReference<Throwable> uncaught = new AtomicReference<>();
        Thread t = EarlyWindow.inBackground(() -> {
            Thread.currentThread().setUncaughtExceptionHandler((th, e) -> uncaught.set(e));
            throw new IllegalStateException("no config folder");
        });
        t.join(5_000);
        assertFalse(t.isAlive());
        assertEquals(null, uncaught.get(), "caught and logged, not thrown out of the thread");
    }
}
