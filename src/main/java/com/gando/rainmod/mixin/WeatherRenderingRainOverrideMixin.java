package com.gando.rainmod.mixin;

import com.gando.rainmod.RainModClient;
import com.gando.rainmod.util.RainContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cancels vanilla rain precipitation rendering and rain ambience when our client-side system is enabled.
 */
@Mixin(WeatherRendering.class)
public final class WeatherRenderingRainOverrideMixin {
	@Inject(
		method = "renderPrecipitation(Lnet/minecraft/world/World;Lnet/minecraft/client/render/VertexConsumerProvider;IFLnet/minecraft/util/math/Vec3d;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void rainmod$cancelRainRender(World world, VertexConsumerProvider vertexConsumers, int ticks, float tickProgress, Vec3d pos, CallbackInfo ci) {
		if (!RainModClient.CONFIG.enableParticles) return;
		if (!(world instanceof ClientWorld clientWorld)) return;

		float rainStrength = RainContext.getRainStrength(clientWorld, tickProgress);
		boolean rainActive = RainContext.isRainAt(clientWorld, pos.x, pos.y, pos.z, rainStrength);
		if (!rainActive) return;

		ci.cancel();
	}

	@Inject(
		method = "addParticlesAndSound(Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/client/render/Camera;ILnet/minecraft/particle/ParticlesMode;)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void rainmod$cancelRainParticlesAndSound(ClientWorld world, Camera camera, int ticks, ParticlesMode particlesMode, CallbackInfo ci) {
		if (!RainModClient.CONFIG.enableSound) return;

		Vec3d camPos = camera.getPos();
		float rainStrength = RainContext.getRainStrength(world, 1.0f);
		boolean rainActive = RainContext.isRainAt(world, camPos.x, camPos.y, camPos.z, rainStrength);
		if (!rainActive) return;

		ci.cancel();
	}
}

