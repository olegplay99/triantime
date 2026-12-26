package com.triantime.mixin;

import com.triantime.TrianManager;
import com.triantime.TrianState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Sleeping in a bed must wake the player up right before trian-time starts instead of skipping
 * straight to the next morning day.
 *
 * Vanilla (ServerLevel.tick): when everyone is asleep it does
 *     long l = dayTime + 24000L; setDayTime(l - l % 24000L);
 * With the trian day cycle (36000 ticks: 0..24000 vanilla day/night, 24000..36000 trian-time)
 * we redirect that setDayTime call so the wake-up lands exactly on the trian-time start (phase 24000).
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
	@Redirect(
			method = "tick(Ljava/util/function/BooleanSupplier;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V")
	)
	private void triantime$wakeBeforeTrian(ServerLevel self, long vanillaWakeTime) {
		long wake = vanillaWakeTime;
		if (TrianState.enabled() && self.dimension() == Level.OVERWORLD) {
			long now = self.getDayTime();
			long phase = Math.floorMod(now, TrianManager.CYCLE);
			long delta = Math.floorMod(TrianManager.TRIAN_START - phase, TrianManager.CYCLE);
			if (delta == 0L) {
				delta = TrianManager.CYCLE;
			}
			wake = now + delta;
		}
		self.setDayTime(wake);
	}
}
