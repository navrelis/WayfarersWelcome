package navrelis.wayfarerswelcome.early;

import java.util.function.Supplier;
import org.lwjgl.system.APIUtil;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.JNI;
import org.lwjgl.system.Library;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Platform;
import org.lwjgl.system.SharedLibrary;

/**
 * The GLFW calls of the early window, made straight through LWJGL's JNI entry points with function pointers looked up
 * here.
 * <p>
 * Ixeris mixes into LWJGL's {@code GLFW} class: once Minecraft's main has started it turns glfwPollEvents on any other
 * thread into a no-op and sends window calls (create, destroy, show, ...) to its own main thread. The early window lives
 * on its own thread, so going through {@code GLFW.glfw*} would freeze it ("Not Responding") and destroy it from the
 * wrong thread. This class never names the {@code GLFW} class (not even {@code GLFW.Functions}, whose static init loads
 * it): the early window may start before the mixins are set up, and a class loaded then can never be transformed, so
 * touching {@code GLFW} early would break Ixeris's required mixins. The library is opened the same way LWJGL's GLFW class
 * opens it (same name, same lookup), so it is the same glfw.dll Minecraft uses later.
 */
final class Glfw {
    private static final SharedLibrary LIB = Library.loadNative(Glfw.class, "org.lwjgl.glfw",
            Configuration.GLFW_LIBRARY_NAME.get(Platform.mapLibraryNameBundled("glfw")), true);

    private static final long INIT = fn("glfwInit"), TERMINATE = fn("glfwTerminate"), GET_ERROR = fn("glfwGetError"),
            DEFAULT_WINDOW_HINTS = fn("glfwDefaultWindowHints"), WINDOW_HINT = fn("glfwWindowHint"),
            CREATE_WINDOW = fn("glfwCreateWindow"), DESTROY_WINDOW = fn("glfwDestroyWindow"), POLL_EVENTS = fn("glfwPollEvents"),
            WINDOW_SHOULD_CLOSE = fn("glfwWindowShouldClose"), GET_WINDOW_ATTRIB = fn("glfwGetWindowAttrib"),
            MAKE_CONTEXT_CURRENT = fn("glfwMakeContextCurrent"), SWAP_BUFFERS = fn("glfwSwapBuffers"),
            SWAP_INTERVAL = fn("glfwSwapInterval"), SHOW_WINDOW = fn("glfwShowWindow"), SET_WINDOW_POS = fn("glfwSetWindowPos"),
            GET_FRAMEBUFFER_SIZE = fn("glfwGetFramebufferSize"), GET_WINDOW_SIZE = fn("glfwGetWindowSize"),
            GET_WINDOW_CONTENT_SCALE = fn("glfwGetWindowContentScale"),
            GET_PRIMARY_MONITOR = fn("glfwGetPrimaryMonitor"), GET_MONITOR_WORKAREA = fn("glfwGetMonitorWorkarea"),
            SET_WINDOW_ICON = fn("glfwSetWindowIcon"), SET_CLIPBOARD_STRING = fn("glfwSetClipboardString");

    /**
     * The glfw3.h values the early window uses. Its own copies: javac records the class of every inlined constant in the
     * constant pool, so {@code import static GLFW.*} would name the GLFW class (GlfwConstantsTest compares them).
     */
    static final int FALSE = 0, TRUE = 1, RELEASE = 0, PRESS = 1, ICONIFIED = 0x20002, RESIZABLE = 0x20003, VISIBLE = 0x20004,
            CLIENT_API = 0x22001, CONTEXT_VERSION_MAJOR = 0x22002, CONTEXT_VERSION_MINOR = 0x22003, OPENGL_FORWARD_COMPAT = 0x22006,
            OPENGL_PROFILE = 0x22008, OPENGL_API = 0x30001, OPENGL_CORE_PROFILE = 0x32001, KEY_V = 86, MOD_CONTROL = 2;

    static final long SET_CURSOR_POS_CALLBACK = fn("glfwSetCursorPosCallback"),
            SET_MOUSE_BUTTON_CALLBACK = fn("glfwSetMouseButtonCallback"), SET_SCROLL_CALLBACK = fn("glfwSetScrollCallback"),
            SET_KEY_CALLBACK = fn("glfwSetKeyCallback"), SET_CHAR_CALLBACK = fn("glfwSetCharCallback");

    private Glfw() {}

    private static long fn(String name) {
        return APIUtil.apiGetFunctionAddress(LIB, name);
    }

    /** Every GLFW call goes through here or {@link #get}, so none reaches GLFW once the game window took it over. */
    private static void run(Runnable call) {
        Handover.EARLY.enter();
        try {
            call.run();
        } finally {
            Handover.EARLY.exit();
        }
    }

    private static <T> T get(Supplier<T> call) {
        Handover.EARLY.enter();
        try {
            return call.get();
        } finally {
            Handover.EARLY.exit();
        }
    }

    static boolean init() {
        return get(() -> JNI.invokeI(INIT) != 0);
    }

