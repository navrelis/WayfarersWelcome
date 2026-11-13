package navrelis.wayfarerswelcome.ingame;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Method;
import java.util.List;

/** Ways to reopen the guide: title and pause screen button, an unbound key, and /wayfarer. */
public final class EntryPoints {
    /** The id FancyMenu uses to find this button in its layouts. */
    public static final String FANCYMENU_ID = "wayfarerswelcome_guide_button";

    private static final int BUTTON_W = 200;
    private static final int PAUSE_BUTTON_W = 204;
    private static final int BUTTON_H = 20;

    private static KeyMapping openKey;
    private static boolean commandPending;

    private EntryPoints() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
                addButton(screen, width, height);
            }
        });

        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.wayfarerswelcome.open",
                InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), "key.category.wayfarerswelcome"));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("wayfarer").executes(ctx -> {
                    commandPending = true; // opened on the next tick, after the chat screen has closed
                    return 1;
                })));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean open = commandPending;
            commandPending = false;
            while (openKey.consumeClick()) {
                open |= client.screen == null;
            }
            if (open) {
                WelcomeScreen.open();
            }
        });
    }

    private static void addButton(net.minecraft.client.gui.screens.Screen screen, int width, int height) {
        List<AbstractWidget> buttons = Screens.getButtons(screen);
        if (buttons.isEmpty()) {
            return; // e.g. the pause screen without its menu (F3 + Esc)
        }
        int bottom = 0;
        for (AbstractWidget b : buttons) {
            if (b.visible) {
                bottom = Math.max(bottom, b.getY() + b.getHeight());
            }
        }
        int y = Math.min(bottom + 4, height - BUTTON_H - 12);
        int w = screen instanceof PauseScreen ? PAUSE_BUTTON_W : BUTTON_W; // same width as the vanilla full-width button
        Button button = Button.builder(Component.translatable("wayfarerswelcome.button.guide"), b -> WelcomeScreen.open())
                .bounds(width / 2 - w / 2, y, w, BUTTON_H).build();
        setFancyMenuId(button);
        buttons.add(button);
    }

    /**
     * FancyMenu mixes UniqueWidget into every AbstractWidget; widgets with a set identifier are matched by it in
     * layouts (move, hide). Reflection keeps FancyMenu optional: without it the method does not exist.
     */
    private static void setFancyMenuId(AbstractWidget widget) {
        try {
            Method m = widget.getClass().getMethod("setWidgetIdentifierFancyMenu", String.class);
            m.invoke(widget, FANCYMENU_ID);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // FancyMenu not installed
        }
    }
}
