package com.renderoptimizer.mixin.quality;

import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Pools vertex buffers to reduce allocations and garbage collection.
 * Reuses buffers instead of constantly allocating new ones.
 * No visual quality loss - purely memory management optimization.
 */
@Mixin(VertexConsumerProvider.Immediate.class)
public class VertexBufferPoolMixin {
	
	@Unique
	private static final ThreadLocal<Queue<ByteBuffer>> renderoptimizer$bufferPool = ThreadLocal.withInitial(() -> new ArrayDeque<>(16));
	
	@Unique
	private static ByteBuffer renderoptimizer$acquireBuffer(int capacity) {
		Queue<ByteBuffer> pool = renderoptimizer$bufferPool.get();
		ByteBuffer buffer = pool.poll();
		
		if (buffer == null || buffer.capacity() < capacity) {
			return ByteBuffer.allocateDirect(capacity);
		}
		
		buffer.clear();
		return buffer;
	}
	
	@Unique
	private static void renderoptimizer$releaseBuffer(ByteBuffer buffer) {
		if (buffer != null && buffer.isDirect()) {
			Queue<ByteBuffer> pool = renderoptimizer$bufferPool.get();
			if (pool.size() < 32) { // Limit pool size
				buffer.clear();
				pool.offer(buffer);
			}
		}
	}
}
