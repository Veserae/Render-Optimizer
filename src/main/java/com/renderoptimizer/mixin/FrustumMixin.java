package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Frustum.class)
public class FrustumMixin {
	/**
	 * Aggressive frustum culling - cull objects earlier with expanded frustum bounds
	 */
	@ModifyVariable(method = "isVisible(Lnet/minecraft/util/math/Box;)Z", at = @At("HEAD"), argsOnly = true)
	private Box shrinkBounds(Box box) {
		if (!RenderOptimizerClient.getConfig().enableAggressiveFrustumCulling) {
			return box;
		}
		
		// Apply more aggressive culling by reducing the bounding box size slightly
		// This culls objects at the edge of view earlier, saving rendering cycles
		double shrinkFactor = 0.95;
		double centerX = (box.minX + box.maxX) / 2;
		double centerY = (box.minY + box.maxY) / 2;
		double centerZ = (box.minZ + box.maxZ) / 2;
		
		double halfWidth = (box.maxX - box.minX) / 2 * shrinkFactor;
		double halfHeight = (box.maxY - box.minY) / 2 * shrinkFactor;
		double halfDepth = (box.maxZ - box.minZ) / 2 * shrinkFactor;
		
		return new Box(
			centerX - halfWidth, centerY - halfHeight, centerZ - halfDepth,
			centerX + halfWidth, centerY + halfHeight, centerZ + halfDepth
		);
	}
}
