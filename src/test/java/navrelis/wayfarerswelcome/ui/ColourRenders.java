package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Offline renders of the guide and the wiki at 1280x720 with every colour token overridden (a green/teal pack), to see that
 * nothing keeps Nytheria's navy and gold. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_COLOUR_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*ColourRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_COLOUR_RENDERS", matches = ".+")
class ColourRenders {
    static final String TEAL = """
            "colors": {
                "background": "#0A1F1E", "background_alt": "#0E2826", "background_deep": "#061413",
                "surface": "#112E2C", "surface_raised": "#163A37", "surface_high": "#1D4844", "line": "#2690E0D0",
                "text": "#E4F4F1", "text_soft": "#B6D6D0", "text_muted": "#84AAA3", "heading": "#EFFFF9",
                "link": "#6FE3C8", "accent": "#2FB89A", "ember": "#4FD08A", "quote": "#5BA7E0"
            },
            """;

    @TempDir
    Path dir;
    private int views;
    private final double[] now = {0};

    private GuideView view(GuideView.Mode mode, boolean returning) throws Exception {
        Path config = dir.resolve("config" + views++);
        Defaults.copyIfMissing(config, Defaults.ROOT);
        Path wj = config.resolve("welcome.json");
        Files.writeString(wj, Files.readString(wj).replaceFirst("\\{", "{\n" + TEAL));
        Branding.reload(config);
        PlayerState state = new PlayerState();
        state.voiceLines = false;
        state.firstLaunchSeen = returning;
        state.save(config.resolve("player_state.json"));
        GuideView.lastSlug = null;
        GuideView v = new GuideView(mode, Content.load(config));
        var random = GuideView.class.getDeclaredField("random");
        random.setAccessible(true);
        random.set(v, new Random(7));
        v.clock = () -> now[0];
        return v;
    }

    private void shot(Path out, GuideView v, ImageBackend b, String name) throws Exception {
        b.raster = false;
        for (int i = 0; i < 40; i++) {
            now[0] += 0.1;
            v.render(b, -1, -1, 0.1f);
        }
        b.raster = true;
        v.render(b, -1, -1, 0);
        ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
    }

    @Test
    void render() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_COLOUR_RENDERS"));
        Files.createDirectories(out);
        Intro.resetRun();
        VoiceLines.resetRun();
        GuiScale.setContentScale(1);
        try {
            ImageBackend b = new ImageBackend(1280, 720, 0);
            GuideView v = view(GuideView.Mode.BOOT, false);
            v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, 0.4f, "Starting mods..."));
            shot(out, v, b, "boot_40_welcome");
            v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
            shot(out, v, b, "boot_loaded");
            GuideView.Rect gear = v.wiki.header.gear;
            v.mouseClicked(gear.x() + gear.w() / 2.0, gear.y() + gear.h() / 2.0, 0);
            shot(out, v, b, "boot_settings");

            v = view(GuideView.Mode.INGAME, true);
            v.wiki.open(GuidePages.PREFIX + "welcome", null);
            shot(out, v, b, "ingame_welcome");
            v.wiki.open(WikiPanel.HOME, null);
            shot(out, v, b, "home");
            v.wiki.scroll = v.wiki.maxScroll() / 3;
            shot(out, v, b, "home_ledger");
            v.wiki.scroll = v.wiki.maxScroll();
            shot(out, v, b, "home_footer");
            v.wiki.open("waystones", null);
            shot(out, v, b, "wiki_waystones");
            v.wiki.open("astral-sword", null);
            shot(out, v, b, "wiki_callouts");
            v.wiki.scroll = v.wiki.maxScroll() / 2;
            shot(out, v, b, "wiki_callouts_mid");
            v.wiki.open("mods/sodium", null);
            shot(out, v, b, "mod_sodium");
            v.wiki.open("waystones", null);
            v.wiki.openMenu = v.wiki.header.level == 0 ? v.wiki.header.sections.indexOf("Guides") : -1;
            shot(out, v, b, "menu_open");
            v.wiki.openMenu = -1;
            v.wiki.field.setText("");
            v.wiki.field.setFocused(true);
            shot(out, v, b, "search_empty");
            v.wiki.paste("way");
            for (int i = 0; i < 100 && v.wiki.searching(); i++) {
                v.render(b, -1, -1, 0.1f);
                Thread.sleep(50);
            }
            assertFalse(v.wiki.searching(), "the search index was not built in 5 s");
            shot(out, v, b, "search_way");
        } finally {
            Branding.reload();
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
    }
}
