package navrelis.wayfarerswelcome.early;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import navrelis.wayfarerswelcome.boot.BootSession;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.ui.GuiScale;
import navrelis.wayfarerswelcome.ui.LoadProgress;
import navrelis.wayfarerswelcome.ui.WelcomeView;

/**
 * The guide in the AWT early window ({@link AwtWindow}), drawn with {@link SoftBackend}: the same view, input and
 * progress as the OpenGL window's loop. Only loaded once our preLaunch has run (the guide's classes use Gson). Used by the
 * window's render thread only.
 */
final class AwtGuide {
    private final WelcomeView view;
    private final SoftBackend soft = new SoftBackend();
    private double cursorX = -1, cursorY = -1;
    private int heldButton = -1;

    private AwtGuide(WelcomeView view) {
        this.view = view;
    }

    static AwtGuide create() {
        WelcomeView view = BootSession.view();
        view.setClipboard(AwtGuide::copy);
        return new AwtGuide(view);
    }

    private static void copy(String text) {
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        } catch (Exception ignored) {
            // the clipboard is busy or unavailable: nothing copied, like a failed copy in the game
        }
    }

    /** One input event from the window, in device pixels. */
    void input(AwtWindow.Event e) {
        float scale = soft.guiScale() > 0 ? soft.guiScale() : 1;
        switch (e.kind()) {
            case MOVE -> {
                double dx = (e.a() - cursorX) / scale, dy = (e.b() - cursorY) / scale;
                cursorX = e.a();
                cursorY = e.b();
                if (heldButton >= 0) view.mouseDragged(cursorX / scale, cursorY / scale, heldButton, dx, dy);
            }
            case PRESS -> {
                heldButton = (int) e.a();
                view.mouseClicked(cursorX / scale, cursorY / scale, heldButton);
            }
            case RELEASE -> {
                int b = (int) e.a();
                if (heldButton == b) heldButton = -1;
                view.mouseReleased(cursorX / scale, cursorY / scale, b);
            }
            case SCROLL -> view.mouseScrolled(cursorX / scale, cursorY / scale, e.a());
            case KEY -> view.keyPressed((int) e.a(), (int) e.b());
            case CHAR -> view.charTyped((int) e.a());
            case PASTE -> view.paste(e.text());
        }
    }

    /** Draws one frame into the image (TYPE_INT_RGB, device pixels). */
    void render(BufferedImage image, float contentScale, float delta) {
        int w = image.getWidth(), h = image.getHeight();
        GuiScale.setContentScale(contentScale);
        view.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, BootTiming.estimateEarlyFraction(), "Starting mods..."));
        soft.begin(w, h);
        float scale = soft.guiScale();
        view.render(soft, (int) (cursorX / scale), (int) (cursorY / scale), delta);
        int[] out = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        System.arraycopy(soft.pixels(), 0, out, 0, w * h);
    }
}
