package navrelis.wayfarerswelcome.mixin;

import navrelis.wayfarerswelcome.boot.mc.BootOverlay;
import navrelis.wayfarerswelcome.ingame.WelcomeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No music while the guide (boot overlay or in-game screen) is up: stop what plays and start nothing. */
@Mixin(MusicManager.class)
public abstract class MusicManagerMixin {
    @Shadow
    public abstract void stopPlaying();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void wayfarerswelcome$tick(CallbackInfo ci) {
        if (guideShowing()) {
            stopPlaying();
            ci.cancel();
        }
    }

    /** Also called directly (for example by credits or other mods), not only from tick. */
    @Inject(method = "startPlaying", at = @At("HEAD"), cancellable = true)
    private void wayfarerswelcome$startPlaying(Music music, CallbackInfo ci) {
        if (guideShowing()) ci.cancel();
    }

    private static boolean guideShowing() {
        return BootOverlay.showing() || Minecraft.getInstance().screen instanceof WelcomeScreen;
    }
}
