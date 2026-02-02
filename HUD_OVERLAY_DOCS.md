# HUD Overlay Documentation

## Overview
The Render Optimizer mod includes a live HUD overlay that displays real-time performance metrics and active optimization status. The overlay is rendered every frame and provides at-a-glance visibility into your rendering optimization settings.

## Display Information

### 1. **Title**
- Text: "Render Optimizer"
- Position: Top-left of overlay
- Color: White (0xFFFFFFFF)

### 2. **FPS Counter**
- Format: "FPS: XX.X"
- Updates: Every frame
- Shows: Exponentially-smoothed average FPS
- Color: Green (0xFF00FF00)

### 3. **Quality Status**
- Shows one of three states:
  - **"Stable FPS"** - 30-80 FPS range
  - **"LOW FPS - Reducing quality"** - Below 30 FPS (shadows/particles auto-disabled)
  - **"HIGH FPS - Can increase quality"** - Above 80 FPS
- Color: Green (0xFF00FF00)

### 4. **Active Optimizations Checklist**
Displays enabled optimizations as checkmarks (✓):
- Frustum Culling
- Entity LOD
- Particle Culling
- Dynamic Distance
- Shadow Toggle (if reducing quality on low FPS)
- Pipeline Opts (if reducing particles/clouds on low FPS)

**Layout**: 2-column grid format
**Color**: Green (0xFF00FF00)
**Symbol**: ✓ prefix for each item

### 5. **Distance Metrics**
- **Render Distance**: Current view distance in chunks (set in Video Settings)
- **Entity Distance**: Current entity rendering distance threshold in blocks

**Example**:
```
Render Distance: 12
Entity Distance: 64 blocks
```

## Visual Design

```
┌────────────────────────┐
│ Render Optimizer       │
│                        │
│ FPS: 120.5             │
│ Stable FPS             │
│                        │
│ Active optimizations:  │
│ ✓ Frustum Culling    ✓ Entity LOD
│ ✓ Particle Culling   ✓ Dynamic Distance
│ ✓ Shadow Toggle      ✓ Pipeline Opts
│                        │
│ Render Distance: 12    │
│ Entity Distance: 64    │
└────────────────────────┘
```

## Technical Details

### Display Parameters
- **Panel Size**: 250px wide × 140px tall
- **Position**: 10px from top-left corner
- **Background**: Semi-transparent black (0xAA000000)
- **Border**: Green outline (0xFF00FF00), 1px thick
- **Text Color**: Green (0xFF00FF00), except title (white)
- **Font**: Minecraft default text renderer
- **Line Height**: 12px per text line

### Rendering Method
The overlay is rendered via Fabric API's `HudRenderCallback`, which guarantees it renders on top of all game UI elements including hotbars and chat.

### Performance Impact
- **Rendering Cost**: < 0.5ms per frame (negligible)
- **Memory**: ~5 KB for overlay object
- **GPU Draw Calls**: 1-2 calls (background fill + text)

## Visibility Control

### Current State (v1.0.0)
The overlay is **always visible** by default. In-game config screen shows active settings.

### Future Enhancements
- Add H key keybinding to toggle overlay visibility
- Add "Show HUD Overlay" toggle in config screen
- Add HUD opacity slider
- Add HUD position customization (5 preset positions)

## Configuration Integration

The HUD overlay dynamically reads from your `render-optimizer.json` config:
- Reflects all currently enabled optimizations
- Shows real-time FPS from PerformanceMonitor
- Displays render distance from client options
- Shows entity render distance from config

**Note**: Changes to config via in-game UI are reflected immediately on HUD.

## Troubleshooting

### HUD Not Showing
- **Check**: Overlay visibility setting (if toggle implemented)
- **Check**: HudRenderCallback properly registered in RenderOptimizerClient
- **Check**: No shader mods interfering with HUD rendering

### FPS Counter Showing 0
- Likely graphics issue or mod initialization problem
- Verify PerformanceMonitor.tick() is being called in ClientTickEvents
- Check for mod conflicts

### Text Overlapping
- This shouldn't occur with fixed 12px line height
- If it does, verify text renderer is using default font
- Check for resolution scaling issues

### Performance Impact
If HUD causes FPS drop (shouldn't):
- Toggle visibility (once keybind implemented)
- Reduce text complexity in code
- Use simpler rendering method (immediate mode instead of buffered)

## Code Reference

**Location**: `src/main/java/com/renderoptimizer/util/HudOverlay.java`

**Key Methods**:
```java
public static void render(DrawContext context)     // Called every frame
public static void toggle()                        // Toggle visibility (future)
public static boolean isVisible()                  // Query visibility status
```

**Event Hook** (in RenderOptimizerClient.java):
```java
HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
    HudOverlay.render(drawContext);
});
```

## Future Customization Options

Potential additions to config file:
```json
{
  "hudOverlay": {
    "enabled": true,
    "position": "top-left",      // top-left, top-right, bottom-left, bottom-right, center
    "opacity": 0.8,               // 0.0 - 1.0
    "scale": 1.0,                 // 0.5 - 2.0
    "showFps": true,
    "showQualityStatus": true,
    "showOptimizations": true,
    "showDistances": true
  }
}
```

---

**Current Version**: 1.0.0  
**Last Updated**: 2026-02-02
