package navrelis.wayfarerswelcome.boot.mc;

import java.nio.file.Path;
import java.util.List;
import navrelis.wayfarerswelcome.content.ConfigDir;
import navrelis.wayfarerswelcome.content.PackChoice;
import navrelis.wayfarerswelcome.content.WelcomeConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Puts the pack picked in the guide into the game's selected packs. options.txt is never written by hand: the list in
 * {@link Options} changes and the game saves it. The pick stays pending until {@link #afterLoad} has seen it in place.
 */
public final class PackSwitch {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");

    private PackSwitch() {}

    /** As Minecraft is about to build the selected packs from options.txt: a pick made by now costs no second reload. */
    public static void atStartup(Options options, PackRepository repository) {
        try {
            Path dir = ConfigDir.get();
            String pick = PackChoice.pending(dir);
            PackChoice choice = pick == null ? null : offering(dir, pick);
            if (choice == null) return;
            List<String> next = choice.apply(options.resourcePacks, pick);
            options.resourcePacks.clear();
            options.resourcePacks.addAll(next);
            allowIncompatible(options, repository, pick);
        } catch (Throwable t) {
            LOG.warn("Could not switch on the picked resource pack at startup", t);
        }
    }

    /** After loading, or at once for a pick in game: one resource reload if the selected packs have to change. */
    public static void afterLoad(Minecraft minecraft) {
        try {
            Path dir = ConfigDir.get();
            String pick = PackChoice.pending(dir);
            if (pick == null) return;
            PackChoice choice = offering(dir, pick);
            PackRepository repository = minecraft.getResourcePackRepository();
            PackChoice.setPending(dir, null);
            if (choice == null || repository.getPack(pick) == null) {
                LOG.warn("The picked resource pack {} is not there", pick);
                return;
            }
            List<String> selected = repository.getSelectedPacks().stream().map(Pack::getId).toList();
            List<String> next = choice.apply(selected, pick);
            if (next.equals(selected)) {
                minecraft.options.save(); // what atStartup changed
            } else {
                allowIncompatible(minecraft.options, repository, pick);
                repository.setSelected(next);
                minecraft.options.updateResourcePacks(repository); // saves, and reloads once
            }
        } catch (Throwable t) {
            LOG.warn("Could not switch on the picked resource pack", t);
        }
    }

    /** The configured choice if it offers this pack, else null. */
    private static PackChoice offering(Path dir, String pick) {
        PackChoice block = WelcomeConfig.load(dir.resolve("welcome.json")).packChoice();
        PackChoice offered = block == null ? null : block.offered(FabricLoader.getInstance().getGameDir());
        return offered != null && offered.options().stream().anyMatch(o -> o.pack().equals(pick)) ? offered : null;
    }

    /** The player chose it: an older pack format does not take it out again (vanilla asks in its own screen). */
    private static void allowIncompatible(Options options, PackRepository repository, String pick) {
        Pack pack = repository.getPack(pick);
        if (pack != null && !pack.getCompatibility().isCompatible() && !options.incompatibleResourcePacks.contains(pick)) {
            options.incompatibleResourcePacks.add(pick);
        }
    }
}
