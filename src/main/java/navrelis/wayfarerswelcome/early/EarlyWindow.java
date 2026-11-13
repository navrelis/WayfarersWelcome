package navrelis.wayfarerswelcome.early;

import static org.lwjgl.glfw.GLFW.*;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Locale;
import navrelis.wayfarerswelcome.boot.BootSession;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.ui.LoadProgress;
import navrelis.wayfarerswelcome.ui.WelcomeView;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.Callback;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stage 1: a small Nytheria window that shows the guide while mods initialise, before Minecraft has a window.
 * <p>
 * Threading: one daemon thread owns everything here, from glfwInit to glfwTerminate: the window (so Windows pumps its
 * messages on this thread and never marks it "Not Responding" while the main thread loads mods), the GL context, the
 * GL backend and, while it runs, the shared {@link WelcomeView}. Minecraft 1.21.1 first touches GLFW in
 * {@code GLX._initGlfw}, right before it creates its own window; a mixin there calls {@link #handoff()}, which stops
 * this thread and joins it. The join gives the next user of the view a happens-before edge, and GLFW is fully
 * terminated again, so Minecraft initialises it from scratch on its own thread as in vanilla.
 */
public final class EarlyWindow {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    private static final String TITLE = "Nytheria";
    /** Small sizes first: the brand icon has a hand-drawn 16 px N, and the OS picks the size that fits (taskbar, title bar). */
    private static final String[] ICONS = {"icon_16.png", "icon_32.png", "icon_48.png", "icon.png"};
    private static final long FRAME_NANOS = 1_000_000_000L / 60;

    private static boolean enabled;
    private static Thread thread;
    private static volatile boolean stop;

    private final int[] size;
    private long window;
    private WelcomeView view;
    private int fbWidth = 1, fbHeight = 1, winWidth = 1, winHeight = 1, scale = 1;
    private double cursorX, cursorY;
    private int heldButton = -1;
    private Throwable callbackFailure;

    private EarlyWindow(int[] size) {
        this.size = size;
    }

    /** preLaunch: decides whether the early window opens. */
    static synchronized void configure(boolean on) {
        enabled = on;
    }

    /** Minecraft's main, after every preLaunch entrypoint (Sodium probes the graphics drivers in its preLaunch). */
    public static synchronized void start() {
        if (!enabled || thread != null) return;
        int[] size = EarlyConfig.windowSize(FabricLoader.getInstance().getLaunchArguments(true));
        Thread t = new Thread(() -> new EarlyWindow(size).run(), "Wayfarers Welcome early window");
        t.setDaemon(true);
        thread = t;
        t.start();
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
            boolean interrupted = false;
            while (t.isAlive()) {
                try {
                    t.join();
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
            if (interrupted) Thread.currentThread().interrupt();
            LOG.info("Early window handed over to the game window in {} ms", (System.nanoTime() - begin) / 1_000_000);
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
            Glfw.windowHint(GLFW_VISIBLE, GLFW_FALSE);
            Glfw.windowHint(GLFW_RESIZABLE, GLFW_TRUE);
            Glfw.windowHint(GLFW_CLIENT_API, GLFW_OPENGL_API);
            Glfw.windowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
            Glfw.windowHint(GLFW_CONTEXT_VERSION_MINOR, 2);
            Glfw.windowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
            Glfw.windowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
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
            Glfw.makeContextCurrent(window);
            GL.createCapabilities();
            Glfw.swapInterval(1);
            gl = new GlBackend();
            view = BootSession.view();
            view.setLinkOpener(EarlyWindow::openLink);
            Glfw.showWindow(window);
            LOG.info("Early window open ({}x{})", size[0], size[1]);
            exit = loop(gl);
        } catch (Throwable t) {
            LOG.warn("Early window failed, Minecraft loads normally", t);
        } finally {
            close(gl, callbacks, glfw);
        }
        if (exit) {
            LOG.info("Early window closed by the player, exiting");
            System.exit(0);
        }
    }

    /** Returns true if the player closed the window. */
    private boolean loop(GlBackend gl) throws Throwable {
        long last = System.nanoTime();
        while (!stop) {
            Glfw.pollEvents();
            if (callbackFailure != null) throw callbackFailure;
            if (Glfw.windowShouldClose(window)) return true;
            int[] fb = Glfw.framebufferSize(window);
            int[] win = Glfw.windowSize(window);
            if (fb[0] <= 0 || fb[1] <= 0 || Glfw.windowAttrib(window, GLFW_ICONIFIED) != 0) {
                Thread.sleep(50);
                continue;
            }
            fbWidth = fb[0];
            fbHeight = fb[1];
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
            if (action == GLFW_PRESS) {
                heldButton = b;
                view.mouseClicked(guiX(cursorX), guiY(cursorY), b);
            } else if (action == GLFW_RELEASE) {
                if (heldButton == b) heldButton = -1;
                view.mouseReleased(guiX(cursorX), guiY(cursorY), b);
            }
        }));
        GLFWScrollCallback scroll = GLFWScrollCallback.create((w, dx, dy) -> guarded(() -> view.mouseScrolled(guiX(cursorX), guiY(cursorY), dy)));
        GLFWKeyCallback key = GLFWKeyCallback.create((w, k, scancode, action, mods) -> guarded(() -> {
            if (action != GLFW_RELEASE) view.keyPressed(k, mods);
        }));
        Glfw.setCallback(window, pos.address(), org.lwjgl.glfw.GLFW.Functions.SetCursorPosCallback);
        Glfw.setCallback(window, button.address(), org.lwjgl.glfw.GLFW.Functions.SetMouseButtonCallback);
        Glfw.setCallback(window, scroll.address(), org.lwjgl.glfw.GLFW.Functions.SetScrollCallback);
        Glfw.setCallback(window, key.address(), org.lwjgl.glfw.GLFW.Functions.SetKeyCallback);
        return new Callback[] {pos, button, scroll, key};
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
                GL.setCapabilities(null);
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

    private static void setIcon(long window) {
        ByteBuffer[] pixels = new ByteBuffer[ICONS.length];
        int count = 0;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            GLFWImage.Buffer images = GLFWImage.malloc(ICONS.length, stack);
            for (String name : ICONS) {
                try (InputStream in = EarlyWindow.class.getResourceAsStream("/assets/wayfarerswelcome/" + name)) {
                    if (in == null) continue;
                    byte[] png = in.readAllBytes();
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
