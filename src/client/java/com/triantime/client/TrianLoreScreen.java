package com.triantime.client;

import com.triantime.TrianState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The lore book of Trian-Time! — a separate mod menu shown before every new world creation.
 * 7 pages (5 pages + volume 2 with 2 more pages); the last page asks "Ты готов к магоприключениям?"
 * and offers Да (add trian-time and its biomes to the world) / Нет (do not add).
 */
public class TrianLoreScreen extends Screen {
	/** Set right before re-calling CreateWorldScreen.openFresh so the mixin lets the vanilla flow through. */
	public static boolean bypassNextOpenFresh = false;

	private static final ResourceLocation TEX_MOON = ResourceLocation.fromNamespaceAndPath("triantime", "textures/gui/lore/moon.png");
	private static final ResourceLocation TEX_SUN = ResourceLocation.fromNamespaceAndPath("triantime", "textures/gui/lore/sun.png");
	private static final ResourceLocation TEX_TRIAN = ResourceLocation.fromNamespaceAndPath("triantime", "textures/gui/lore/trian.png");

	private static final String[] PAGES = {
			"Как ты знаешь, в майнкрафте есть 2 типа времени: день и ночь.\n\nНо ты знал, что есть третье?",
			"Ночью светит луна, а днём — солнце.\n\nНо что светит в третий период времени?",
			"Триан-время — это время после ночи и перед днём, но в обычных биомах оно не проявляется.",
			"В триан-время на улице не так холодно, но и не так жарко (называется порд), и не так светло, но и не так темно, скорее... зелено??\n\nВсе существа в триан-время не могут контролировать своим телом и крутятся до остановки триан-времени.\n\nНо почему всё это происходит только в 2 биомах?",
			"Всё, что происходит в триан-время, проявляется только в двух биомах: Триджи и Трипла.\n\nВ биоме Триджи всегда только триан-время, и ни дня, ни ночи.\n\nВ Трипла есть день, ночь и триан.\n\nВ этих биомах всегда всё зелено, нету тени.",
			"Обманки триан-времени.\n\nДля остановки триан-времени и контролирования своим телом в биомах триана воспользуйтесь Часами триана (или обычными часами).\n\nНажмите ПКМ, держа часы в триан-время, и вы сможете контролировать своим телом. Нажмите ещё раз — и... вы опять крутитесь.",
			"Ты готов к магоприключениям?"
	};
	private static final int LAST_PAGE = PAGES.length - 1;

	private static final int COL_BACKDROP_TOP = 0xF0081A10;
	private static final int COL_BACKDROP_BOTTOM = 0xF00B2A18;
	private static final int COL_BOOK_BORDER = 0xFF16351F;
	private static final int COL_BOOK_PAGE = 0xFFEAF4D9;
	private static final int COL_PAGE_SHADOW = 0x55203820;
	private static final int COL_TITLE = 0xFF1B5E20;
	private static final int COL_TEXT = 0xFF1B2E1F;
	private static final int COL_TEXT_SOFT = 0xFF3C5A41;
	private static final int COL_VOLUME = 0xFF4E7A55;

	private final Screen parent;
	private int page = 0;
	private Button backButton;
	private int bookX;
	private int bookY;
	private int bookW;
	private int bookH;

