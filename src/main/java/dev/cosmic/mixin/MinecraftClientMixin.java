package dev.cosmic.mixin;

import dev.cosmic.module.Freecam;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** While Freecam mining is on, the module does the mining; stop vanilla attacking whatever the frozen body faces. */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doAttack()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void cosmic$attack(CallbackInfoReturnable<Boolean> cir) { if (Freecam.blocksVanillaAttack()) cir.setReturnValue(false); }

    @Inject(method = "handleBlockBreaking(Z)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void cosmic$breaking(boolean b, CallbackInfo ci) { if (Freecam.blocksVanillaAttack()) ci.cancel(); }
}
