package dev.cosmic.mixin;

import dev.cosmic.module.TotemTweaks;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class FloatingItemMixin {
    @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void cosmic$noTotemAnim(ItemStack stack, CallbackInfo ci) {
        if (TotemTweaks.hideAnimation()) ci.cancel();
    }
}
