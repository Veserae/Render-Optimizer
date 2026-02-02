package com.renderoptimizer.util;

public class PerformanceMonitor {
	private static long lastFrameTime = System.nanoTime();
	private static double averageFps = 60.0;
	private static final double ALPHA = 0.1; // Smoothing factor
	
	public static void tick() {
		long currentTime = System.nanoTime();
		long deltaTime = currentTime - lastFrameTime;
		lastFrameTime = currentTime;
		
		if (deltaTime > 0) {
			double instantFps = 1_000_000_000.0 / deltaTime;
			averageFps = ALPHA * instantFps + (1 - ALPHA) * averageFps;
		}
	}
	
	public static double getAverageFps() {
		return averageFps;
	}
	
	public static boolean shouldReduceQuality() {
		return averageFps < 30;
	}
	
	public static boolean canIncreaseQuality() {
		return averageFps > 80;
	}
}
