package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
public class EntityRenderDispatcherMixin {
	/**
	 * Distance-based entity culling - don't render entities beyond configured distance
	 */
	@Inject(method = "shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z", at = @At("HEAD"), cancellable = true)
	private void distanceCulling(Entity entity, Frustum frustum, double cameraX, double cameraY, double cameraZ, CallbackInfoReturnable<Boolean> cir) {
		if (!RenderOptimizerClient.getConfig().enableEntityDistanceCulling) {
			return;
		}
		
		double dx = entity.getX() - cameraX;
		double dy = entity.getY() - cameraY;
		double dz = entity.getZ() - cameraZ;
		double distanceSq = dx * dx + dy * dy + dz * dz;
		
		int maxDistance = RenderOptimizerClient.getConfig().entityRenderDistance;
		double maxDistanceSq = maxDistance * maxDistance;
		
		if (distanceSq > maxDistanceSq) {
			cir.setReturnValue(false);
			return;
		}

		if (RenderOptimizerClient.getConfig().enableEntityLOD) {
			String entityId = Registries.ENTITY_TYPE.getId(entity.getType()).toString();
			double lodMultiplier = RenderOptimizerClient.getConfig().entityLodDistanceMultiplierOverrides
				.getOrDefault(entityId, RenderOptimizerClient.getConfig().entityLodDistanceMultiplier);
			double lodDistanceSq = maxDistanceSq * lodMultiplier * lodMultiplier;
			if (distanceSq > lodDistanceSq) {
				double size = entity.getBoundingBox().getAverageSideLength();
				double minSize = RenderOptimizerClient.getConfig().entityLodMinSizeOverrides
					.getOrDefault(entityId, RenderOptimizerClient.getConfig().entityLodMinSize);
				if (size < minSize) {
					cir.setReturnValue(false);
				}
			}
		}
	}
}
