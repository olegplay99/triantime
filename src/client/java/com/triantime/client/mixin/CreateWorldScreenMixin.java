package com.triantime.client.mixin;

import com.triantime.client.TrianLoreScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The lore of Trian-Time! must be shown before every new world creation.
 * "Create New World" goes through {@code CreateWorldScreen.openFresh(...)}:
 * we intercept it and open our own lore book first. When the player finishes the book
 * (Да / Нет on the last page), the lore screen re-calls openFresh with bypassNextOpenFresh=true.
 */
@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenMixin {
	@Inject(method = "openFresh(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"), cancellable = true)
	private static void triantime$openFresh(Minecraft minecraft, Screen parent, CallbackInfo ci) {
		if (TrianLoreScreen.bypassNextOpenFresh) {
			TrianLoreScreen.bypassNextOpenFresh = false;
			return;
		}
		ci.cancel();
		minecraft.setScreen(new TrianLoreScreen(parent));
	}
}
