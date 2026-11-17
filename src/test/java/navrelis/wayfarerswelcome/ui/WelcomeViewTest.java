package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import navrelis.wayfarerswelcome.render.RenderBackend;
import org.junit.jupiter.api.Test;

/** What the hosts deliver to a view: typed characters, and pasted text as the same characters. */
class WelcomeViewTest {
    private static final class Recorder implements WelcomeView {
        final List<Integer> typed = new ArrayList<>();
        final boolean consume;

        Recorder(boolean consume) {
            this.consume = consume;
        }

        @Override
        public boolean charTyped(int codepoint) {
            typed.add(codepoint);
            return consume;
        }

        @Override
        public void render(RenderBackend b, int mouseX, int mouseY, float deltaSeconds) {}

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            return false;
        }

        @Override
        public boolean mouseReleased(double x, double y, int button) {
            return false;
        }

        @Override
        public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
            return false;
        }

        @Override
        public boolean mouseScrolled(double x, double y, double amount) {
            return false;
        }

        @Override
        public boolean keyPressed(int glfwKey, int mods) {
            return false;
        }

        @Override
        public void setProgress(LoadProgress p) {}

        @Override
        public void setLinkOpener(Consumer<String> opener) {}

        @Override
        public boolean wantsToClose() {
            return false;
        }
    }

    @Test
    void pasteIsTypedCodePointByCodePoint() {
        Recorder view = new Recorder(true);
        assertTrue(view.paste("aé😀"));
        assertEquals(List.of((int) 'a', 0xE9, 0x1F600), view.typed);
    }

    @Test
    void pasteIsNotConsumedWhenNobodyTakesTheChars() {
        Recorder view = new Recorder(false);
        assertFalse(view.paste("ab"));
        assertEquals(2, view.typed.size());
    }

}
