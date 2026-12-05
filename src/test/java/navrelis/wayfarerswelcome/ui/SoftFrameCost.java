package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import java.util.ArrayList;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.early.SoftBackend;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/** Opt-in: what a full wiki frame costs on the early window's software backend (env WAYFARERSWELCOME_FRAME_COST). */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_FRAME_COST", matches = ".+")
class SoftFrameCost {
    @TempDir
    Path dir;

    private void measure(String name, GuideView v, SoftBackend b, int w, int h) {
        long first = 0;
        double[] ms = new double[60];
        for (int i = 0; i < 80; i++) {
            long t = System.nanoTime();
            b.begin(w, h);
            v.render(b, -1, -1, 0.016f);
            long dt = System.nanoTime() - t;
            if (i == 0) first = dt;
            if (i >= 20) ms[i - 20] = dt / 1e6;
        }
        java.util.Arrays.sort(ms);
        System.out.printf("FRAMECOST %s: first %.1f ms, median %.2f ms, max %.2f ms%n", name, first / 1e6, ms[30], ms[59]);
    }

    @Test
    void measure() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Defaults.copyIfMissing(dir, Defaults.ROOT);
        PlayerState state = new PlayerState();
        state.voiceLines = false;
        state.firstLaunchSeen = true;
        state.save(dir.resolve("player_state.json"));
        for (int[] s : new int[][] {{1280, 720}, {1920, 1080}, {2560, 1440}}) {
            GuiScale.setContentScale(s[0] == 2560 ? 1.25f : 1);
            SoftBackend b = new SoftBackend();
            b.begin(s[0], s[1]);
            for (String page : new String[] {null, WikiPanel.HOME, "waystones", "mods/waystones"}) {
                GuideView v = new GuideView(GuideView.Mode.BOOT, Content.load(dir));
                v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, 0.4f, "Starting mods..."));
                if (page != null) v.wiki.open(page, null);
                measure(s[0] + "x" + s[1] + " " + page, v, b, s[0], s[1]);
            }
        }
    }
}
