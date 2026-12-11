package dev.cosmic.mixin;

import dev.cosmic.module.Freecam;
import dev.cosmic.module.Freelook;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    // Freelook: swap the rotation the camera is given, so third-person offset still follows it.
    @ModifyArgs(method = "update", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"), require = 0)
    private void cosmic$freelook(Args args) {
        if (Freelook.active() && !Freecam.active()) { args.set(0, Freelook.yaw); args.set(1, Freelook.pitch); }
    }

    // Freecam: after vanilla finishes, overwrite position and rotation.
    @Inject(method = "update", at = @At("TAIL"), require = 0)
    private void cosmic$freecam(CallbackInfo ci) {
        if (Freecam.active()) { setPos(Freecam.x, Freecam.y, Freecam.z); setRotation(Freecam.yaw, Freecam.pitch); }
    }
}
