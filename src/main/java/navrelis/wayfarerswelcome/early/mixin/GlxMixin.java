package navrelis.wayfarerswelcome.early.mixin;

import com.mojang.blaze3d.platform.GLX;
import java.util.function.LongSupplier;
import navrelis.wayfarerswelcome.early.EarlyWindow;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Minecraft's first GLFW call (glfwInit, right before its window is created): close the early window first. */
@Mixin(GLX.class)
public class GlxMixin {
    @Inject(method = "_initGlfw", at = @At("HEAD"))
    private static void wayfarerswelcome$handOff(CallbackInfoReturnable<LongSupplier> cir) {
        try {
            EarlyWindow.handoff();
        } catch (Throwable t) {
            LoggerFactory.getLogger("wayfarerswelcome").warn("Early window hand-over failed", t);
        }
    }
}
