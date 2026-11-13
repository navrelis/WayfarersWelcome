package navrelis.wayfarerswelcome.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ContentTest {
    private static final Map<String, String> VARS = Map.of("pack_name", "Nytheria", "discord", "https://discord.gg/x");

    @Test
    void variables() {
        assertEquals("Hi Nytheria!", Inline.substitute("Hi {pack_name}!", VARS));
        assertEquals("{unknown} stays", Inline.substitute("{unknown} stays", VARS));
        assertEquals("{pack_name} is escaped", Inline.substitute("\\{pack_name} is escaped", VARS));
        assertEquals("open { brace", Inline.substitute("open { brace", VARS));
    }

    @Test
    void inlineStyles() {
        List<Span> s = Inline.parse("a **b** *c* `K` [Discord]({discord}) e", VARS);
        assertEquals(List.of(
                Span.plain("a "),
                new Span("b", true, false, false, null),
                Span.plain(" "),
                new Span("c", false, true, false, null),
                Span.plain(" "),
                new Span("K", false, false, true, null),
                Span.plain(" "),
                new Span("Discord", false, false, false, "https://discord.gg/x"),
                Span.plain(" e")), s);
    }

    @Test
    void bareUrlsBecomeLinks() {
        assertEquals(List.of(Span.plain("Join: "), new Span("https://discord.gg/x", false, false, false, "https://discord.gg/x")),
                Inline.parse("Join: {discord}", VARS));
        assertEquals(List.of(
                        new Span("Wiki: ", true, false, false, null),
                        new Span("http://a.b/c?d=1", true, false, false, "http://a.b/c?d=1"),
                        new Span(".", true, false, false, null),
                        Span.plain(" and "),
                        new Span("https://x.y", false, false, false, "https://x.y"),
                        Span.plain(", done")),
                Inline.parse("**Wiki: http://a.b/c?d=1.** and https://x.y, done"));
        // inside a [label](url) link and in keys nothing changes; a scheme alone is no link
        assertEquals(List.of(new Span("see https://x.y", false, false, false, "https://z")), Inline.parse("[see https://x.y](https://z)"));
        assertEquals(List.of(new Span("https://x.y", false, false, true, null)), Inline.parse("`https://x.y`"));
        assertEquals(List.of(Span.plain("ftp://x and https://.")), Inline.parse("ftp://x and https://."));
    }

    @Test
    void unclosedMarkersStayLiteral() {
        assertEquals(List.of(Span.plain("2 * 3 and [x] (y) `")), Inline.parse("2 * 3 and [x] (y) `"));
        assertEquals(List.of(Span.plain("**open")), Inline.parse("**open"));
    }

    @Test
    void parsesPage() {
        Page p = PageParser.parse("""
                ---
                id: ram
                title: Memory for {pack_name}
                tab: RAM
                order: 30
                wayfarer: Give me **room**.
                mascot: point
                unknown: ignored
                ---
                # Heading
                ## Sub

                First line
                soft wrapped.

                - one
                  continued
                - two
                > callout one
                > callout two
                ::ram-check::
                ::tip::
                ### not a heading
                """, VARS);
        assertEquals("ram", p.id());
        assertEquals("Memory for Nytheria", p.title());
        assertEquals("RAM", p.tab());
        assertEquals(30, p.order());
        assertEquals("point", p.mascot());
        assertEquals("Give me room.", Inline.plain(p.wayfarer()));
        List<Block> b = p.blocks();
        assertEquals(new Block.Heading(1, List.of(Span.plain("Heading"))), b.get(0));
        assertEquals(new Block.Heading(2, List.of(Span.plain("Sub"))), b.get(1));
        assertEquals(new Block.Paragraph(List.of(Span.plain("First line soft wrapped."))), b.get(2));
        assertEquals(new Block.Bullet(List.of(Span.plain("one continued"))), b.get(3));
        assertEquals(new Block.Bullet(List.of(Span.plain("two"))), b.get(4));
        assertEquals(new Block.Callout(List.of(Span.plain("callout one callout two"))), b.get(5));
        assertInstanceOf(Block.RamCheck.class, b.get(6));
        assertInstanceOf(Block.Tip.class, b.get(7));
        assertEquals(new Block.Paragraph(List.of(Span.plain("### not a heading"))), b.get(8));
        assertEquals(9, b.size());
    }

    @Test
    void defaultsForMissingFrontMatterKeys() {
        Page p = PageParser.parse("---\r\nid: x\r\n---\r\ntext\r\n", VARS);
        assertEquals("x", p.title());
        assertEquals("x", p.tab());
        assertEquals("idle", p.mascot());
        assertTrue(p.wayfarer().isEmpty());
    }

    @Test
    void brokenPagesThrow() {
        assertThrows(IllegalArgumentException.class, () -> PageParser.parse("no front matter", VARS));
        assertThrows(IllegalArgumentException.class, () -> PageParser.parse("---\nid: x\n", VARS));
        assertThrows(IllegalArgumentException.class, () -> PageParser.parse("---\nid: Bad Id\n---\n", VARS));
        assertThrows(IllegalArgumentException.class, () -> PageParser.parse("---\nid: x\norder: two\n---\n", VARS));
    }

    @Test
    void tips() {
        List<List<Span>> tips = PageParser.parseTips("# Tips\n- Press `K`.\n\n- Play {pack_name}\nnot a tip\n", VARS);
        assertEquals(2, tips.size());
        assertEquals("Play Nytheria", Inline.plain(tips.get(1)));
    }

    @Test
    void copiesDefaultsOnlyIntoMissingFolder(@TempDir Path tmp) throws Exception {
        Path dir = tmp.resolve("wayfarerswelcome");
        Defaults.copyIfMissing(dir, "/test_defaults/");
        assertTrue(Files.isRegularFile(dir.resolve("welcome.json")));
        assertTrue(Files.isRegularFile(dir.resolve("pages/a.md")));

        Files.writeString(dir.resolve("pages/a.md"), "---\nid: a\ntitle: Edited\n---\n");
        Files.delete(dir.resolve("welcome.json"));
        Defaults.copyIfMissing(dir, "/test_defaults/");
        assertFalse(Files.exists(dir.resolve("welcome.json")));
        assertEquals("---\nid: a\ntitle: Edited\n---\n", Files.readString(dir.resolve("pages/a.md")));
    }

    @Test
    void hiddenFilesInPagesAreSkipped(@TempDir Path tmp) throws Exception {
        Path dir = tmp.resolve("wayfarerswelcome");
        Defaults.copyIfMissing(dir, "/test_defaults/");
        Files.writeString(dir.resolve("pages/._a.md"), "binary junk from macOS");
        Content c = Content.load(dir);
        assertEquals(1, c.pages().size());
        assertEquals("a", c.pages().get(0).id());
    }

    @Test
    void loadsContentWithErrorPageAndVariables(@TempDir Path tmp) throws Exception {
        Path dir = tmp.resolve("wayfarerswelcome");
        Defaults.copyIfMissing(dir, "/test_defaults/");
        Files.writeString(dir.resolve("pages/b.md"), "broken");
        Content c = Content.load(dir);
        assertEquals("a", c.config().firstLaunchPage());
        assertEquals("random_tip", c.config().returningPage());
        assertEquals("nytheria.modded.fun", c.variables().get("server_ip"));
        assertTrue(c.variables().get("ram_allocated_gb").matches("\\d+\\.\\d"));
        assertEquals(2, c.pages().size());
        assertEquals("a", c.pages().get(0).id());
        assertEquals(new Block.Paragraph(List.of(Span.plain("Hello Testpack"))), c.pages().get(0).blocks().get(0));
        assertEquals("Broken page", c.pages().get(1).title());
    }

    @Test
    void filesNotInUtf8StillLoad(@TempDir Path tmp) throws Exception {
        // an editor saving "café" as Windows-1252: 0xE9 alone is not valid UTF-8
        byte[] e9 = {(byte) 0xE9};
        Path dir = tmp.resolve("wayfarerswelcome");
        Files.createDirectories(dir.resolve("pages"));
        Files.write(dir.resolve("pages/a.md"), concat("---\nid: a\n---\nCaf", e9, "\n"));
        Files.write(dir.resolve("tips.md"), concat("- Caf", e9, "\n"));
        Files.write(dir.resolve("welcome.json"), concat("{\"early_window\": false, \"variables\": {\"cafe\": \"Caf", e9, "\"}}"));
        Content c = Content.load(dir);
        assertEquals("a", c.pages().get(0).id());
        assertEquals(new Block.Paragraph(List.of(Span.plain("Caf�"))), c.pages().get(0).blocks().get(0));
        assertEquals("Caf�", Inline.plain(c.tips().get(0)));
        assertFalse(c.config().earlyWindow());
        assertEquals("Caf�", c.variables().get("cafe"));
    }

    private static byte[] concat(String before, byte[] middle, String after) {
        byte[] a = before.getBytes(java.nio.charset.StandardCharsets.UTF_8), c = after.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] out = new byte[a.length + middle.length + c.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(middle, 0, out, a.length, middle.length);
        System.arraycopy(c, 0, out, a.length + middle.length, c.length);
        return out;
    }

    @Test
    void playerStateRoundTrip(@TempDir Path tmp) {
        Path f = tmp.resolve("player_state.json");
        PlayerState s = PlayerState.load(f);
        assertFalse(s.firstLaunchSeen);
        s.firstLaunchSeen = true;
        s.autoContinue = true;
        s.lastPage = "ram";
        s.save(f);
        PlayerState r = PlayerState.load(f);
        assertTrue(r.firstLaunchSeen && r.autoContinue);
        assertEquals("ram", r.lastPage);
    }

    @Test
    void playerStateSaveReplacesTheFileWithoutLeavingATempFile(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("player_state.json");
        PlayerState s = new PlayerState();
        s.lastPage = "first";
        s.save(f);
        s.lastPage = "second";
        s.save(f);
        assertEquals("second", PlayerState.load(f).lastPage);
        try (var files = Files.list(tmp)) {
            assertEquals(List.of("player_state.json"), files.map(p -> p.getFileName().toString()).toList());
        }
    }
}
