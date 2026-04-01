package com.gando.rainmod.config;

/**
 * User configuration.
 * <p>
 * Keep this data client-only and purely visual/audio (no gameplay).
 */
public class RainModConfig {
	public static RainModConfig defaults() {
		return new RainModConfig();
	}

	// Master feature toggles.
	public boolean enableParticles = true;
	public boolean enableSound = true;
	public boolean enableFog = true;

	/**
	 * A general intensity multiplier (particles density, sound volume, fog strength).
	 * Typically in range [0..2].
	 */
	public float intensity = 1.0f;

	// Particles
	public int baseParticlesPerTick = 18;
	public int maxParticlesPerTick = 90;
	public float particleScale = 0.55f;

	// Wind
	public float windStrength = 1.0f;
	public float windSpeed = 0.55f;

	// Fog
	public float fogStrength = 0.22f;

	// Sound
	public float soundVolume = 1.0f;
	public int soundRefreshTicks = 40;
	public float openPitch = 1.00f;
	public float coveredPitch = 0.86f;
	public float coveredVolumeMultiplier = 0.55f;
}

