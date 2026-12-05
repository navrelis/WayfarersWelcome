package navrelis.wayfarerswelcome.early;

/**
 * What the AWT early window ({@link AwtWindow}, opened by the language adapter) and the OpenGL one ({@link EarlyWindow},
 * opened at Minecraft's main) share, so the window opens exactly once and the hand-over finds whichever is running. It
 * names no LWJGL, Gson or logging class: it is loaded before those can be, and must never fail to load.
 */
final class EarlyState {
    private static Thread awt;
    private static boolean mainReached;
    private static volatile boolean awtStop, guideAllowed;
    private static volatile long awtShownAt = -1;

    private EarlyState() {}

    /** Language adapter: the AWT window's thread, unless the game is already further along (then false, nothing opens). */
    static synchronized boolean claimAwt(Thread t) {
        if (awt != null || mainReached || awtStop) return false;
        awt = t;
        return true;
    }

    /** The AWT window's thread while it runs, else null. */
    static synchronized Thread awt() {
        return awt;
    }

    /**
     * The AWT window ended by itself (it failed): forget it. True if Minecraft's main has run meanwhile and nobody took
     * over, so the OpenGL window must be opened now; false if Minecraft's main still comes (it opens it) or it was
     * handed over.
     */
    static synchronized boolean releaseAwt(Thread t) {
        if (awt != t) return false;
        awt = null;
        return mainReached && !awtStop;
    }

    /** Minecraft's main: the OpenGL window may open now unless the AWT window runs. True if it runs. */
    static synchronized boolean reachMain() {
        mainReached = true;
        return awt != null;
    }

    /** Hand-over: stops the AWT window and returns its thread to join (null if none). */
    static synchronized Thread takeAwt() {
        awtStop = true;
        Thread t = awt;
        awt = null;
        return t;
    }

    static boolean awtStopped() {
        return awtStop;
    }

    /** Our preLaunch ran: Gson and the rest of the game's libraries load now, the AWT window may build the guide. */
    static void allowGuide() {
        guideAllowed = true;
    }

    static boolean guideAllowed() {
        return guideAllowed;
    }

    /** The AWT window's first frame is on screen: wall-clock ms ({@link System#currentTimeMillis}), first call wins. */
    static synchronized void markAwtShown(long epochMillis) {
        if (awtShownAt < 0) awtShownAt = epochMillis;
    }

    /** Wall-clock ms of the AWT window's first frame, or -1 if it never showed. */
    static long awtShownAt() {
        return awtShownAt;
    }

    /** Tests only. */
    static synchronized void reset() {
        awt = null;
        mainReached = awtStop = guideAllowed = false;
        awtShownAt = -1;
    }
}
