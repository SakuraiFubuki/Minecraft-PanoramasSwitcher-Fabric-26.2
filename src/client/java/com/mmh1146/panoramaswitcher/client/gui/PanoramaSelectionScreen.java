package com.mmh1146.panoramaswitcher.client.gui;

import com.mmh1146.panoramaswitcher.PanoramaSwitcherConfig;
import com.mmh1146.panoramaswitcher.client.PanoramaSwitcherManager;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class PanoramaSelectionScreen extends Screen {
	private static final int MARGIN = 16;
	private static final int GAP = 10;
	private static final int MIN_CARD_WIDTH = 116;
	private static final int CARD_PADDING = 4;
	private static final int LABEL_HEIGHT = 18;
	private static final int SCROLLBAR_WIDTH = 4;

	private final Screen previousScreen;
	private final Screen titleScreen;
	private final List<PanoramaSwitcherManager.Entry> entries;
	private boolean previewsRegistered;
	private boolean initialScrollPending = true;
	private boolean draggingScrollbar;

	private int gridLeft;
	private int gridTop;
	private int gridBottom;
	private int gridWidth;
	private int columns;
	private int cardWidth;
	private int cardHeight;
	private int thumbWidth;
	private int thumbHeight;
	private int rowStride;
	private int contentHeight;
	private double scroll;
	private double maxScroll;

	public PanoramaSelectionScreen(Screen parent) {
		this(parent, parent, Component.translatable("panoramas-switcher.screen.title"), PanoramaSwitcherManager.selectionEntries());
	}

	private PanoramaSelectionScreen(Screen previousScreen, Screen titleScreen, Component title, List<PanoramaSwitcherManager.Entry> entries) {
		super(title);
		this.previousScreen = previousScreen;
		this.titleScreen = titleScreen;
		this.entries = entries;
	}

	@Override
	protected void init() {
		this.updateLayout();
		if (this.initialScrollPending) {
			this.initialScrollPending = false;
			this.scrollToCurrent();
		}
		if (!this.previewsRegistered) {
			this.previewsRegistered = true;
			TextureManager textureManager = this.minecraft.getTextureManager();
			for (PanoramaSwitcherManager.Entry entry : this.entries) {
				textureManager.registerAndLoad(entry.previewKey(), new SimpleTexture(entry.previewResource()));
			}
		}
		this.addRenderableWidget(
			Button.builder(Component.translatable("panoramas-switcher.screen.done"), button -> this.onClose())
				.bounds((this.width - 160) / 2, this.height - 32, 160, 20)
				.build()
		);
	}

	private void updateLayout() {
		this.gridWidth = Math.max(220, this.width - 2 * MARGIN);
		this.gridLeft = (this.width - this.gridWidth) / 2;
		this.gridTop = 46;
		this.gridBottom = Math.max(this.gridTop + 40, this.height - 40);
		this.columns = Math.max(2, Math.min(6, (this.gridWidth + GAP) / (MIN_CARD_WIDTH + GAP)));
		this.cardWidth = (this.gridWidth - GAP * (this.columns - 1)) / this.columns;
		this.thumbWidth = Math.max(1, this.cardWidth - CARD_PADDING * 2);
		this.thumbHeight = Math.max(24, this.thumbWidth * 9 / 16);
		if (this.entries.size() == 5 && this.columns == 3) {
			this.thumbHeight = Math.min(this.thumbHeight, 44);
		}
		this.cardHeight = this.thumbHeight + CARD_PADDING * 2 + LABEL_HEIGHT;
		this.rowStride = this.cardHeight + GAP;
		int rows = (this.entries.size() + this.columns - 1) / this.columns;
		this.contentHeight = rows == 0 ? 0 : rows * this.cardHeight + (rows - 1) * GAP;
		this.maxScroll = Math.max(0, this.contentHeight - (this.gridBottom - this.gridTop));
		this.clampScroll();
	}

	private void scrollToCurrent() {
		String current = PanoramaSwitcherConfig.getPanorama();
		if (PanoramaSwitcherConfig.VANILLA_PANORAMA.equals(current)) {
			this.scroll = 0;
			return;
		}
		for (int i = 0; i < this.entries.size(); i++) {
			if (matchesSelection(this.entries.get(i), current)) {
				int row = i / this.columns;
				int viewport = this.gridBottom - this.gridTop;
				this.scroll = Math.max(0, row * this.rowStride - (viewport - this.cardHeight) / 2);
				this.clampScroll();
				return;
			}
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float deltaTracker) {
		if (PanoramaSwitcherManager.isLegacyDirtActive()) {
			PanoramaSwitcherManager.extractLegacyDirt(graphics, this.width, this.height);
		} else {
			super.extractPanorama(graphics, deltaTracker);
		}
		graphics.fill(0, 0, this.width, this.height, 0xB0000000);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float deltaTracker) {
		graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
		Component current = Component.translatable(
			"panoramas-switcher.screen.current",
			PanoramaSwitcherManager.versionLabel(PanoramaSwitcherConfig.getPanorama())
		);
		graphics.centeredText(this.font, current, this.width / 2, 27, 0xFFB8B8B8);

		int panelLeft = this.gridLeft - 8;
		int panelTop = this.gridTop - 6;
		int panelRight = this.gridLeft + this.gridWidth + 10;
		int panelBottom = this.gridBottom + 6;
		graphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0x80000000);
		graphics.outline(panelLeft, panelTop, panelRight - panelLeft, panelBottom - panelTop, 0xFF484848);

		graphics.enableScissor(this.gridLeft, this.gridTop, this.gridLeft + this.gridWidth, this.gridBottom);
		for (int i = 0; i < this.entries.size(); i++) {
			int row = i / this.columns;
			int column = i % this.columns;
			int x = this.gridLeft + column * (this.cardWidth + GAP);
			int y = this.gridTop + row * this.rowStride - (int)Math.round(this.scroll);
			if (y + this.cardHeight < this.gridTop || y > this.gridBottom) {
				continue;
			}
			this.extractCard(graphics, this.entries.get(i), x, y, mouseX, mouseY);
		}
		graphics.disableScissor();

		this.extractScrollbar(graphics);
		super.extractRenderState(graphics, mouseX, mouseY, deltaTracker);
	}

	private void extractCard(GuiGraphicsExtractor graphics, PanoramaSwitcherManager.Entry entry, int x, int y, int mouseX, int mouseY) {
		boolean insideGrid = mouseY >= this.gridTop && mouseY < this.gridBottom;
		boolean hovered = insideGrid
			&& mouseX >= x && mouseX < x + this.cardWidth
			&& mouseY >= y && mouseY < y + this.cardHeight;
		boolean selected = matchesSelection(entry, PanoramaSwitcherConfig.getPanorama());

		int cardColor = selected ? 0xE02A2416 : hovered ? 0xE0242424 : 0xE0181818;
		graphics.fill(x, y, x + this.cardWidth, y + this.cardHeight, cardColor);

		int thumbX = x + CARD_PADDING;
		int thumbY = y + CARD_PADDING;
		graphics.fill(thumbX, thumbY, thumbX + this.thumbWidth, thumbY + this.thumbHeight, 0xFF000000);
		if (entry.dirt()) {
			extractMenuBackgroundTexture(graphics, entry.previewKey(), thumbX, thumbY, 0.0F, 0.0F, this.thumbWidth, this.thumbHeight);
		} else {
			float sourceHeight = Math.min(1.0F, this.thumbHeight / (float)this.thumbWidth);
			float previewV0 = (1.0F - sourceHeight) / 2.0F;
			float previewV1 = 1.0F - previewV0;
			graphics.blit(
				entry.previewKey(),
				thumbX,
				thumbY,
				thumbX + this.thumbWidth,
				thumbY + this.thumbHeight,
				0.0F,
				1.0F,
				previewV0,
				previewV1
			);
		}
		graphics.outline(thumbX, thumbY, this.thumbWidth, this.thumbHeight, 0xFF303030);
		if (entry.isGroup()) {
			Component badgeText = Component.literal(entry.children().size() + " >");
			int badgeWidth = this.font.width(badgeText) + 6;
			int badgeX = thumbX + this.thumbWidth - badgeWidth - 2;
			int badgeY = thumbY + 2;
			graphics.fill(badgeX, badgeY, badgeX + badgeWidth, badgeY + 13, 0xD0000000);
			graphics.outline(badgeX, badgeY, badgeWidth, 13, 0xFFE0B040);
			graphics.centeredText(this.font, badgeText, badgeX + badgeWidth / 2, badgeY + 2, 0xFFFFE7A0);
		}

		int labelColor = selected ? 0xFFFFD54A : hovered ? 0xFFFFFFFF : 0xFFD0D0D0;
		this.extractCardLabel(graphics, entry.label(), x + this.cardWidth / 2, y + CARD_PADDING + this.thumbHeight + 5, labelColor);

		int borderColor = selected ? 0xFFFFD54A : hovered ? 0xFFFFFFFF : 0xFF454545;
		graphics.outline(x, y, this.cardWidth, this.cardHeight, borderColor);
		if (selected) {
			graphics.outline(x + 1, y + 1, this.cardWidth - 2, this.cardHeight - 2, 0x80FFD54A);
		}
	}

	private void extractCardLabel(GuiGraphicsExtractor graphics, Component label, int centerX, int y, int color) {
		int textWidth = this.font.width(label);
		int maxWidth = this.cardWidth - 6;
		if (textWidth <= maxWidth) {
			graphics.centeredText(this.font, label, centerX, y, color);
			return;
		}
		float scale = Math.max(0.4F, maxWidth / (float)textWidth);
		graphics.pose().pushMatrix();
		graphics.pose().translate((float)centerX, y + (1.0F - scale) * 4.5F);
		graphics.pose().scale(scale, scale);
		graphics.centeredText(this.font, label, 0, 0, color);
		graphics.pose().popMatrix();
	}

	private static boolean matchesSelection(PanoramaSwitcherManager.Entry entry, String selection) {
		if (entry.id().equals(selection)) {
			return true;
		}
		for (PanoramaSwitcherManager.Entry child : entry.children()) {
			if (child.id().equals(selection)) {
				return true;
			}
		}
		return false;
	}

	private int scrollbarX() {
		return this.gridLeft + this.gridWidth + 4;
	}

	private int scrollThumbHeight() {
		int trackHeight = this.gridBottom - this.gridTop;
		if (this.maxScroll <= 0 || trackHeight <= 0) {
			return trackHeight;
		}
		double visibleRatio = trackHeight / (double)(trackHeight + this.maxScroll);
		return Math.max(24, (int)(trackHeight * visibleRatio));
	}

	private void extractScrollbar(GuiGraphicsExtractor graphics) {
		if (this.maxScroll <= 0) {
			return;
		}
		int x = this.scrollbarX();
		int trackHeight = this.gridBottom - this.gridTop;
		int thumbHeight = this.scrollThumbHeight();
		int thumbY = this.gridTop + (int)((trackHeight - thumbHeight) * (this.scroll / this.maxScroll));
		graphics.fill(x, this.gridTop, x + SCROLLBAR_WIDTH, this.gridBottom, 0x80000000);
		graphics.fill(x, thumbY, x + SCROLLBAR_WIDTH, thumbY + thumbHeight, this.draggingScrollbar ? 0xFFFFFFFF : 0xFFB0B0B0);
	}

	private void clampScroll() {
		this.scroll = Math.max(0.0, Math.min(this.maxScroll, this.scroll));
	}

	private void scrollBy(double delta) {
		this.scroll += delta;
		this.clampScroll();
	}

	private void updateScrollFromMouse(double mouseY) {
		int trackHeight = this.gridBottom - this.gridTop;
		int thumbHeight = this.scrollThumbHeight();
		double travel = Math.max(1, trackHeight - thumbHeight);
		double top = mouseY - this.gridTop - thumbHeight / 2.0;
		this.scroll = (top / travel) * this.maxScroll;
		this.clampScroll();
	}

	private int cardIndexAt(double mouseX, double mouseY) {
		if (mouseX < this.gridLeft || mouseX >= this.gridLeft + this.gridWidth
			|| mouseY < this.gridTop || mouseY >= this.gridBottom) {
			return -1;
		}
		int localX = (int)(mouseX - this.gridLeft);
		int localY = (int)(mouseY - this.gridTop + this.scroll);
		int column = localX / (this.cardWidth + GAP);
		int row = localY / this.rowStride;
		int withinX = localX - column * (this.cardWidth + GAP);
		int withinY = localY - row * this.rowStride;
		if (column < 0 || column >= this.columns || withinX >= this.cardWidth || withinY >= this.cardHeight) {
			return -1;
		}
		int index = row * this.columns + column;
		return index >= 0 && index < this.entries.size() ? index : -1;
	}

	private void select(String panorama) {
		PanoramaSwitcherManager.apply(panorama);
		this.minecraft.gui.setScreen(this.titleScreen);
	}

	private void openGroup(PanoramaSwitcherManager.Entry entry) {
		this.minecraft.gui.setScreen(new PanoramaSelectionScreen(this, this.titleScreen, entry.label(), entry.children()));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			int scrollbarX = this.scrollbarX();
			if (this.maxScroll > 0
				&& event.x() >= scrollbarX && event.x() < scrollbarX + SCROLLBAR_WIDTH
				&& event.y() >= this.gridTop && event.y() < this.gridBottom) {
				this.draggingScrollbar = true;
				this.updateScrollFromMouse(event.y());
				return true;
			}
			int index = this.cardIndexAt(event.x(), event.y());
			if (index >= 0) {
				PanoramaSwitcherManager.Entry entry = this.entries.get(index);
				if (entry.isGroup()) {
					this.openGroup(entry);
				} else {
					this.select(entry.id());
				}
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.draggingScrollbar) {
			this.draggingScrollbar = false;
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (this.draggingScrollbar) {
			this.updateScrollFromMouse(event.y());
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (this.maxScroll > 0) {
			this.scrollBy(-scrollY * 48.0);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.previousScreen);
	}
}
