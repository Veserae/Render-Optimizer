package com.renderoptimizer.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GameRenderer.class, priority = 900)
public class GameRendererMixin {
	
	@Shadow
	private MinecraftClient client;
	
	/**
	 * Prevent rendering when in a world but camera's focused entity is null
	 * Only blocks during world initialization, not at main menu
	 */
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void preventRenderWithNullCamera(CallbackInfo ci) {
		// Only protect during world initialization when player hasn't spawned yet
		if (this.client != null && this.client.world != null && this.client.player == null) {
			// World exists but player hasn't spawned - prevent rendering
			ci.cancel();
		}
	}
}
