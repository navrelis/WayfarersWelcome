package navrelis.wayfarerswelcome.ingame;

import navrelis.wayfarerswelcome.boot.mc.McBackend;
import navrelis.wayfarerswelcome.boot.mc.PackSwitch;
import navrelis.wayfarerswelcome.ui.GuideView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The guide in game, like a wiki. Pages are read again each time it opens. */
public final class WelcomeScreen extends Screen {
    private final Screen parent;
    private final GuideView view = GuideView.inGame();
    private final McBackend backend = new McBackend();
    private long lastFrame;

    private WelcomeScreen(Screen parent) {
        super(Component.literal("Wayfarer's Guide"));
        this.parent = parent;
        view.setClipboard(url -> Minecraft.getInstance().keyboardHandler.setClipboard(url));
        Minecraft mc = Minecraft.getInstance();
        view.setPackApply(() -> mc.tell(() -> PackSwitch.afterLoad(mc)));
    }

    /** Opens the guide over the current screen; closing returns to it. */
    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new WelcomeScreen(mc.screen));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0 : (now - lastFrame) / 1e9f;
        lastFrame = now;
        backend.begin(graphics);
        try {
            view.render(backend, (int) backend.fromMinecraftGui(mouseX), (int) backend.fromMinecraftGui(mouseY), dt);
        } finally {
            backend.end();
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // the guide draws its own full-screen background
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return closeIfDone(view.mouseClicked(backend.fromMinecraftGui(x), backend.fromMinecraftGui(y), button));
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return view.mouseReleased(backend.fromMinecraftGui(x), backend.fromMinecraftGui(y), button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return view.mouseDragged(backend.fromMinecraftGui(x), backend.fromMinecraftGui(y), button, backend.fromMinecraftGui(dx), backend.fromMinecraftGui(dy));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return view.mouseScrolled(backend.fromMinecraftGui(x), backend.fromMinecraftGui(y), scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scancode, int mods) {
        if (isPaste(key)) return view.paste(minecraft.keyboardHandler.getClipboard()) || super.keyPressed(key, scancode, mods);
        return closeIfDone(view.keyPressed(key, mods)) || super.keyPressed(key, scancode, mods);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return view.charTyped(codePoint) || super.charTyped(codePoint, modifiers);
    }

    private boolean closeIfDone(boolean handled) {
        if (view.wantsToClose()) onClose();
        return handled;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