	public TrianLoreScreen(Screen parent) {
		super(Component.literal("Trian-Time!"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.bookW = Math.min(360, this.width - 20);
		this.bookH = Math.min(240, this.height - 20);
		this.bookX = (this.width - this.bookW) / 2;
		this.bookY = (this.height - this.bookH) / 2;
		int navY = this.bookY + this.bookH - 26;

		this.backButton = this.addRenderableWidget(Button.builder(Component.literal("< Назад"), b -> goBack())
				.bounds(this.bookX + 10, navY, 70, 20).build());

		if (this.page < LAST_PAGE) {
			this.addRenderableWidget(Button.builder(Component.literal("Далее >"), b -> goNext())
					.bounds(this.bookX + this.bookW - 80, navY, 70, 20).build());
		} else {
			int bw = 96;
			int centerX = this.width / 2;
			this.addRenderableWidget(Button.builder(Component.literal("Да").withStyle(ChatFormatting.GREEN), b -> finish(true))
					.bounds(centerX - bw - 6, navY, bw, 20).build());
			this.addRenderableWidget(Button.builder(Component.literal("Нет").withStyle(ChatFormatting.RED), b -> finish(false))
					.bounds(centerX + 6, navY, bw, 20).build());
		}
	}

	private void goBack() {
		if (this.page > 0) {
			this.page--;
			this.rebuildWidgets();
		} else {
			onClose();
		}
	}

	private void goNext() {
		if (this.page < LAST_PAGE) {
			this.page++;
			this.rebuildWidgets();
		}
	}

	private void finish(boolean addTrian) {
		TrianState.setPendingChoice(addTrian);
		bypassNextOpenFresh = true;
		CreateWorldScreen.openFresh(this.minecraft, this.parent);
	}

	@Override
	public void onClose() {
		TrianState.clearPendingChoice();
		this.minecraft.setScreen(this.parent != null ? this.parent : new TitleScreen());
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		// Vanilla Screen.render() would draw the blurred panorama/menu background ON TOP of our book
		// (we draw the book before calling super.render), so we disable it: we paint our own backdrop.
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		// Backdrop
		graphics.fillGradient(0, 0, this.width, this.height, COL_BACKDROP_TOP, COL_BACKDROP_BOTTOM);

		// Book: border + drop shadow + page
		graphics.fill(this.bookX + 3, this.bookY + 3, this.bookX + this.bookW + 3, this.bookY + this.bookH + 3, COL_PAGE_SHADOW);
		graphics.fill(this.bookX - 3, this.bookY - 3, this.bookX + this.bookW + 3, this.bookY + this.bookH + 3, COL_BOOK_BORDER);
		graphics.fill(this.bookX, this.bookY, this.bookX + this.bookW, this.bookY + this.bookH, COL_BOOK_PAGE);

		int centerX = this.width / 2;
		int contentX = this.bookX + 14;
		int contentW = this.bookW - 28;
		int y = this.bookY + 8;

		// Header
		graphics.drawCenteredString(this.font, "TRIAN-TIME!", centerX, y, COL_TITLE);
		y += 14;

		// Page number / volume in the footer bar (left side, after the Back button)
		int navY = this.bookY + this.bookH - 26;
		String volume = this.page >= 5 ? "Том 2" : "Том 1";
		graphics.drawString(this.font, "Стр. " + (this.page + 1) + "/" + PAGES.length + " • " + volume, this.bookX + 88, navY + 6, COL_VOLUME, false);

		// Page content
		int textY = y + 4;
		if (this.page == LAST_PAGE) {
			graphics.drawCenteredString(this.font, PAGES[this.page], centerX, textY + 12, COL_TITLE);
			graphics.drawCenteredString(this.font, "Да — добавить триан-время и его биомы в этот мир.", centerX, textY + 34, COL_TEXT_SOFT);
			graphics.drawCenteredString(this.font, "Нет — не добавлять триан-время и его биомы.", centerX, textY + 46, COL_TEXT_SOFT);
		} else {
			int after = drawWrapped(graphics, PAGES[this.page], contentX, textY, contentW, COL_TEXT);

			if (this.page == 1) {
				// Moon (night) and Sun (day) pictures
				int imgSize = 48;
				int gap = 20;
				int total = imgSize * 2 + gap;
				int leftX = centerX - total / 2;
				int imgY = Math.min(after + 10, this.bookY + this.bookH - 70);
				graphics.blit(TEX_MOON, leftX, imgY, 0.0F, 0.0F, imgSize, imgSize, imgSize, imgSize);
				graphics.blit(TEX_SUN, leftX + imgSize + gap, imgY, 0.0F, 0.0F, imgSize, imgSize, imgSize, imgSize);
				graphics.drawCenteredString(this.font, "Луна", leftX + imgSize / 2, imgY + imgSize + 3, COL_TEXT_SOFT);
				graphics.drawCenteredString(this.font, "Солнце", leftX + imgSize + gap + imgSize / 2, imgY + imgSize + 3, COL_TEXT_SOFT);
			} else if (this.page == 2) {
				// The big green triangle — the luminary of trian-time: Trian
				int imgSize = 64;
				int imgY = Math.min(after + 6, this.bookY + this.bookH - 62);
				graphics.blit(TEX_TRIAN, centerX - imgSize / 2, imgY, 0.0F, 0.0F, imgSize, imgSize, imgSize, imgSize);
				graphics.drawCenteredString(this.font, "Светило триан-времени: Триан", centerX, imgY + imgSize - 2, COL_TITLE);
			}
		}

		super.render(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return true;
	}

	/** Wraps and draws text, returns the next free y. */
	private int drawWrapped(GuiGraphics graphics, String text, int x, int y, int maxWidth, int color) {
		for (String paragraph : text.split("\n")) {
			if (paragraph.isEmpty()) {
				y += 5;
				continue;
			}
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
