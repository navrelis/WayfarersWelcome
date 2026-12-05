package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AwtWindowTest {
    @TempDir
    Path dir;

    @Test
    void everyFrameSleeps() {
        assertEquals(33, AwtWindow.sleepMillis(0), "a fast frame waits the rest of 1/30 s");
        assertEquals(23, AwtWindow.sleepMillis(10_000_000L));
        assertEquals(5, AwtWindow.sleepMillis(32_000_000L));
        assertEquals(5, AwtWindow.sleepMillis(200_000_000L), "a slow frame still sleeps 5 ms");
    }

    @Test
    void keysAndButtonsInGlfwNumbering() {
        assertEquals(256, AwtWindow.glfwKey(KeyEvent.VK_ESCAPE, KeyEvent.KEY_LOCATION_STANDARD));
        assertEquals(257, AwtWindow.glfwKey(KeyEvent.VK_ENTER, KeyEvent.KEY_LOCATION_STANDARD));
        assertEquals(335, AwtWindow.glfwKey(KeyEvent.VK_ENTER, KeyEvent.KEY_LOCATION_NUMPAD));
        assertEquals(259, AwtWindow.glfwKey(KeyEvent.VK_BACK_SPACE, 0));
        assertEquals(264, AwtWindow.glfwKey(KeyEvent.VK_DOWN, 0));
        assertEquals(269, AwtWindow.glfwKey(KeyEvent.VK_END, 0));
        assertEquals(75, AwtWindow.glfwKey(KeyEvent.VK_K, 0));
        assertEquals(32, AwtWindow.glfwKey(KeyEvent.VK_SPACE, 0));
        assertEquals(-1, AwtWindow.glfwKey(KeyEvent.VK_F5, 0));
        assertEquals(0, AwtWindow.button(MouseEvent.BUTTON1));
        assertEquals(1, AwtWindow.button(MouseEvent.BUTTON3));
        assertEquals(2, AwtWindow.button(MouseEvent.BUTTON2));
        assertEquals(2 | 4, AwtWindow.mods(InputEvent.CTRL_DOWN_MASK | InputEvent.ALT_DOWN_MASK));
        assertEquals(1, AwtWindow.mods(InputEvent.SHIFT_DOWN_MASK));
    }

    @Test
    void titleFromWelcomeJsonWithoutGson() throws Exception {
        assertEquals("Nytheria", AwtWindow.title(dir));
        Files.writeString(dir.resolve("welcome.json"), "{\"variables\": {\"pack_name\": \"Moonfall\"}}");
        assertEquals("Moonfall", AwtWindow.title(dir));
        Files.writeString(dir.resolve("welcome.json"), "\uFEFF{\"window_title\": \"Moonfall Plus\", \"variables\": {\"pack_name\": \"Moonfall\"}}");
        assertEquals("Moonfall Plus", AwtWindow.title(dir));
        Files.writeString(dir.resolve("welcome.json"), "{broken");
        assertEquals("Nytheria", AwtWindow.title(dir));
    }

    /** The splash fills the frame with the background, draws the mark in the middle and a bar under it. */
    @Test
    void splashDrawsMarkAndBar() throws Exception {
        BufferedImage logo = ImageIO.read(AwtWindow.class.getResourceAsStream("/assets/wayfarerswelcome/textures/brand_mark.png"));
        BufferedImage wordmark = ImageIO.read(AwtWindow.class.getResourceAsStream("/assets/wayfarerswelcome/textures/wordmark.png"));
        for (int[] s : new int[][] {{854, 480}, {1280, 720}, {1920, 1080}, {640, 900}}) {
            BufferedImage img = new BufferedImage(s[0], s[1], BufferedImage.TYPE_INT_RGB);
            int h = AwtWindow.logoHeight(s[0], s[1]);
            AwtWindow.splash(img, AwtWindow.fit(logo, h), AwtWindow.fit(wordmark, (int) Math.round(h * AwtWindow.MARK_RATIO)), 0.8);
            int bg = AwtWindow.BACKGROUND & 0xFFFFFF;
            assertEquals(bg, img.getRGB(2, 2) & 0xFFFFFF, "background at the corner");
            int ink = 0;
            for (int y = 0; y < s[1]; y++) for (int x = 0; x < s[0]; x++) if ((img.getRGB(x, y) & 0xFFFFFF) != bg) ink++;
            assertTrue(ink > s[0] * s[1] / 200, "something is drawn at " + s[0] + "x" + s[1]);
            assertNotEquals(bg, img.getRGB(s[0] / 2, (int) (s[1] * 0.46)) & 0xFFFFFF, "the mark sits in the middle");
            String out = System.getenv("WAYFARERSWELCOME_SPLASH_RENDERS");
            if (out != null && !out.isBlank()) {
                Files.createDirectories(Path.of(out));
                ImageIO.write(img, "png", Path.of(out, "splash_" + s[0] + "x" + s[1] + ".png").toFile());
            }
        }
    }
}
