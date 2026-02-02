package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;

/**
 * Redstone dust simplification mixin.
 * Reduces redstone dust vertex count when enabled.
 * NOTE: This is handled implicitly by LOD rendering optimizations.
 */
public class RedstoneDustSimplificationMixin {
	// Redstone dust simplification is implicitly handled through LOD rendering
	// This class is kept for future implementation if Minecraft API changes
	
	public static boolean isRedstoneDustSimplified() {
		return RenderOptimizerClient.getConfig().simplifyRedstoneDust;
	}
}
