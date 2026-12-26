package com.triantime;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.BlockHitResult;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Server-side trian-time logic:
 *   - the trian window in the day cycle (after night, before day) for the Tripla biome;
 *   - Trij biome: trian-time is always on, there is never day or night;
 *   - every non-player creature in a trian biome during trian-time loses control and spins until trian-time stops;
 *   - right-click with a vanilla Clock during trian-time toggles "frozen time" for that player
 *     (the client stops spinning him; a second click makes him spin again).
 */
public final class TrianManager {
	/**
	 * The trian day cycle is 36000 ticks long:
	 *   0..24000     — the normal vanilla day/night cycle (untouched),
	 *   24000..36000 — trian-time, right after night and before day.
	 * Trian-time lasts 12000 ticks = as long as the day (10 minutes), and it does NOT replace the day or the night.
	 */
	public static final long CYCLE = 36000L;
	public static final long TRIAN_START = 24000L;
	public static final long TRIAN_END = 36000L;

	private static final String SPIN_TAG = "triantime_spinning";
	private static final float MOB_SPIN_DEGREES = 14.0F;

	private static final Map<UUID, Boolean> PLAYER_ACTIVE = new HashMap<>();
	private static final Set<UUID> FROZEN_PLAYERS = new HashSet<>();
	private static volatile boolean lastWindow = false;
	private static volatile boolean anySpinning = false;

	private TrianManager() {
	}

