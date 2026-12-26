package com.triantime.client;

/**
 * Client-side visual state: is trian-time currently happening for the local player?
 * Used by the sky/light mixins to make trian-time look like a rainy (but not night-dark) day.
 */
public final class TrianVisual {
	private static volatile boolean active = false;

	private TrianVisual() {
	}

	public static boolean isActive() {
		return active;
	}

	public static void setActive(boolean value) {
		active = value;
	}
}
