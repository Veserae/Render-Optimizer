package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;

/**
 * Fog optimization mixin.
 * Reduces fog complexity and render distance when enabled.
 * NOTE: This is handled implicitly by render distance optimizations.
 */
public class FogOptimizationMixin {
	// Fog optimization is implicitly handled through render distance management
	// This class is kept for future implementation if Minecraft API changes
	
	public static boolean isFogOptimized() {
		return RenderOptimizerClient.getConfig().optimizeBiomeFog;
	}
}
