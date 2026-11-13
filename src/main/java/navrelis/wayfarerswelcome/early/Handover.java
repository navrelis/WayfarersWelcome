package navrelis.wayfarerswelcome.early;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Who may call GLFW: the early window's thread until the hand-over, then only Minecraft's main thread.
 * <p>
 * Every GLFW call of the early window runs between {@link #enter()} and {@link #exit()} (see {@link Glfw}). The main
 * thread calls {@link #takeOver} right before Minecraft's glfwInit: it waits a bounded time for the early thread to end,
 * then closes the gate for good. A call that starts after that throws {@link TakenOver} instead of reaching GLFW, so a
 * thread that was stuck and comes back later touches nothing. The one call that may still be running is the one the
 * thread is stuck in; the main thread cannot stop it, only stop waiting for it.
 */
final class Handover {
    /** The gate of the early window. */
    static final Handover EARLY = new Handover();

    enum Result {
        /** The early thread ended in time: it released everything, and its writes happen-before the caller's reads. */
        CLOSED,
        /** The early thread is still alive, but not inside a GLFW call. */
        TIMED_OUT,
        /** The early thread is still alive and inside a GLFW call that did not return within the grace time. */
        TIMED_OUT_IN_CALL
    }

    /** Thrown on the early thread for a GLFW call after the main thread took GLFW over. */
    static final class TakenOver extends RuntimeException {
        TakenOver() {
            super("GLFW belongs to the game window now", null, false, false);
        }
    }

    private final ReentrantLock lock = new ReentrantLock();
    private volatile boolean taken;

    /** Early thread, before a GLFW call; pair with {@link #exit()} in a finally block. */
    void enter() {
        lock.lock();
        if (taken) {
            lock.unlock();
            throw new TakenOver();
        }
    }

    void exit() {
        lock.unlock();
    }

    boolean taken() {
        return taken;
    }

    /**
     * Main thread: waits up to {@code timeoutMillis} for {@code early} to end, then closes the gate. If the thread is
     * still alive and inside a GLFW call, waits up to {@code graceMillis} more for that call to return (one that just
     * started), then closes the gate without it. Interrupts do not shorten the waits; the interrupt flag is kept.
     */
    Result takeOver(Thread early, long timeoutMillis, long graceMillis) {
        boolean interrupted = false;
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis);
        long left;
        while (early.isAlive() && (left = deadline - System.nanoTime()) > 0) {
            try {
                early.join(Duration.ofNanos(left));
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        Result result = Result.CLOSED;
        if (early.isAlive()) {
            boolean idle = false;
            deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(graceMillis);
            while (!idle && (left = deadline - System.nanoTime()) > 0) {
                try {
                    idle = lock.tryLock(left, TimeUnit.NANOSECONDS);
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
            if (!idle) idle = lock.tryLock();
            taken = true;
            if (idle) lock.unlock();
            result = idle ? Result.TIMED_OUT : Result.TIMED_OUT_IN_CALL;
        }
        taken = true;
        if (interrupted) Thread.currentThread().interrupt();
        return result;
    }
}
