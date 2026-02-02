package com.renderoptimizer;

import com.renderoptimizer.config.RenderConfig;
import com.renderoptimizer.util.DynamicRenderDistance;
import com.renderoptimizer.util.HudOverlay;
import com.renderoptimizer.util.PerformanceMonitor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.particle.ParticlesMode;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RenderOptimizerClient implements ClientModInitializer {
	public static final String MOD_ID = "renderoptimizer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	
	private static RenderConfig config;
	private static Boolean shadowsForcedOff = null;
	private static Boolean pipelineReduced = null;
	private static CloudRenderMode savedCloudMode = null;
	private static ParticlesMode savedParticlesMode = null;
	private static KeyBinding hudToggleKeyBinding;
	
	@Override
	public void onInitializeClient() {
		LOGGER.info("Initializing Render Optimizer...");
		config = RenderConfig.load();
		
		// Register HUD toggle keybind - appears in Minecraft's keybinds settings
		hudToggleKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.renderoptimizer.hud_toggle",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_H,
			Category.MISC
		));
		
		// Register HUD render callback
		HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
			HudOverlay.render(drawContext);
		});
		
		// Register key input listener for HUD toggle
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client == null) {
				return;
			}
			
			// Check for keybind press using Fabric's KeyBinding
			while (hudToggleKeyBinding.wasPressed()) {
				HudOverlay.toggle();
			}
			
			if (client.world == null || client.player == null || client.options == null) {
				return;
			}

			PerformanceMonitor.tick();
			if (config.enableDynamicRenderDistance) {
				DynamicRenderDistance.tick();
			}

			if (config.reduceShadowQuality && client.options != null) {
				boolean shouldReduce = PerformanceMonitor.shouldReduceQuality();
				boolean shouldRestore = PerformanceMonitor.canIncreaseQuality();
				if (shouldReduce && (shadowsForcedOff == null || !shadowsForcedOff)) {
					client.options.getEntityShadows().setValue(false);
					shadowsForcedOff = true;
				} else if (shouldRestore && (shadowsForcedOff != null && shadowsForcedOff)) {
					client.options.getEntityShadows().setValue(true);
					shadowsForcedOff = false;
				}
			}

			if (config.enablePipelineMicroOptimizations && client.options != null) {
				boolean shouldReduce = PerformanceMonitor.shouldReduceQuality();
				boolean shouldRestore = PerformanceMonitor.canIncreaseQuality();

				if (shouldReduce && (pipelineReduced == null || !pipelineReduced)) {
					if (config.reduceCloudsWhenLowFps) {
						savedCloudMode = client.options.getCloudRenderMode().getValue();
						client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
					}
					if (config.reduceParticlesWhenLowFps) {
						savedParticlesMode = client.options.getParticles().getValue();
						client.options.getParticles().setValue(ParticlesMode.MINIMAL);
					}
					pipelineReduced = true;
				} else if (shouldRestore && (pipelineReduced != null && pipelineReduced)) {
					if (config.reduceCloudsWhenLowFps && savedCloudMode != null) {
						client.options.getCloudRenderMode().setValue(savedCloudMode);
					}
					if (config.reduceParticlesWhenLowFps && savedParticlesMode != null) {
						client.options.getParticles().setValue(savedParticlesMode);
					}
					pipelineReduced = false;
				}
			}
		});
		LOGGER.info("Render Optimizer initialized with {} optimizations enabled", 
			config.getEnabledOptimizationCount());
	}
	
	public static RenderConfig getConfig() {
		return config;
	}
}
