package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemStack.class, priority = 900)
public class ItemStackColorMixin {
	@Inject(method = "hasGlint", at = @At("HEAD"), cancellable = true)
	private void disableEnchantmentGlint(CallbackInfoReturnable<Boolean> cir) {
		if (RenderOptimizerClient.getConfig().disableEnchantmentGlint) {
			cir.setReturnValue(false);
		}
	}
}
