package navrelis.wayfarerswelcome.content;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** config/wayfarerswelcome/ */
public final class ConfigDir {
    private ConfigDir() {}

    public static Path get() {
        return FabricLoader.getInstance().getConfigDir().resolve("wayfarerswelcome");
    }
}
