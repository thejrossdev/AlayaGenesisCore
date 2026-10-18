package com.github.thejrossdev.alaya_core.client.gui;

import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.common.menu.StatusContainer;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.fml.ModList;

/**
 * Attributes tab. Placeholder shell: it reports whether Apothic Attributes is
 * installed and defers the actual attribute overview to a later iteration.
 */
public class AttributesScreen extends AlayaContainerScreen<StatusContainer> {
	private static final String APOTHIC_ATTRIBUTES = "apothic_attributes";

	public AttributesScreen(StatusContainer container, Inventory playerInventory, Component title) {
		super(container, playerInventory, title);
	}

	@Override
	protected void addStatusTabs() {
		addTabButton(StatusTab.INVENTORY, false, 0);
		addTabButton(StatusTab.LEVELING, false, 1);
		addTabButton(StatusTab.ATTRIBUTES, true, 2);
	}

	@Override
	protected void renderInfoContent(GuiGraphics graphics, int mouseX, int mouseY) {
		drawPlayerModel(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderInfoText(GuiGraphics graphics) {
		drawCenteredText(graphics, getTitle().copy().withStyle(ChatFormatting.BOLD), 6, GuiPalette.TEXT_TITLE);

		boolean apothicLoaded = ModList.get().isLoaded(APOTHIC_ATTRIBUTES);
		String key = apothicLoaded ? TranslateKeys.TABS_COMING_SOON : TranslateKeys.TABS_MISSING;
		drawWrappedText(graphics, Component.translatable(key), TEXT_X, 26, contentWidth(), GuiPalette.TEXT_SECONDARY);
	}
}
