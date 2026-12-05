package navrelis.wayfarerswelcome.ingame;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.lang.reflect.Method;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.render.Downscale;
import navrelis.wayfarerswelcome.render.ImageSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;

/** Ways to reopen the guide: title and pause screen button, an unbound key, and /wayfarer. */
public final class EntryPoints {
    /** The id FancyMenu uses to find this button in its layouts. */
    public static final String FANCYMENU_ID = "wayfarerswelcome_guide_button";

    private static final int BUTTON_W = ButtonPlacement.TEXT_W;
    private static final int BUTTON_H = ButtonPlacement.H;

    static final String PACK_ICON = "branding/guide_icon.png";
    /** CSS px the pack's icon is shrunk to at most (area filter), like the jar's 48 px guide_icon. */
    private static final int PACK_ICON_PX = 48;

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

    /**
     * The icon button's picture: null for the Wayfarer's head (the jar's guide_icon, the Wayfarer mascot); otherwise the
     * pack's branding/guide_icon.png if valid, else its header logo (a {@code RenderBackend.texture} path).
     */
    static String iconPath(Branding br) {
        if (br.mascot() == Branding.Mascot.WAYFARER) return null;
        return br.dir() != null && Branding.image(br.dir(), PACK_ICON) != null ? Branding.CONFIG_PREFIX + PACK_ICON : br.logo();
    }

    private static void addButton(net.minecraft.client.gui.screens.Screen screen, int width, int height) {
        List<AbstractWidget> buttons = Screens.getButtons(screen);
        if (buttons.isEmpty()) {
            return; // e.g. the pause screen without its menu (F3 + Esc)
        }
        GuideButton button = new GuideButton();
        setFancyMenuId(button);
        button.place(screen);
        buttons.add(button);
    }

    /**
     * The guide button: a text button, or a square icon button when the spot under the menu holds a row of small icon
     * buttons (a pack's Discord, wiki, bug icons). FancyMenu adds its custom buttons after this screen's init, so the
     * spot is worked out again every frame until something else (a FancyMenu layout) moves the button.
     */
    private static final class GuideButton extends Button {
        private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath("wayfarerswelcome", "textures/guide_icon.png");
        private static final ResourceLocation FRAME = ResourceLocation.fromNamespaceAndPath("wayfarerswelcome", "textures/gui/icon_button.png");
        private static final ResourceLocation FRAME_HOVER = ResourceLocation.fromNamespaceAndPath("wayfarerswelcome", "textures/gui/icon_button_hover.png");
        private static final int ICON_TEX = 48;
        private static final ResourceLocation PACK_ICON_ID = ResourceLocation.fromNamespaceAndPath("wayfarerswelcome", "pack_guide_icon");
        /** The icon in use and its texture size; loaded on first draw (the pack's icon or logo, else the jar's). */
        private static ResourceLocation picture;
        private static int iconW, iconH;
        private static final int FRAME_TEX = 60;

        private boolean icon;
        private boolean placed;
        private boolean moved; // by someone else: leave it where it is
        private int placedX, placedY, placedW;

        GuideButton() {
            super(0, 0, BUTTON_W, BUTTON_H, Component.translatable("wayfarerswelcome.button.guide"), b -> WelcomeScreen.open(), DEFAULT_NARRATION);
        }

        void place(net.minecraft.client.gui.screens.Screen screen) {
            if (moved) return;
            if (placed && (getX() != placedX || getY() != placedY || getWidth() != placedW)) {
                moved = true;
                return;
            }
            List<ButtonPlacement.Box> others = new ArrayList<>();
            for (GuiEventListener c : screen.children()) {
                if (c instanceof AbstractWidget w && w != this && w.visible) {
                    others.add(new ButtonPlacement.Box(w.getX(), w.getY(), w.getWidth(), w.getHeight()));
                }
            }
            ButtonPlacement.Result r = ButtonPlacement.place(others, screen.width, screen.height);
            icon = r.icon();
            setTooltip(icon ? Tooltip.create(getMessage()) : null);
            placedX = r.box().x();
            placedY = r.box().y();
            placedW = r.box().w();
            setPosition(placedX, placedY);
            setWidth(placedW);
            placed = true;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            net.minecraft.client.gui.screens.Screen screen = Minecraft.getInstance().screen;
            if (screen != null) place(screen);
            if (!icon) {
                super.renderWidget(g, mouseX, mouseY, partialTick);
                return;
            }
            // The pack's square icon-button frame (60x60 texture) and our 16x16-art icon (48x48 texture) at +2,+2.
            int w = getWidth(), h = getHeight();
            g.setColor(1.0F, 1.0F, 1.0F, alpha);
            RenderSystem.enableBlend();
            g.blit(isHoveredOrFocused() ? FRAME_HOVER : FRAME, getX(), getY(), w, h, 0, 0, FRAME_TEX, FRAME_TEX, FRAME_TEX, FRAME_TEX);
            if (picture == null) loadIcon();
            g.blit(picture, getX() + 2, getY() + 2, w - 4, h - 4, 0, 0, iconW, iconH, iconW, iconH);
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }

        /** The pack's picture (see {@link #iconPath}) shrunk to at most 48 px as a smooth texture, or the jar's Wayfarer head. */
        private static void loadIcon() {
            picture = ICON;
            iconW = iconH = ICON_TEX;
            String path = iconPath(Branding.get());
            if (path == null) return;
            try (InputStream in = ImageSource.open(path)) {
                BufferedImage img = in == null ? null : ImageIO.read(in);
                if (img == null) return;
                int w = img.getWidth(), h = img.getHeight();
                int[] argb = img.getRGB(0, 0, w, h, null, 0, w);
                if (w > PACK_ICON_PX || h > PACK_ICON_PX) { // square frame: the longer side becomes 48
                    int tw = Math.max(1, Math.round(PACK_ICON_PX * w / (float) Math.max(w, h))), th = Math.max(1, Math.round(PACK_ICON_PX * h / (float) Math.max(w, h)));
                    argb = Downscale.area(argb, w, h, tw, th);
                    w = tw;
                    h = th;
                }
                NativeImage n = new NativeImage(w, h, false);
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int c = argb[y * w + x]; // ARGB to NativeImage's ABGR
                        n.setPixelRGBA(x, y, c & 0xFF00FF00 | (c & 0xFF) << 16 | (c >> 16) & 0xFF);
                    }
                }
                DynamicTexture texture = new DynamicTexture(n);
                texture.setFilter(true, false);
                Minecraft.getInstance().getTextureManager().register(PACK_ICON_ID, texture);
                picture = PACK_ICON_ID;
                iconW = w;
                iconH = h;
            } catch (Exception e) {
                LoggerFactory.getLogger("wayfarerswelcome").warn("Could not load the guide icon {}, using the Wayfarer's: {}", path, e.toString());
            }
        }

        @Override
        public void renderString(GuiGraphics g, Font font, int color) {
            if (!icon) super.renderString(g, font, color);
        }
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
