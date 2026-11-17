package navrelis.wayfarerswelcome.mixin;

import navrelis.wayfarerswelcome.boot.mc.BootOverlay;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keys go to the boot guide while it is on screen, not to the screen behind the overlay. */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void wayfarerswelcome$keyPress(long window, int key, int scancode, int action, int mods, CallbackInfo ci) {
        if (window == Minecraft.getInstance().getWindow().getWindow() && BootOverlay.key(key, action, mods)) ci.cancel();
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void wayfarerswelcome$charTyped(long window, int codePoint, int mods, CallbackInfo ci) {
        if (window == Minecraft.getInstance().getWindow().getWindow() && BootOverlay.charTyped(codePoint)) ci.cancel();
    }
}
