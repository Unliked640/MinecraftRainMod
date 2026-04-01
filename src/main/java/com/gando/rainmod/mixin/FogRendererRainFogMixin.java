package com.gando.rainmod.mixin;

import com.gando.rainmod.RainModClient;
import com.gando.rainmod.util.RainContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Subtle extra fog during rain for immersion.
 */
@Mixin(FogRenderer.class)
public final class FogRendererRainFogMixin {
	@ModifyReturnValue(
		method = "getFogColor(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/world/ClientWorld;IFZ)Lorg/joml/Vector4f;",
		at = @At("RETURN")
	)
	private Vector4f rainmod$applyRainFog(Vector4f fogColor, Camera camera, float tickProgress, ClientWorld world, int viewDistance, float skyDarkness, boolean thick) {
		if (!RainModClient.CONFIG.enableFog) return fogColor;

		float rainStrength = RainContext.getRainStrength(world, tickProgress);
		if (rainStrength <= 0.01f) return fogColor;

		var camPos = camera.getPos();
		boolean rainActive = RainContext.isRainAt(world, camPos.x, camPos.y, camPos.z, rainStrength);
		if (!rainActive) return fogColor;

		// Vector4f.w is the fog density component in the FogRenderer UBO.
		// Keep it subtle to avoid harsh/washed visuals and shader conflicts.
		float extra = RainModClient.CONFIG.fogStrength * rainStrength * 0.08f;
		fogColor.w = Math.min(1.0f, fogColor.w + extra);
		return fogColor;
	}
}

