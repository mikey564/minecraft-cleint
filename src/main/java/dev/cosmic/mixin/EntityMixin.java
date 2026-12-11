package dev.cosmic.mixin;

import dev.cosmic.module.Freecam;
import dev.cosmic.module.Freelook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true, require = 0)
    private void cosmic$look(double dx, double dy, CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player) return;
        if (Freecam.active()) { Freecam.look(dx, dy); ci.cancel(); }
        else if (Freelook.active()) { Freelook.look(dx, dy); ci.cancel(); }
    }
}
