package com.triantime.client;

/** Client-side copy of the server state (synced by {@code TrianNetworking.SyncPayload}). */
public final class TrianClientState {
	public static volatile boolean enabled = false;
	public static volatile boolean frozen = false;

	/** Set when the client starts joining a world; used to show the motion-sickness warning only on world entry. */
	public static volatile boolean justJoined = false;
	/** Waiting for the world to finish loading to show the warning screen. */
	public static volatile boolean pendingWarning = false;

	private TrianClientState() {
	}
}
