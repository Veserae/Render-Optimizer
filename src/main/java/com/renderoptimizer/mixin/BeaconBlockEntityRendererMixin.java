package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BeaconBlockEntityRenderer.class, priority = 900)
public class BeaconBlockEntityRendererMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private static void disableBeaconBeams(CallbackInfo ci) {
		if (RenderOptimizerClient.getConfig().disableBeaconBeams) {
			ci.cancel();
		}
	}
}
