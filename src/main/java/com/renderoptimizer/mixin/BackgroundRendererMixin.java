package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Optimizes fog rendering calculations.
 * Note: Disabled - BackgroundRenderer structure differs in this Minecraft version.
 */
@Mixin(Camera.class)
public class BackgroundRendererMixin {
	// Fog optimization disabled for compatibility
}
