package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** The early window's title bar and taskbar icon is the Nytheria N in the gold frame, not the mod icon. */
class EarlyWindowIconTest {
    private static final List<String> MOD_ICON = List.of("icon_16.png", "icon_32.png", "icon_48.png", "icon.png");

    @Test
    void theEarlyWindowUsesTheWindowIcons() {
        assertArrayEquals(new String[] {"textures/window_icon_16.png", "textures/window_icon_32.png", "textures/window_icon_48.png",
                "textures/window_icon_128.png"}, EarlyWindow.ICONS);
    }

    @Test
    void everyWindowIconIsThereSquareAtItsSizeAndNotTheModIcon() throws Exception {
        List<byte[]> icons = EarlyWindow.iconFiles(EarlyWindow.ICONS);
        assertEquals(EarlyWindow.ICONS.length, icons.size(), "every file is in the resources");
        List<byte[]> mod = EarlyWindow.iconFiles(MOD_ICON.toArray(String[]::new));
        assertEquals(MOD_ICON.size(), mod.size(), "the mod icon is still there");
        int[] sizes = {16, 32, 48, 128};
        for (int i = 0; i < sizes.length; i++) {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(icons.get(i)));
            assertEquals(sizes[i], img.getWidth(), EarlyWindow.ICONS[i]);
            assertEquals(sizes[i], img.getHeight(), EarlyWindow.ICONS[i] + " is square");
            for (byte[] m : mod) assertFalse(Arrays.equals(icons.get(i), m), EarlyWindow.ICONS[i] + " is not a mod icon file");
        }
    }

    @Test
    void aMissingFileIsSkippedNotAnError() throws Exception {
        List<byte[]> files = EarlyWindow.iconFiles("textures/no_such_icon.png", "textures/window_icon_16.png");
        assertEquals(1, files.size(), "the boot carries on with the files that are there");
        assertTrue(EarlyWindow.iconFiles("textures/no_such_icon.png").isEmpty());
    }
}
