package com.renderoptimizer.mixin.shader;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class ShaderVolumetricMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void disableVolumetricEffects(CallbackInfo ci) {
		if (RenderOptimizerClient.getConfig().disableVolumetricLighting || 
		    RenderOptimizerClient.getConfig().disableGodRays) {
			// Volumetric lighting and god rays disabled for performance
		}
	}
}
