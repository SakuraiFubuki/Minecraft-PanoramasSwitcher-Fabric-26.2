package com.mmh1146.panoramaswitcher.client.gui;

import com.mmh1146.panoramaswitcher.PanoramasSwitcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class PanoramaButton extends AbstractWidget {
	public static final Identifier ICON = PanoramasSwitcher.id("textures/gui/panorama_button.png");
	public static final int SIZE = 20;

	private static boolean iconRegistered = false;

	private final Runnable onPress;

	public PanoramaButton(int x, int y, Runnable onPress) {
		super(x, y, SIZE, SIZE, Component.translatable("panoramas-switcher.button.switch"));
		this.onPress = onPress;
		this.setTooltip(Tooltip.create(Component.translatable("panoramas-switcher.button.switch.tooltip")));
	}

	public static void registerIconTexture() {
		if (!iconRegistered) {
			iconRegistered = true;
			Minecraft.getInstance().getTextureManager().registerAndLoad(ICON, new SimpleTexture(ICON));
		}
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		this.onPress.run();
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		this.defaultButtonNarrationText(output);
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		float alpha = this.active ? (this.isHovered() ? 1.0F : 0.85F) : 0.4F;
		graphics.blit(RenderPipelines.GUI_TEXTURED, ICON, this.getX(), this.getY(), 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE, ARGB.white(alpha));
	}
}
