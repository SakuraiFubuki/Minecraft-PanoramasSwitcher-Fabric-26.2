package com.mmh1146.panoramaswitcher.client.mixin;

import com.mmh1146.panoramaswitcher.client.PanoramaSwitcherManager;
import com.mmh1146.panoramaswitcher.client.gui.PanoramaButton;
import com.mmh1146.panoramaswitcher.client.gui.PanoramaSelectionScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
	protected TitleScreenMixin(Component title) {
		super(title);
	}

	@Override
	protected void extractPanorama(GuiGraphicsExtractor graphics, float deltaTracker) {
		if (PanoramaSwitcherManager.isLegacyDirtActive()) {
			PanoramaSwitcherManager.extractLegacyDirt(graphics, this.width, this.height);
		} else {
			super.extractPanorama(graphics, deltaTracker);
		}
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void panoramasSwitcher$addButton(CallbackInfo ci) {
		PanoramaSwitcherManager.onTitleScreenInit();
		PanoramaButton.registerIconTexture();
		this.addRenderableWidget(new PanoramaButton(
			this.width - 4 - PanoramaButton.SIZE,
			this.height - 14 - PanoramaButton.SIZE,
			() -> this.minecraft.gui.setScreen(new PanoramaSelectionScreen(this))
		));
	}
}
