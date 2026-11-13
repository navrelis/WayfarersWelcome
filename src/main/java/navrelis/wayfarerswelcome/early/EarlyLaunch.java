package navrelis.wayfarerswelcome.early;

import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.ConfigDir;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.slf4j.LoggerFactory;

/** Marks the boot start and decides whether the early window opens; it opens when Minecraft's main starts. */
public final class EarlyLaunch implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        BootTiming.markPreLaunch();
        boolean on = false;
        try {
            on = EarlyConfig.enabled(System.getProperty("os.name"), System.getProperty("wayfarerswelcome.early"),
                    ConfigDir.get().resolve("welcome.json"));
        } catch (Throwable t) {
            LoggerFactory.getLogger("wayfarerswelcome").warn("Early window disabled", t);
        }
        EarlyWindow.configure(on);
    }
}
