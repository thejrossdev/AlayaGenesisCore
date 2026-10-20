package com.github.thejrossdev.alaya_core.client.gui;

import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.github.thejrossdev.alaya_core.client.gui.widget.ProgressRowComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.RingComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.StatRowComponent;
import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.common.features.leveling.LevelXpCache;
import com.github.thejrossdev.alaya_core.common.menu.StatusContainer;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.init.ModCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Leveling tab: player model and a progress ring on the left, level rows on the right.
 *
 * <p>The rows are plain widget components added to the inherited stack, so adding a new
 * statistic here is one {@code add} call and no coordinate arithmetic.</p>
 *
 * @since 1.0
 */
public class LevelingScreen extends AlayaContainerScreen<StatusContainer> {
	private static final float RING_RADIUS = 23.0F;
	private static final float RING_THICKNESS = 5.5F;
	/** Vertical offset of the ring centre from the panel top. */
	private static final int RING_CENTER_Y = 112;

	private final RingComponent ring = new RingComponent(RING_RADIUS, RING_THICKNESS);

	public LevelingScreen(StatusContainer container, Inventory playerInventory, Component title) {
		super(container, playerInventory, title);
	}

	@Override
	protected void addStatusTabs() {
		addTabButton(StatusTab.INVENTORY, false, 0);
		addTabButton(StatusTab.LEVELING, true, 1);
	}

	@Override
	protected ItemStack headerIcon() {
		return new ItemStack(Items.EXPERIENCE_BOTTLE);
	}

	@Override
	protected Component headerStatus() {
		return Component.translatable(TranslateKeys.STATUS_LEVEL_SHORT, currentLevel());
	}

	@Override
	protected @Nullable GuiTexture frameTexture() {
		return GuiTextures.panelBody();
	}

	@Override
	protected @Nullable GuiTexture contentTexture() {
		return GuiTextures.panelSunken();
	}

	@Override
	protected void buildContent() {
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
				this.ring.caption(Component.literal("MAX"));
				this.ring.setProgress(1.0F);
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

			this.ring.setProgress(progress);
			this.ring.caption(Component.literal(Math.round(progress * 100.0F) + "%"));
		});
	}

	@Override
	protected void renderContent(GuiGraphics graphics, float alpha) {
		super.renderContent(graphics, alpha);

		int centerX = leftPos + MODEL_COLUMN_WIDTH / 2;
		int centerY = topPos + RING_CENTER_Y;

		this.ring.render(graphics, this.font, centerX - Math.round(RING_RADIUS),
				centerY - Math.round(RING_RADIUS), Math.round(RING_RADIUS * 2.0F),
				alpha * openAlpha());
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
