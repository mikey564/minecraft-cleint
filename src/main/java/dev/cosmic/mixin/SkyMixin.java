package dev.cosmic.mixin;

import dev.cosmic.module.CustomSky;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Two variants because the return type of getSkyColor differs between versions; the one that doesn't exist is skipped. */
@Mixin(ClientWorld.class)
public class SkyMixin {
    @Inject(method = "getSkyColor(Lnet/minecraft/util/math/Vec3d;F)I", at = @At("RETURN"), cancellable = true, require = 0)
    private void cosmic$skyInt(Vec3d pos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        if (CustomSky.active()) cir.setReturnValue(CustomSky.I.rgb());
    }

    @Inject(method = "getSkyColor(Lnet/minecraft/util/math/Vec3d;F)Lnet/minecraft/util/math/Vec3d;", at = @At("RETURN"), cancellable = true, require = 0)
    private void cosmic$skyVec(Vec3d pos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        if (CustomSky.active()) {
            int c = CustomSky.I.rgb();
            cir.setReturnValue(new Vec3d(((c >> 16) & 255) / 255.0, ((c >> 8) & 255) / 255.0, (c & 255) / 255.0));
        }
    }
}
