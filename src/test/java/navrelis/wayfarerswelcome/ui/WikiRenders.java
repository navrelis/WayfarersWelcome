package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.wiki.WikiDoc;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Offline renders of the wiki fixture pages on a parchment page, a column of the guide's measure (72 body characters,
 * less on a small window), at every GUI scale 2..4 a window width allows, all spoilers open; plus a narrow column of 150 with the spoilers closed. Opt-in; the variable names
 * the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_WIKI_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*WikiRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_WIKI_RENDERS", matches = ".+")
class WikiRenders {
    private static final String SAMPLE = "The Wayfarer was an old traveller. She mapped this land with campfires along the road and wrote it all down in a journal.";

    @Test
    void renderFixturePages() throws Exception {
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_WIKI_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int fbw : new int[] {854, 1280, 1920}) {
                for (int scale = 2; scale <= Math.min(4, GuiScale.maxFor(fbw, fbw * 9 / 16)); scale++) {
                    for (String slug : WikiLayoutTest.PAGES) {
                        problems.addAll(render(out, WikiLayoutTest.INDEX, slug, fbw, scale, 0, true));
                    }
                }
            }
            for (String slug : WikiLayoutTest.PAGES) problems.addAll(render(out, WikiLayoutTest.INDEX, slug, 854, 2, 150, false));
        } finally {
            GuiScale.setPreferred(0);
        }
        assertEquals(List.of(), problems);
    }

    /** Real bundle pages with screenshots, 1280x720 at GUI scale 2: images are drawn smaller than their pixels (area-averaged). */
    @Test
    void renderRealPagesWithScreenshots() throws Exception {
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_WIKI_RENDERS"));
        Files.createDirectories(out);
        WikiIndex real = WikiIndex.load();
        List<String> problems = new ArrayList<>();
        try {
            for (String slug : List.of("dimension-overworld", "getting-started")) problems.addAll(render(out, real, slug, 1280, 2, 0, true));
        } finally {
            GuiScale.setPreferred(0);
        }
        assertEquals(List.of(), problems);
    }

    /** column 0: the guide's measure; open: all spoilers opened. */
    private static List<String> render(Path out, WikiIndex index, String slug, int fbw, int scale, int fixedColumn, boolean open) throws Exception {
        WikiDoc doc = index.document(slug);
        Font body = Assets.get().body(scale);
        int guiW = fbw / scale, pad = 10;
        float measure = (float) Math.ceil(72 * body.width(SAMPLE) / SAMPLE.length());
        int column = fixedColumn > 0 ? fixedColumn : (int) Math.min(measure, guiW - 2 * pad - 40);
        WikiLayout l = new WikiLayout(doc, index);
        l.layout(column, scale);
        for (int guard = 0; open && guard < 5; guard++) {
            WikiLayout.TextOp hint = (WikiLayout.TextOp) l.ops.stream()
                    .filter(o -> o instanceof WikiLayout.TextOp t && t.text().contains("(click")).findFirst().orElse(null);
            if (hint == null || !l.toggleAt(hint.x(), hint.y() + 2)) break;
        }
        int guiH = (int) Math.ceil(l.height()) + 2 * pad + 20;
        GuiScale.setPreferred(scale);
        ImageBackend b = new ImageBackend(fbw, Math.max(guiH * scale, 240 * scale), 0);
        b.fill(0, 0, b.width, b.height, Palette.NAVY);
        float px = (b.width - column) / 2f - pad;
        px = Math.round(px);
        Draw.sprite(b, "page", px, pad / 2f, column + 2 * pad, l.height() + 2 * pad);
        b.pushScissor((int) px, 0, column + 2 * pad, b.height);
        l.draw(b, px + pad, pad / 2f + pad, 0, b.height, "wiki:mods/test-mod");
        b.popScissor();
        String name = (index == WikiLayoutTest.INDEX ? "" : "real_") + slug.replace('/', '_') + "_" + fbw + "_s" + scale + (fixedColumn > 0 ? "_col" + fixedColumn : "") + ".png";
        ImageIO.write(b.image, "png", out.resolve(name).toFile());
        List<String> problems = new ArrayList<>();
        for (String p : b.problems) problems.add(name + ": " + p);
        return problems;
    }
}
