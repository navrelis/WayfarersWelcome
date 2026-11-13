package navrelis.wayfarerswelcome.early;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import navrelis.wayfarerswelcome.ui.GuiScale;

/** The early window's rules that need no display: enable switch, window size, GUI scale, link check. */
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
     * Whether the early window may open at language adapter time, drawn in software (Windows). Off with
     * -Dwayfarerswelcome.early.software=false or "early_window_software": false in welcome.json; the window then opens
     * at Minecraft's main with OpenGL, as before.
     */
    static boolean softwareEnabled(String property, Path welcomeJson) {
        return !"false".equalsIgnoreCase(property) && flag(welcomeJson, "early_window_software");
    }

    /** True unless the key is the boolean false in the file (missing or unreadable file: true). */
    private static boolean flag(Path welcomeJson, String key) {
        if (welcomeJson == null || !Files.isRegularFile(welcomeJson)) return true;
        try {
            // lenient like Content.read: a byte that is not UTF-8 elsewhere in the file must not undo a "false"
            JsonElement root = JsonParser.parseString(new String(Files.readAllBytes(welcomeJson), StandardCharsets.UTF_8));
            if (!root.isJsonObject()) return true;
            JsonObject o = root.getAsJsonObject();
            JsonElement e = o.get(key);
            return e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isBoolean() || e.getAsBoolean();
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

    /** The guide's GUI scale: the largest that keeps the GUI at least 400x240 GUI pixels, or the player's smaller preference. */
    static int guiScale(int framebufferWidth, int framebufferHeight) {
        return GuiScale.pick(framebufferWidth, framebufferHeight);
    }

    /** GUI size for a framebuffer size and scale, rounded up like Minecraft. */
    static int guiSize(int framebufferSize, int scale) {
        return (framebufferSize + scale - 1) / scale;
    }

    /** True for a plain http/https url with a host and no spaces, quotes or control characters. */
    static boolean isOpenableLink(String url) {
        if (url == null || url.isEmpty() || url.length() > 2048) return false;
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= 0x20 || c == 0x7f || c == '"' || c > 0x7e) return false;
        }
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            return scheme != null
                    && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    && uri.getHost() != null;
        } catch (Exception e) {
            return false;
        }
    }
}
