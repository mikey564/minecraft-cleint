package dev.cosmic.mixin;

import dev.cosmic.module.TotemTweaks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class EntityStatusMixin {
    @Inject(method = "onEntityStatus", at = @At("HEAD"), require = 0)
    private void cosmic$status(EntityStatusS2CPacket packet, CallbackInfo ci) {
        if (packet.getStatus() == 35 && MinecraftClient.getInstance().world != null)
            TotemTweaks.onPop(packet.getEntity(MinecraftClient.getInstance().world));
    }
}
