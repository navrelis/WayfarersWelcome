package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Offline renders of the early window's boot strip before and during the hand-over warning ("The game window opens next...")
 * at 854x480, 1280x720 and the narrow 240x320. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_HANDOVER_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*HandoverRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_HANDOVER_RENDERS", matches = ".+")
class HandoverRenders {
    private static final int[][] SIZES = {{854, 480}, {1280, 720}, {240, 320}};

    @TempDir
    Path dir;

    @Test
    void render() throws Exception {
        var history = BootTiming.class.getDeclaredField("history"); // no boot history file
        history.setAccessible(true);
        history.set(null, new ArrayList<>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_HANDOVER_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int[] s : SIZES) {
                for (boolean warn : new boolean[] {false, true}) {
                    Path config = dir.resolve("config" + s[0] + warn);
                    Defaults.copyIfMissing(config, Defaults.ROOT);
                    PlayerState state = new PlayerState();
                    state.voiceLines = false;
                    state.firstLaunchSeen = true;
                    state.save(config.resolve("player_state.json"));
                    GuiScale.setContentScale(1);
                    GuideView.lastSlug = null;
                    GuideView v = new GuideView(GuideView.Mode.BOOT, Content.load(config));
                    v.handoverSoon = () -> warn;
                    v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, warn ? 0.38f : 0.25f, "Starting mods..."));
                    ImageBackend b = new ImageBackend(s[0], s[1], 0);
                    b.raster = false;
                    for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
                    b.raster = true;
                    v.render(b, -1, -1, 0);
                    String name = "handover_" + (warn ? "warning_" : "before_") + s[0] + "x" + s[1];
                    ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
                    for (String p : b.problems) problems.add(name + ": " + p);
                    if (warn) {
                        assertTrue(v.thinBar, name + ": the line takes the track's room");
                        Font body = SitePage.Fonts.of(b.scale, b.guiWidth()).body();
                        String line = GuideView.handoverLine(body, v.stripLabel.w());
                        System.out.printf("%s: '%s' %.0f of %d CSS px%n", name, line, body.width(line), v.stripLabel.w());
                        if (s[0] >= 854) assertTrue(body.width(line) <= v.stripLabel.w(), name + " shows a whole sentence");
                    }
                }
            }
        } finally {
            GuiScale.setContentScale(0);
        }
        assertEquals(List.of(), problems);
    }
}
