package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WeatherRendererMixin {
	@Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true)
	private void disableWeatherEffects(CallbackInfo ci) {
		if (RenderOptimizerClient.getConfig().disableWeatherEffects) {
			ci.cancel();
		}
	}
}
