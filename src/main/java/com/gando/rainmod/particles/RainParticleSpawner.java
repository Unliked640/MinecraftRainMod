package com.gando.rainmod.particles;

import com.gando.rainmod.RainModClient;
import com.gando.rainmod.util.RainContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

/**
 * Spawns thin rain drops (client-only) with directional drift and splash-on-impact.
 */
public final class RainParticleSpawner {
	private final Random random = new Random();
	private double spawnCarry = 0.0;

	public void tick(ClientWorld world, double camX, double camY, double camZ, float rainStrength) {
		if (!RainModClient.CONFIG.enableParticles) return;

		// If the client reports almost no rain, avoid spawning.
		if (rainStrength <= 0.001f) return;

		// Wind is derived from the world time/seed and made deterministic per session.
		Vec3d wind = RainContext.getWindVector(world);

		double intensity = RainModClient.CONFIG.intensity;
		double desired = RainModClient.CONFIG.baseParticlesPerTick * intensity * rainStrength;
		spawnCarry += desired;

		int toSpawn = (int) Math.min(RainModClient.CONFIG.maxParticlesPerTick, Math.floor(spawnCarry));
		if (toSpawn <= 0) return;
		spawnCarry -= toSpawn;

		// Spawn volume: a centered box around the camera.
		// Keep it tight to avoid wasting particles that are outside the view.
		double halfRange = 28.0;
		double yMin = camY + 6.0;
		double yMax = camY + 26.0;

		float windStrength = RainModClient.CONFIG.windStrength;

		for (int i = 0; i < toSpawn; i++) {
			double x = camX + (random.nextDouble() * 2.0 - 1.0) * halfRange;
			double z = camZ + (random.nextDouble() * 2.0 - 1.0) * halfRange;
			double y = yMin + random.nextDouble() * (yMax - yMin);

			// Directional rain: sideways drift (x/z) + downward velocity.
			double sideways = (0.04 + random.nextDouble() * 0.16) * windStrength * (0.35 + rainStrength);
			double vx = wind.x * sideways;
			double vz = wind.z * sideways;
			double vy = -(0.52 + random.nextDouble() * 0.48);

			// Client-only spawn.
			world.addParticleClient(ThinRainParticleTypes.THIN_RAIN, x, y, z, vx, vy, vz);
		}
	}
}

