package com.gando.rainmod.util;

import com.gando.rainmod.config.RainModConfig;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;

/**
 * Shared “client rain state” helpers used by tick logic and mixins.
 * <p>
 * This mod is client-only: server weather state is never changed.
 */
public final class RainContext {
	private static RainModConfig config = RainModConfig.defaults();

	private static long cachedWorldTime = Long.MIN_VALUE;
	private static long cachedBlockKey = Long.MIN_VALUE;
	private static boolean cachedIsRain = false;

	private RainContext() {}

	public static void updateConfig(RainModConfig newConfig) {
		if (newConfig != null) {
			config = newConfig;
		}
	}

	public static float getRainStrength(ClientWorld world, float tickDelta) {
		// Vanilla rain strength smoothly blends in/out on the client.
		return world.getRainGradient(tickDelta);
	}

	/**
	 * Returns true only when rain is the precipitation type at the local camera position.
	 * This avoids breaking snow rendering in cold biomes.
	 */
	public static boolean isRainAt(ClientWorld world, double camX, double camY, double camZ, float rainStrength) {
		if (rainStrength <= 0.01f) return false;

		BlockPos pos = BlockPos.ofFloored(camX, camY, camZ);
		long worldTime = world.getTime();
		long key = pos.asLong();

		if (worldTime == cachedWorldTime && key == cachedBlockKey) {
			return cachedIsRain;
		}

		Biome.Precipitation precipitation = world.getBiome(pos).value().getPrecipitation(pos, world.getSeaLevel());
		cachedWorldTime = worldTime;
		cachedBlockKey = key;
		cachedIsRain = precipitation == Biome.Precipitation.RAIN;
		return cachedIsRain;
	}

	/**
	 * Lightweight wind simulation (deterministic per world time/seed).
	 * Used for sideways rain drift and directional sound illusion.
	 */
	public static Vec3d getWindVector(ClientWorld world) {
		// Angle changes over time; seed makes different worlds feel distinct.
		double time = world.getTime();
		double pseudoSeed = world.getRegistryKey().getValue().hashCode();
		double angle = (time * (0.00008 * config.windSpeed) + pseudoSeed * 0.0000017) * Math.PI * 2.0;
		double x = Math.cos(angle);
		double z = Math.sin(angle);
		return new Vec3d(x, 0.0, z);
	}

	/**
	 * Estimate “under cover” factor for muffling rain ambience.
	 * <p>
	 * Returns 1.0 for open sky, 0.0 when likely under an opaque structure overhead.
	 */
	public static float computeCoverFactor(ClientWorld world, double x, double y, double z) {
		// Sample a few blocks above the camera eye position.
		int samples = 6;
		int opaque = 0;

		double[] offsets = new double[] {-0.8, -0.2, 0.2, 0.8};
		int idx = 0;

		for (double ox : offsets) {
			for (double oz : offsets) {
				// Spread checks vertically too.
				double yCheck = y + 1.5 + (idx % 3) * 1.7;
				BlockPos checkPos = BlockPos.ofFloored(x + ox, yCheck, z + oz);

				if (world.isChunkLoaded(checkPos.getX() >> 4, checkPos.getZ() >> 4)) {
					if (world.getBlockState(checkPos).isOpaqueFullCube()) {
						opaque++;
					}
				}

				idx++;
				if (idx >= samples) break;
			}
			if (idx >= samples) break;
		}

		return 1.0f - (opaque / (float) samples);
	}
}

