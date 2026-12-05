package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Offline renders of real wiki pages in the SITE theme: the article column only (740 CSS px wide, at content scales 1.0 and 1.25) on the
 * website's dark background. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_SITE_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*WikiSiteRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_SITE_RENDERS", matches = ".+")
class WikiSiteRenders {
    private static final int COLUMN = 740, PAD = 24, MAX_HEIGHT = 1500;

    @Test
    void renderArticleColumns() throws Exception {
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_SITE_RENDERS"));
        Files.createDirectories(out);
        WikiIndex index = WikiIndex.load();
        List<String> problems = new ArrayList<>();
        try {
            for (float scale : new float[] {1f, 1.25f}) {
                for (String slug : List.of("waystones", "mods/waystones", "dimension-overworld", "fixture:callouts", "fixture:lists-and-tables")) {
                    WikiIndex ix = slug.startsWith("fixture:") ? WikiLayoutTest.INDEX : index;
                    WikiLayout l = new WikiLayout(ix.document(slug.replace("fixture:", "")), ix, WikiTheme.site());
                    l.layout(COLUMN, scale);
                    for (int guard = 0; guard < 10; guard++) {
                        WikiLayout.TextOp hint = l.ops.stream().filter(o -> o instanceof WikiLayout.TextOp t && t.text().equals("Show"))
                                .map(o -> (WikiLayout.TextOp) o).findFirst().orElse(null);
                        if (hint == null || !l.toggleAt(hint.x(), hint.y() + 2)) break;
                    }
                    GuiScale.setContentScale(scale);
                    // a framebuffer big enough for the guide to allow this scale (GuiScale caps it by the window size)
                    // only the top MAX_HEIGHT: float coordinates far down a long page lose the 1/3 pixel the whole-pixel check needs
                    int guiH = Math.min((int) Math.ceil(l.height()), MAX_HEIGHT);
                    int fbw = Math.max(Math.round((COLUMN + 2 * PAD) * scale), 1280), fbh = Math.max(Math.round((guiH + 2 * PAD) * scale), 720);
                    ImageBackend b = new ImageBackend(fbw, fbh, 0);
                    b.fill(0, 0, b.width, b.height, WikiTheme.site().background());
                    l.draw(b, (fbw / scale - COLUMN) / 2, PAD, 0, PAD + MAX_HEIGHT, "wiki:none");
                    String name = slug.replace('/', '_').replace(':', '_') + "_s" + Math.round(scale * 100) + ".png";
                    ImageIO.write(b.image, "png", out.resolve(name).toFile());
                    for (String p : b.problems) problems.add(name + ": " + p);
                }
            }
        } finally {
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
        assertEquals(List.of(), problems);
    }
}
