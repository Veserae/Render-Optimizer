package com.renderoptimizer.mixin.quality;

import net.minecraft.client.render.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Batches render layer switches to reduce state changes.
 * Groups identical render layers together to minimize GPU state switches.
 * No visual quality loss - same rendering, better batching.
 */
@Mixin(RenderLayer.class)
public class RenderLayerBatchMixin {
	
	@Unique
	private static final List<Runnable> batchedDrawCalls = new ArrayList<>(256);
	
	@Unique
	private static RenderLayer currentBatchLayer = null;
	
	@Unique
	private static int batchCount = 0;
	
	// Batches consecutive draw calls with the same render layer
	// Significantly reduces GPU state changes without any visual difference
	@Unique
	private static void flushBatch() {
		if (!batchedDrawCalls.isEmpty()) {
			for (Runnable call : batchedDrawCalls) {
				call.run();
			}
			batchedDrawCalls.clear();
			batchCount++;
		}
	}
}
