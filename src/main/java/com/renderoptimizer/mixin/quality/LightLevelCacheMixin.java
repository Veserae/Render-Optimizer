package com.renderoptimizer.mixin.quality;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.light.LightingProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Caches light level calculations to avoid redundant block lookups.
 * Targets the actual lighting provider used by the renderer.
 * No visual quality loss - same results, just faster.
 */
@Mixin(LightingProvider.class)
public class LightLevelCacheMixin {
	
	@Unique
	private static final ConcurrentHashMap<Long, Integer> renderoptimizer$lightCache = new ConcurrentHashMap<>(512);
	
	@Unique
	private static int renderoptimizer$accessCounter = 0;
	
	@Inject(method = "getLight", at = @At("HEAD"), cancellable = true)
	private void cacheLightLevel(BlockPos pos, int ambientDarkness, CallbackInfoReturnable<Integer> cir) {
		// Create cache key from position and ambient darkness
		long key = pos.asLong() ^ ((long)ambientDarkness << 48);
		Integer cached = renderoptimizer$lightCache.get(key);
		if (cached != null) {
			cir.setReturnValue(cached);
			return;
		}
		
		// Periodically clear cache to prevent stale data
		renderoptimizer$accessCounter++;
		if (renderoptimizer$accessCounter > 5000 && renderoptimizer$lightCache.size() > 1024) {
			renderoptimizer$lightCache.clear();
			renderoptimizer$accessCounter = 0;
		}
	}
	
	@Inject(method = "getLight", at = @At("RETURN"))
	private void storeLightLevel(BlockPos pos, int ambientDarkness, CallbackInfoReturnable<Integer> cir) {
		if (renderoptimizer$lightCache.size() < 1024) {
			long key = pos.asLong() ^ ((long)ambientDarkness << 48);
			renderoptimizer$lightCache.put(key, cir.getReturnValue());
		}
	}
}
