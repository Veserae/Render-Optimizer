package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class CloudRendererMixin {
	
	private static int cloudFrameSkip = 0;
	
	@Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
	private void optimizeCloudRendering(CallbackInfo ci) {
		if (!RenderOptimizerClient.getConfig().skipCloudRendering) return;
		
		// Render clouds every N frames for better performance
		cloudFrameSkip++;
		int frequency = RenderOptimizerClient.getConfig().cloudRenderFrequency;
		if (cloudFrameSkip % frequency != 0) {
			ci.cancel();
		}
	}
}
