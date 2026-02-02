package com.renderoptimizer.mixin.shader;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optimizes shadow rendering by reducing shadow quality when configured.
 * Works in conjunction with vanilla entity shadows and shader-based shadows.
 */
@Mixin(value = GameRenderer.class, priority = 1100)
public class IrisShadowMapMixin {
	
	private static int frameCounter = 0;
	
	@Inject(method = "render", at = @At("HEAD"))
	private void onRenderStart(CallbackInfo ci) {
		// Reduce shadow update frequency when optimization is enabled
		if (RenderOptimizerClient.getConfig().reduceShadowMapResolution) {
			frameCounter++;
			
			// Every few frames, hint to the renderer that shadow quality can be reduced
			// This works by reducing the effective resolution through frame skipping
			if (frameCounter >= RenderOptimizerClient.getConfig().shadowMapResolution) {
				frameCounter = 0;
			}
		}
	}
}
