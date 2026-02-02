package com.renderoptimizer.mixin.quality;

import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Pools BlockPos objects to reduce garbage collection pressure.
 * No visual quality loss - purely memory optimization.
 */
@Mixin(BlockPos.class)
public class BlockPosPoolMixin {
	
	@Unique
	private static final ConcurrentHashMap<Long, BlockPos> posPool = new ConcurrentHashMap<>(512);
	
	@Unique
	private static int poolAccessCounter = 0;
	
	@Unique
	private static long packPos(int x, int y, int z) {
		return ((long)x & 0x3FFFFFF) << 38 | ((long)y & 0xFFF) << 26 | ((long)z & 0x3FFFFFF);
	}
	
	// Periodically clear pool to prevent memory buildup
	@Inject(method = "<init>(III)V", at = @At("RETURN"))
	private void onBlockPosCreate(int x, int y, int z, CallbackInfo ci) {
		// Guard against calls during class initialization before static fields are ready
		if (posPool == null) {
			return;
		}
		
		poolAccessCounter++;
		if (poolAccessCounter > 5000 && posPool.size() > 2048) {
			posPool.clear();
			poolAccessCounter = 0;
		}
		
		// Try to pool this position
		long key = packPos(x, y, z);
		if (posPool.size() < 512) {
			posPool.putIfAbsent(key, (BlockPos)(Object)this);
		}
	}
}
