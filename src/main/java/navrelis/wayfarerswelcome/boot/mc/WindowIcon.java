package navrelis.wayfarerswelcome.boot.mc;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Locale;
import navrelis.wayfarerswelcome.early.EarlyWindow;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.LoggerFactory;

/**
 * The game window's icon right after Minecraft set its own (once, from Minecraft's constructor): the early window's round
 * Nytheria N, so the taskbar does not switch to Minecraft's icon after the hand-over. Only when the early window was shown
 * in this start, not on macOS, and only where GLFW can set icons (Win32, X11; see {@link #platformAllows}). FancyMenu sets
 * its own icon later and wins; without it the N stays for the session.
 * Any problem leaves Minecraft's icon and is logged once; it never stops the boot.
 */
public final class WindowIcon {
    private static boolean done;

    private WindowIcon() {}

    /** Whether to replace Minecraft's icon: the early window was shown in this start, not on macOS. */
    static boolean wanted(boolean earlyWindowShown, String osName) {
        String os = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        return earlyWindowShown && !os.contains("mac") && !os.contains("darwin");
    }

    /**
     * Whether GLFW's platform (glfwGetPlatform) takes a window icon, as vanilla's Window.setIcon decides: Win32 and X11
     * only. Wayland always raises an error for icons, and during the Window constructor Minecraft turns any GLFW error
     * into a modal error box before our catch could run.
     */
    static boolean platformAllows(int platform) {
        return platform == GLFW.GLFW_PLATFORM_WIN32 || platform == GLFW.GLFW_PLATFORM_X11;
    }

    /** Called once Minecraft's own Window.setIcon returned; does its work at most once per start. */
    public static void afterVanilla(long window) {
        synchronized (WindowIcon.class) {
            if (done) return;
            done = true;
        }
        try {
            if (!wanted(EarlyWindow.wasShown(), System.getProperty("os.name"))) return;
            if (!platformAllows(GLFW.glfwGetPlatform())) return; // before any image is decoded
            set(window, EarlyWindow.iconFiles(EarlyWindow.ICONS));
        } catch (Throwable t) {
            LoggerFactory.getLogger("wayfarerswelcome").warn("Could not set the Nytheria window icon, Minecraft's stays", t);
        }
    }

    /** Decodes the PNGs and sets them all on the window; throws (leaving the icon as it is) if one is missing or broken. */
    static void set(long window, List<byte[]> pngs) {
        if (pngs.size() != EarlyWindow.ICONS.length) throw new IllegalStateException("window icon files missing: " + pngs.size() + " of " + EarlyWindow.ICONS.length);
        ByteBuffer[] pixels = new ByteBuffer[pngs.size()];
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1), c = stack.mallocInt(1);
            GLFWImage.Buffer images = GLFWImage.malloc(pngs.size(), stack);
            for (int i = 0; i < pngs.size(); i++) {
                byte[] png = pngs.get(i);
                ByteBuffer encoded = MemoryUtil.memAlloc(png.length).put(png).flip();
                try {
                    pixels[i] = STBImage.stbi_load_from_memory(encoded, w, h, c, 4);
                } finally {
                    MemoryUtil.memFree(encoded);
                }
                if (pixels[i] == null) throw new IllegalStateException("window icon " + EarlyWindow.ICONS[i] + " not decoded: " + STBImage.stbi_failure_reason());
                images.get(i).set(w.get(0), h.get(0), pixels[i]);
            }
            GLFW.glfwSetWindowIcon(window, images);
        } finally {
            for (ByteBuffer p : pixels) if (p != null) STBImage.stbi_image_free(p);
        }
    }
}
