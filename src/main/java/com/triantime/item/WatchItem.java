package com.triantime.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Trian Watch (triantime:watch) — the "deception" of trian-time.
 * Right-click during trian-time to freeze time for yourself (you control your body and can move again);
 * right-click again and you spin once more. The logic lives in TrianManager#onUseItem.
 */
public class WatchItem extends Item {
	public WatchItem(Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
		tooltipComponents.add(Component.translatable(this.getDescriptionId() + ".tooltip1").withStyle(ChatFormatting.GRAY));
		tooltipComponents.add(Component.translatable(this.getDescriptionId() + ".tooltip2").withStyle(ChatFormatting.DARK_GREEN));
	}
}
