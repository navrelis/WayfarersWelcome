package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import navrelis.wayfarerswelcome.content.wiki.WikiIndex;
import org.junit.jupiter.api.Test;

/**
 * The parchment look (WikiTheme.BOOK) must not change when the layout learns other themes: fixture pages and a real page are drawn
 * on a parchment page at GUI scales 2 and 3, two widths, spoilers closed and open, and the pixels are hashed against
 * src/test/resources/wiki-book-golden.txt. After an intended change of the book look: WAYFARERSWELCOME_GOLDEN=write rewrites the file.
 */
class WikiBookGoldenTest {
    private static final Path GOLDEN = Path.of("src/test/resources/wiki-book-golden.txt");

    @Test
    void bookLookIsPixelIdentical() throws Exception {
        List<String> lines = new ArrayList<>();
        try {
            WikiIndex real = WikiIndex.load();
            for (int scale = 2; scale <= 3; scale++) {
                for (int width : new int[] {200, 360}) {
                    for (boolean open : new boolean[] {false, true}) {
                        for (String slug : WikiLayoutTest.PAGES) lines.add(render(WikiLayoutTest.INDEX, "fixture/", slug, scale, width, open));
                        lines.add(render(real, "real/", "dimension-overworld", scale, width, open));
                    }
                }
            }
        } finally {
            GuiScale.setPreferred(0);
        }
        if ("write".equals(System.getenv("WAYFARERSWELCOME_GOLDEN"))) {
            Files.writeString(GOLDEN, String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
            return;
        }
        assertEquals(Files.readAllLines(GOLDEN, StandardCharsets.UTF_8), lines);
    }

    private static String render(WikiIndex index, String prefix, String slug, int scale, int width, boolean open) throws Exception {
        WikiLayout l = new WikiLayout(index.document(slug), index);
        l.layout(width, scale);
        for (int guard = 0; open && guard < 10; guard++) {
            WikiLayout.TextOp hint = l.ops.stream().filter(o -> o instanceof WikiLayout.TextOp t && t.text().contains("(click")).map(o -> (WikiLayout.TextOp) o)
                    .findFirst().orElse(null);
            if (hint == null || !l.toggleAt(hint.x(), hint.y() + 2)) break;
        }
        int pad = 6;
        GuiScale.setPreferred(scale);
        ImageBackend b = new ImageBackend((width + 2 * pad) * scale, ((int) Math.ceil(l.height()) + 2 * pad) * scale, 0);
        b.fill(0, 0, b.width, b.height, Palette.NAVY);
        Draw.sprite(b, "page", 0, 0, width + 2 * pad, l.height() + 2 * pad);
        l.draw(b, pad, pad, 0, b.height, "wiki:mods/test-mod");
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        int[] px = b.image.getRGB(0, 0, b.image.getWidth(), b.image.getHeight(), null, 0, b.image.getWidth());
        byte[] bytes = new byte[px.length * 4];
        for (int i = 0; i < px.length; i++) {
            bytes[4 * i] = (byte) (px[i] >> 24);
            bytes[4 * i + 1] = (byte) (px[i] >> 16);
            bytes[4 * i + 2] = (byte) (px[i] >> 8);
            bytes[4 * i + 3] = (byte) px[i];
        }
        return prefix + slug + " s" + scale + " w" + width + (open ? " open " : " closed ") + b.image.getWidth() + "x" + b.image.getHeight() + " "
                + HexFormat.of().formatHex(md.digest(bytes)).substring(0, 16);
    }
}
