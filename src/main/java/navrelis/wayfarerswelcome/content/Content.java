package navrelis.wayfarerswelcome.content;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/** Everything the guide shows, read from config/wayfarerswelcome/. */
public record Content(Path dir, WelcomeConfig config, Map<String, String> variables, List<Page> pages, List<List<Span>> tips) {

    public static Content load() {
        Path dir = ConfigDir.get();
        Defaults.copyIfMissing(dir, Defaults.ROOT);
        return load(dir);
    }

    public static Content load(Path dir) {
        WelcomeConfig config = WelcomeConfig.load(dir.resolve("welcome.json"));
        Map<String, String> vars = new LinkedHashMap<>(config.variables());
        vars.put("ram_allocated_gb", String.format(Locale.ROOT, "%.1f", allocatedGb()));

        List<Page> pages = new ArrayList<>();
        Path pageDir = dir.resolve("pages");
        if (Files.isDirectory(pageDir)) {
            try (Stream<Path> files = Files.list(pageDir)) {
                for (Path f : files.filter(p -> p.getFileName().toString().endsWith(".md") && !p.getFileName().toString().startsWith(".")).sorted().toList()) {
                    try {
                        pages.add(PageParser.parse(read(f), vars));
                    } catch (Exception e) {
                        pages.add(PageParser.errorPage(f.getFileName().toString(), e.getMessage() == null ? e.toString() : e.getMessage()));
                    }
                }
            } catch (Exception e) {
                pages.add(PageParser.errorPage("pages", e.toString()));
            }
        }
        if (pages.isEmpty()) pages.add(PageParser.errorPage("pages", "No page files (*.md) found in " + pageDir));
        pages.sort(Comparator.comparingInt(Page::order));

        List<List<Span>> tips = List.of();
        try {
            Path tipFile = dir.resolve("tips.md");
            if (Files.isRegularFile(tipFile)) tips = PageParser.parseTips(read(tipFile), vars);
        } catch (Exception ignored) {
            // no tips then
        }
        return new Content(dir, config, vars, pages, tips);
    }

    /** A text file as UTF-8; bytes that are not valid UTF-8 (a file saved as Windows-1252) become U+FFFD instead of failing. */
    static String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    public static float allocatedGb() {
        return Runtime.getRuntime().maxMemory() / (1024f * 1024f * 1024f);
    }

    public int indexOf(String pageId) {
        for (int i = 0; i < pages.size(); i++) {
            if (pages.get(i).id().equals(pageId)) return i;
        }
        return -1;
    }

    public float ramNumber(String key, float fallback) {
        try {
            return Float.parseFloat(variables.getOrDefault(key, ""));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
