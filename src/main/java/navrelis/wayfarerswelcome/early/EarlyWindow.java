package navrelis.wayfarerswelcome.early;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import navrelis.wayfarerswelcome.boot.BootSession;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.ConfigDir;
import navrelis.wayfarerswelcome.render.RenderBackend;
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
import org.lwjgl.glfw.GLFWWindowRefreshCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.Callback;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stage 1: a small Nytheria window that shows the guide while mods initialise, before Minecraft has a window.
 * <p>
 * Two ways to open it. On 64-bit Windows it opens at language adapter time ({@link #startSoftware()}, called by
 * {@link EarlyStart}), a few seconds after the loader starts. That is before Sodium's preLaunch, which must run before
 * the first OpenGL context of the process (its AMD and NVIDIA driver workarounds), so this window has no OpenGL: it is
 * drawn by {@link SoftBackend} and shown with {@link Gdi}. Elsewhere, when that is switched off, or when it failed before
 * Minecraft's main, it opens at Minecraft's main with OpenGL ({@link #start()}), after every preLaunch entrypoint.
 * <p>
 * Threading: one daemon thread owns everything here, from glfwInit to glfwTerminate: the window (so Windows pumps its
 * messages on this thread and never marks it "Not Responding" while the main thread loads mods), the GL context or GDI
 * presenter, the backend and, while it runs, the shared {@link WelcomeView}. Minecraft 1.21.1 first touches GLFW in
 * {@code GLX._initGlfw}, right before it creates its own window; a mixin there calls {@link #handoff()}, which stops
 * this thread and joins it. The join gives the next user of the view a happens-before edge, and GLFW is fully
 * terminated again, so Minecraft initialises it from scratch on its own thread as in vanilla. The join is bounded
 * ({@link Handover}): if this thread is stuck (a hung driver call), the game starts anyway, stage 2 gets a fresh view,
 * and this thread makes no further GLFW call.
 * <p>
 * The software path may run before Mixin is set up, and a class loaded then is never transformed. So it names no class
 * that a mod in the pack transforms: no {@code org.lwjgl.opengl} class and not LWJGL's {@code GLFW} class (see
 * {@link Glfw}); {@link GlBackend} and {@link DriverWorkarounds} are only used on the OpenGL path.
 */
public final class EarlyWindow {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    private static final String TITLE = "Nytheria";
    /**
     * The title bar and taskbar icon: the round Nytheria N, as the pack's FancyMenu sets it on the game window later (not the
     * mod icon), small sizes first (hand-drawn 16 px N); the OS picks the size that fits. A missing file is skipped.
     */
    public static final String[] ICONS = {"textures/window_icon_16.png", "textures/window_icon_32.png", "textures/window_icon_48.png",
            "textures/window_icon_128.png"};
    private static final long FRAME_NANOS = 1_000_000_000L / 60, SOFTWARE_FRAME_NANOS = 1_000_000_000L / 30;
    /**
     * A healthy hand-over takes one frame (at most 33 ms) plus destroying the window and glfwTerminate, well under a
     * second even on a slow PC. Five seconds is far beyond that and still short next to a modpack boot.
     */
    private static final long HANDOFF_TIMEOUT_MILLIS = 5_000, CALL_GRACE_MILLIS = 1_000;

    private static boolean enabled, mainReached;
    private static Thread thread;
    private static volatile boolean stop;
    /** True once the early window was on screen in this start (set right after it was shown, never cleared). */
    private static volatile boolean everShown;

    private final int[] size;
    private final boolean software;
    private long window;
    private WelcomeView view;
    private int fbWidth = 1, fbHeight = 1, winWidth = 1, winHeight = 1;
    private float scale = 1;
    private double cursorX, cursorY;
    private int heldButton = -1;
    private Throwable callbackFailure;
    private long frames, unchanged, drawNanos, presentNanos;
    private boolean presentFailed;
    /** Windows asked for a repaint (shown, uncovered, restored): the next software frame is shown even if it did not change. */
    private boolean damaged;

    private EarlyWindow(int[] size, boolean software) {
        this.size = size;
        this.software = software;
    }

    /** preLaunch: decides whether the early window opens at Minecraft's main. */
    static synchronized void configure(boolean on) {
        enabled = on;
    }

    /**
     * Language adapter time, after {@link EarlyStart} made LWJGL and Gson visible: opens the window drawn in software,
     * unless the early window or its software mode is switched off.
     */
    static synchronized void startSoftware() {
        Path json = ConfigDir.get().resolve("welcome.json");
        if (!EarlyConfig.enabled(System.getProperty("os.name"), System.getProperty("wayfarerswelcome.early"), json)) {
            LOG.info("Early start: the early window is switched off");
            return;
        }
        if (!EarlyConfig.softwareEnabled(System.getProperty("wayfarerswelcome.early.software"), json)) {
            LOG.info("Early start: early_window_software is off, the window opens at Minecraft's main with OpenGL");
            return;
        }
        if (thread != null) return;
        BootTiming.markPreLaunch();
        launch(true);
        LOG.info("Early start: software early window thread started, {}", EarlyStart.sinceStart());
    }

    /** Minecraft's main, after every preLaunch entrypoint (Sodium probes the graphics drivers in its preLaunch). */
    public static synchronized void start() {
        mainReached = true;
        if (thread != null) {
            LOG.info("Early window: already open since the language adapter, nothing to open at Minecraft's main");
            return;
        }
        if (!enabled) return;
        launch(false);
    }

    private static void launch(boolean software) {
        int[] size = EarlyConfig.windowSize(FabricLoader.getInstance().getLaunchArguments(true));
        Thread t = new Thread(() -> new EarlyWindow(size, software).run(), "Wayfarers Welcome early window");
        t.setDaemon(true);
        thread = t;
        t.start();
    }

    /** True if the early window was shown in this start (also after the hand-over); false when it was off or failed before. */
    public static boolean wasShown() {
        return everShown;
    }

    /** Right before Minecraft initialises GLFW: close the early window and give the view to stage 2. */
    public static void handoff() {
        Thread t;
        synchronized (EarlyWindow.class) {
            t = thread;
            thread = null;
            enabled = false;
        }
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
        boolean glfw = false, exit = false, failed = false;
        GlBackend gl = null;
        Gdi gdi = null;
        Callback[] callbacks = {};
        try {
            DriverWorkarounds drivers = software ? null : DriverWorkarounds.find();
            if (!Glfw.init()) throw new IllegalStateException("glfwInit failed: " + lastError());
            glfw = true;
            Glfw.defaultWindowHints();
            Glfw.windowHint(Glfw.VISIBLE, Glfw.FALSE);
            Glfw.windowHint(Glfw.RESIZABLE, Glfw.TRUE);
            if (software) {
                Glfw.windowHint(Glfw.CLIENT_API, Glfw.NO_API); // no context, so no graphics driver is loaded yet
            } else {
                Glfw.windowHint(Glfw.CLIENT_API, Glfw.OPENGL_API);
                Glfw.windowHint(Glfw.CONTEXT_VERSION_MAJOR, 3);
                Glfw.windowHint(Glfw.CONTEXT_VERSION_MINOR, 2);
                Glfw.windowHint(Glfw.OPENGL_PROFILE, Glfw.OPENGL_CORE_PROFILE);
                Glfw.windowHint(Glfw.OPENGL_FORWARD_COMPAT, Glfw.TRUE);
            }
            if (drivers != null) drivers.apply();
            try {
                window = Glfw.createWindow(size[0], size[1], TITLE);
            } finally {
                if (drivers != null) drivers.undo();
            }
            if (window == 0L) throw new IllegalStateException("glfwCreateWindow failed: " + lastError());

            int[] area = Glfw.primaryWorkarea();
            if (area != null) {
                Glfw.setWindowPos(window, area[0] + Math.max(0, (area[2] - size[0]) / 2), area[1] + Math.max(0, (area[3] - size[1]) / 2));
            }
            setIcon(window);
            callbacks = installCallbacks();
            view = BootSession.view();
            view.setLinkOpener(EarlyWindow::openLink);
            if (software) {
                long hwnd = Glfw.win32Window(window);
                if (hwnd == 0L) throw new IllegalStateException("glfwGetWin32Window failed: " + lastError());
                gdi = new Gdi(hwnd);
                LOG.info("Early window: window without OpenGL and GDI presenter ready, {}", EarlyStart.sinceStart());
                exit = loop(null, new SoftBackend(), gdi);
            } else {
                Glfw.makeContextCurrent(window);
                Glfw.swapInterval(1);
                gl = new GlBackend();
                exit = loop(gl, null, null);
            }
        } catch (Throwable t) {
            if (Handover.EARLY.taken()) {
                LOG.info("Early window: the thread is back after the game window took GLFW over; it ends without cleanup");
            } else {
                failed = true;
                LOG.warn(software ? "Early window (software) failed" : "Early window failed, Minecraft loads normally", t);
            }
        } finally {
            if (frames > 0) {
                LOG.info("Early window: {} frames drawn in software ({} unchanged, not shown again), {} ms to draw and {} ms to "
                        + "show one on average", frames, unchanged, drawNanos / frames / 1_000_000, presentNanos / frames / 1_000_000);
            }
            if (!Handover.EARLY.taken()) close(gl, gdi, callbacks, glfw);
        }
        if (failed && software) fallBack();
        if (exit) {
            LOG.info("Early window closed by the player, exiting");
            System.exit(0);
        }
    }

    /** After the software window failed and was cleaned up: the OpenGL window takes over, unless the game window is next. */
    private static synchronized void fallBack() {
        if (thread != Thread.currentThread()) return; // handed over to the game window meanwhile
        thread = null;
        if (stop) return;
        if (!mainReached) {
            LOG.info("Early window: the OpenGL early window opens at Minecraft's main instead");
        } else if (enabled) {
            LOG.info("Early window: opening the OpenGL early window instead");
            launch(false);
        }
    }

    /** Returns true if the player closed the window. Exactly one of gl and soft is set; gdi goes with soft. */
    private boolean loop(GlBackend gl, SoftBackend soft, Gdi gdi) throws Throwable {
        long frameNanos = soft != null ? SOFTWARE_FRAME_NANOS : FRAME_NANOS;
        long last = System.nanoTime();
        boolean shown = false, retry = true; // retry: show the next software frame (the first one, or the last BitBlt failed)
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
            RenderBackend b;
            if (soft != null) {
                soft.begin(fbWidth, fbHeight);
                b = soft;
            } else {
                gl.begin(fbWidth, fbHeight);
                b = gl;
            }
            scale = b.guiScale();
            view.render(b, (int) guiX(cursorX), (int) guiY(cursorY), delta);
            if (gl != null) gl.end();
            if (!shown) {
                Glfw.showWindow(window);
                shown = true;
                everShown = true;
                LOG.info("Early window open ({}x{}, {}), {}", size[0], size[1], soft != null ? "drawn in software" : "OpenGL",
                        EarlyStart.sinceStart());
            }
            if (soft != null) {
                long drawn = System.nanoTime();
                int[] pixels = soft.pixels();
                if (!mustShow(retry || damaged, () -> gdi.showing(pixels, fbWidth, fbHeight))) {
                    unchanged++;
                } else {
                    damaged = false;
                    retry = !gdi.present(pixels, fbWidth, fbHeight);
                    if (retry && !presentFailed) {
                        presentFailed = true;
                        LOG.warn("Early window: BitBlt failed at frame {}, trying again every frame", frames);
                    }
                }
                frames++;
                drawNanos += drawn - now;
                presentNanos += System.nanoTime() - drawn;
            } else {
                Glfw.swapBuffers(window);
            }
            long spare = frameNanos - (System.nanoTime() - now);
            if (spare > 1_000_000L) Thread.sleep(spare / 1_000_000L);
        }
        return false;
    }

    /**
     * Whether a software frame goes to the screen. The guide is never fully still (the Wayfarer's idle loop, the bar), so
     * every frame is drawn; but many come out pixel for pixel like the one on screen, and showing those again changes
     * nothing. repaint: Windows asked for one, or the first frame, or the last BitBlt failed; then the frame is shown
     * without comparing. unchanged: the window already shows exactly these pixels at this size.
     */
    static boolean mustShow(boolean repaint, BooleanSupplier unchanged) {
        return repaint || !unchanged.getAsBoolean();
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
        GLFWWindowRefreshCallback refresh = GLFWWindowRefreshCallback.create(w -> damaged = true); // WM_PAINT
        Glfw.setCallback(window, pos.address(), Glfw.SET_CURSOR_POS_CALLBACK);
        Glfw.setCallback(window, button.address(), Glfw.SET_MOUSE_BUTTON_CALLBACK);
        Glfw.setCallback(window, scroll.address(), Glfw.SET_SCROLL_CALLBACK);
        Glfw.setCallback(window, key.address(), Glfw.SET_KEY_CALLBACK);
        Glfw.setCallback(window, character.address(), Glfw.SET_CHAR_CALLBACK);
        Glfw.setCallback(window, refresh.address(), Glfw.SET_WINDOW_REFRESH_CALLBACK);
        return new Callback[] {pos, button, scroll, key, character, refresh};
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
    private void close(GlBackend gl, Gdi gdi, Callback[] callbacks, boolean glfw) {
        if (gl != null) {
            try {
                gl.close();
            } catch (Throwable t) {
                LOG.warn("Early window: GL cleanup failed", t);
            }
        }
        if (gdi != null) {
            try {
                gdi.close();
            } catch (Throwable t) {
                LOG.warn("Early window: GDI cleanup failed", t);
            }
        }
        try {
            if (window != 0L) {
                if (!software) Glfw.makeContextCurrent(0L);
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

    private static void setIcon(long window) {
        ByteBuffer[] pixels = new ByteBuffer[ICONS.length];
        int count = 0;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            GLFWImage.Buffer images = GLFWImage.malloc(ICONS.length, stack);
            for (byte[] png : iconFiles(ICONS)) {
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

    /** Opens an http/https link in the default browser, the way Minecraft does, without AWT. */
    static void openLink(String url) {
        if (!EarlyConfig.isOpenableLink(url)) {
            LOG.warn("Early window: not opening link {}", url);
            return;
        }
        LOG.info("Early window: opening link {}", url);
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        List<String> command;
        if (os.contains("win")) {
            String root = System.getenv("SystemRoot");
            File rundll = new File(root == null ? "C:\\Windows" : root, "System32\\rundll32.exe");
            command = List.of(rundll.getPath(), "url.dll,FileProtocolHandler", url);
        } else {
            command = List.of("xdg-open", url);
        }
        try {
            new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .start();
        } catch (IOException e) {
            LOG.warn("Early window: could not open {}", url, e);
        }
    }
}
