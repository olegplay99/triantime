package com.triantime;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Syncs "trian-time enabled in this world" and "this player has frozen time with a clock" to the client. */
public final class TrianNetworking {
	private TrianNetworking() {
	}

	public record SyncPayload(boolean enabled, boolean frozen) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<SyncPayload> TYPE =
				new CustomPacketPayload.Type<>(TrianTime.id("sync"));

		public static final StreamCodec<RegistryFriendlyByteBuf, SyncPayload> CODEC = StreamCodec.composite(
				ByteBufCodecs.BOOL, SyncPayload::enabled,
				ByteBufCodecs.BOOL, SyncPayload::frozen,
				SyncPayload::new
		);

		@Override
		public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public static void registerPayloads() {
		PayloadTypeRegistry.playS2C().register(SyncPayload.TYPE, SyncPayload.CODEC);
	}

	public static void sendSync(ServerPlayer player, boolean enabled, boolean frozen) {
		try {
			ServerPlayNetworking.send(player, new SyncPayload(enabled, frozen));
		} catch (Throwable t) {
			TrianTime.LOGGER.warn("[Trian-Time] couldn't send sync payload", t);
		}
	}
}
