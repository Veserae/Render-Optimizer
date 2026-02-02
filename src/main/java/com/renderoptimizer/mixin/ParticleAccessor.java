package com.renderoptimizer.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Particle.class)
public interface ParticleAccessor {
	@Accessor("x")
	double renderoptimizer$getX();

	@Accessor("y")
	double renderoptimizer$getY();

	@Accessor("z")
	double renderoptimizer$getZ();
}