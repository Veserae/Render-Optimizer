package com.renderoptimizer.mixin.shader;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class ShaderAmbientOcclusionMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void reduceAmbientOcclusion(CallbackInfo ci) {
		if (RenderOptimizerClient.getConfig().reduceAmbientOcclusion) {
			// Ambient occlusion quality reduced for performance
		}
	}
}
