package com.triantime.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/**
 * Shown when entering a world where trian-time is enabled (triantime.json enabled=true).
 * Warns about real motion sickness and offers three choices.
 */
public class TrianWarningScreen extends Screen {
	private static final String[] PARAGRAPHS = {
			"ВНИМАНИЕ! Раскрут в триан-время может вызвать РЕАЛЬНОЕ головокружение, тошноту, укачивание (motion sickness), дезориентацию, потерю равновесия, головную боль, напряжение глаз и усталость, а в редких случаях — эпилептические приступы/судороги при чувствительности к мельканию и быстрому вращению.",
			"Если тебе стало плохо — сразу останови время Часами триана (ПКМ), выйди из биома или из мира, отдохни. Не играй при плохом самочувствии.",
			"Кнопка «больше не спрашивать» отключает это предупреждение навсегда (настройка в config/triantime-client.properties)."
	};

	private Button understandButton;
	private Button dontAskButton;
	private Button exitButton;

	public TrianWarningScreen() {
		super(Component.literal("Trian-Time! — предупреждение"));
	}

	@Override
	protected void init() {
		int bw = Math.min(380, Math.max(220, this.width - 30));
		int bh = 20;
		int bx = (this.width - bw) / 2;
		int by = this.height - 78;
		this.understandButton = this.addRenderableWidget(Button.builder(
						Component.literal("Я понимаю риск и запускаю мир").withStyle(ChatFormatting.GREEN),
						b -> this.minecraft.setScreen(null))
				.bounds(bx, by, bw, bh).build());
		this.dontAskButton = this.addRenderableWidget(Button.builder(
						Component.literal("Я понимаю риск, и больше не спрашивать"),
						b -> {
							TrianWarningConfig.setSkipped();
							this.minecraft.setScreen(null);
						})
				.bounds(bx, by + 24, bw, bh).build());
		this.exitButton = this.addRenderableWidget(Button.builder(
						Component.literal("Выйти из мира").withStyle(ChatFormatting.RED),
						b -> exitWorld())
				.bounds(bx, by + 48, bw, bh).build());
	}

	private void exitWorld() {
		try {
			if (this.minecraft.getConnection() != null) {
				this.minecraft.disconnect(new TitleScreen());
			} else {
				this.minecraft.setScreen(new TitleScreen());
			}
		} catch (Throwable ignored) {
			try {
				this.minecraft.clearClientLevel(new TitleScreen());
			} catch (Throwable ignored2) {
			}
		}
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		// Own backdrop; no vanilla blurred menu background.
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fillGradient(0, 0, this.width, this.height, 0xF01A0A08, 0xF0101A0C);

		int panelW = Math.min(460, this.width - 16);
		int panelH = Math.min(260, this.height - 16);
		int px = (this.width - panelW) / 2;
		int py = (this.height - panelH) / 2;
		graphics.fill(px - 2, py - 2, px + panelW + 2, py + panelH + 2, 0xFF8A1F10);
		graphics.fill(px, py, px + panelW, py + panelH, 0xFF1E130C);

		int maxW = panelW - 20;
		int x = px + 10;
		int y = py + 8;
		graphics.drawCenteredString(this.font, "⚠ ВНИМАНИЕ! ⚠", this.width / 2, y, 0xFFFF4D4D);
		y += 16;

		for (String paragraph : PARAGRAPHS) {
			y += 2;
			y = drawWrapped(graphics, paragraph, x, y, maxW, 0xFFFFE08A);
		}

		super.render(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		// The player must choose one of the three buttons.
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return true;
	}

	private int drawWrapped(GuiGraphics graphics, String text, int x, int y, int maxWidth, int color) {
		if (text == null) {
			return y;
		}
		for (String paragraph : text.split("\n")) {
			StringBuilder line = new StringBuilder();
			for (String word : paragraph.split(" ")) {
				if (word.isEmpty()) {
					continue;
				}
				String candidate = line.length() == 0 ? word : line + " " + word;
				if (this.font.width(candidate) > maxWidth && line.length() > 0) {
					graphics.drawString(this.font, line.toString(), x, y, color, false);
					y += 10;
					line.setLength(0);
					line.append(word);
				} else {
					line.setLength(0);
					line.append(candidate);
				}
			}
			if (line.length() > 0) {
				graphics.drawString(this.font, line.toString(), x, y, color, false);
				y += 10;
			}
		}
		return y;
	}
}
