package com.renderoptimizer.util;

import net.minecraft.client.MinecraftClient;

public class DynamicRenderDistance {
	private static final int MIN_RENDER_DISTANCE = 4;
	private static final int TARGET_FPS = 60;
	private static final int FPS_CHECK_INTERVAL = 20; // ticks
	
	private static int tickCounter = 0;
	private static int lastRenderDistance = 12;
	
	public static void tick() {
		tickCounter++;
		
		if (tickCounter < FPS_CHECK_INTERVAL) {
			return;
		}
		
		tickCounter = 0;
		MinecraftClient client = MinecraftClient.getInstance();
		
		if (client == null || client.world == null || client.player == null || client.options == null) {
			return;
		}
		
		// Get current FPS (approximation)
		int currentFps = client.getCurrentFps();
		int currentRenderDistance = client.options.getViewDistance().getValue();
		
		// Adjust render distance based on FPS
		if (currentFps < TARGET_FPS - 10 && currentRenderDistance > MIN_RENDER_DISTANCE) {
			// Reduce render distance if FPS is low
			int newDistance = Math.max(MIN_RENDER_DISTANCE, currentRenderDistance - 1);
			client.options.getViewDistance().setValue(newDistance);
			lastRenderDistance = newDistance;
		} else if (currentFps > TARGET_FPS + 20 && currentRenderDistance < 32) {
			// Increase render distance if FPS is high
			int newDistance = Math.min(32, currentRenderDistance + 1);
			client.options.getViewDistance().setValue(newDistance);
			lastRenderDistance = newDistance;
		}
	}
}