    static void terminate() {
        run(() -> JNI.invokeV(TERMINATE));
    }

    /** Returns and clears this thread's last error (or the pre-init error); 0 if none. */
    static int error(StringBuilder description) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long ptr = stack.nmalloc(8, 8);
            MemoryUtil.memPutAddress(ptr, 0L);
            int code = get(() -> JNI.invokePI(ptr, GET_ERROR));
            long text = MemoryUtil.memGetAddress(ptr);
            if (description != null && text != 0L) description.append(MemoryUtil.memUTF8(text));
            return code;
        }
    }

    static void defaultWindowHints() {
        run(() -> JNI.invokeV(DEFAULT_WINDOW_HINTS));
    }

    static void windowHint(int hint, int value) {
        run(() -> JNI.invokeV(hint, value, WINDOW_HINT));
    }

    static long createWindow(int width, int height, String title) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            stack.nUTF8(title, true);
            long text = stack.getPointerAddress();
            return get(() -> JNI.invokePPPP(width, height, text, 0L, 0L, CREATE_WINDOW));
        }
    }

    static void destroyWindow(long window) {
        run(() -> JNI.invokePV(window, DESTROY_WINDOW));
    }

    static void pollEvents() {
        run(() -> JNI.invokeV(POLL_EVENTS));
    }

    static boolean windowShouldClose(long window) {
        return get(() -> JNI.invokePI(window, WINDOW_SHOULD_CLOSE) != 0);
    }

    static int windowAttrib(long window, int attrib) {
        return get(() -> JNI.invokePI(window, attrib, GET_WINDOW_ATTRIB));
    }

    static void makeContextCurrent(long window) {
        run(() -> JNI.invokePV(window, MAKE_CONTEXT_CURRENT));
    }

    static void swapBuffers(long window) {
        run(() -> JNI.invokePV(window, SWAP_BUFFERS));
    }

    static void swapInterval(int interval) {
        run(() -> JNI.invokeV(interval, SWAP_INTERVAL));
    }

    static void showWindow(long window) {
        run(() -> JNI.invokePV(window, SHOW_WINDOW));
    }

    static void setWindowPos(long window, int x, int y) {
        run(() -> JNI.invokePV(window, x, y, SET_WINDOW_POS));
    }

    /** {width, height} of the framebuffer. */
    static int[] framebufferSize(long window) {
        return size(window, GET_FRAMEBUFFER_SIZE);
    }

    /** {width, height} of the window in screen coordinates. */
    static int[] windowSize(long window) {
        return size(window, GET_WINDOW_SIZE);
    }

    /** The window's content scale (the monitor's display scale, e.g. 1.25 at Windows' 125 %), x axis; 0 if unknown. */
    static float contentScale(long window) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long x = stack.nmalloc(4, 8);
            long y = x + 4;
            run(() -> JNI.invokePPPV(window, x, y, GET_WINDOW_CONTENT_SCALE));
            return MemoryUtil.memGetFloat(x);
        }
    }

    private static int[] size(long window, long function) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long w = stack.nmalloc(4, 8);
            long h = w + 4;
            run(() -> JNI.invokePPPV(window, w, h, function));
            return new int[] {MemoryUtil.memGetInt(w), MemoryUtil.memGetInt(h)};
        }
    }

    /** {x, y, width, height} of the primary monitor's work area, or null. */
    static int[] primaryWorkarea() {
        long monitor = get(() -> JNI.invokeP(GET_PRIMARY_MONITOR));
        if (monitor == 0L) return null;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long p = stack.nmalloc(4, 16);
            run(() -> JNI.invokePPPPPV(monitor, p, p + 4, p + 8, p + 12, GET_MONITOR_WORKAREA));
            int[] area = new int[4];
            for (int i = 0; i < 4; i++) area[i] = MemoryUtil.memGetInt(p + 4L * i);
            return area[2] > 0 && area[3] > 0 ? area : null;
        }
    }

    /** images: address of a GLFWimage array. */
    static void setWindowIcon(long window, int count, long images) {
        run(() -> JNI.invokePPV(window, count, images, SET_WINDOW_ICON));
    }

    /** The system clipboard's text, or "" if it has none. Window thread only (GLFW's clipboard calls belong to the thread that owns the window). */
    static String clipboard(long window) {
        long text = get(() -> JNI.invokePP(window, fn("glfwGetClipboardString")));
        return text == 0L ? "" : MemoryUtil.memUTF8(text);
    }

    /** Puts text on the system clipboard. Window thread only, like {@link #clipboard}. */
    static void setClipboard(long window, String text) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            stack.nUTF8(text, true);
            long p = stack.getPointerAddress();
            run(() -> JNI.invokePPV(window, p, SET_CLIPBOARD_STRING));
        }
    }

    /** Returns the previous callback's address. */
    static long setCallback(long window, long callback, long setter) {
        return get(() -> JNI.invokePPP(window, callback, setter));
    }
}
