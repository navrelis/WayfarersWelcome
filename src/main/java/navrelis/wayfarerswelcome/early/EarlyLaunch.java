package navrelis.wayfarerswelcome.early;

import navrelis.wayfarerswelcome.boot.BootTiming;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/** Stub until the early worker delivers the early window. */
public final class EarlyLaunch implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        BootTiming.markPreLaunch();
    }
}
