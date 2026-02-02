package com.renderoptimizer.config;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class RenderConfigScreen extends Screen {
	private final Screen parent;
	private final RenderConfig config;
	private int page = 0;

	public RenderConfigScreen(Screen parent) {
		super(Text.literal("Render Optimizer Config"));
		this.parent = parent;
		this.config = RenderOptimizerClient.getConfig();
	}

	@Override
	protected void init() {
		super.init();
		addPageWidgets();
	}

	private void addPageWidgets() {
		int y = 30;
		int rowHeight = 24;
		int leftX = this.width / 2 - 155;
		int rightX = this.width / 2 + 5;
		int w = 150;
		
		String[] pageNames = { "General", "Advanced", "Extra", "Extreme", "Shaders" };
		addDrawableChild(new TextWidget(this.width / 2 - 70, 12, 140, 10,
			Text.literal(pageNames[page]), this.textRenderer));

		if (page == 0) {
			y = addToggle(leftX, y, w, "Frustum Culling", config.enableAggressiveFrustumCulling,
				value -> config.enableAggressiveFrustumCulling = value);
			y = addToggle(leftX, y, w, "Chunk Rebuild Batching", config.enableChunkRebuildBatching,
				value -> config.enableChunkRebuildBatching = value);
			y = addToggle(leftX, y, w, "Entity Distance Culling", config.enableEntityDistanceCulling,
				value -> config.enableEntityDistanceCulling = value);
			y = addToggle(leftX, y, w, "Entity LOD Culling", config.enableEntityLOD,
				value -> config.enableEntityLOD = value);
			y = addToggle(leftX, y, w, "Particle Optimization", config.enableParticleOptimization,
				value -> config.enableParticleOptimization = value);
			y = addToggle(leftX, y, w, "Particle Distance Culling", config.enableParticleDistanceCulling,
				value -> config.enableParticleDistanceCulling = value);
			y = addToggle(leftX, y, w, "Dynamic Render Distance", config.enableDynamicRenderDistance,
				value -> config.enableDynamicRenderDistance = value);

			int yRight = 30;
			yRight = addSlider(rightX, yRight, w, "Entity Distance", 16, 128, config.entityRenderDistance,
				value -> config.entityRenderDistance = value);
			yRight = addSlider(rightX, yRight, w, "Particle Distance", 8, 96, config.particleRenderDistance,
				value -> config.particleRenderDistance = value);
			yRight = addSlider(rightX, yRight, w, "Max Particles/Frame", 500, 10000, config.maxParticlesPerFrame,
				value -> config.maxParticlesPerFrame = value);
			yRight = addSlider(rightX, yRight, w, "Max Chunk Rebuilds", 1, 6, config.maxChunkRebuildsPerFrame,
				value -> config.maxChunkRebuildsPerFrame = value);
			yRight = addDoubleSlider(rightX, yRight, w, "LOD Distance", 0.3, 1.0, 0.05, config.lodDistanceMultiplier,
				value -> config.lodDistanceMultiplier = value);
		}

		if (page == 1) {
			y = addToggle(leftX, y, w, "VBO Batching", config.enableVBOBatching,
				value -> config.enableVBOBatching = value);
			y = addToggle(leftX, y, w, "Occlusion Culling", config.enableOcclusionCulling,
				value -> config.enableOcclusionCulling = value);
			y = addToggle(leftX, y, w, "LOD Rendering", config.enableLODRendering,
				value -> config.enableLODRendering = value);
			y = addToggle(leftX, y, w, "Reduce Shadows on Low FPS", config.reduceShadowQuality,
				value -> config.reduceShadowQuality = value);
			y = addToggle(leftX, y, w, "Pipeline Micro-Opts", config.enablePipelineMicroOptimizations,
				value -> config.enablePipelineMicroOptimizations = value);
			y = addToggle(leftX, y, w, "Reduce Clouds on Low FPS", config.reduceCloudsWhenLowFps,
				value -> config.reduceCloudsWhenLowFps = value);
			y = addToggle(leftX, y, w, "Reduce Particles on Low FPS", config.reduceParticlesWhenLowFps,
				value -> config.reduceParticlesWhenLowFps = value);

			int yRight = 30;
			yRight = addDoubleSlider(rightX, yRight, w, "Entity LOD Distance", 0.3, 1.0, 0.05, config.entityLodDistanceMultiplier,
				value -> config.entityLodDistanceMultiplier = value);
			yRight = addDoubleSlider(rightX, yRight, w, "Entity LOD Min Size", 0.1, 2.0, 0.05, config.entityLodMinSize,
				value -> config.entityLodMinSize = value);
			yRight += 10;
			addDrawableChild(ButtonWidget.builder(Text.literal("Edit Per-Entity LOD"), button -> {
				if (this.client != null) {
					this.client.setScreen(new EntityLodOverridesScreen(this, config));
				}
			}).dimensions(rightX, yRight, w, 20).build());
		}

		if (page == 2) {
			y = addToggle(leftX, y, w, "Disable Enchantment Glint", config.disableEnchantmentGlint,
				value -> config.disableEnchantmentGlint = value);
			y = addToggle(leftX, y, w, "Disable Beacon Beams", config.disableBeaconBeams,
				value -> config.disableBeaconBeams = value);
			y = addToggle(leftX, y, w, "Disable Weather Effects", config.disableWeatherEffects,
				value -> config.disableWeatherEffects = value);
			y = addToggle(leftX, y, w, "Disable Smooth Lighting", config.disableSmoothLighting,
				value -> config.disableSmoothLighting = value);
			y = addToggle(leftX, y, w, "Optimize Biome Fog", config.optimizeBiomeFog,
				value -> config.optimizeBiomeFog = value);
			
			int yRight = 30;
			yRight += 5;
			addDrawableChild(new TextWidget(rightX, yRight, w, 10,
				Text.literal("§7Advanced Effects"), this.textRenderer));
			yRight += 15;
		}

		if (page == 3) {
			y = addToggle(leftX, y, w, "Block Entity Culling", config.enableBlockEntityCulling,
				value -> config.enableBlockEntityCulling = value);
			y = addToggle(leftX, y, w, "Simplify Redstone Dust", config.simplifyRedstoneDust,
				value -> config.simplifyRedstoneDust = value);
			y = addToggle(leftX, y, w, "Disable Potion Overlay", config.disablePotionEffectOverlay,
				value -> config.disablePotionEffectOverlay = value);
			y = addToggle(leftX, y, w, "Entity Batching", config.enableEntityBatching,
				value -> config.enableEntityBatching = value);
			y = addToggle(leftX, y, w, "Cache Lighting Calcs", config.cacheLightingCalculations,
				value -> config.cacheLightingCalculations = value);
			
			int yRight = 30;
			addDrawableChild(new TextWidget(rightX, yRight, w, 20,
				Text.literal("§cWarning: Extreme options"), this.textRenderer));
			yRight += 30;
			addDrawableChild(new TextWidget(rightX, yRight, w, 20,
				Text.literal("§7may reduce visual quality"), this.textRenderer));
		}

		if (page == 4) {
			y = addToggle(leftX, y, w, "Reduce Shadow Map Res", config.reduceShadowMapResolution,
				value -> config.reduceShadowMapResolution = value);
			y = addToggle(leftX, y, w, "Reduce Shadow Distance", config.reduceShadowDistance,
				value -> config.reduceShadowDistance = value);
			y = addToggle(leftX, y, w, "Disable Volumetric Light", config.disableVolumetricLighting,
				value -> config.disableVolumetricLighting = value);
			y = addToggle(leftX, y, w, "Reduce Shadow Samples", config.reduceShadowSamples,
				value -> config.reduceShadowSamples = value);
			y = addToggle(leftX, y, w, "Disable Bloom", config.disableBloom,
				value -> config.disableBloom = value);
			y = addToggle(leftX, y, w, "Disable Depth of Field", config.disableDepthOfField,
				value -> config.disableDepthOfField = value);
			y = addToggle(leftX, y, w, "Disable Motion Blur", config.disableMotionBlur,
				value -> config.disableMotionBlur = value);
			
			int yRight = 30;
			yRight = addToggle(rightX, yRight, w, "Reduce AO Quality", config.reduceAmbientOcclusion,
				value -> config.reduceAmbientOcclusion = value);
			yRight = addToggle(rightX, yRight, w, "Disable SSR", config.disableScreenSpaceReflections,
				value -> config.disableScreenSpaceReflections = value);
			yRight = addToggle(rightX, yRight, w, "Reduce Water Quality", config.reduceWaterQuality,
				value -> config.reduceWaterQuality = value);
			yRight = addToggle(rightX, yRight, w, "Disable God Rays", config.disableGodRays,
				value -> config.disableGodRays = value);
			yRight = addToggle(rightX, yRight, w, "Reduce Render Quality", config.reduceRenderQualityScale,
				value -> config.reduceRenderQualityScale = value);
			yRight = addToggle(rightX, yRight, w, "Disable Chromatic Aberr", config.disableChromaticAberration,
				value -> config.disableChromaticAberration = value);
			yRight = addToggle(rightX, yRight, w, "Reduce Anti-Aliasing", config.reduceAntiAliasing,
				value -> config.reduceAntiAliasing = value);
		}

		int navY = this.height - 28;
		addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> {
			if (page > 0) {
				page--;
				rebuild();
			} else {
				// On page 0, back button closes the screen
				config.save();
				if (this.client != null) {
					this.client.setScreen(parent);
				}
			}
		}).dimensions(this.width / 2 - 120, navY, 60, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Next"), button -> {
			if (page < 3) {
				page++;
				rebuild();
			}
		}).dimensions(this.width / 2 + 60, navY, 60, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Save & Close"), button -> {
			config.save();
			if (this.client != null) {
				this.client.setScreen(parent);
			}
		}).dimensions(this.width / 2 - 40, navY, 80, 20).build());
	}

	private void rebuild() {
		this.clearChildren();
		this.init();
	}

	private int addToggle(int x, int y, int width, String label, boolean initial, Consumer<Boolean> setter) {
		addDrawableChild(CyclingButtonWidget.onOffBuilder(initial)
			.build(x, y, width, 20, Text.literal(label), (button, value) -> setter.accept(value)));
		return y + 24;
	}

	private int addSlider(int x, int y, int width, String label, int min, int max, int value, Consumer<Integer> setter) {
		addDrawableChild(new IntSlider(x, y, width, 20, label, min, max, value, setter));
		return y + 24;
	}

	private int addDoubleSlider(int x, int y, int width, String label, double min, double max, double step, double value, Consumer<Double> setter) {
		addDrawableChild(new DoubleSlider(x, y, width, 20, label, min, max, step, value, setter));
		return y + 24;
	}

	private static class IntSlider extends SliderWidget {
		private final int min;
		private final int max;
		private final String label;
		private final Consumer<Integer> setter;

		private IntSlider(int x, int y, int width, int height, String label, int min, int max, int value, Consumer<Integer> setter) {
			super(x, y, width, height, Text.literal(label), toProgress(min, max, value));
			this.min = min;
			this.max = max;
			this.label = label;
			this.setter = setter;
			updateMessage();
		}

		@Override
		protected void applyValue() {
			setter.accept(toValue());
		}

		@Override
		protected void updateMessage() {
			setMessage(Text.literal(label + ": " + toValue()));
		}

		private int toValue() {
			return (int) Math.round(min + (max - min) * this.value);
		}

		private static double toProgress(int min, int max, int value) {
			return (value - min) / (double) (max - min);
		}
	}

	private static class DoubleSlider extends SliderWidget {
		private final double min;
		private final double max;
		private final double step;
		private final String label;
		private final Consumer<Double> setter;

		private DoubleSlider(int x, int y, int width, int height, String label, double min, double max, double step, double value, Consumer<Double> setter) {
			super(x, y, width, height, Text.literal(label), toProgress(min, max, value));
			this.min = min;
			this.max = max;
			this.step = step;
			this.label = label;
			this.setter = setter;
			updateMessage();
		}

		@Override
		protected void applyValue() {
			setter.accept(toValue());
		}

		@Override
		protected void updateMessage() {
			setMessage(Text.literal(label + ": " + String.format("%.2f", toValue())));
		}

		private double toValue() {
			double raw = min + (max - min) * this.value;
			double stepped = Math.round(raw / step) * step;
			return Math.max(min, Math.min(max, stepped));
		}

		private static double toProgress(double min, double max, double value) {
			return (value - min) / (max - min);
		}
	}
}