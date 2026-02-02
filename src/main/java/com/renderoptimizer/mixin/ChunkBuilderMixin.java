package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkBuilder.class)
public class ChunkBuilderMixin {
	
	private int taskCounter = 0;
	
	@Inject(method = "scheduleRunTasks", at = @At("HEAD"), cancellable = true)
	private void limitChunkRebuilds(CallbackInfo ci) {
		if (!RenderOptimizerClient.getConfig().limitChunkUpdates) return;
		
		// Limit chunk rebuilds per frame
		taskCounter++;
		int maxRebuilds = RenderOptimizerClient.getConfig().maxChunkRebuildsPerFrame;
		
		if (taskCounter > maxRebuilds) {
			taskCounter = 0;
			ci.cancel();
		}
	}
}
