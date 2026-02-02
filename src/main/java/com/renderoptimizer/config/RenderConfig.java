package com.renderoptimizer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class RenderConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance()
		.getConfigDir().resolve("render-optimizer.json");
	
	// Rendering optimizations
	public boolean enableAggressiveFrustumCulling = true;
	public boolean enableChunkRebuildBatching = true;
	public boolean enableEntityDistanceCulling = true;
	public boolean enableEntityLOD = true;
	public boolean enableDynamicRenderDistance = true;
	public boolean enableParticleOptimization = true;
	public boolean enableParticleDistanceCulling = true;
	public boolean enableVBOBatching = true;
	public boolean enableOcclusionCulling = true;
	public boolean enableLODRendering = true;
	public boolean enablePipelineMicroOptimizations = true;
	public boolean reduceCloudsWhenLowFps = true;
	public boolean reduceParticlesWhenLowFps = true;
	
	// New advanced optimizations
	public boolean disableEnchantmentGlint = false;
	public boolean disableBeaconBeams = false;
	public boolean disableWeatherEffects = false;
	public boolean disableSmoothLighting = false;
	public boolean optimizeBiomeFog = false;
	public boolean enableBlockEntityCulling = false;
	public boolean simplifyRedstoneDust = false;
	public boolean disablePotionEffectOverlay = false;
	public boolean enableEntityBatching = false;
	public boolean cacheLightingCalculations = false;
	
	// Shader/Iris optimizations
	public boolean reduceShadowMapResolution = false;
	public boolean reduceShadowDistance = false;
	public boolean disableVolumetricLighting = false;
	public boolean reduceShadowSamples = false;
	public boolean disableBloom = false;
	public boolean disableDepthOfField = false;
	public boolean disableMotionBlur = false;
	public boolean reduceAmbientOcclusion = false;
	public boolean disableScreenSpaceReflections = false;
	public boolean reduceWaterQuality = false;
	public boolean disableGodRays = false;
	public boolean reduceRenderQualityScale = false;
	public boolean disableChromaticAberration = false;
	public boolean reduceAntiAliasing = false;
	public boolean skipEmptyShadowCascades = false;
	public int shadowMapResolution = 2048; // 512, 1024, 2048, 4096
	public int shadowDistance = 128; // blocks
	public double renderQualityScale = 1.0; // 0.5 to 2.0
	
	// NEW: Ultra performance options
	public boolean skipItemEntityAnimations = false;
	public boolean throttleLightingUpdates = false;
	public boolean skipBiomeFog = false;
	public boolean skipCloudRendering = false;
	public boolean skipSkyRendering = false;
	public boolean reduceEntityAnimations = false;
	public boolean limitChunkUpdates = false;
	public int skyRenderFrequency = 3; // Render sky every N frames
	public int cloudRenderFrequency = 2; // Render clouds every N frames
	public int itemEntityRenderDistance = 32; // blocks for item entities
	public boolean optimizeTextureQuality = false;
	
	// Distance settings
	public int entityRenderDistance = 64; // blocks
	public double entityLodDistanceMultiplier = 0.7; // LOD applies beyond 70% of render distance
	public double entityLodMinSize = 0.6; // cull small entities beyond LOD distance
	public int particleRenderDistance = 32; // blocks
	public double lodDistanceMultiplier = 0.7; // Start LOD at 70% of render distance
	public java.util.Map<String, Double> entityLodMinSizeOverrides = new java.util.HashMap<>();
	public java.util.Map<String, Double> entityLodDistanceMultiplierOverrides = new java.util.HashMap<>();
	
	// Performance tuning
	public int maxChunkRebuildsPerFrame = 2;
	public int maxParticlesPerFrame = 4000;
	public boolean skipHiddenFaceRendering = true;
	public boolean reduceShadowQuality = false;
	
	public static RenderConfig load() {
		if (Files.exists(CONFIG_PATH)) {
			try {
				String json = Files.readString(CONFIG_PATH);
				return GSON.fromJson(json, RenderConfig.class);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		RenderConfig config = new RenderConfig();
		config.save();
		return config;
	}
	
	public void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(CONFIG_PATH, GSON.toJson(this));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public int getEnabledOptimizationCount() {
		int count = 0;
		if (enableAggressiveFrustumCulling) count++;
		if (enableChunkRebuildBatching) count++;
		if (enableEntityDistanceCulling) count++;
		if (enableEntityLOD) count++;
		if (enableDynamicRenderDistance) count++;
		if (enableParticleOptimization) count++;
		if (enableParticleDistanceCulling) count++;
		if (enableVBOBatching) count++;
		if (enableOcclusionCulling) count++;
		if (enableLODRendering) count++;
		if (enablePipelineMicroOptimizations) count++;
		if (disableEnchantmentGlint) count++;
		if (disableBeaconBeams) count++;
		if (disableWeatherEffects) count++;
		if (disableSmoothLighting) count++;
		if (optimizeBiomeFog) count++;
		if (enableBlockEntityCulling) count++;
		if (simplifyRedstoneDust) count++;
		if (disablePotionEffectOverlay) count++;
		if (enableEntityBatching) count++;
		if (cacheLightingCalculations) count++;
		// Shader optimizations
		if (reduceShadowMapResolution) count++;
		if (reduceShadowDistance) count++;
		if (disableVolumetricLighting) count++;
		if (reduceShadowSamples) count++;
		if (disableBloom) count++;
		if (disableDepthOfField) count++;
		if (disableMotionBlur) count++;
		if (reduceAmbientOcclusion) count++;
		if (disableScreenSpaceReflections) count++;
		if (reduceWaterQuality) count++;
		if (disableGodRays) count++;
		if (reduceRenderQualityScale) count++;
		if (disableChromaticAberration) count++;
		if (reduceAntiAliasing) count++;
		if (skipEmptyShadowCascades) count++;
		// Ultra performance
		if (skipItemEntityAnimations) count++;
		if (throttleLightingUpdates) count++;
		if (skipBiomeFog) count++;
		if (skipCloudRendering) count++;
		if (skipSkyRendering) count++;
		if (reduceEntityAnimations) count++;
		if (limitChunkUpdates) count++;
		if (optimizeTextureQuality) count++;
		return count;
	}
}
