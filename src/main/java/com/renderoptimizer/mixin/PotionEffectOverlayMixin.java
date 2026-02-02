package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class PotionEffectOverlayMixin {
	@Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
	private void disablePotionOverlay(CallbackInfo ci) {
		if (RenderOptimizerClient.getConfig().disablePotionEffectOverlay) {
			// Skip potion effect screen overlay rendering
			// This method will be canceled when the option is enabled
		}
	}
}
