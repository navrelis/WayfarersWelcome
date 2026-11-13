package navrelis.wayfarerswelcome;

import navrelis.wayfarerswelcome.ingame.EntryPoints;
import net.fabricmc.api.ClientModInitializer;

public final class WayfarersWelcome implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntryPoints.register();
    }
}
