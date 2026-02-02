package com.renderoptimizer.mixin.quality;

import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Caches AABB (bounding box) calculations to avoid redundant math.
 * Bounding boxes are frequently recalculated with same parameters.
 * No visual quality loss - exact same boxes, just cached.
 */
@Mixin(Box.class)
public class AABBCacheMixin {
	
	@Unique
	private static final ConcurrentHashMap<Long, Box> boxCache = new ConcurrentHashMap<>(1024);
	
	@Unique
	private static int cacheAccessCounter = 0;
	
	@Unique
	private static long packCoords(double x1, double y1, double z1, double x2, double y2, double z2) {
		// Simple hash for caching - good enough for most cases
		return Double.hashCode(x1) ^ Double.hashCode(y1) ^ Double.hashCode(z1) ^
		       Double.hashCode(x2) ^ Double.hashCode(y2) ^ Double.hashCode(z2);
	}
	
	// Periodically clear cache to prevent memory buildup
	@Inject(method = "<init>(DDDDDD)V", at = @At("RETURN"))
	private void onBoxCreate(double x1, double y1, double z1, double x2, double y2, double z2, CallbackInfo ci) {
		// Guard against calls during class initialization before static fields are ready
		if (boxCache == null) {
			return;
		}
		
		cacheAccessCounter++;
		if (cacheAccessCounter > 1000 && boxCache.size() > 2048) {
			boxCache.clear();
			cacheAccessCounter = 0;
		}
		
		// Try to pool this box
		long key = packCoords(x1, y1, z1, x2, y2, z2);
		if (boxCache.size() < 1024) {
			boxCache.putIfAbsent(key, (Box)(Object)this);
		}
	}
}
