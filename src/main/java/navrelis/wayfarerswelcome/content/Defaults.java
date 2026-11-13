package navrelis.wayfarerswelcome.content;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Copies the default pages from the jar into the config folder when that folder is missing. */
public final class Defaults {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    public static final String ROOT = "/wayfarerswelcome/defaults/";

    private Defaults() {}

    /** Copies every file listed in root + "index.txt" into dir, only if dir does not exist yet. Never overwrites. */
    public static synchronized void copyIfMissing(Path dir, String root) {
        if (Files.exists(dir)) return;
        try (InputStream index = Defaults.class.getResourceAsStream(root + "index.txt")) {
            if (index == null) {
                LOG.warn("No default pages in the jar ({}index.txt missing)", root);
                return;
            }
            Files.createDirectories(dir);
            for (String name : new String(index.readAllBytes(), StandardCharsets.UTF_8).split("\r?\n")) {
                name = name.trim();
                if (name.isEmpty() || name.contains("..")) continue;
                Path target = dir.resolve(name);
                try (InputStream in = Defaults.class.getResourceAsStream(root + name)) {
                    if (in == null || Files.exists(target)) continue;
                    Files.createDirectories(target.getParent());
                    Files.copy(in, target);
                }
            }
        } catch (IOException e) {
            LOG.warn("Could not copy the default pages to {}: {}", dir, e.toString());
        }
    }
}
