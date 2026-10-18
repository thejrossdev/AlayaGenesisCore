package com.github.thejrossdev.alaya_core.client.gui;

import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.common.menu.StatusContainer;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.common.leveling.LevelXpCache;
import com.github.thejrossdev.alaya_core.init.ModCapabilities;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Leveling tab: player model, current level and XP progress towards the next level. */
public class LevelingScreen extends AlayaContainerScreen<StatusContainer> {
	public LevelingScreen(StatusContainer container, Inventory playerInventory, Component title) {
		super(container, playerInventory, title);
	}

	@Override
	protected void addStatusTabs() {
		addTabButton(StatusTab.INVENTORY, false, 0);
		addTabButton(StatusTab.LEVELING, true, 1);
		addTabButton(StatusTab.ATTRIBUTES, false, 2);
	}

	@Override
	protected void renderInfoContent(GuiGraphics graphics, int mouseX, int mouseY) {
		drawPlayerModel(graphics, mouseX, mouseY);

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}
		minecraft.player.getCapability(ModCapabilities.PLAYER_LEVEL).ifPresent(cap -> {
			int level = cap.getLevel();
			float progress = LevelXpCache.isMaxLevel(level) ? 1.0F : progressOf(cap.getXp(), level);
			drawProgressBar(graphics, leftPos + TEXT_X, topPos + BAR_Y, BAR_WIDTH, BAR_HEIGHT, progress);
		});
	}

	@Override
	protected void renderInfoText(GuiGraphics graphics) {
		drawCenteredText(graphics, getTitle().copy().withStyle(ChatFormatting.BOLD), 6, GuiPalette.TEXT_TITLE);

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}
		minecraft.player.getCapability(ModCapabilities.PLAYER_LEVEL).ifPresent(cap -> {
			int level = cap.getLevel();
			drawWrappedText(graphics, Component.translatable(TranslateKeys.STATUS_LEVEL, level),
					TEXT_X, 26, contentWidth(), GuiPalette.TEXT_PRIMARY);

			if (LevelXpCache.isMaxLevel(level)) {
				drawWrappedText(graphics, Component.translatable(TranslateKeys.STATUS_MAX_LEVEL),
						TEXT_X, 52, contentWidth(), GuiPalette.ACCENT);
			} else {
				long needed = LevelXpCache.getXpToNext(level);
				long inLevel = LevelXpCache.getXpProgress(cap.getXp(), level);
				drawWrappedText(graphics, Component.translatable(TranslateKeys.STATUS_XP, inLevel, needed),
						TEXT_X, 52, contentWidth(), GuiPalette.TEXT_SECONDARY);
			}
		});
	}

	private static float progressOf(long xp, int level) {
		long needed = LevelXpCache.getXpToNext(level);
		if (needed <= 0L) {
			return 1.0F;
		}
		return (float) ((double) LevelXpCache.getXpProgress(xp, level) / needed);
	}
}
