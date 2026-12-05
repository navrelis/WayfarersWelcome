package navrelis.wayfarerswelcome.early;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.boot.BootSession;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.ConfigDir;
import navrelis.wayfarerswelcome.ui.GuiScale;
import navrelis.wayfarerswelcome.ui.LoadProgress;
import navrelis.wayfarerswelcome.ui.WelcomeView;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFWCharCallback;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.Callback;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stage 1: a small Nytheria window that shows the guide while mods initialise, before Minecraft has a window.
 * <p>
 * It opens at Minecraft's main ({@link #start()}), after every preLaunch entrypoint (Sodium's preLaunch must run before
 * the first OpenGL context of the process, for its AMD and NVIDIA driver workarounds), and draws with OpenGL
 * ({@link GlBackend}).
 * <p>
 * Threading: one daemon thread owns everything here, from glfwInit to glfwTerminate: the window (so Windows pumps its
 * messages on this thread and never marks it "Not Responding" while the main thread loads mods), the GL context, the backend and, while it runs, the shared {@link WelcomeView}. Minecraft 1.21.1 first
 * touches GLFW in {@code GLX._initGlfw}, right before it creates its own window; a mixin there calls {@link #handoff()}, which stops
 * this thread and joins it. The join gives the next user of the view a happens-before edge, and GLFW is fully
 * terminated again, so Minecraft initialises it from scratch on its own thread as in vanilla. The join is bounded
 * ({@link Handover}): if this thread is stuck (a hung driver call), the game starts anyway, stage 2 gets a fresh view,
 * and this thread makes no further GLFW call.
 * <p>
 * It names no OpenGL class outside {@link GlBackend} and {@link DriverWorkarounds}, and not LWJGL's {@code GLFW} class
 * (see {@link Glfw}).
 */
public final class EarlyWindow {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    /**
     * The default title bar and taskbar icon (a pack's branding/icon_*.png replace it, {@link #windowIcons}): the round Nytheria
     * N, as the pack's FancyMenu sets it on the game window later (not the mod icon), small sizes first (hand-drawn 16 px N);
     * the OS picks the size that fits. A missing file is skipped.
     */
    public static final String[] ICONS = {"textures/window_icon_16.png", "textures/window_icon_32.png", "textures/window_icon_48.png",
            "textures/window_icon_128.png"};
    private static final long FRAME_NANOS = 1_000_000_000L / 60;
    /**
     * A healthy hand-over takes one frame (at most 33 ms) plus destroying the window and glfwTerminate, well under a
     * second even on a slow PC. Five seconds is far beyond that and still short next to a modpack boot.
     */
    private static final long HANDOFF_TIMEOUT_MILLIS = 5_000, CALL_GRACE_MILLIS = 1_000;

    private static boolean enabled;
    private static Thread thread;
    private static volatile boolean stop;
    /** True once the early window was on screen in this start (set right after it was shown, never cleared). */
    private static volatile boolean everShown;

    private final int[] size;
    private long window;
    private WelcomeView view;
    private int fbWidth = 1, fbHeight = 1, winWidth = 1, winHeight = 1;
    private float scale = 1;
    private double cursorX, cursorY;
    private int heldButton = -1;
    private Throwable callbackFailure;

    private EarlyWindow(int[] size) {
        this.size = size;
    }

    /**
     * preLaunch: decides whether the early window opens at Minecraft's main. If it does, the guide (content, layout,
     * their classes) is built now on a side thread, so the window thread finds it ready instead of building it after the
     * window exists. No OpenGL and no GLFW there; the intro starts at the first real frame, not here.
     */
    static synchronized void configure(boolean on) {
        enabled = on;
        if (on) {
            EarlyState.allowGuide();
            inBackground(BootSession::view);
        }
    }

    /** Runs work on a daemon thread; a failure is only logged at debug, the window thread builds the guide again. */
    static Thread inBackground(Runnable work) {
        Thread t = new Thread(() -> {
            try {
                work.run();
            } catch (Throwable e) {
                LOG.debug("Early window: preparing the guide ahead failed, the window thread builds it", e);
            }
        }, "Wayfarers Welcome early prepare");
        t.setDaemon(true);
        t.start();
        return t;
    }

    /** Minecraft's main, after every preLaunch entrypoint (Sodium probes the graphics drivers in its preLaunch). */
    public static synchronized void start() {
        if (EarlyState.reachMain()) {
            LOG.info("Early window: already open since the language adapter, nothing to open at Minecraft's main");
            return;
        }
        if (thread != null || !enabled) return;
        launch();
    }

    /** The AWT window failed after Minecraft's main: the OpenGL window takes over, unless the game window is next. */
    static synchronized void openAfterAwt() {
        if (thread != null || !enabled || stop) return;
        LOG.info("Early window: opening the OpenGL early window instead");
        launch();
    }

    private static void launch() {
        int[] size = EarlyConfig.windowSize(FabricLoader.getInstance().getLaunchArguments(true));
        Thread t = new Thread(() -> new EarlyWindow(size).run(), "Wayfarers Welcome early window");
        t.setDaemon(true);
        thread = t;
        t.start();
    }

    /** Wall-clock ms of the AWT early window's first frame, or -1 if it never showed. */
    public static long awtShownAt() {
        return EarlyState.awtShownAt();
    }

    /** True if the early window was shown in this start (also after the hand-over); false when it was off or failed before. */
    public static boolean wasShown() {
        return everShown || EarlyState.awtShownAt() >= 0;
    }

    /** Right before Minecraft initialises GLFW: close the early window and give the view to stage 2. */
    public static void handoff() {
        Thread t;
        synchronized (EarlyWindow.class) {
            t = thread;
            thread = null;
            enabled = false;
        }
        Thread awt = EarlyState.takeAwt();
        if (t == null) t = awt;
        if (t != null) {
            long begin = System.nanoTime();
            stop = true;
            Handover.Result result = Handover.EARLY.takeOver(t, HANDOFF_TIMEOUT_MILLIS, CALL_GRACE_MILLIS);
            long millis = (System.nanoTime() - begin) / 1_000_000;
            if (result == Handover.Result.CLOSED) {
                LOG.info("Early window handed over to the game window in {} ms", millis);
            } else {
                // The stuck thread keeps its view; stage 2 must not share it without the join's happens-before.
                BootSession.replaceView();
                Throwable where = new Throwable("Stack of the early window thread");
                where.setStackTrace(t.getStackTrace());
                LOG.error("Early window: its thread did not close within {} ms ({}), the game window opens anyway. The thread is "
                        + "left as it is and makes no further GLFW call; GLFW may stay initialised by it and its window may stay "
                        + "on screen. The boot guide starts again in the game window", millis,
                        result == Handover.Result.TIMED_OUT_IN_CALL ? "stuck in a GLFW call" : "stuck outside GLFW", where);
            }
        }
        BootTiming.markWindowCreated();
    }

    private void run() {
        boolean glfw = false, exit = false;
        GlBackend gl = null;
        Callback[] callbacks = {};
        try {
            DriverWorkarounds drivers = DriverWorkarounds.find();
            if (!Glfw.init()) throw new IllegalStateException("glfwInit failed: " + lastError());
            glfw = true;
            Glfw.defaultWindowHints();
            Glfw.windowHint(Glfw.VISIBLE, Glfw.FALSE);
            Glfw.windowHint(Glfw.RESIZABLE, Glfw.TRUE);
            Glfw.windowHint(Glfw.CLIENT_API, Glfw.OPENGL_API);
            Glfw.windowHint(Glfw.CONTEXT_VERSION_MAJOR, 3);
            Glfw.windowHint(Glfw.CONTEXT_VERSION_MINOR, 2);
            Glfw.windowHint(Glfw.OPENGL_PROFILE, Glfw.OPENGL_CORE_PROFILE);
            Glfw.windowHint(Glfw.OPENGL_FORWARD_COMPAT, Glfw.TRUE);
            if (drivers != null) drivers.apply();
            try {
                window = Glfw.createWindow(size[0], size[1], Branding.get().windowTitle());
            } finally {
                if (drivers != null) drivers.undo();
            }
            if (window == 0L) throw new IllegalStateException("glfwCreateWindow failed: " + lastError());

            int[] area = Glfw.primaryWorkarea();
            if (area != null) {
                Glfw.setWindowPos(window, area[0] + Math.max(0, (area[2] - size[0]) / 2), area[1] + Math.max(0, (area[3] - size[1]) / 2));
            }
            setIcon(window);
            Glfw.makeContextCurrent(window);
            Glfw.swapInterval(1);
            gl = new GlBackend();
            showBlank(gl);
            callbacks = installCallbacks();
            view = BootSession.view();
            view.setClipboard(url -> Glfw.setClipboard(window, url)); // runs in a mouse callback, on this thread
            exit = loop(gl);
        } catch (Throwable t) {
            if (Handover.EARLY.taken()) {
                LOG.info("Early window: the thread is back after the game window took GLFW over; it ends without cleanup");
            } else {
                LOG.warn("Early window failed, Minecraft loads normally", t);
            }
        } finally {
            if (!Handover.EARLY.taken()) close(gl, callbacks, glfw);
        }
        if (exit) {
            LOG.info("Early window closed by the player, exiting");
            System.exit(0);
        }
    }

    /**
     * Shows the window as soon as it has a context, with an empty dark frame (the frame's clear), before the guide's
     * first frame, which may still wait for the guide, its fonts and textures.
     */
    private void showBlank(GlBackend gl) {
        int[] fb = Glfw.framebufferSize(window);
        gl.begin(Math.max(1, fb[0]), Math.max(1, fb[1]));
        gl.end();
        Glfw.swapBuffers(window);
        Glfw.showWindow(window);
        everShown = true;
        LOG.info("Early window open ({}x{})", size[0], size[1]);
    }

    /** Returns true if the player closed the window. */
    private boolean loop(GlBackend gl) throws Throwable {
        long last = System.nanoTime(), opened = last;
        boolean drawn = false;
        while (!stop) {
            Glfw.pollEvents();
            if (callbackFailure != null) throw callbackFailure;
            if (Glfw.windowShouldClose(window)) return true;
            int[] fb = Glfw.framebufferSize(window);
            int[] win = Glfw.windowSize(window);
            if (fb[0] <= 0 || fb[1] <= 0 || Glfw.windowAttrib(window, Glfw.ICONIFIED) != 0) {
                Thread.sleep(50);
                continue;
            }
            fbWidth = fb[0];
            fbHeight = fb[1];
            GuiScale.setContentScale(Glfw.contentScale(window));
            winWidth = Math.max(1, win[0]);
            winHeight = Math.max(1, win[1]);
            long now = System.nanoTime();
            float delta = (now - last) / 1e9f;
            last = now;
            view.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, BootTiming.estimateEarlyFraction(), "Starting mods..."));
            gl.begin(fbWidth, fbHeight);
            scale = gl.guiScale();
            view.render(gl, (int) guiX(cursorX), (int) guiY(cursorY), delta);
            gl.end();
            Glfw.swapBuffers(window);
            if (!drawn) {
                drawn = true;
                LOG.info("Early window: first guide frame {} ms after it opened", (System.nanoTime() - opened) / 1_000_000);
            }
            long spare = FRAME_NANOS - (System.nanoTime() - now);
            if (spare > 1_000_000L) Thread.sleep(spare / 1_000_000L);
        }
        return false;
    }

    private double guiX(double x) {
        return x * fbWidth / winWidth / scale;
    }

    private double guiY(double y) {
        return y * fbHeight / winHeight / scale;
    }

    private Callback[] installCallbacks() {
        GLFWCursorPosCallback pos = GLFWCursorPosCallback.create((w, x, y) -> guarded(() -> {
            double dx = guiX(x) - guiX(cursorX), dy = guiY(y) - guiY(cursorY);
            cursorX = x;
            cursorY = y;
            if (heldButton >= 0) view.mouseDragged(guiX(x), guiY(y), heldButton, dx, dy);
        }));
        GLFWMouseButtonCallback button = GLFWMouseButtonCallback.create((w, b, action, mods) -> guarded(() -> {
            if (action == Glfw.PRESS) {
                heldButton = b;
                view.mouseClicked(guiX(cursorX), guiY(cursorY), b);
            } else if (action == Glfw.RELEASE) {
                if (heldButton == b) heldButton = -1;
                view.mouseReleased(guiX(cursorX), guiY(cursorY), b);
            }
        }));
        GLFWScrollCallback scroll = GLFWScrollCallback.create((w, dx, dy) -> guarded(() -> view.mouseScrolled(guiX(cursorX), guiY(cursorY), dy)));
        GLFWKeyCallback key = GLFWKeyCallback.create((w, k, scancode, action, mods) -> guarded(() -> {
            if (action == Glfw.RELEASE) return;
            if (k == Glfw.KEY_V && (mods & Glfw.MOD_CONTROL) != 0) pasteClipboard();
            else view.keyPressed(k, mods);
        }));
        GLFWCharCallback character = GLFWCharCallback.create((w, codepoint) -> guarded(() -> view.charTyped(codepoint)));
        Glfw.setCallback(window, pos.address(), Glfw.SET_CURSOR_POS_CALLBACK);
        Glfw.setCallback(window, button.address(), Glfw.SET_MOUSE_BUTTON_CALLBACK);
        Glfw.setCallback(window, scroll.address(), Glfw.SET_SCROLL_CALLBACK);
        Glfw.setCallback(window, key.address(), Glfw.SET_KEY_CALLBACK);
        Glfw.setCallback(window, character.address(), Glfw.SET_CHAR_CALLBACK);
        return new Callback[] {pos, button, scroll, key, character};
    }

    /**
     * Ctrl+V: the clipboard text as typed characters. It is read through the same own-JNI Glfw path, on this thread (the
     * window's), so Ixeris and the handover gate see nothing. A clipboard that cannot be read is no reason to close the window.
     */
    private void pasteClipboard() {
        String text;
        try {
            text = Glfw.clipboard(window);
        } catch (Throwable t) {
            return;
        }
        view.paste(text);
    }

    /** Callbacks run inside glfwPollEvents on this thread; a failure is rethrown after the poll. */
    private void guarded(Runnable r) {
        if (callbackFailure != null || view == null) return;
        try {
            r.run();
        } catch (Throwable t) {
            callbackFailure = t;
        }
    }

    /** Releases everything in reverse order; each step runs even if an earlier one failed. */
    private void close(GlBackend gl, Callback[] callbacks, boolean glfw) {
        if (gl != null) {
            try {
                gl.close();
            } catch (Throwable t) {
                LOG.warn("Early window: GL cleanup failed", t);
            }
        }
        try {
            if (window != 0L) {
                Glfw.makeContextCurrent(0L);
                Glfw.destroyWindow(window);
                window = 0L;
            }
            for (Callback c : callbacks) c.free();
        } catch (Throwable t) {
            LOG.error("Early window: window cleanup failed", t);
        }
        try {
            if (glfw) Glfw.terminate();
            String error = lastError();
            if (!error.isEmpty()) LOG.info("Early window: cleared GLFW error before Minecraft's init: {}", error);
        } catch (Throwable t) {
            LOG.error("Early window: GLFW cleanup failed", t);
        }
    }

    /** Reads and clears GLFW's pending error, so Minecraft's own init does not see it. Empty if none. */
    private static String lastError() {
        StringBuilder text = new StringBuilder();
        int code = Glfw.error(text);
        return code == 0 ? "" : "0x" + Integer.toHexString(code) + " " + text;
    }

    /** The PNG bytes of the named files under assets/wayfarerswelcome/, in order; a missing file is skipped. */
    public static List<byte[]> iconFiles(String... names) throws IOException {
        List<byte[]> files = new ArrayList<>();
        for (String name : names) {
            try (InputStream in = EarlyWindow.class.getResourceAsStream("/assets/wayfarerswelcome/" + name)) {
                if (in != null) files.add(in.readAllBytes());
            }
        }
        return files;
    }

    /** The window icon PNGs: the pack's own (branding/icon_*.png in the config folder), else the jar's {@link #ICONS}. */
    public static List<byte[]> windowIcons() throws IOException {
        List<byte[]> own = Branding.get().iconPngs();
        return own.isEmpty() ? iconFiles(ICONS) : own;
    }

    private static void setIcon(long window) {
        ByteBuffer[] pixels = new ByteBuffer[ICONS.length];
        int count = 0;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            GLFWImage.Buffer images = GLFWImage.malloc(ICONS.length, stack);
            for (byte[] png : windowIcons()) {
                ByteBuffer encoded = MemoryUtil.memAlloc(png.length).put(png).flip();
                try {
                    ByteBuffer decoded = STBImage.stbi_load_from_memory(encoded, w, h, c, 4);
                    if (decoded == null) continue;
                    pixels[count] = decoded;
                    images.get(count++).set(w.get(0), h.get(0), decoded);
                } finally {
                    MemoryUtil.memFree(encoded);
                }
            }
            if (count > 0) Glfw.setWindowIcon(window, count, images.address());
        } catch (IOException e) {
            LOG.debug("Early window icon not loaded", e);
        } finally {
            for (int i = 0; i < count; i++) STBImage.stbi_image_free(pixels[i]);
        }
    }
}
