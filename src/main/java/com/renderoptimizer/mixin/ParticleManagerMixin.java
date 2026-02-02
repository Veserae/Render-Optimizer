package com.renderoptimizer.mixin;

import com.renderoptimizer.RenderOptimizerClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
	private int particlesThisFrame = 0;
	
	/**
	 * Limit particle rendering per frame to prevent FPS drops in particle-heavy scenes
	 */
	@Inject(method = "tick()V", at = @At("HEAD"))
	private void resetParticleCounter(CallbackInfo ci) {
		particlesThisFrame = 0;
	}
	
	@Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
	private void limitParticles(Particle particle, CallbackInfo ci) {
		if (!RenderOptimizerClient.getConfig().enableParticleOptimization) {
			return;
		}

		if (RenderOptimizerClient.getConfig().enableParticleDistanceCulling) {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client != null && client.gameRenderer != null && client.gameRenderer.getCamera() != null) {
				CameraAccessor cameraAccessor = (CameraAccessor) client.gameRenderer.getCamera();
				Vec3d camPos = cameraAccessor.renderoptimizer$getPos();
				ParticleAccessor accessor = (ParticleAccessor) particle;
				double dx = accessor.renderoptimizer$getX() - camPos.x;
				double dy = accessor.renderoptimizer$getY() - camPos.y;
				double dz = accessor.renderoptimizer$getZ() - camPos.z;
				double distanceSq = dx * dx + dy * dy + dz * dz;
				int maxDistance = RenderOptimizerClient.getConfig().particleRenderDistance;
				double maxDistanceSq = (double) maxDistance * maxDistance;
				if (distanceSq > maxDistanceSq) {
					ci.cancel();
					return;
				}
			}
		}
		
		particlesThisFrame++;
		int maxParticles = RenderOptimizerClient.getConfig().maxParticlesPerFrame;
		
		if (particlesThisFrame > maxParticles) {
			ci.cancel();
		}
	}
}
