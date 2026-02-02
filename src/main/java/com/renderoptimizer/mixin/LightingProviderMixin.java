package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.world.chunk.light.LightingProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightingProvider.class)
public class LightingProviderMixin {
	
	private static int updateCounter = 0;
	
	@Inject(method = "doLightUpdates", at = @At("HEAD"), cancellable = true)
	private void throttleLightUpdates(CallbackInfoReturnable<Integer> cir) {
		if (!RenderOptimizerClient.getConfig().throttleLightingUpdates) return;
		
		// Throttle lighting updates - only process every other frame
		updateCounter++;
		if (updateCounter % 2 != 0) {
			cir.setReturnValue(0);
		}
	}
}
