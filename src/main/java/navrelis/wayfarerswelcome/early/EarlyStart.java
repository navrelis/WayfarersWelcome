package navrelis.wayfarerswelcome.early;

import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Not a real language adapter: Fabric Loader creates every mod's language adapters right after mod discovery, seconds
 * before the preLaunch entrypoints, and this constructor uses that moment to open the early window (drawn in software,
 * see {@link EarlyWindow#startSoftware()}). No entrypoint uses this adapter.
 * <p>
 * The constructor must never throw: Fabric stops the game when an adapter cannot be created. Any failure leaves the early
 * window to {@link EarlyWindow#start()} at Minecraft's main, as before. This class names no LWJGL or Gson class and has
 * no static state that can fail, so it links before those libraries are visible to mods; it makes them visible
 * ({@link #exposeLibraries}) before anything that uses them is loaded.
 */
public final class EarlyStart implements LanguageAdapter {
    /** One class from each library jar the software early window needs. */
    private static final String[] LIBRARY_CLASSES = {
        "org/lwjgl/system/JNI.class", // lwjgl
        "org/lwjgl/glfw/GLFWKeyCallback.class", // lwjgl-glfw (never the GLFW class itself, see Glfw)
        "org/lwjgl/stb/STBImage.class", // lwjgl-stb
        "com/google/gson/Gson.class", // gson
    };

    public EarlyStart() {
        try {
            Logger log = LoggerFactory.getLogger("wayfarerswelcome");
            log.info("Early start: language adapter created, {}", sinceStart());
            String os = System.getProperty("os.name"), arch = System.getProperty("os.arch");
            if (!supported(os, arch)) {
                log.info("Early start: no software early window on {} {}, the window opens at Minecraft's main", os, arch);
                return;
            }
            exposeLibraries(log);
            EarlyWindow.startSoftware();
        } catch (Throwable t) {
            try {
                LoggerFactory.getLogger("wayfarerswelcome").warn("Early start failed, the early window opens at Minecraft's main instead", t);
            } catch (Throwable ignored) {
                // nothing left to report with; the game must still start
            }
        }
    }

    @Override
    public <T> T create(ModContainer mod, String value, Class<T> type) throws LanguageAdapterException {
        throw new LanguageAdapterException("wayfarerswelcome_early only opens the early window, it creates no entrypoints");
    }

    /** 64-bit Windows (x64 or ARM64): the only place the window is drawn in software and shown with GDI. */
    static boolean supported(String osName, String osArch) {
        String os = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        return os.startsWith("windows") && ("amd64".equals(osArch) || "aarch64".equals(osArch));
    }

    /**
     * Adds the LWJGL, GLFW callback, STB and Gson jars to the mod class loader. Knot adds them itself a few seconds later
     * ({@code unlockClassPath}, before preLaunch) and skips jars it already has, so this only moves that step earlier.
     */
    private static void exposeLibraries(Logger log) throws Exception {
        ClassLoader parent = FabricLauncherBase.class.getClassLoader();
        List<String> names = new ArrayList<>();
        for (String resource : LIBRARY_CLASSES) {
            URL url = parent.getResource(resource);
            if (url == null) throw new IllegalStateException(resource + " is not on the class path");
            if (!"jar".equals(url.getProtocol())) throw new IllegalStateException(resource + " is not in a jar: " + url);
            Path jar = Path.of(((JarURLConnection) url.openConnection()).getJarFileURL().toURI());
            FabricLauncherBase.getLauncher().addToClassPath(jar);
            names.add(jar.getFileName().toString());
        }
        log.info("Early start: made {} visible to mods", String.join(", ", names));
    }

    /** "N ms after the process started", for the log lines that show how early each step ran. */
    static String sinceStart() {
        return ProcessHandle.current().info().startInstant()
                .map(start -> (System.currentTimeMillis() - start.toEpochMilli()) + " ms after the process started")
                .orElse("process start time unknown");
    }
}
