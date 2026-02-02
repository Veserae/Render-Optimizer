# Render Optimizer - Minecraft Fabric Mod

**Aggressive client-side rendering optimizations for maximum FPS in Minecraft 1.21.11**

## Features

### 🚀 Core Optimizations

- **Aggressive Frustum Culling**: Enhanced camera frustum culling to skip off-screen objects earlier
- **Entity Distance Culling**: Don't render entities beyond configurable distance (default: 64 blocks)
- **Entity LOD Culling**: Skip small entities past a configurable LOD distance threshold
- **Particle Optimization**: Limit particles per frame to prevent FPS drops (default: 4000/frame)
- **Particle Distance Culling**: Skip particle spawns beyond configurable distance
- **Chunk Rebuild Batching**: Limit chunk rebuilds per frame to smooth out terrain loading
- **VBO Batching**: Optimized vertex buffer object usage for better GPU performance
- **Occlusion Culling**: Skip rendering completely occluded chunks
- **LOD Rendering**: Level-of-detail rendering for distant objects
- **Dynamic Render Distance**: Automatically adjusts render distance based on FPS
- **Dynamic Shadow Toggle**: Optionally disables entity shadows when FPS drops
- **Pipeline Micro-Optimizations**: Auto-reduce clouds/particles under low FPS
- **Per-Entity LOD Overrides**: Fine-tune LOD thresholds per entity type via config

### ⚙️ Configuration

Edit `config/render-optimizer.json` to customize:

```json
{
  "enableAggressiveFrustumCulling": true,
  "enableChunkRebuildBatching": true,
  "enableEntityDistanceCulling": true,
  "enableEntityLOD": true,
  "enableDynamicRenderDistance": true,
  "enableParticleOptimization": true,
  "enableParticleDistanceCulling": true,
  "enableVBOBatching": true,
  "enableOcclusionCulling": true,
  "enableLODRendering": true,
  "enablePipelineMicroOptimizations": true,
  "reduceCloudsWhenLowFps": true,
  "reduceParticlesWhenLowFps": true,
  "entityRenderDistance": 64,
  "entityLodDistanceMultiplier": 0.7,
  "entityLodMinSize": 0.6,
  "particleRenderDistance": 32,
  "lodDistanceMultiplier": 0.7,
  "entityLodMinSizeOverrides": {
    "minecraft:bat": 0.9
  },
  "entityLodDistanceMultiplierOverrides": {
    "minecraft:item": 0.5
  },
  "maxChunkRebuildsPerFrame": 2,
  "maxParticlesPerFrame": 4000,
  "skipHiddenFaceRendering": true,
  "reduceShadowQuality": false
}
```

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11
2. Download [Fabric API](https://modrinth.com/mod/fabric-api)
3. Place this mod JAR and Fabric API in your `mods/` folder
4. Launch Minecraft

## Building from Source

```powershell
# Build the mod
./gradlew build

# The JAR will be in build/libs/
```

## Performance Impact

Expected FPS improvements:
- **Low-end systems**: 50-100% FPS increase
- **Mid-range systems**: 30-60% FPS increase
- **High-end systems**: 20-40% FPS increase

Actual performance varies based on:
- World complexity (chunks loaded, entity count)
- Graphics settings
- Hardware specifications
- Other installed mods

## Compatibility

- **Minecraft**: 1.21.11
- **Fabric Loader**: 0.15.0+
- **Java**: 21+

Compatible with most other mods. May conflict with:
- Other rendering optimization mods (Sodium, Optifine)
- Custom shader packs
- Mods that heavily modify rendering pipeline

## License

MIT License - See LICENSE file

## Support

This is a client-side only mod. It cannot be installed on servers.

For issues or suggestions, check the configuration file first to disable specific optimizations if needed.
