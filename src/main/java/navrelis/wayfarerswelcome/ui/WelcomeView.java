package navrelis.wayfarerswelcome.ui;

import navrelis.wayfarerswelcome.render.RenderBackend;

/** The guide as seen by a host window (early GLFW window, boot overlay, in-game screen). Coordinates are GUI pixels. */
public interface WelcomeView {
    void render(RenderBackend b, int mouseX, int mouseY, float deltaSeconds);

    boolean mouseClicked(double x, double y, int button);

    boolean mouseReleased(double x, double y, int button);

    boolean mouseDragged(double x, double y, int button, double dx, double dy);

    boolean mouseScrolled(double x, double y, double amount);

    boolean keyPressed(int glfwKey, int mods);

    /** A typed character (Unicode code point), after key mapping and shift; true = consumed. */
    boolean charTyped(int codepoint);

    /** Clipboard text (Ctrl+V in the host): typed as characters; true = consumed. */
    default boolean paste(String text) {
        boolean handled = false;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            handled |= charTyped(cp);
        }
        return handled;
    }

    void setProgress(LoadProgress p);

    /** Only http/https urls are passed. */
    void setLinkOpener(java.util.function.Consumer<String> opener);

    /** True after loading is done and Continue was pressed (or auto-continue). */
    boolean wantsToClose();
}
