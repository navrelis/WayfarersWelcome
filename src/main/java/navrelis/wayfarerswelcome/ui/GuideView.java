package navrelis.wayfarerswelcome.ui;

import java.util.function.Consumer;
import navrelis.wayfarerswelcome.render.RenderBackend;

/** The guide. Placeholder until the full UI lands. */
public final class GuideView implements WelcomeView {
    private LoadProgress progress = new LoadProgress(LoadProgress.Stage.EARLY, -1, "");
    private boolean close;

    public static GuideView boot() {
        return new GuideView();
    }

    @Override
    public void render(RenderBackend b, int mouseX, int mouseY, float deltaSeconds) {
        b.fill(0, 0, b.guiWidth(), b.guiHeight(), 0xFF1B2340);
        float f = progress.stage() == LoadProgress.Stage.DONE ? 1 : Math.max(0, progress.fraction());
        b.fill(20, b.guiHeight() - 20, (b.guiWidth() - 40) * f, 6, 0xFFC9A24A);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (progress.stage() == LoadProgress.Stage.DONE) close = true;
        return true;
    }
    @Override public boolean mouseReleased(double x, double y, int button) { return false; }
    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) { return false; }
    @Override public boolean mouseScrolled(double x, double y, double amount) { return false; }
    @Override public boolean keyPressed(int glfwKey, int mods) { return false; }
    @Override public void setProgress(LoadProgress p) { progress = p; }
    @Override public void setLinkOpener(Consumer<String> opener) {}
    @Override public boolean wantsToClose() { return close; }
}
