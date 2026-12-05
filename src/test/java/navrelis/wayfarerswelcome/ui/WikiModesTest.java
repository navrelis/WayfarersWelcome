package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.wiki.WikiBlock;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import navrelis.wayfarerswelcome.content.wiki.WikiSearch;
import navrelis.wayfarerswelcome.content.wiki.WikiSite;
import navrelis.wayfarerswelcome.content.wiki.WikiSpan;
import navrelis.wayfarerswelcome.render.ImageSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** welcome.json "wiki": bundled (Nytheria's site), none (only the guide pages) and custom (the pack's bundle in config/wayfarerswelcome/wiki/). */
class WikiModesTest {
    @TempDir
    Path dir;

    @AfterEach
    void defaults() {
        Branding.reload(); // no Fabric loader in tests: the defaults
    }

    /** The shipped config folder with these welcome.json replacements, made this run's branding. */
    static Path config(Path dir, String... replace) throws Exception {
        Path config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        Path wj = config.resolve("welcome.json");
        String json = Files.readString(wj);
        for (int i = 0; i < replace.length; i += 2) {
            assertTrue(json.contains(replace[i]), replace[i]);
            json = json.replace(replace[i], replace[i + 1]);
        }
        Files.writeString(wj, json);
        Branding.reload(config);
        return config;
    }

    /** A pack without a wiki: "wiki": "none", its own name and wiki address. */
    static Path none(Path dir) throws Exception {
        return config(dir, "\"wiki\": \"bundled\"", "\"wiki\": \"none\"", "\"pack_name\": \"Nytheria\"", "\"pack_name\": \"Aurora Peaks\"");
    }

    /** A pack with its own wiki: the test bundle wiki-custom (2 pages, 1 image, a footer) in config/wiki/. */
    static Path custom(Path dir) throws Exception {
        Path config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        copy("/wiki-custom/", config.resolve("wiki"));
        return config(dir, "\"wiki\": \"bundled\"", "\"wiki\": \"custom\"", "\"pack_name\": \"Nytheria\"", "\"pack_name\": \"Aurora Peaks\"",
                "\"wiki\": \"https://nytheria.pages.dev\"", "\"wiki\": \"https://aurora.example.com\"");
    }

    static void copy(String resource, Path to) throws Exception {
        Path from = Path.of(WikiModesTest.class.getResource(resource + "index.json").toURI()).getParent();
        try (Stream<Path> files = Files.walk(from)) {
            for (Path f : files.toList()) {
                Path t = to.resolve(from.relativize(f).toString());
                if (Files.isDirectory(f)) Files.createDirectories(t);
                else Files.copy(f, t);
            }
        }
    }

    private static WikiPanel panel(WikiIndex index, List<String> external) {
        return new WikiPanel(index, null, new WikiPanel.Listener() {
            public void settings() {}

            public void opened(String slug, String title, String summary, boolean byHistory) {}

            public void external(String url) {
                external.add(url);
            }

            public SiteHeader.Action action() {
                return null;
            }

            public void close() {}
        });
    }

    @Test
    void noneShowsOnlyTheGuide() throws Exception {
        Path config = none(dir);
        assertEquals(Branding.Wiki.NONE, Branding.get().wiki());
        WikiIndex bundle = WikiPanel.bundle();
        assertTrue(bundle.pages().isEmpty());
        WikiIndex index = GuidePages.index(Content.load(config), bundle, null);
        assertEquals(List.of(GuidePages.SECTION), index.sections().stream().map(WikiIndex.Section::name).toList(), "header menus");
        assertTrue(index.mods().isEmpty());
        assertNull(index.page(WikiPanel.HOME), "no home page");
        assertSame(WikiSite.NONE, index.site(), "no home data, no footer");
        for (WikiIndex.PageInfo p : index.pages()) assertTrue(p.slug().startsWith(GuidePages.PREFIX), p.slug());

        List<WikiSearch.Result> hits = WikiSearch.of(index).search("memory", 30);
        assertFalse(hits.isEmpty());
        for (WikiSearch.Result r : hits) assertTrue(r.slug().startsWith(GuidePages.PREFIX), "search covers guide pages only: " + r.slug());

        List<String> external = new ArrayList<>();
        WikiPanel p = panel(index, external);
        assertEquals("Search pages...", placeholder(p.field));
        assertFalse(p.open(WikiPanel.HOME, null));
        p.follow("wiki:getting-started");
        assertNull(p.slug(), "a wiki: link to a page the pack does not have opens nothing");
        p.follow("https://nytheria.pages.dev/getting-started.html");
        assertEquals(List.of("https://nytheria.pages.dev/getting-started.html"), external, "a wiki address is copied like any web link");
    }

    @Test
    void guideLinksToMissingWikiPagesArePlainText() throws Exception {
        Path config = none(dir);
        Files.writeString(config.resolve("pages/95_links_test.md"), """
                ---
                id: links_test
                tab: Links
                ---
                # Links
                See [fixes](troubleshooting), [the start](wiki:getting-started) or [the site](https://example.com/x).
                """);
        Content content = Content.load(config);
        WikiDoc none = GuidePages.index(content, WikiPanel.bundle(), null).document("guide/links_test");
        assertEquals(List.of("https://example.com/x"), links(none));

        Branding.reload(); // bundled: the same links open wiki pages
        WikiDoc bundled = GuidePages.index(content, WikiPanel.bundle(), null).document("guide/links_test");
        assertEquals(List.of("wiki:troubleshooting", "wiki:getting-started", "https://example.com/x"), links(bundled));
    }

