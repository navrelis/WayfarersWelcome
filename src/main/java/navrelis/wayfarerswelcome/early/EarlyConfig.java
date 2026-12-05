package navrelis.wayfarerswelcome.early;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import navrelis.wayfarerswelcome.ui.GuiScale;

/** The early window's rules that need no display: enable switch, window size, GUI scale. */
final class EarlyConfig {
    static final int DEFAULT_WIDTH = 854;
    static final int DEFAULT_HEIGHT = 480;

    private EarlyConfig() {}

    /** Off on macOS, with -Dwayfarerswelcome.early=false, or with "early_window": false in welcome.json. */
    static boolean enabled(String osName, String property, Path welcomeJson) {
        String os = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        if (os.contains("mac") || os.contains("darwin")) return false;
        return !"false".equalsIgnoreCase(property) && flag(welcomeJson, "early_window");
    }

    /**
     * The window drawn in software in a plain Java (AWT) window, opened from the language adapter right after mod
     * discovery: Windows only, on unless -Dwayfarerswelcome.early.awt=false or "early_window_awt": false, and never when
     * java.awt.headless is forced. Otherwise the OpenGL window opens at Minecraft's main.
     */
    static boolean awtEnabled(String osName, String property, String headless, Path welcomeJson) {
        String os = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        return os.startsWith("windows") && !"true".equalsIgnoreCase(headless) && !"false".equalsIgnoreCase(property)
                && flag(welcomeJson, "early_window_awt");
    }

    /**
     * True unless the key is the boolean false in the file (missing or unreadable file: true). Read with {@link MiniJson},
     * not Gson: the language adapter runs before Gson can be loaded.
     */
    private static boolean flag(Path welcomeJson, String key) {
        if (welcomeJson == null || !Files.isRegularFile(welcomeJson)) return true;
        try {
            // lenient like Content.read: a byte that is not UTF-8 elsewhere in the file must not undo a "false"
            String text = new String(Files.readAllBytes(welcomeJson), StandardCharsets.UTF_8);
            if (text.startsWith("﻿")) text = text.substring(1);
            return !(MiniJson.parse(text) instanceof Map<?, ?> o) || !Boolean.FALSE.equals(o.get(key));
        } catch (Exception e) {
            return true;
        }
    }

    /** {width, height} from Minecraft's --width/--height launch arguments, else 854x480. */
    static int[] windowSize(String[] args) {
        int w = intArg(args, "--width"), h = intArg(args, "--height");
        return new int[] {w > 0 ? w : DEFAULT_WIDTH, h > 0 ? h : DEFAULT_HEIGHT};
    }

    private static int intArg(String[] args, String name) {
        if (args == null) return -1;
        for (int i = 0; i < args.length; i++) {
            String value = null;
            if (name.equals(args[i]) && i + 1 < args.length) value = args[i + 1];
            else if (args[i] != null && args[i].startsWith(name + "=")) value = args[i].substring(name.length() + 1);
            if (value != null) {
                try {
                    return Integer.parseInt(value.trim());
                } catch (NumberFormatException e) {
                    return -1;
                }
            }
        }
        return -1;
    }

    /** The guide's device scale ({@link GuiScale#pick}). */
    static float guiScale(int framebufferWidth, int framebufferHeight) {
        return GuiScale.pick(framebufferWidth, framebufferHeight);
    }

    /** Layout size for a framebuffer size and scale, rounded up so fills reach the window's edge. */
    static int guiSize(int framebufferSize, float scale) {
        return GuiScale.size(framebufferSize, scale);
    }
}
