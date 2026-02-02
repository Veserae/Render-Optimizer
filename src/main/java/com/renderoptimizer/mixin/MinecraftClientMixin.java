package com.renderoptimizer.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Safety mixin to prevent crashes during early initialization.
 * Only prevents ticking when world exists but player doesn't to avoid ClientWorld crashes.
 */
@Mixin(value = MinecraftClient.class, priority = 1)
public class MinecraftClientMixin {
	
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void preventTickBeforePlayerReady(CallbackInfo ci) {
		MinecraftClient client = (MinecraftClient) (Object) this;
		
		// Cancel ticking when world exists but player doesn't yet
		// This prevents ClientWorld from trying to access null player during updates
		if (client.world != null && client.player == null) {
			ci.cancel();
		}
	}
}
