package com.triantime;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/** The two biomes where trian-time manifests: Триджи (Trij) and Трипла (Tripla). */
public final class TrianBiomes {
	/** Триджи: only trian-time, never day or night. */
	public static final ResourceKey<Biome> TRIJ = ResourceKey.create(Registries.BIOME, TrianTime.id("trij"));
	/** Трипла: normal day, night, and trian-time in between. */
	public static final ResourceKey<Biome> TRIPLA = ResourceKey.create(Registries.BIOME, TrianTime.id("tripla"));

	private TrianBiomes() {
	}
}
