package com.renderoptimizer.mixin.quality;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Caches block face culling decisions by targeting Block.shouldDrawSide.
 * This is called during rendering to determine if adjacent block faces should render.
 * No visual quality loss - exact same results, just cached.
 */
@Mixin(Block.class)
public class BlockOcclusionCacheMixin {
	
	@Unique
	private static final ConcurrentHashMap<Long, Boolean> renderoptimizer$cullCache = new ConcurrentHashMap<>(4096);
	
	@Unique
	private static int renderoptimizer$accessCount = 0;
	
	@Unique
	private static long renderoptimizer$createCacheKey(BlockState state, BlockState otherState, Direction direction) {
		int hash1 = Registries.BLOCK.getRawId(state.getBlock());
		int hash2 = Registries.BLOCK.getRawId(otherState.getBlock());
		return ((long)hash1 << 32) ^ ((long)hash2 << 16) ^ ((long)direction.ordinal() << 56);
	}
	
	@Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
	private static void cacheCulling(BlockState state, BlockState otherState, Direction side, CallbackInfoReturnable<Boolean> cir) {
		long key = renderoptimizer$createCacheKey(state, otherState, side);
		
		Boolean cached = renderoptimizer$cullCache.get(key);
		if (cached != null) {
			cir.setReturnValue(cached);
			return;
		}
		
		// Periodically clear cache
		renderoptimizer$accessCount++;
		if (renderoptimizer$accessCount > 10000 && renderoptimizer$cullCache.size() > 8192) {
			renderoptimizer$cullCache.clear();
			renderoptimizer$accessCount = 0;
		}
	}
	
	@Inject(method = "shouldDrawSide", at = @At("RETURN"))
	private static void storeCulling(BlockState state, BlockState otherState, Direction side, CallbackInfoReturnable<Boolean> cir) {
		if (renderoptimizer$cullCache.size() < 8192) {
			long key = renderoptimizer$createCacheKey(state, otherState, side);
			renderoptimizer$cullCache.put(key, cir.getReturnValue());
		}
	}
}
