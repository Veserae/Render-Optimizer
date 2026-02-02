package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
	
	@Inject(method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V", at = @At("HEAD"), cancellable = true)
	private void onUpdateRenderState(ItemEntity entity, ItemEntityRenderState state, float tickDelta, CallbackInfo ci) {
		if (!RenderOptimizerClient.getConfig().enableEntityDistanceCulling) return;
		
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) return;
		
		double distance = entity.squaredDistanceTo(client.player);
		int renderDistance = RenderOptimizerClient.getConfig().itemEntityRenderDistance;
		
		// Cull items beyond render distance by skipping render state update
		if (distance > renderDistance * renderDistance) {
			ci.cancel();
			return;
		}
		
		// Reduce item entity bobbing animation for performance
		if (RenderOptimizerClient.getConfig().skipItemEntityAnimations && distance > (renderDistance * 0.5) * (renderDistance * 0.5)) {
			// Far items skip animation frames
			if (client.world.getTime() % 2 != 0) {
				ci.cancel();
			}
		}
	}
}
