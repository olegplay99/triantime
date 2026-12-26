package com.triantime;

import com.triantime.item.WatchItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** Items of Trian-Time!: the Trian Watch (triantime:watch) — a "deception" against trian-time. */
public final class ModItems {
	public static final Item WATCH = Registry.register(BuiltInRegistries.ITEM, TrianTime.id("watch"),
			new WatchItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

	public static final ResourceKey<CreativeModeTab> ITEM_GROUP_KEY =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, TrianTime.id("triantime"));

	public static final CreativeModeTab ITEM_GROUP = FabricItemGroup.builder()
			.icon(() -> new ItemStack(WATCH))
			.title(Component.translatable("itemGroup.triantime"))
			.displayItems((params, output) -> output.accept(WATCH))
			.build();

	private ModItems() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ITEM_GROUP_KEY, ITEM_GROUP);
	}
}
