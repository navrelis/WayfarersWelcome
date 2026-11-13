package navrelis.wayfarerswelcome.early;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/**
 * The GLFW calls of the early window, made straight through LWJGL's JNI entry points.
 * <p>
 * Ixeris mixes into {@link GLFW}'s Java methods: once Minecraft's main has started it turns glfwPollEvents on any
 * other thread into a no-op and sends window calls (create, destroy, show, ...) to its own main thread. The early
 * window lives on its own thread, so going through {@code GLFW.glfw*} would freeze it ("Not Responding") and destroy
 * it from the wrong thread. Calling the native function pointers directly keeps the early window invisible to Ixeris
 * and to any other mod that hooks the GLFW class.
 */
final class Glfw {
    private Glfw() {}

    static boolean init() {
        return JNI.invokeI(GLFW.Functions.Init) != 0;
    }

    static void terminate() {
        JNI.invokeV(GLFW.Functions.Terminate);
    }

    /** Returns and clears this thread's last error (or the pre-init error); 0 if none. */
    static int error(StringBuilder description) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long ptr = stack.nmalloc(8, 8);
            MemoryUtil.memPutAddress(ptr, 0L);
            int code = JNI.invokePI(ptr, GLFW.Functions.GetError);
            long text = MemoryUtil.memGetAddress(ptr);
            if (description != null && text != 0L) description.append(MemoryUtil.memUTF8(text));
            return code;
        }
    }

    static void defaultWindowHints() {
        JNI.invokeV(GLFW.Functions.DefaultWindowHints);
    }

    static void windowHint(int hint, int value) {
        JNI.invokeV(hint, value, GLFW.Functions.WindowHint);
    }

    static long createWindow(int width, int height, String title) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            stack.nUTF8(title, true);
            return JNI.invokePPPP(width, height, stack.getPointerAddress(), 0L, 0L, GLFW.Functions.CreateWindow);
        }
    }

    static void destroyWindow(long window) {
        JNI.invokePV(window, GLFW.Functions.DestroyWindow);
    }

    static void pollEvents() {
        JNI.invokeV(GLFW.Functions.PollEvents);
    }

    static boolean windowShouldClose(long window) {
        return JNI.invokePI(window, GLFW.Functions.WindowShouldClose) != 0;
    }

    static int windowAttrib(long window, int attrib) {
        return JNI.invokePI(window, attrib, GLFW.Functions.GetWindowAttrib);
    }

    static void makeContextCurrent(long window) {
        JNI.invokePV(window, GLFW.Functions.MakeContextCurrent);
    }

    static void swapBuffers(long window) {
        JNI.invokePV(window, GLFW.Functions.SwapBuffers);
    }

    static void swapInterval(int interval) {
        JNI.invokeV(interval, GLFW.Functions.SwapInterval);
    }

    static void showWindow(long window) {
        JNI.invokePV(window, GLFW.Functions.ShowWindow);
    }

    static void setWindowPos(long window, int x, int y) {
        JNI.invokePV(window, x, y, GLFW.Functions.SetWindowPos);
    }

    /** {width, height} of the framebuffer. */
    static int[] framebufferSize(long window) {
        return size(window, GLFW.Functions.GetFramebufferSize);
    }

    /** {width, height} of the window in screen coordinates. */
    static int[] windowSize(long window) {
        return size(window, GLFW.Functions.GetWindowSize);
    }

    private static int[] size(long window, long function) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long w = stack.nmalloc(4, 8);
            long h = w + 4;
            JNI.invokePPPV(window, w, h, function);
            return new int[] {MemoryUtil.memGetInt(w), MemoryUtil.memGetInt(h)};
        }
    }

    /** {x, y, width, height} of the primary monitor's work area, or null. */
    static int[] primaryWorkarea() {
        long monitor = JNI.invokeP(GLFW.Functions.GetPrimaryMonitor);
        if (monitor == 0L) return null;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            long p = stack.nmalloc(4, 16);
            JNI.invokePPPPPV(monitor, p, p + 4, p + 8, p + 12, GLFW.Functions.GetMonitorWorkarea);
            int[] area = new int[4];
            for (int i = 0; i < 4; i++) area[i] = MemoryUtil.memGetInt(p + 4L * i);
            return area[2] > 0 && area[3] > 0 ? area : null;
        }
    }

    /** images: address of a GLFWimage array. */
    static void setWindowIcon(long window, int count, long images) {
        JNI.invokePPV(window, count, images, GLFW.Functions.SetWindowIcon);
    }

    /** Returns the previous callback's address. */
    static long setCallback(long window, long callback, long setter) {
        return JNI.invokePPP(window, callback, setter);
    }
}
