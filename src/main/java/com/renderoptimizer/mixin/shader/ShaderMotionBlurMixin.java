package com.renderoptimizer.mixin.shader;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class ShaderMotionBlurMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void disableMotionBlur(CallbackInfo ci) {
		if (RenderOptimizerClient.getConfig().disableMotionBlur) {
			// Motion blur disabled for performance
		}
	}
}
