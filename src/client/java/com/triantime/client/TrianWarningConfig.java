package com.triantime.client;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Remembers the player's choice "Я понимаю риск, и больше не спрашивать" between game sessions.
 * Stored in config/triantime-client.properties.
 */
public final class TrianWarningConfig {
	private static Boolean cachedSkip = null;

	private TrianWarningConfig() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("triantime-client.properties");
	}

	public static boolean isSkipped() {
		if (cachedSkip == null) {
			boolean value = false;
			try {
				Path file = file();
				if (Files.exists(file)) {
					for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
						String trimmed = line.trim();
						if (trimmed.startsWith("skipWarning=")) {
							value = trimmed.substring("skipWarning=".length()).trim().equalsIgnoreCase("true");
						}
					}
				}
			} catch (Throwable ignored) {
			}
			cachedSkip = value;
		}
		return cachedSkip;
	}

	public static void setSkipped() {
		cachedSkip = true;
		try {
			Path file = file();
			Files.createDirectories(file.getParent());
			Files.writeString(file, "skipWarning=true\n", StandardCharsets.UTF_8);
		} catch (Throwable ignored) {
		}
	}
}
