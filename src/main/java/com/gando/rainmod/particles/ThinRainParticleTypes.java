package com.gando.rainmod.particles;

import com.gando.rainmod.RainModClient;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registers the custom particle type and its factory.
 */
public final class ThinRainParticleTypes {
	public static final Identifier THIN_RAIN_ID = Identifier.of(RainModClient.MOD_ID, "thin_rain");
	public static final ThinRainParticleType THIN_RAIN = new ThinRainParticleType();

	private ThinRainParticleTypes() {}

	public static void bootstrap() {
		Registry.register(Registries.PARTICLE_TYPE, THIN_RAIN_ID, THIN_RAIN);

		ParticleFactoryRegistry.getInstance().register(THIN_RAIN, (FabricSpriteProvider provider) -> new ThinRainParticleFactory(provider));
	}

	private static final class ThinRainParticleFactory implements ParticleFactory<SimpleParticleType> {
		private final FabricSpriteProvider provider;

		private ThinRainParticleFactory(FabricSpriteProvider provider) {
			this.provider = provider;
		}

		@Override
		public net.minecraft.client.particle.Particle createParticle(SimpleParticleType parameters, ClientWorld world, double x, double y,
																	   double z, double velocityX, double velocityY, double velocityZ) {
			ThinRainParticle particle = new ThinRainParticle(world, x, y, z, velocityX, velocityY, velocityZ);
			particle.setSpriteForAge(provider);
			return particle;
		}
	}
}