	public static void init() {
		ServerLifecycleEvents.SERVER_STARTED.register(TrianState::onServerStarted);
		ServerLifecycleEvents.SERVER_STOPPING.register(TrianState::onServerStopping);
		ServerTickEvents.END_WORLD_TICK.register(TrianManager::onWorldTick);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.getPlayer();
			FROZEN_PLAYERS.remove(player.getUUID());
			TrianNetworking.sendSync(player, TrianState.enabled(), false);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			UUID id = handler.getPlayer().getUUID();
			FROZEN_PLAYERS.remove(id);
			PLAYER_ACTIVE.remove(id);
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			FROZEN_PLAYERS.remove(newPlayer.getUUID());
			PLAYER_ACTIVE.remove(newPlayer.getUUID());
			TrianNetworking.sendSync(newPlayer, TrianState.enabled(), false);
		});
		UseItemCallback.EVENT.register(TrianManager::onUseItem);
		UseBlockCallback.EVENT.register(TrianManager::onUseBlock);
	}

	/** During trian-time you cannot fall asleep: beds refuse to work. */
	private static InteractionResult onUseBlock(Player player, Level world, InteractionHand hand, BlockHitResult hitResult) {
		if (!(world instanceof ServerLevel level) || !TrianState.enabled() || level.dimension() != Level.OVERWORLD) {
			return InteractionResult.PASS;
		}
		if (!isTrianWindow(level)) {
			return InteractionResult.PASS;
		}
		if (level.getBlockState(hitResult.getBlockPos()).getBlock() instanceof BedBlock) {
			player.displayClientMessage(Component.literal("Во время триан-времени уснуть нельзя!").withStyle(ChatFormatting.RED), true);
			return InteractionResult.FAIL;
		}
		return InteractionResult.PASS;
	}

	/** True while the overworld is in the trian slice of the 36000-tick day cycle. */
	public static boolean isTrianWindow(Level level) {
		long time = Math.floorMod(level.getDayTime(), CYCLE);
		return time >= TRIAN_START && time < TRIAN_END;
	}

	public static boolean isTrianBiome(Level level, Entity entity) {
		Holder<Biome> biome = level.getBiome(entity.blockPosition());
		return biome.is(TrianBiomes.TRIJ) || biome.is(TrianBiomes.TRIPLA);
	}

	/** Is trian-time active for this entity right now? (needs the world switch, the overworld, a trian biome, and the time window) */
	public static boolean isTrianActiveFor(Level level, Entity entity) {
		if (!TrianState.enabled() || level.dimension() != Level.OVERWORLD) {
			return false;
		}
		Holder<Biome> biome = level.getBiome(entity.blockPosition());
		if (biome.is(TrianBiomes.TRIJ)) {
			return true; // Trij: only trian-time, always
		}
		if (biome.is(TrianBiomes.TRIPLA)) {
			return isTrianWindow(level); // Tripla: day, night and trian in between
		}
		return false;
	}

	public static void onWorldTick(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}
		boolean enabled = TrianState.enabled();
		boolean window = isTrianWindow(level);
		boolean windowStarted = window && !lastWindow;
		boolean windowEnded = !window && lastWindow;
		lastWindow = window;

		// ---- creatures: lose control and spin during trian-time ----
		// Only one biome lookup per creature per tick; when trian-time is off and nothing is spinning we do nothing at all.
		if (enabled || anySpinning) {
			boolean stillSpinning = false;
			for (Entity entity : level.getAllEntities()) {
				if (!(entity instanceof LivingEntity living) || living instanceof Player) {
					continue; // players are spun client-side (see TrianTimeClient)
				}
				boolean spinning = living.getTags().contains(SPIN_TAG);
				boolean active = false;
				if (enabled) {
					Holder<Biome> biome = level.getBiome(living.blockPosition());
					active = biome.is(TrianBiomes.TRIJ) || (window && biome.is(TrianBiomes.TRIPLA));
				}
				if (active) {
					stillSpinning = true;
					if (!spinning) {
						living.addTag(SPIN_TAG);
						if (living instanceof Mob mob) {
							mob.setNoAi(true);
						}
					}
					spinEntity(living, MOB_SPIN_DEGREES);
				} else if (spinning) {
					living.removeTag(SPIN_TAG);
					if (living instanceof Mob mob) {
						mob.setNoAi(false);
					}
				}
			}
			anySpinning = stillSpinning;
		}

		// ---- players: action bar / title messages when trian-time starts or ends for them ----
		if (enabled || !PLAYER_ACTIVE.isEmpty()) {
			for (ServerPlayer player : level.players()) {
				boolean active = false;
				if (enabled) {
					Holder<Biome> biome = level.getBiome(player.blockPosition());
					active = biome.is(TrianBiomes.TRIJ) || (window && biome.is(TrianBiomes.TRIPLA));
				}
				Boolean previous = PLAYER_ACTIVE.put(player.getUUID(), active);
				if (active && !Boolean.TRUE.equals(previous)) {
					// Warning goes to the chat, not to the whole screen.
					player.displayClientMessage(Component.literal("ТРИАН-ВРЕМЯ! На улице порд: не холодно и не жарко, скорее... зелено.").withStyle(ChatFormatting.GREEN), false);
					player.displayClientMessage(Component.literal("Ты не контролируешь своё тело и не можешь двигаться! ПКМ Часами триана (или обычными часами) — остановить триан-время для себя.").withStyle(ChatFormatting.YELLOW), false);
				} else if (!active && Boolean.TRUE.equals(previous)) {
					player.displayClientMessage(Component.literal("Триан-время закончилось — ты снова владеешь своим телом.").withStyle(ChatFormatting.GREEN), true);
				}
			}
		}
		if (!enabled) {
			anySpinning = false;
		}
		if (windowEnded || windowStarted) {
			// kept for readability of the cycle
		}
	}

	private static boolean inBiome(Entity entity, net.minecraft.resources.ResourceKey<Biome> key) {
		return entity.level().getBiome(entity.blockPosition()).is(key);
	}

	private static void spinEntity(LivingEntity living, float degrees) {
		float yaw = living.getYRot() + degrees;
		living.setYRot(yaw);
		living.setYHeadRot(yaw);
		living.yBodyRot = yaw;
	}

	private static InteractionResultHolder<ItemStack> onUseItem(Player player, Level world, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean isWatch = stack.is(ModItems.WATCH);
		boolean isClock = stack.is(Items.CLOCK);
		if ((!isWatch && !isClock) || !(world instanceof ServerLevel level) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResultHolder.pass(stack);
		}
		if (!TrianState.enabled() || !isTrianActiveFor(level, player)) {
			return InteractionResultHolder.pass(stack);
		}
		if (serverPlayer.getCooldowns().isOnCooldown(stack.getItem())) {
			return InteractionResultHolder.pass(stack);
		}

		UUID id = serverPlayer.getUUID();
		boolean frozen;
		if (FROZEN_PLAYERS.contains(id)) {
			FROZEN_PLAYERS.remove(id);
			frozen = false;
		} else {
			FROZEN_PLAYERS.add(id);
			frozen = true;
		}
		TrianNetworking.sendSync(serverPlayer, true, frozen);

		if (frozen) {
			serverPlayer.displayClientMessage(Component.literal("Триан-время остановлено: ты контролируешь своё тело. Нажми часы ещё раз — и ты снова закрутишься!").withStyle(ChatFormatting.GREEN), false);
			level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
		} else {
			serverPlayer.displayClientMessage(Component.literal("Ты отпустил время... и снова крутишься!").withStyle(ChatFormatting.YELLOW), false);
			level.playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 0.8F);
		}
		serverPlayer.getCooldowns().addCooldown(stack.getItem(), 10);
		serverPlayer.swing(hand, true);
		return InteractionResultHolder.success(stack);
	}
}
