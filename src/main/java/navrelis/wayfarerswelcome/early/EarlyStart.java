package navrelis.wayfarerswelcome.early;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;
import org.slf4j.LoggerFactory;

/**
 * Not a real language adapter: Fabric Loader creates every mod's language adapters right after mod discovery, before
 * Mixin and long before Minecraft's main, and this constructor uses that moment to open the early window as a plain Java
 * (AWT) window ({@link AwtWindow}). No entrypoint uses this adapter. Only Fabric Loader's public API.
 * <p>
 * The constructor must never throw: Fabric stops the game when an adapter cannot be created. Any failure leaves the early
 * window to Minecraft's main (OpenGL), as without this class. Nothing here or in what it loads names LWJGL or Gson, which
 * mods cannot load yet at this point.
 */
public final class EarlyStart implements LanguageAdapter {
    public EarlyStart() {
        try {
            Path config = FabricLoader.getInstance().getConfigDir().resolve("wayfarerswelcome");
            Path json = config.resolve("welcome.json");
            String os = System.getProperty("os.name");
            if (!EarlyConfig.enabled(os, System.getProperty("wayfarerswelcome.early"), json)) return;
            if (!EarlyConfig.awtEnabled(os, System.getProperty("wayfarerswelcome.early.awt"), System.getProperty("java.awt.headless"), json)) {
                LoggerFactory.getLogger("wayfarerswelcome").info("Early start: no AWT early window here, the window opens at Minecraft's main");
                return;
            }
            int[] size = EarlyConfig.windowSize(FabricLoader.getInstance().getLaunchArguments(true));
            if (AwtWindow.start(size, config)) LoggerFactory.getLogger("wayfarerswelcome").info("Early start: AWT early window thread started");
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
}
