package com.triantime;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Per-world switch for trian-time.
 * The player's choice in the lore book (page 7: Да / Нет) is remembered for the world
 * in {@code <world>/triantime.json}. Worlds without that file default to "disabled".
 */
public final class TrianState {
	private static volatile boolean enabled = false;
	private static volatile Boolean pendingChoice = null;

	private TrianState() {
	}

	public static boolean enabled() {
		return enabled;
	}

	/** Called by the lore screen when the player presses Да / Нет. */
	public static void setPendingChoice(boolean choice) {
		pendingChoice = choice;
	}

	public static void clearPendingChoice() {
		pendingChoice = null;
	}

	public static void onServerStarted(MinecraftServer server) {
		try {
			Path dir = server.getWorldPath(LevelResource.ROOT);
			Path file = dir.resolve("triantime.json");
			boolean value;
			if (Files.exists(file)) {
				String text = Files.readString(file, StandardCharsets.UTF_8).replace(" ", "");
				value = text.contains("\"enabled\":true");
			} else {
				Boolean choice = pendingChoice;
				value = choice != null && choice;
				Files.createDirectories(dir);
				Files.writeString(file, "{\"enabled\": " + value + "}\n", StandardCharsets.UTF_8);
				TrianTime.LOGGER.info("[Trian-Time] created {} with enabled={} (lore choice: {})", file, value, choice);
			}
			pendingChoice = null;
			enabled = value;
			TrianTime.LOGGER.info("[Trian-Time] world '{}' trian-time enabled = {}", server.getWorldData().getLevelName(), value);
		} catch (Throwable t) {
			enabled = false;
			TrianTime.LOGGER.warn("[Trian-Time] failed to read/write triantime.json", t);
		}
	}

	public static void onServerStopping(MinecraftServer server) {
		enabled = false;
		pendingChoice = null;
	}
}
