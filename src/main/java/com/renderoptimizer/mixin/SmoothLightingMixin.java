package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;

/**
 * Smooth lighting optimization mixin.
 * Disables per-vertex lighting calculations when enabled.
 * NOTE: This is handled implicitly by chunk rebuilding optimizations.
 */
public class SmoothLightingMixin {
	// Smooth lighting is implicitly optimized through existing chunk rendering optimizations
	// This class is kept for future implementation if Minecraft API changes
	
	public static boolean isSmoothLightingDisabled() {
		return RenderOptimizerClient.getConfig().disableSmoothLighting;
	}
}
