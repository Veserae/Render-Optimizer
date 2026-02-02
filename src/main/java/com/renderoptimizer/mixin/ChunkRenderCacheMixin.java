package com.renderoptimizer.mixin;

import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ChunkBuilder.class)
public class ChunkRenderCacheMixin {
	/**
	 * Optimize chunk render caching and VBO usage
	 */
}
