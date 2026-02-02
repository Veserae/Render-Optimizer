package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class SkyRenderMixin {
	
	private static int skyFrameCounter = 0;
	
	@Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
	private void optimizeSkyRendering(CallbackInfo ci) {
		if (!RenderOptimizerClient.getConfig().skipSkyRendering) return;
		
		// Render sky every N frames for massive performance boost
		skyFrameCounter++;
		int frequency = RenderOptimizerClient.getConfig().skyRenderFrequency;
		if (skyFrameCounter % frequency != 0) {
			ci.cancel();
		}
	}
}
