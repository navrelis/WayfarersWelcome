package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import navrelis.wayfarerswelcome.content.PackChoice;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PackPageTest {
    @TempDir
    Path game;

    @AfterEach
    void reset() throws Exception {
        PackFixture.reset();
    }

    private static ImageBackend draw(GuideView v, int w, int h) {
        ImageBackend b = new ImageBackend(w, h, 0);
        b.raster = false;
        v.render(b, -1, -1, 0.1f);
        v.render(b, -1, -1, 0.1f);
        return b;
    }

    private static void loaded(GuideView v) {
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
    }

    private static void autoContinue(PackFixture f) {
        var s = f.state();
        s.autoContinue = true;
        s.save(f.config.resolve("player_state.json"));
    }

    private static void click(GuideView v, GuideView.Rect r) {
        v.mouseClicked(r.x() + r.w() / 2.0, r.y() + r.h() / 2.0, 0);
    }

    @Test
    void aNewPlayerStartsOnTheChoiceAndContinuingTakesThePreselectedOne() throws Exception {
        PackFixture f = new PackFixture(game, 2, "vanilla", "file/B.zip");
        GuideView v = f.view(GuideView.Mode.BOOT, false);
        assertEquals(PackPage.SLUG, v.wiki.slug());
        assertEquals(0, v.packs.highlight, "the default, not the active one");
        draw(v, 854, 480);
        loaded(v);
        v.wiki.open("guide/welcome", null); // looking around first still counts as continuing past
        draw(v, 854, 480);
        v.keyPressed(257, 0);
        assertTrue(v.wantsToClose());
        assertEquals("gui-1", f.state().packChoiceId);
        assertEquals("file/A.zip", f.state().packChoice);
        assertEquals("file/A.zip", PackChoice.pending(f.config));
    }

    @Test
    void anExistingPlayerWhoDoesNotClickKeepsTheSetup() throws Exception {
        PackFixture f = new PackFixture(game, 2, "vanilla", "file/Old 1.zip");
        GuideView v = f.view(GuideView.Mode.BOOT, true);
        assertEquals(PackPage.SLUG, v.wiki.slug());
        assertEquals(0, v.packs.highlight);
        draw(v, 854, 480);
        v.keyPressed(262, 0); // moving the frame is no pick
        loaded(v);
        v.wiki.open("guide/welcome", null);
        draw(v, 854, 480);
        v.keyPressed(257, 0);
        assertTrue(v.wantsToClose());
        assertEquals("gui-1", f.state().packChoiceId);
        assertEquals("", f.state().packChoice);
        assertNull(PackChoice.pending(f.config));
    }

    @Test
    void anExistingPlayerHasTheActiveOnePreselectedAndIsAskedOnce() throws Exception {
        PackFixture f = new PackFixture(game, 2, "file/B.zip");
        assertEquals(1, f.view(GuideView.Mode.BOOT, true).packs.highlight);
        var s = f.state();
        s.packChoiceId = "gui-1";
        s.save(f.config.resolve("player_state.json"));
        assertNotEquals(PackPage.SLUG, f.view(GuideView.Mode.BOOT, true).wiki.slug());
        s.packChoiceId = "gui-0";
        s.save(f.config.resolve("player_state.json"));
        assertEquals(PackPage.SLUG, f.view(GuideView.Mode.BOOT, true).wiki.slug());
    }

    @Test
    void autoContinueWaitsForThePickAndThenGoes() throws Exception {
        PackFixture f = new PackFixture(game, 2);
        autoContinue(f);
        GuideView v = f.view(GuideView.Mode.BOOT, true);
        draw(v, 854, 480);
        loaded(v);
        assertFalse(v.wantsToClose());
        assertEquals("Ready. Press Continue.", v.labelText(1));
        click(v, v.packs.cards.get(1));
        assertTrue(v.wantsToClose());
        assertEquals("file/B.zip", f.state().packChoice);
        assertEquals("file/B.zip", PackChoice.pending(f.config));
    }

    @Test
    void theButtonAndTheArrowKeysPickAndTheGuideMovesOnWhileLoading() throws Exception {
        PackFixture f = new PackFixture(game, 2);
        GuideView v = f.view(GuideView.Mode.BOOT, true);
        draw(v, 854, 480);
        v.keyPressed(262, 0);
        v.keyPressed(264, 0);
        assertEquals(1, v.packs.highlight);
        assertEquals(1, v.packs.scene);
        assertNull(PackChoice.pending(f.config));
        draw(v, 854, 480);
        click(v, v.packs.button);
        assertEquals("file/B.zip", PackChoice.pending(f.config));
        assertNotEquals(PackPage.SLUG, v.wiki.slug());
        assertFalse(v.wantsToClose());
    }

    @Test
    void aPickInTheEarlyWindowIsStoredAndTheViewThatReplacesItStillKnowsTheNewPlayer() throws Exception {
        PackFixture f = new PackFixture(game, 2);
        GuideView early = f.view(GuideView.Mode.BOOT, false);
        draw(early, 854, 480);
        GuideView replaced = f.view(GuideView.Mode.BOOT, false); // the window thread was not joined: a new view
        assertEquals(PackPage.SLUG, replaced.wiki.slug());
        assertTrue(GuideView.newPlayer);
        draw(early, 854, 480);
        click(early, early.packs.cards.get(1));
        assertEquals("file/B.zip", PackChoice.pending(f.config));
        assertFalse(early.wantsToClose());
        assertNotEquals(PackPage.SLUG, f.view(GuideView.Mode.BOOT, false).wiki.slug());
    }

    @Test
    void inGameAPickAppliesAtOnceAndStays() throws Exception {
        PackFixture f = new PackFixture(game, 2, "file/B.zip");
        GuideView v = f.view(GuideView.Mode.INGAME, true);
        int[] applied = {0};
        v.setPackApply(() -> applied[0]++);
        assertTrue(v.wiki.open(PackPage.SLUG, null));
        draw(v, 854, 480);
        assertEquals(1, v.packs.highlight);
        click(v, v.packs.button); // already in use
        assertEquals(0, applied[0]);
        click(v, v.packs.cards.get(0));
        assertEquals(1, applied[0]);
        assertEquals("file/A.zip", PackChoice.pending(f.config));
        assertEquals(PackPage.SLUG, v.wiki.slug());
        assertFalse(v.wantsToClose());
    }

    @Test
    void withoutTheBlockOrWithOnePackLeftThereIsNoPage() throws Exception {
        PackFixture f = new PackFixture(game, 2);
        Files.delete(game.resolve("resourcepacks/B.zip"));
        GuideView v = f.view(GuideView.Mode.BOOT, false);
        assertNull(v.packs);
        assertFalse(v.wiki.open(PackPage.SLUG, null));
    }

    @Test
    void columnsStackWhenNarrowAndSideBySidePicturesFit() throws Exception {
        PackFixture f = new PackFixture(game, 4);
        GuideView v = f.view(GuideView.Mode.BOOT, true);
        ImageBackend wide = draw(v, 1280, 720);
        assertEquals(1, v.packs.cards.stream().mapToInt(GuideView.Rect::y).distinct().count());
        assertTrue(v.packs.cards.get(3).bottom() <= v.packs.view.bottom(), wide.guiHeight() + " " + v.packs.cards);
        draw(v, 240, 320);
        assertEquals(4, v.packs.cards.stream().mapToInt(GuideView.Rect::y).distinct().count());
        assertEquals(1, v.packs.cards.stream().mapToInt(GuideView.Rect::x).distinct().count());
    }
}
