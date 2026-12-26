package com.triantime.client;

import com.triantime.TrianBiomes;
import com.triantime.TrianManager;
import com.triantime.TrianNetworking;
import com.triantime.TrianTime;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public class TrianTimeClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger(TrianTime.MOD_ID + "-client");

	/** Base spin speed in degrees per client tick (20 ticks/s). */
	private static final float BASE_SPIN_DEGREES = 14.0F;
	/** Every 5 seconds (100 ticks) of continuous spinning the spin gets 15% stronger... */
	private static final int SPIN_STEP_TICKS = 100;
	private static final float SPIN_STEP_BONUS = 0.15F;
	/** ...up to x6 (84 degrees/tick, over 4 turns per second). */
	private static final float MAX_SPIN_MULTIPLIER = 6.0F;
	/** 5 minutes of continuous spinning without stopping -> you take off like a helicopter. */
	private static final int HELICOPTER_TICKS = 6000;
	/** How high the helicopter takes you above the takeoff point (blocks). */
	private static final double HELICOPTER_HEIGHT = 20.0D;
	private static final double HELICOPTER_RISE_SPEED = 0.35D;
	private static final double LANDING_SPEED = -0.12D;

	/** Position the player is locked to while trian-time spins him (body movement is impossible). */
	private static boolean locked = false;
	private static double lockX = 0.0D;
	private static double lockZ = 0.0D;

	/** Continuous spinning time (client ticks) — resets whenever the spin stops. */
	private static int spinTicks = 0;
	private static int lastAnnouncedStep = 0;

	/** Helicopter state: rising/hovering while spinning, then gently landing when the spin ends. */
	private static boolean helicopter = false;
	private static double heliTargetY = 0.0D;
	private static boolean landing = false;

	@Override
	public void onInitializeClient() {
		// Remember that we are joining a world right now (the warning is shown once per world entry, not on respawn).
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			TrianClientState.justJoined = true;
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			TrianClientState.justJoined = false;
			TrianClientState.pendingWarning = false;
			TrianClientState.enabled = false;
			TrianClientState.frozen = false;
		});

		ClientPlayNetworking.registerGlobalReceiver(TrianNetworking.SyncPayload.TYPE, (payload, context) ->
				context.client().execute(() -> {
					TrianClientState.enabled = payload.enabled();
					TrianClientState.frozen = payload.frozen();
					if (payload.enabled() && TrianClientState.justJoined) {
						TrianClientState.justJoined = false;
						TrianClientState.pendingWarning = true;
					}
				}));
		ClientTickEvents.END_CLIENT_TICK.register(TrianTimeClient::onClientTick);
		LOGGER.info("Trian-Time! client ready.");
	}

	/** Shows the motion-sickness warning when the world has finished loading, unless "больше не спрашивать" was chosen. */
	private static void checkWarning(Minecraft client) {
		if (TrianClientState.pendingWarning && client.player != null && client.level != null && client.screen == null) {
			TrianClientState.pendingWarning = false;
			if (!TrianWarningConfig.isSkipped()) {
				client.setScreen(new TrianWarningScreen());
			}
		}
	}

	private static void onClientTick(Minecraft client) {
		checkWarning(client);
		LocalPlayer player = client.player;
		if (player == null || client.level == null) {
			TrianVisual.setActive(false);
			resetSpinState();
			landing = false;
			return;
		}

		boolean active = false;
		if (TrianClientState.enabled && client.level.dimension() == Level.OVERWORLD && !player.isSpectator()) {
			Holder<Biome> biome = client.level.getBiome(player.blockPosition());
			active = biome.is(TrianBiomes.TRIJ)
					|| (biome.is(TrianBiomes.TRIPLA) && TrianManager.isTrianWindow(client.level));
		}
		// The sky / light mixins read this flag (rainy-day look instead of night darkness).
		TrianVisual.setActive(active);

		// Paused (pause menu, warning screen, etc.): neither spin nor advance the spin/acceleration timer.
		if (client.isPaused()) {
			return;
		}

		if (active && !TrianClientState.frozen && !player.isDeadOrDying()) {
			spinTicks++;
			int steps = spinTicks / SPIN_STEP_TICKS;
			float multiplier = Math.min(1.0F + SPIN_STEP_BONUS * steps, MAX_SPIN_MULTIPLIER);
			spinPlayer(player, BASE_SPIN_DEGREES * multiplier);

			// Body is out of control: no walking, no jumping, no sliding.
			player.setSprinting(false);
			if (!locked) {
				lockX = player.getX();
				lockZ = player.getZ();
				locked = true;
			}
			if (player.input != null) {
				player.input.forwardImpulse = 0.0F;
				player.input.leftImpulse = 0.0F;
				player.input.jumping = false;
			}

			// Announce every +5 seconds of spinning.
			if (steps > lastAnnouncedStep && spinTicks < HELICOPTER_TICKS) {
				lastAnnouncedStep = steps;
				player.displayClientMessage(Component.literal("Раскрут усилился! x" + String.format(Locale.ROOT, "%.2f", multiplier)).withStyle(ChatFormatting.GREEN), true);
			}

			if (spinTicks >= HELICOPTER_TICKS) {
				helicopterFly(player);
			} else {
				// Grounded spin: hold the position, only gravity is allowed vertically until the ground stops it.
				double dy = player.getDeltaMovement().y;
				if (player.onGround()) {
					dy = 0.0D;
				}
				player.setDeltaMovement(0.0D, dy, 0.0D);
				player.setPos(lockX, player.getY(), lockZ);
			}
		} else {
			// The spin stopped (frozen with a watch, left the trian biome, trian-time ended...).
			boolean wasHelicopter = helicopter;
			resetSpinState();
			if (wasHelicopter && !player.onGround() && !player.isSpectator() && !player.getAbilities().flying) {
				landing = true;
			}
		}

		// Gentle helicopter landing after the effect ends, so the fall never hurts or kills.
		if (landing) {
			if (player.onGround() || player.isSpectator() || player.getAbilities().flying || player.isDeadOrDying()) {
				landing = false;
			} else {
				player.fallDistance = 0.0F;
				player.setDeltaMovement(0.0D, LANDING_SPEED, 0.0D);
			}
		}
	}

	/** Spins the camera and the whole player. */
	private static void spinPlayer(LocalPlayer player, float degrees) {
		player.setYRot(player.getYRot() + degrees);
		player.yRotO += degrees;
		player.setYHeadRot(player.getYRot());
		player.yHeadRotO += degrees;
		player.yBodyRot = player.getYRot();
		player.yBodyRotO += degrees;
	}

	/** 5 minutes of non-stop spinning: take off like a helicopter and hover in the air. */
	private static void helicopterFly(LocalPlayer player) {
		if (!helicopter) {
			helicopter = true;
			heliTargetY = player.getY() + HELICOPTER_HEIGHT;
			player.displayClientMessage(Component.literal("Ты крутился 5 минут без остановки — и взлетел как вертолёт!").withStyle(ChatFormatting.GOLD), false);
		}
		player.fallDistance = 0.0F;
		if (player.getY() < heliTargetY - 0.05D) {
			// Rising like a helicopter on its rotor.
			player.setDeltaMovement(0.0D, HELICOPTER_RISE_SPEED, 0.0D);
		} else {
			// Hovering in the air, still spinning.
			player.setPos(lockX, heliTargetY, lockZ);
			player.setDeltaMovement(0.0D, 0.0D, 0.0D);
		}
	}

	private static void resetSpinState() {
		spinTicks = 0;
		lastAnnouncedStep = 0;
		helicopter = false;
		locked = false;
	}
}
