package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class EntityAnimationMixin {
	
	@Unique
	private static final ThreadLocal<LivingEntity> renderoptimizer$entity = new ThreadLocal<>();
	
	// Capture the entity during updateRenderState
	@Inject(method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V", at = @At("HEAD"))
	private void captureEntity(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
		renderoptimizer$entity.set(entity);
	}
	
	// Clear after rendering
	@Inject(method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V", at = @At("RETURN"))
	private void clearEntity(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
		renderoptimizer$entity.remove();
	}
	
	// Modify the tickDelta in the render state for distant entities
	@ModifyVariable(
		method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
		at = @At("HEAD"),
		argsOnly = true,
		ordinal = 0
	)
	private float reduceAnimationSmoothing(float tickDelta) {
		if (!RenderOptimizerClient.getConfig().reduceEntityAnimations) return tickDelta;
		
		LivingEntity entity = renderoptimizer$entity.get();
		if (entity == null) return tickDelta;
		
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.player == null || client.world == null) return tickDelta;
		
		double distance = entity.squaredDistanceTo(client.player);
		int renderDistance = RenderOptimizerClient.getConfig().entityRenderDistance;
		
		// Reduce animation smoothness for distant entities
		if (distance > (renderDistance * 0.6) * (renderDistance * 0.6)) {
			// Snap to full ticks instead of interpolating
			return Math.round(tickDelta);
		}
		
		return tickDelta;
	}
}