    @Test
    void customLoadsThePacksBundle() throws Exception {
        Path config = custom(dir);
        assertEquals(Branding.Wiki.CUSTOM, Branding.get().wiki());
        WikiIndex bundle = WikiPanel.bundle();
        assertEquals(List.of("Handbook"), bundle.sections().stream().map(WikiIndex.Section::name).toList());
        assertEquals(List.of("welcome", "crafting"), bundle.pages().stream().map(WikiIndex.PageInfo::slug).toList());
        WikiIndex.Image hero = bundle.page("welcome").hero();
        assertEquals("config:wiki/img/shots/harbor.png", hero.path());
        try (InputStream in = ImageSource.open(hero.path())) {
            assertNotNull(in, "the image loads through the config: path");
        }
        WikiDoc welcome = bundle.document("welcome");
        assertEquals("Welcome to Aurora Peaks", welcome.title());
        assertTrue(welcome.blocks().stream().anyMatch(b -> b instanceof WikiBlock.Image i && bundle.resolve(i.path()).equals("config:wiki/img/shots/harbor.png")));
        assertNotNull(bundle.document("crafting"));
        assertNull(bundle.document("../welcome"));
        assertEquals("A small handbook for the Aurora Peaks modpack.", bundle.site().footer().tagline());

        WikiIndex index = GuidePages.index(Content.load(config), bundle, null);
        assertEquals(List.of(GuidePages.SECTION, "Handbook"), index.sections().stream().map(WikiIndex.Section::name).toList());
        assertTrue(WikiSearch.of(index).search("workbench", 10).stream().anyMatch(r -> r.slug().equals("crafting")));

        assertEquals("aurora.example.com", WikiLinks.host(), "the host of variables.wiki");
        assertEquals(new WikiLinks.Target("crafting", ""), WikiLinks.route("https://aurora.example.com/crafting.html").orElseThrow());
        assertTrue(WikiLinks.route("https://nytheria.pages.dev/crafting.html").isEmpty());
        List<String> external = new ArrayList<>();
        WikiPanel p = panel(index, external);
        assertEquals("Search pages...", placeholder(p.field));
        p.follow("https://aurora.example.com/crafting.html#workbenches");
        assertEquals("crafting", p.slug());
        assertEquals(List.of(), external);
    }

    @Test
    void brokenOrMissingCustomBundleIsNoWiki() throws Exception {
        Path config = custom(dir);
        Files.writeString(config.resolve("wiki/index.json"), "{\"format\": 1, \"sections\": [");
        WikiIndex broken = WikiPanel.bundle();
        assertTrue(broken.sections().isEmpty() && broken.pages().isEmpty());
        assertSame(WikiSite.NONE, broken.site(), "no footer from a broken bundle");
        assertEquals(List.of(GuidePages.SECTION), GuidePages.index(Content.load(config), broken, null).sections().stream().map(WikiIndex.Section::name).toList());

        Files.delete(config.resolve("wiki/index.json"));
        Branding.reload(config);
        assertTrue(WikiPanel.bundle().pages().isEmpty(), "missing index.json");
        Files.writeString(config.resolve("wiki/index.json"), "{\"format\": 2}");
        Branding.reload(config);
        assertTrue(WikiPanel.bundle().pages().isEmpty(), "other format");
    }

    @Test
    void packNameKeysTheNoteAndChip() throws Exception {
        WikiIndex.Mod mod = new WikiIndex.Mod("m", "M", List.of(), "Tools", "mod", "client", "1", "", true, false, null, "", "", List.of(), List.of(), "");
        assertTrue(SiteChip.of(mod, WikiTheme.site(), false).stream().anyMatch(c -> c.text().equals("Made for Nytheria")));
        assertEquals("nytheria.pages.dev", WikiLinks.host());
        none(dir);
        assertTrue(SiteChip.of(mod, WikiTheme.site(), false).stream().anyMatch(c -> c.text().equals("Made for Aurora Peaks")));
        assertEquals("nytheria.pages.dev", WikiLinks.host(), "the shipped variables.wiki");
    }

    @Test
    void hostOfAddresses() {
        assertEquals("wiki.example.com", WikiLinks.hostOf("https://Wiki.Example.com/start"));
        assertEquals(WikiLinks.DEFAULT_HOST, WikiLinks.hostOf(""));
        assertEquals(WikiLinks.DEFAULT_HOST, WikiLinks.hostOf("not a url"));
        assertEquals(WikiLinks.DEFAULT_HOST, WikiLinks.hostOf(null));
    }

    private static String placeholder(TextField f) throws Exception {
        var field = TextField.class.getDeclaredField("placeholder");
        field.setAccessible(true);
        return (String) field.get(f);
    }

    private static List<String> links(WikiDoc doc) {
        List<String> out = new ArrayList<>();
        for (WikiBlock b : doc.blocks()) {
            if (b instanceof WikiBlock.Paragraph p) for (WikiSpan s : p.spans()) if (s.link() != null) out.add(s.link());
        }
        return out;
    }
}
