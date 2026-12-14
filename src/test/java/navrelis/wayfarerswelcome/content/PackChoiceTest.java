package navrelis.wayfarerswelcome.content;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PackChoiceTest {
    @TempDir
    Path dir;

    static final String BLOCK = """
            {"pack_choice": {"id": "gui-1", "title": "Choose your look", "text": "Later too.",
              "options": [
                {"name": "Night Road", "pack": "file/A.zip", "text": "Dark.", "pictures": "night_road", "default": true},
                {"name": "Journal", "pack": "file/B.zip", "text": "Bright.", "pictures": "journal"}],
              "scenes": [{"file": "inventory.png", "name": "Inventory"}, {"file": "chest.png", "name": "Chest"}],
              "replaces": ["file/Old Pack*.zip"]}}
            """;

    private PackChoice load(String json) throws Exception {
        Path f = dir.resolve("welcome.json");
        Files.writeString(f, json);
        return WelcomeConfig.load(f).packChoice();
    }

    @Test
    void readsTheBlock() throws Exception {
        PackChoice c = load(BLOCK);
        assertEquals("gui-1", c.id());
        assertEquals(2, c.options().size());
        assertEquals(0, c.defaultIndex());
        assertEquals("chest.png", c.scenes().get(1).file());
        assertEquals(List.of("file/Old Pack*.zip"), c.replaces());
    }

    @Test
    void noBlockOrABrokenOneTurnsTheFeatureOffAndKeepsTheRest() throws Exception {
        assertNull(load("{}"));
        assertNull(load("{\"pack_choice\": 3}"));
        assertNull(load("{\"pack_choice\": {\"id\": \"x\", \"options\": []}}"));
        assertNull(load(BLOCK.replace("\"id\": \"gui-1\", ", "")));
        assertNull(load(BLOCK.replace("file/B.zip", "file/A.zip")));
        assertNull(load(BLOCK.replace("inventory.png", "../x.png")));
        Path f = dir.resolve("welcome.json");
        Files.writeString(f, "{\"returning_page\": \"rules\", \"pack_choice\": []}");
        assertEquals("rules", WelcomeConfig.load(f).returningPage());
    }

    @Test
    void theBundledDefaultHasNoBlock() throws Exception {
        try (var in = PackChoiceTest.class.getResourceAsStream("/wayfarerswelcome/defaults/welcome.json")) {
            assertNull(load(new String(in.readAllBytes())));
        }
    }

    @Test
    void anOptionWithoutItsFileIsNotOfferedAndOneLeftIsNoChoice() throws Exception {
        PackChoice c = load(BLOCK);
        assertNull(c.offered(dir));
        Files.createDirectories(dir.resolve("resourcepacks"));
        Files.writeString(dir.resolve("resourcepacks/A.zip"), "");
        assertNull(c.offered(dir));
        Files.createDirectories(dir.resolve("resourcepacks/B.zip")); // a folder pack counts too
        assertEquals(2, c.offered(dir).options().size());
    }

    @Test
    void thePickTakesThePlaceOfTheActiveOption() throws Exception {
        PackChoice c = load(BLOCK);
        assertEquals(List.of("vanilla", "file/B.zip", "file/top.zip"), c.apply(List.of("vanilla", "file/A.zip", "file/top.zip"), "file/B.zip"));
    }

    @Test
    void thePickTakesThePlaceOfAReplacedPackAndAllOthersLeave() throws Exception {
        PackChoice c = load(BLOCK);
        assertEquals(List.of("vanilla", "x", "file/A.zip", "y"),
                c.apply(List.of("vanilla", "file/B.zip", "x", "file/Old Pack 2.zip", "y"), "file/A.zip"));
        assertEquals(List.of("vanilla", "file/A.zip"), c.apply(List.of("vanilla", "file/Old Pack.zip"), "file/A.zip"));
    }

    @Test
    void withNoneActiveThePickGoesToTheTop() throws Exception {
        PackChoice c = load(BLOCK);
        assertEquals(List.of("vanilla", "file/Old.zip", "file/B.zip"), c.apply(List.of("vanilla", "file/Old.zip"), "file/B.zip"));
        assertEquals(List.of("file/B.zip"), c.apply(List.of(), "file/B.zip"));
    }

    @Test
    void theActivePickChangesNothing() throws Exception {
        PackChoice c = load(BLOCK);
        List<String> list = List.of("vanilla", "file/A.zip", "file/top.zip");
        assertEquals(list, c.apply(list, "file/A.zip"));
        assertEquals(0, c.activeIndex(list));
        assertEquals(1, c.activeIndex(List.of("file/A.zip", "file/B.zip")));
        assertEquals(-1, c.activeIndex(List.of("vanilla")));
    }

    @Test
    void wildcardsMatchRunsOfCharactersOnly() {
        assertTrue(PackChoice.matches("file/Old Pack*.zip", "file/Old Pack (1.2).zip"));
        assertTrue(PackChoice.matches("*", "anything"));
        assertFalse(PackChoice.matches("file/Old Pack*.zip", "file/Old Pack.jar"));
        assertFalse(PackChoice.matches("file/a.zip", "file/axzip"));
    }

    @Test
    void readsTheSelectedPacksAndKeepsThePendingPick() throws Exception {
        assertEquals(List.of(), PackChoice.readSelected(dir));
        Files.writeString(dir.resolve("options.txt"), "fov:0.0\r\nresourcePacks:[\"vanilla\",\"file/A.zip\"]\r\n");
        assertEquals(List.of("vanilla", "file/A.zip"), PackChoice.readSelected(dir));
        assertNull(PackChoice.pending(dir));
        PackChoice.setPending(dir, "file/B.zip");
        assertEquals("file/B.zip", PackChoice.pending(dir));
        PackChoice.setPending(dir, null);
        assertNull(PackChoice.pending(dir));
    }

    @Test
    void playerStateRemembersTheAnswer() {
        Path f = dir.resolve("player_state.json");
        PlayerState s = new PlayerState();
        assertEquals("", s.packChoiceId);
        s.packChoiceId = "gui-1";
        s.packChoice = "file/A.zip";
        s.save(f);
        PlayerState back = PlayerState.load(f);
        assertEquals("gui-1", back.packChoiceId);
        assertEquals("file/A.zip", back.packChoice);
    }
}
