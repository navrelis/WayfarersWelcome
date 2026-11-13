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

    void setProgress(LoadProgress p);

    /** Only http/https urls are passed. */
    void setLinkOpener(java.util.function.Consumer<String> opener);

    /** True after loading is done and Continue was pressed (or auto-continue). */
    boolean wantsToClose();
}
