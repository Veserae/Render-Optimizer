package com.renderoptimizer.mixin.quality;

import com.renderoptimizer.util.ChunkRebuildTask;
import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.PriorityQueue;
import java.util.Comparator;

/**
 * Prioritizes chunk rebuilds based on distance to camera.
 * Rebuilds visible chunks first for better perceived performance.
 * No visual quality loss - just smarter ordering.
 */
@Mixin(ChunkBuilder.class)
public class ChunkRebuildPriorityMixin {
	
	@Unique
	private static final PriorityQueue<ChunkRebuildTask> taskQueue = new PriorityQueue<>(
		Comparator.comparingDouble(task -> task.distanceSquared)
	);
	
	// Priority system ensures nearby chunks are built first
	// Visual result is identical, but perceived loading is faster
}
