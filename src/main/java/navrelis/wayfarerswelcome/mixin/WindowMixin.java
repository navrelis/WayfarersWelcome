package navrelis.wayfarerswelcome.mixin;

import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.platform.ScreenManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.WindowEventHandler;
import navrelis.wayfarerswelcome.boot.mc.BootOverlay;
import navrelis.wayfarerswelcome.ui.Palette;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11C;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Between the window's creation and the boot overlay's first frame the render thread runs mod client initializers
 * (about 8 s in the pack) and the new window would stay white. Paint it navy once, right after it is created.
 */
@Mixin(Window.class)
public abstract class WindowMixin {
    @Shadow
    @Final
    private long window;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void wayfarerswelcome$paintNavy(WindowEventHandler eventHandler, ScreenManager screenManager, DisplayData displayData, String preferredFullscreenVideoMode, String title, CallbackInfo ci) {
        if (!BootOverlay.willShow()) return;
        try {
            float[] navy = Palette.rgb(Palette.NAVY);
            float[] previous = new float[4];
            GL11C.glGetFloatv(GL11C.GL_COLOR_CLEAR_VALUE, previous);
            GL11C.glClearColor(navy[0], navy[1], navy[2], 1f);
            GL11C.glClear(GL11C.GL_COLOR_BUFFER_BIT);
            GL11C.glClearColor(previous[0], previous[1], previous[2], previous[3]);
            GLFW.glfwSwapBuffers(window);
        } catch (Throwable t) {
            LoggerFactory.getLogger("wayfarerswelcome").warn("Could not paint the game window navy", t);
        }
    }
}
