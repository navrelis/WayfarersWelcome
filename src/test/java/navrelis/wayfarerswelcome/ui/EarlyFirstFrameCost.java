package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import navrelis.wayfarerswelcome.content.Content;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Opt-in: where the early window's first frame spends its time. WAYFARERSWELCOME_FIRST_FRAME = a config/wayfarerswelcome folder. */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_FIRST_FRAME", matches = ".+")
class EarlyFirstFrameCost {
    @Test
    void firstFrame() throws Exception {
        var history = navrelis.wayfarerswelcome.boot.BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new java.util.ArrayList<long[]>());
        Path dir = Path.of(System.getenv("WAYFARERSWELCOME_FIRST_FRAME"));
        long t0 = System.nanoTime();
        Content c = Content.load(dir);
        long t1 = System.nanoTime();
        GuideView v = new GuideView(GuideView.Mode.BOOT, c);
        long t2 = System.nanoTime();
        ImageBackend b = new ImageBackend(1280, 720, 0);
        v.render(b, -1, -1, 0f);
        long t3 = System.nanoTime();
        v.render(b, -1, -1, 0.016f);
        long t4 = System.nanoTime();
        System.out.printf("FIRSTFRAME content %d ms, view %d ms, first render %d ms, second render %d ms%n",
                (t1 - t0) / 1_000_000, (t2 - t1) / 1_000_000, (t3 - t2) / 1_000_000, (t4 - t3) / 1_000_000);
    }
}
