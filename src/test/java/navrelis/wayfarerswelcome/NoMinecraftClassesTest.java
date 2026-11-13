package navrelis.wayfarerswelcome;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import navrelis.wayfarerswelcome.render.RenderBackend;
import org.junit.jupiter.api.Test;

/** render, ui, content, boot (not boot.mc) and audio run in preLaunch: they must not name Minecraft or Fabric API classes. */
class NoMinecraftClassesTest {
    private static final String[] FORBIDDEN = {"net/minecraft/", "com/mojang/", "net/fabricmc/fabric/"};

    @Test
    void preLaunchPackagesStayFreeOfGameClasses() throws Exception {
        Path root = Path.of(RenderBackend.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path pkg = root.resolve("navrelis/wayfarerswelcome");
        List<String> bad = new ArrayList<>();
        int scanned = 0;
        for (String sub : new String[] {"render", "ui", "content", "boot", "audio"}) {
            try (Stream<Path> files = Files.list(pkg.resolve(sub))) {
                for (Path f : files.filter(p -> p.toString().endsWith(".class")).toList()) {
                    scanned++;
                    String text = new String(Files.readAllBytes(f), StandardCharsets.ISO_8859_1);
                    for (String forbidden : FORBIDDEN) {
                        if (text.contains(forbidden)) bad.add(root.relativize(f) + " -> " + forbidden);
                    }
                }
            }
        }
        assertTrue(scanned > 5, "scanned only " + scanned + " classes");
        assertEquals(List.of(), bad);
    }
}
