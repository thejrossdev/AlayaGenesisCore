package com.github.thejrossdev.alaya_core.client.screen;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.GuiTextures;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.github.thejrossdev.alaya_core.client.gui.widget.ProgressRowComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.StatRowComponent;
import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.common.features.leveling.LevelXpCache;
import com.github.thejrossdev.alaya_core.common.menu.StatusContainer;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.init.ModCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Leveling tab: the level rows of the player, filling the whole content column.
 *
 * <p>The rows are plain widget components added to the inherited stack, so adding a new
 * statistic here is one {@code add} call and no coordinate arithmetic. The player
 * model is not shown on this tab; a screen that wants it turns
 * {@link #showsPlayerModel()} on and the content column gives the space away.</p>
 *
 * @since 1.0
 */
public class LevelingScreen extends AlayaContainerScreen<StatusContainer> {
	public LevelingScreen(StatusContainer container, Inventory playerInventory, Component title) {
		super(container, playerInventory, title);
	}

	@Override
	protected void addStatusTabs() {
		addTabButton(StatusTab.INVENTORY, false, 0);
		addTabButton(StatusTab.LEVELING, true, 1);
	}

	@Override
	public ItemStack headerIcon() {
		return new ItemStack(Items.EXPERIENCE_BOTTLE);
	}

	@Override
	public @Nullable GuiTexture frameTexture() {
		return GuiTextures.panelBody();
	}

	@Override
	public @Nullable GuiTexture contentTexture() {
		return GuiTextures.panelSunken();
	}

	@Override
	protected void buildContent() {
		this.contentStack.clear();

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}

		minecraft.player.getCapability(ModCapabilities.PLAYER_LEVEL).ifPresent(cap -> {
			int level = cap.getLevel();
			float progress = progress(cap.getXp(), level);

			this.contentStack.add(new StatRowComponent(
					Component.translatable(TranslateKeys.STATUS_LEVEL_LABEL),
					Component.literal(Integer.toString(level)), GuiPalette.ACCENT));

			if (LevelXpCache.isMaxLevel(level)) {
				this.contentStack.add(new StatRowComponent(
						Component.translatable(TranslateKeys.STATUS_MAX_LEVEL)));
				return;
			}

			this.contentStack.add(new StatRowComponent(
					Component.translatable(TranslateKeys.STATUS_XP_LABEL),
					Component.translatable(TranslateKeys.STATUS_XP_VALUE,
							LevelXpCache.getXpProgress(cap.getXp(), level),
							LevelXpCache.getXpToNext(level)),
					GuiPalette.TEXT_PRIMARY));

			this.contentStack.add(new ProgressRowComponent(
					Component.translatable(TranslateKeys.STATUS_PROGRESS_LABEL),
					Component.literal(Math.round(progress * 100.0F) + "%"),
					progress));
		});
	}

	/**
	 * Reads the current level for the header status.
	 *
	 * @return the player's level, or {@code 1} when the capability is missing
	 */
	private static int currentLevel() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return 1;
		}
		return minecraft.player.getCapability(ModCapabilities.PLAYER_LEVEL)
				.map(cap -> cap.getLevel())
				.orElse(1);
	}

	/**
	 * Converts XP into a fill ratio for the current level.
	 *
	 * @param xp total XP
	 * @param level current level
	 * @return ratio in {@code [0, 1]}
	 */
	private static float progress(long xp, int level) {
		long needed = LevelXpCache.getXpToNext(level);
		if (needed <= 0L) {
			return 1.0F;
		}
		return (float) ((double) LevelXpCache.getXpProgress(xp, level) / needed);
	}
}
