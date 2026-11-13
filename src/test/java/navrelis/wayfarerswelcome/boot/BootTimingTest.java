package navrelis.wayfarerswelcome.boot;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BootTimingTest {
    @Test
    void saveOverwritesWithoutLeavingATempFile(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("sub").resolve("boot_timing.json");
        BootTiming.save(f, List.of(new long[] {1, 2}));
        BootTiming.save(f, List.of(new long[] {3, 4}, new long[] {5, 6}));
        List<long[]> boots = BootTiming.load(f);
        assertEquals(2, boots.size());
        assertArrayEquals(new long[] {3, 4}, boots.get(0));
        try (var files = Files.list(f.getParent())) {
            assertEquals(List.of("boot_timing.json"), files.map(p -> p.getFileName().toString()).toList());
        }
    }
}
