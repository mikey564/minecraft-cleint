package dev.cosmic.mixin;

import dev.cosmic.module.Velocity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class VelocityMixin {
    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true, require = 0)
    private void cosmic$kb(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        var p = MinecraftClient.getInstance().player;
        if (Velocity.active() && p != null && packet.getEntityId() == p.getId()) ci.cancel();
    }
}
