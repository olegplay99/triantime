package com.triantime;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TrianTime implements ModInitializer {
	public static final String MOD_ID = "triantime";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.register();
		TrianNetworking.registerPayloads();
		TrianManager.init();
		LOGGER.info("Trian-Time! loaded: the third time of day is waiting...");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
