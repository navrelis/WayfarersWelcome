package navrelis.wayfarerswelcome.early.mixin;

import navrelis.wayfarerswelcome.early.EarlyWindow;
import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Opens the early window once every preLaunch entrypoint has run. */
@Mixin(Main.class)
public class MainMixin {
    @Inject(method = "main", at = @At("HEAD"), remap = false)
    private static void wayfarerswelcome$openEarlyWindow(String[] args, CallbackInfo ci) {
        EarlyWindow.start();
    }
}
