package com.github.thejrossdev.alaya_core.client.screen;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.widget.ProgressRowComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.StackLayout;
import com.github.thejrossdev.alaya_core.client.gui.widget.StatRowComponent;
import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.common.features.leveling.LevelXpCache;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.init.ModCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * The leveling tab: the level of the player, the experience it takes and the progress
 * towards the next one.
 *
 * <p>The rows are plain widget components added to the stack, so adding a new
 * statistic here is one {@code add} call and no coordinate arithmetic.</p>
 *
 * @since 1.0
 */
public class LevelingView implements BaseView {
	private final StackLayout content = new StackLayout(5);

	/**
	 * Creates the view and fills it with the current values.
	 */
	public LevelingView() {
		this.refresh();
	}

	@Override
	public ItemStack headerIcon() {
		return new ItemStack(Items.EXPERIENCE_BOTTLE);
	}

	@Override
	public Component headerTitle() {
		return StatusTab.LEVELING.displayName();
	}

	@Override
	public @Nullable Component headerStatus() {
		return null;
	}

	@Override
	public StackLayout content() {
		return this.content;
	}

	@Override
	public boolean fitsContent() {
		return true;
	}

	@Override
	public void refresh() {
		this.content.clear();

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}

		minecraft.player.getCapability(ModCapabilities.PLAYER_LEVEL).ifPresent(cap -> {
			int level = cap.getLevel();
			float progress = progress(cap.getXp(), level);

			this.content.add(new StatRowComponent(
					Component.translatable(TranslateKeys.STATUS_LEVEL_LABEL),
					Component.literal(Integer.toString(level)), GuiPalette.ACCENT));

			if (LevelXpCache.isMaxLevel(level)) {
				this.content.add(new StatRowComponent(
						Component.translatable(TranslateKeys.STATUS_MAX_LEVEL)));
				return;
			}

			this.content.add(new StatRowComponent(
					Component.translatable(TranslateKeys.STATUS_XP_LABEL),
					Component.translatable(TranslateKeys.STATUS_XP_VALUE,
							LevelXpCache.getXpProgress(cap.getXp(), level),
							LevelXpCache.getXpToNext(level)),
					GuiPalette.TEXT_PRIMARY));

			this.content.add(new ProgressRowComponent(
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
