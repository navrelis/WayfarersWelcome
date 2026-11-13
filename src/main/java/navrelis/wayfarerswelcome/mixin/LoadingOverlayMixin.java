package navrelis.wayfarerswelcome.mixin;

import java.util.Optional;
import java.util.function.Consumer;
import navrelis.wayfarerswelcome.boot.mc.BootOverlay;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The boot guide replaces the first LoadingOverlay; see BootOverlay for the flow. */
@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
    @Shadow
    @Final
    private ReloadInstance reload;

    @Shadow
    private long fadeOutStart;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void wayfarerswelcome$init(Minecraft minecraft, ReloadInstance reload, Consumer<Optional<Throwable>> onFinish, boolean fadeIn, CallbackInfo ci) {
        BootOverlay.onCreate(this, fadeIn);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void wayfarerswelcome$renderHead(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        int result = BootOverlay.renderHead(this, graphics, reload);
        if (result == BootOverlay.DRAWN) {
            ci.cancel();
        } else if (result == BootOverlay.CLOSE) {
            fadeOutStart = Math.min(fadeOutStart, Util.getMillis() - 2000L);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void wayfarerswelcome$renderTail(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        BootOverlay.renderTail(this, graphics, fadeOutStart != -1L);
    }
}
