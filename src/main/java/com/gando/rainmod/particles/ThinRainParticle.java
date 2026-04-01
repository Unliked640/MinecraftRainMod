package com.gando.rainmod.particles;

import com.gando.rainmod.RainModClient;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;

/**
 * Lightweight, collision-aware rain drop.
 * <p>
 * On ground impact, spawns a splash particle.
 */
public class ThinRainParticle extends SpriteBillboardParticle {
	private static final float DRAG = 0.985f;

	public ThinRainParticle(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
		super(world, x, y, z, velocityX, velocityY, velocityZ);

		// “Thinner” drops: smaller billboard scale.
		float thickness = RainModClient.CONFIG.particleScale;
		this.scale = (0.028f * thickness) * (0.85f + this.random.nextFloat() * 0.35f);

		// Make it feel like a quick droplet streak.
		this.maxAge = 7 + this.random.nextInt(5);
		this.gravityStrength = 0.01f + this.random.nextFloat() * 0.01f;

		this.collidesWithWorld = true;
		this.setColor(0.78f, 0.82f, 0.95f);
		this.setAlpha(0.85f);
	}

	@Override
	public ParticleTextureSheet getType() {
		return ParticleTextureSheet.PARTICLE_SHEET_OPAQUE;
	}

	@Override
	public void tick() {
		// Lifetime
		this.age++;
		if (this.age >= this.maxAge) {
			this.markDead();
			return;
		}

		// Fade out near the end of life.
		float life = 1.0f - (float) this.age / (float) this.maxAge;
		this.setAlpha(0.18f + life * 0.85f);

		// Apply mild drag so sideways motion doesn’t explode.
		this.velocityX *= DRAG;
		this.velocityZ *= DRAG;

		// Basic gravity.
		this.velocityY -= this.gravityStrength;

		// Move + collide.
		this.move(this.velocityX, this.velocityY, this.velocityZ);

		// Impact splash.
		if (this.onGround) {
			// Use vanilla splash particles for correct “ground impact” visuals.
			this.world.addParticleClient(
				ParticleTypes.SPLASH,
				this.x, this.y, this.z,
				0.0, 0.02, 0.0
			);
			this.markDead();
		}
	}
}

