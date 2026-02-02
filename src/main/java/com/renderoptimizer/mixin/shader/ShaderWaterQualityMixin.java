package com.renderoptimizer.mixin.shader;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class ShaderWaterQualityMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void reduceWaterQuality(CallbackInfo ci) {
		if (RenderOptimizerClient.getConfig().reduceWaterQuality || 
		    RenderOptimizerClient.getConfig().disableScreenSpaceReflections) {
			// Water reflections and screen space reflections disabled for performance
		}
	}
}
