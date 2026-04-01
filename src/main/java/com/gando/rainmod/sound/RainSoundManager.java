package com.gando.rainmod.sound;

import com.gando.rainmod.RainModClient;
import com.gando.rainmod.util.RainContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/**
 * Plays replaced, directional rain ambience (client-side only).
 * <p>
 * Vanilla rain ambience is suppressed by mixins when this system is enabled.
 */
public final class RainSoundManager {
	private static final int RAIN_SOUND_RADIUS_Y_OFFSET = 0;

	private final net.minecraft.util.math.random.Random random = net.minecraft.util.math.random.Random.create();

	private boolean soundsActive = false;
	private long lastRefreshWorldTime = Long.MIN_VALUE;

	public void tick(MinecraftClient client, ClientWorld world, double camX, double camY, double camZ, float rainStrength) {
		if (!RainModClient.CONFIG.enableSound) return;
		if (rainStrength <= 0.001f) return;
		if (client.getSoundManager() == null) return;

		long time = world.getTime();
		long refreshEvery = Math.max(5, RainModClient.CONFIG.soundRefreshTicks);

		// Refresh only every N ticks to avoid frequent sound restarts.
		if (time == lastRefreshWorldTime) return;
		if ((time % refreshEvery) != 0 && soundsActive) return;

		refresh(client, world, camX, camY, camZ, rainStrength);
		lastRefreshWorldTime = time;
		soundsActive = true;
	}

	public void stopIfNeeded(MinecraftClient client) {
		if (!soundsActive) return;
		soundsActive = false;

		// Stop both vanilla rain events (we only play our replacements).
		client.getSoundManager().stopSounds(Registries.SOUND_EVENT.getId(SoundEvents.WEATHER_RAIN), SoundCategory.WEATHER);
		client.getSoundManager().stopSounds(Registries.SOUND_EVENT.getId(SoundEvents.WEATHER_RAIN_ABOVE), SoundCategory.WEATHER);
	}

	private void refresh(MinecraftClient client, ClientWorld world, double camX, double camY, double camZ, float rainStrength) {
		float intensity = RainModClient.CONFIG.intensity;
		float strength = rainStrength * intensity;

		// Open areas sound louder; under cover gets muffled.
		float coverFactor = RainContext.computeCoverFactor(world, camX, camY, camZ); // [0..1], 1=open

		float openVolume = RainModClient.CONFIG.soundVolume * strength * coverFactor;
		float coveredVolume = RainModClient.CONFIG.soundVolume * strength * (1.0f - coverFactor) * RainModClient.CONFIG.coveredVolumeMultiplier;

		float openPitch = RainModClient.CONFIG.openPitch;
		float coveredPitch = RainModClient.CONFIG.coveredPitch;

		// Stop old loops before starting new ones.
		client.getSoundManager().stopSounds(Registries.SOUND_EVENT.getId(SoundEvents.WEATHER_RAIN), SoundCategory.WEATHER);
		client.getSoundManager().stopSounds(Registries.SOUND_EVENT.getId(SoundEvents.WEATHER_RAIN_ABOVE), SoundCategory.WEATHER);

		Vec3d wind = RainContext.getWindVector(world);
		Vec3d perp = new Vec3d(-wind.z, 0.0, wind.x);

		// Directional sound illusion: place sound sources offset from the camera.
		double y = camY + 0.4;

		// Open: play WEATHER_RAIN_ABOVE with louder volume “in the wind direction”.
		if (openVolume > 0.001f) {
			playLoop(
				client,
				Registries.SOUND_EVENT.getId(SoundEvents.WEATHER_RAIN_ABOVE),
				SoundCategory.WEATHER,
				openVolume,
				openPitch,
				camX + wind.x * 12.0 + perp.x * 4.0 + random.nextDouble() * 1.5,
				y + random.nextDouble() * 0.2 + RAIN_SOUND_RADIUS_Y_OFFSET,
				camZ + wind.z * 12.0 + perp.z * 4.0 + random.nextDouble() * 1.5
			);
		}

		// Covered: quieter/muffled WEATHER_RAIN placed closer to the camera.
		if (coveredVolume > 0.001f) {
			playLoop(
				client,
				Registries.SOUND_EVENT.getId(SoundEvents.WEATHER_RAIN),
				SoundCategory.WEATHER,
				coveredVolume,
				coveredPitch,
				camX - wind.x * 6.0 + random.nextDouble() * 2.0,
				y,
				camZ - wind.z * 6.0 + random.nextDouble() * 2.0
			);
		}
	}

	private void playLoop(MinecraftClient client, net.minecraft.util.Identifier soundId, SoundCategory category, float volume, float pitch, double x, double y, double z) {
		int repeatDelay = Math.max(1, RainModClient.CONFIG.soundRefreshTicks);

		PositionedSoundInstance instance = new PositionedSoundInstance(
			soundId,
			category,
			volume,
			pitch,
			random,
			true,
			repeatDelay,
			SoundInstance.AttenuationType.LINEAR,
			x,
			y,
			z,
			false
		);
		client.getSoundManager().play(instance);
	}
}

