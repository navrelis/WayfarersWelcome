package navrelis.wayfarerswelcome.mixin;

import navrelis.wayfarerswelcome.boot.mc.PackSwitch;
import net.minecraft.client.Options;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft.&lt;init&gt; builds the selected packs from options.txt here, once: a pick made before goes into the list first. */
@Mixin(Options.class)
public abstract class OptionsMixin {
    @Inject(method = "loadSelectedResourcePacks", at = @At("HEAD"))
    private void wayfarerswelcome$pickedPack(PackRepository repository, CallbackInfo ci) {
        PackSwitch.atStartup((Options) (Object) this, repository);
    }
}
