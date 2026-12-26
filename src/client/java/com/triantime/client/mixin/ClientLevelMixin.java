package com.triantime.client.mixin;

import com.triantime.client.TrianVisual;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Visual tweak for trian-time: instead of the dark night/evening sky it should look like a rainy daytime —
 * not night-dark, but dimmed and greenish (the green comes from the Trian biomes' own sky/fog colours).
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
	/**
	 * New method on ClientLevel (overrides LevelTimeAccess.getTimeOfDay): during trian-time the sky is
	 * rendered as a daytime sky (sun high, no sunset glow), not as the night it actually is.
	 */
	public float getTimeOfDay(float partialTick) {
		if (TrianVisual.isActive()) {
			return 0.0F; // noon-like sun position -> bright-day sky gradient
		}
		ClientLevel self = (ClientLevel) (Object) this;
		return self.dimensionType().timeOfDay(self.getDayTime());
	}

	/** Sky brightness: 1.0 = clear day, 0.2 = night. 0.75 is exactly the vanilla "rainy day" value. */
	@Inject(method = "getSkyDarken(F)F", at = @At("RETURN"), cancellable = true)
	private void triantime$skyDarken(float partialTick, CallbackInfoReturnable<Float> cir) {
		if (TrianVisual.isActive()) {
			cir.setReturnValue(0.75F);
		}
	}

	/** Sky colour: keep the biome's green sky but dim it like an overcast/rainy day. */
	@Inject(method = "getSkyColor(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"), cancellable = true)
	private void triantime$skyColor(Vec3 cameraPos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
		if (TrianVisual.isActive()) {
			cir.setReturnValue(cir.getReturnValue().scale(0.8D));
		}
	}

	/** Clouds: heavy grey-green rain clouds instead of white ones. */
	@Inject(method = "getCloudColor(F)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"), cancellable = true)
	private void triantime$cloudColor(float partialTick, CallbackInfoReturnable<Vec3> cir) {
		if (TrianVisual.isActive()) {
			cir.setReturnValue(new Vec3(0.60D, 0.66D, 0.60D));
		}
	}
}
