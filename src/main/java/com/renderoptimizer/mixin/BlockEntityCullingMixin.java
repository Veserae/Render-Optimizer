package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class BlockEntityCullingMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void cullingBlockEntities(CallbackInfo ci) {
		// Prevent rendering if camera isn't initialized
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.gameRenderer == null || client.gameRenderer.getCamera() == null) {
			ci.cancel();
			return;
		}
		if (client.gameRenderer.getCamera().getFocusedEntity() == null) {
			ci.cancel();
			return;
		}
		
		if (RenderOptimizerClient.getConfig().enableBlockEntityCulling) {
			// Block entity culling is handled by the render dispatcher
		}
	}
}
