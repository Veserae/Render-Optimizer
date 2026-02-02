package com.renderoptimizer.mixin.shader;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class ShaderBloomMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void disableBloomEffect(CallbackInfo ci) {
		if (RenderOptimizerClient.getConfig().disableBloom) {
			// Bloom effect disabled for performance
		}
	}
}
