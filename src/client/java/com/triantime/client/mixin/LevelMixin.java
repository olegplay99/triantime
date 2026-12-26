package com.triantime.client.mixin;

import com.triantime.client.TrianVisual;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * World lighting: during trian-time the lightmap sky darkness is 3 (exactly the vanilla rainy-day value)
 * instead of 11 (night). So the world is dim like a rainy day, not dark like an evening.
 */
@Mixin(Level.class)
public abstract class LevelMixin {
	@Inject(method = "getSkyDarken()I", at = @At("HEAD"), cancellable = true)
	private void triantime$skyDarkenInt(CallbackInfoReturnable<Integer> cir) {
		if ((Object) this instanceof ClientLevel && TrianVisual.isActive()) {
			cir.setReturnValue(3);
		}
	}
}
