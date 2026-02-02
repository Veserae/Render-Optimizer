package com.renderoptimizer.util;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class HudOverlay {
	private static boolean visible = true;
	private static boolean keyPressed = false;
	private static final int TEXT_COLOR = 0xFF00FF00;
	private static final int BG_COLOR = 0xAA000000;
	private static final int BORDER_COLOR = 0xFF00FF00;

	public static void toggle() {
		visible = !visible;
	}

	public static boolean isVisible() {
		return visible;
	}

	public static void setKeyPressed(boolean pressed) {
		keyPressed = pressed;
	}

	public static boolean isKeyPressed() {
		return keyPressed;
	}

	public static void render(DrawContext context) {
		if (!visible) {
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.world == null || client.player == null) {
			return;
		}
		
		// Ensure camera is fully initialized
		if (client.gameRenderer == null || client.gameRenderer.getCamera() == null) {
			return;
		}
		
		if (client.gameRenderer.getCamera().getFocusedEntity() == null) {
			return;
		}

		int x = 10;
		int y = 10;
		int lineHeight = 12;
		int bgWidth = 250;
		int bgHeight = 140;

		// Draw background rectangle
		context.fill(x - 2, y - 2, x + bgWidth, y + bgHeight, BG_COLOR);
		
		// Draw border (4 lines)
		context.fill(x - 2, y - 2, x + bgWidth, y - 1, BORDER_COLOR);  // top
		context.fill(x - 2, y + bgHeight - 1, x + bgWidth, y + bgHeight, BORDER_COLOR);  // bottom
		context.fill(x - 2, y - 2, x - 1, y + bgHeight, BORDER_COLOR);  // left
		context.fill(x + bgWidth - 1, y - 2, x + bgWidth, y + bgHeight, BORDER_COLOR);  // right

		// Draw title
		String title = "Render Optimizer";
		context.drawText(client.textRenderer, title, x + 5, y + 2, 0xFFFFFFFF, false);

		y += lineHeight + 4;

		// FPS - get actual client FPS from debug info
		int actualFps = client.getCurrentFps();
		String fpsText = String.format("FPS: %d", actualFps);
		context.drawText(client.textRenderer, fpsText, x + 5, y, TEXT_COLOR, false);
		y += lineHeight;

		// Quality status based on actual FPS
		String qualityStatus = actualFps < 30 ? "LOW FPS - Reducing quality" :
			(actualFps > 80 ? "HIGH FPS - Can increase quality" : "Stable FPS");
		context.drawText(client.textRenderer, qualityStatus, x + 5, y, TEXT_COLOR, false);
		y += lineHeight + 4;

		// Active optimizations
		context.drawText(client.textRenderer, "Active optimizations:", x + 5, y, 0xFFFFFF00, false);
		y += lineHeight;

		int col = 0;
		int cols = 2;
		int colWidth = (bgWidth - 20) / cols;

		if (RenderOptimizerClient.getConfig().enableAggressiveFrustumCulling) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "Frustum Culling");
			col++;
		}
		if (RenderOptimizerClient.getConfig().enableEntityLOD) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "Entity LOD");
			col++;
		}
		if (col % cols == 0) y += lineHeight;

		if (RenderOptimizerClient.getConfig().enableParticleDistanceCulling) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "Particle Culling");
			col++;
		}
		if (RenderOptimizerClient.getConfig().enableDynamicRenderDistance) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "Dynamic Distance");
			col++;
		}
		if (col % cols == 0) y += lineHeight;

		if (RenderOptimizerClient.getConfig().reduceShadowQuality) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "Shadow Toggle");
			col++;
		}
		if (RenderOptimizerClient.getConfig().enablePipelineMicroOptimizations) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "Pipeline Opts");
			col++;
		}
		if (col % cols == 0) y += lineHeight;

		if (RenderOptimizerClient.getConfig().disableEnchantmentGlint) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "No Glint");
			col++;
		}
		if (RenderOptimizerClient.getConfig().disableBeaconBeams) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "No Beacons");
			col++;
		}
		if (col % cols == 0) y += lineHeight;

		if (RenderOptimizerClient.getConfig().disableWeatherEffects) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "No Weather");
			col++;
		}
		if (RenderOptimizerClient.getConfig().cacheLightingCalculations) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "Light Cache");
			col++;
		}
		if (col % cols == 0) y += lineHeight;

		if (RenderOptimizerClient.getConfig().disableBloom) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "No Bloom");
			col++;
		}
		if (RenderOptimizerClient.getConfig().disableMotionBlur) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "No M.Blur");
			col++;
		}
		if (col % cols == 0) y += lineHeight;

		if (RenderOptimizerClient.getConfig().reduceShadowMapResolution) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "Low Shadows");
			col++;
		}
		if (RenderOptimizerClient.getConfig().disableVolumetricLighting) {
			drawOptimization(context, client, x + 5 + (col % cols) * colWidth, y, "No Volumetric");
			col++;
		}
		if (col % cols == 0) y += lineHeight;

		y += lineHeight;

		// Render distance
		int renderDistance = client.options.getViewDistance().getValue();
		String renderDistText = String.format("Render Distance: %d", renderDistance);
		context.drawText(client.textRenderer, renderDistText, x + 5, y, TEXT_COLOR, false);
		y += lineHeight;

		// Entity render distance
		String entityDistText = String.format("Entity Distance: %d blocks", 
			RenderOptimizerClient.getConfig().entityRenderDistance);
		context.drawText(client.textRenderer, entityDistText, x + 5, y, TEXT_COLOR, false);
	}

	private static void drawOptimization(DrawContext context, MinecraftClient client, int x, int y, String name) {
		context.drawText(client.textRenderer, "✓ " + name, x, y, 0xFF00FF00, false);
	}
}
