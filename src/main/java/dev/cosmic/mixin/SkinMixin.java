package dev.cosmic.mixin;

import dev.cosmic.module.CustomSkin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.util.AssetInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** MOST LIKELY FILE TO NEED A FIX: the skin classes were reworked in 1.21.9+. */
@Mixin(AbstractClientPlayerEntity.class)
public class SkinMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true, require = 0)
    private void cosmic$skin(CallbackInfoReturnable<SkinTextures> cir) {
        if (!CustomSkin.active() || (Object) this != MinecraftClient.getInstance().player) return;
        SkinTextures o = cir.getReturnValue();
        cir.setReturnValue(new SkinTextures(new AssetInfo.TextureAssetInfo(CustomSkin.TEX),
                o.cape(), o.elytra(),
CustomSkin.I.slim.on() ? PlayerSkinType.SLIM : PlayerSkinType.WIDE, o.secure()));    }
}
