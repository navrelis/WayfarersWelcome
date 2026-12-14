package navrelis.wayfarerswelcome.boot.mc;

import navrelis.wayfarerswelcome.boot.BootSession;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.ui.LoadProgress;
import navrelis.wayfarerswelcome.ui.WelcomeView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Draws the boot guide in place of the first LoadingOverlay (the boot reload) and routes input to it.
 *
 * Flow: while the reload runs, render() is cancelled at HEAD and we draw. The frame the reload is done, vanilla render
 * runs once (onFinish builds the title screen exactly as vanilla, fadeOutStart is set) and we draw over it at RETURN.
 * We keep cancelling until the view wants to close; then vanilla render runs with fadeOutStart moved 2 s back, so it
 * draws the title screen and removes the overlay itself (Drippy's and FancyMenu's hooks in render run as usual).
 * Any exception switches us off and vanilla carries on.
 */
public final class BootOverlay {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    public static final int VANILLA = 0, DRAWN = 1, CLOSE = 2;

    private static Object owner;
    private static boolean claimed, failed, completed, finished;
    private static final McBackend BACKEND = new McBackend();
    private static long lastFrame;
    private static int heldButton = -1;
    private static double lastX, lastY;

    private BootOverlay() {}

    /** From the LoadingOverlay constructor: the first one, without fade-in, is the boot reload. */
    public static void onCreate(Object overlay, boolean fadeIn) {
        if (claimed) return;
        claimed = true;
        if (fadeIn) return;
        try {
            BootTiming.markWindowCreated();
            BootSession.view().setClipboard(url -> Minecraft.getInstance().keyboardHandler.setClipboard(url));
            owner = overlay;
        } catch (Throwable t) {
            fail(t);
        }
    }

    /** From the Window constructor: true until the first overlay is claimed (the boot guide always shows unless it failed). */
    public static boolean willShow() {
        return !claimed && !failed;
    }

    /**
     * True while the boot guide's overlay is on screen and not finished or failed (the music is silenced meanwhile). A
     * failed boot reload makes vanilla replace the overlay with a recovery LoadingOverlay; ours is never rendered again
     * then, so only the overlay on screen counts.
     */
    public static boolean showing() {
        return ours(Minecraft.getInstance().getOverlay());
    }

    private static boolean ours(Object overlay) {
        return overlay == owner && owner != null && !failed && !finished;
    }

    /** HEAD of LoadingOverlay.render. */
    public static int renderHead(Object overlay, GuiGraphics g, ReloadInstance reload) {
        if (!ours(overlay)) return VANILLA;
        try {
            WelcomeView view = BootSession.view();
            if (!completed) {
                if (reload.isDone()) return VANILLA; // vanilla completes this frame, renderTail draws over it
                view.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, reload.getActualProgress(), "Loading resources"));
                BootTiming.markFirstFrame();
            } else if (view.wantsToClose()) {
                finished = true;
                owner = null; // ours() is false from now on anyway; vanilla removes the overlay, which may now be collected
                Minecraft mc = Minecraft.getInstance();
                mc.tell(() -> PackSwitch.afterLoad(mc)); // next frame, when vanilla has removed this overlay
                return CLOSE;
            }
            draw(g, view);
            return DRAWN;
        } catch (Throwable t) {
            fail(t);
            return VANILLA;
        }
    }

    /** RETURN of LoadingOverlay.render; fadeOutStarted = vanilla has run onFinish. */
    public static void renderTail(Object overlay, GuiGraphics g, boolean fadeOutStarted) {
        if (!ours(overlay) || completed || !fadeOutStarted) return;
        try {
            completed = true;
            BootTiming.markLoaded();
            WelcomeView view = BootSession.view();
            view.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
            draw(g, view);
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static void draw(GuiGraphics g, WelcomeView view) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0 : (now - lastFrame) / 1e9f;
        lastFrame = now;
        double x = McBackend.fromWindow(mc.mouseHandler.xpos(), false), y = McBackend.fromWindow(mc.mouseHandler.ypos(), true);
        if (heldButton >= 0 && (x != lastX || y != lastY)) view.mouseDragged(x, y, heldButton, x - lastX, y - lastY);
        lastX = x;
        lastY = y;
        BACKEND.begin(g);
        try {
            view.render(BACKEND, (int) x, (int) y, dt);
        } finally {
            BACKEND.end();
        }
    }

    private static boolean inputActive() {
        return ours(Minecraft.getInstance().getOverlay());
    }

    /** MouseHandler.onPress; true = consumed. */
    public static boolean mouseButton(int button, int action) {
        if (!inputActive()) return false;
        try {
            Minecraft mc = Minecraft.getInstance();
            double x = McBackend.fromWindow(mc.mouseHandler.xpos(), false), y = McBackend.fromWindow(mc.mouseHandler.ypos(), true);
            if (action == 1) {
                heldButton = button;
                BootSession.view().mouseClicked(x, y, button);
            } else {
                heldButton = -1;
                BootSession.view().mouseReleased(x, y, button);
            }
        } catch (Throwable t) {
            fail(t);
        }
        return true;
    }

    /** MouseHandler.onScroll; true = consumed. */
    public static boolean scroll(double amount) {
        if (!inputActive()) return false;
        try {
            BootSession.view().mouseScrolled(lastX, lastY, amount);
        } catch (Throwable t) {
            fail(t);
        }
        return true;
    }

    /** KeyboardHandler.keyPress / charTyped; true = consumed. F2 (screenshot) and F11 (fullscreen) stay vanilla. */
    public static boolean key(int key, int action, int mods) {
        if (!inputActive() || key == 291 || key == 300) return false;
        try {
            if (action == 0) return true;
            if (Screen.isPaste(key)) BootSession.view().paste(Minecraft.getInstance().keyboardHandler.getClipboard());
            else BootSession.view().keyPressed(key, mods);
        } catch (Throwable t) {
            fail(t);
        }
        return true;
    }

    /** KeyboardHandler.charTyped (a code point; Ctrl+V gives none, see {@link #key}); true = consumed. */
    public static boolean charTyped(int codepoint) {
        if (!inputActive()) return false;
        try {
            BootSession.view().charTyped(codepoint);
        } catch (Throwable t) {
            fail(t);
        }
        return true;
    }

    private static void fail(Throwable t) {
        if (!failed) LOG.error("Wayfarers Welcome boot guide failed, falling back to the vanilla loading screen", t);
        failed = true;
        owner = null; // ours() is false from now on anyway
    }
}
