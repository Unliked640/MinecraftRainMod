package com.gando.rainmod;

import com.gando.rainmod.config.RainModConfig;
import com.gando.rainmod.config.RainModConfigManager;
import com.gando.rainmod.particles.RainParticleSpawner;
import com.gando.rainmod.particles.ThinRainParticleTypes;
import com.gando.rainmod.sound.RainSoundManager;
import com.gando.rainmod.util.RainContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;

/**
 * Client-only entrypoint.
 * <p>
 * This mod intentionally does not change server-side weather/state.
 */
public final class RainModClient implements ClientModInitializer {
	public static final String MOD_ID = "rainmod";

	public static RainModConfig CONFIG = RainModConfig.defaults();

	private static final RainParticleSpawner PARTICLE_SPAWNER = new RainParticleSpawner();
	private static final RainSoundManager SOUND_MANAGER = new RainSoundManager();

	@Override
	public void onInitializeClient() {
		CONFIG = RainModConfigManager.loadOrCreate(CONFIG);
		RainContext.updateConfig(CONFIG);

		ThinRainParticleTypes.bootstrap();

		ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
	}

	private void onClientTick(MinecraftClient client) {
		if (client.world == null || client.player == null) return;

		// Camera position is the best available approximation for “local immersion”.
		Camera camera = client.gameRenderer.getCamera();
		double camX = camera.getPos().x;
		double camY = camera.getPos().y;
		double camZ = camera.getPos().z;
		ClientWorld world = client.world;

		float rainStrength = RainContext.getRainStrength(world, 1.0f);
		boolean rainActive = RainContext.isRainAt(world, camX, camY, camZ, rainStrength);

		if (!rainActive) {
			// Ensure we stop our own sounds/particles when rain ends.
			SOUND_MANAGER.stopIfNeeded(client);
			return;
		}

		PARTICLE_SPAWNER.tick(world, camX, camY, camZ, rainStrength);
		SOUND_MANAGER.tick(client, world, camX, camY, camZ, rainStrength);
	}
}

