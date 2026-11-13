package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** The hand-over without GLFW: plain threads stand in for the early window, a latch for a hung native call. */
class HandoverTest {
    private final Handover gate = new Handover();
    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicReference<Throwable> after = new AtomicReference<>();

    /** One "GLFW call" through the gate, like Glfw does. */
    private void call(CountDownLatch hang) throws InterruptedException {
        gate.enter();
        try {
            calls.incrementAndGet();
            if (hang != null) hang.await();
        } finally {
            gate.exit();
        }
    }

    private static Thread daemon(Runnable r) {
        Thread t = new Thread(r, "early window stand-in");
        t.setDaemon(true);
        t.start();
        return t;
    }

    @Test
    void threadThatEndsInTimeIsJoined() throws Exception {
        int[] view = new int[1];
        Thread t = daemon(() -> {
            try {
                Thread.sleep(50);
                call(null);
                view[0] = 42; // plain write, visible to the main thread through the join
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        assertEquals(Handover.Result.CLOSED, gate.takeOver(t, 5_000, 1_000));
        assertFalse(t.isAlive());
        assertEquals(42, view[0]);
        assertTrue(gate.taken());
        assertThrows(Handover.TakenOver.class, () -> call(null), "no GLFW call after the hand-over");
    }

    @Test
    void threadStuckOutsideGlfwTimesOutAndMakesNoFurtherCall() throws Exception {
        CountDownLatch stuck = new CountDownLatch(1), back = new CountDownLatch(1);
        Thread t = daemon(() -> {
            try {
                call(null);
                stuck.await(); // a hung driver call that is not a GLFW call (BitBlt, an OpenGL call)
                call(null);
            } catch (Throwable e) {
                after.set(e);
            }
            back.countDown();
        });
        long begin = System.nanoTime();
        assertEquals(Handover.Result.TIMED_OUT, gate.takeOver(t, 200, 5_000));
        long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - begin);
        assertTrue(millis >= 200 && millis < 2_000, "waited " + millis + " ms, no grace time without a running call");
        assertTrue(t.isAlive());

        stuck.countDown();
        assertTrue(back.await(5, TimeUnit.SECONDS));
        assertTrue(after.get() instanceof Handover.TakenOver, "the late thread is refused");
        assertEquals(1, calls.get(), "only the call before the hand-over ran");
    }

    @Test
    void threadStuckInsideAGlfwCallTimesOutAfterTheGraceTime() throws Exception {
        CountDownLatch hang = new CountDownLatch(1), inside = new CountDownLatch(1), back = new CountDownLatch(1);
        Thread t = daemon(() -> {
            try {
                gate.enter();
                try {
                    inside.countDown();
                    hang.await(); // e.g. glfwPollEvents or glfwTerminate that never returns
                } finally {
                    gate.exit();
                }
                call(null);
            } catch (Throwable e) {
                after.set(e);
            }
            back.countDown();
        });
        assertTrue(inside.await(5, TimeUnit.SECONDS));
        long begin = System.nanoTime();
        assertEquals(Handover.Result.TIMED_OUT_IN_CALL, gate.takeOver(t, 200, 300));
        long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - begin);
        assertTrue(millis >= 500 && millis < 3_000, "waited " + millis + " ms");
        assertTrue(gate.taken());

        hang.countDown();
        assertTrue(back.await(5, TimeUnit.SECONDS));
        assertTrue(after.get() instanceof Handover.TakenOver, "the call after the hung one is refused");
        assertEquals(0, calls.get());
    }

    @Test
    void callThatReturnsWithinTheGraceTimeIsWaitedFor() throws Exception {
        CountDownLatch inside = new CountDownLatch(1), stuck = new CountDownLatch(1);
        Thread t = daemon(() -> {
            try {
                gate.enter();
                try {
                    inside.countDown();
                    Thread.sleep(400); // a slow call, still running when the timeout ends
                } finally {
                    gate.exit();
                }
                stuck.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        assertTrue(inside.await(5, TimeUnit.SECONDS));
        assertEquals(Handover.Result.TIMED_OUT, gate.takeOver(t, 100, 5_000));
        stuck.countDown();
    }

    @Test
    void interruptDoesNotShortenTheWaitAndIsKept() throws Exception {
        Thread t = daemon(() -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        Thread.currentThread().interrupt();
        try {
            assertEquals(Handover.Result.CLOSED, gate.takeOver(t, 5_000, 1_000));
            assertFalse(t.isAlive());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
