package com.github.thejrossdev.alaya_core.client.event;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.client.gui.button.PlayerStatusTabButton;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps vanilla mob effect icons from overlapping the status tabs.
 *
 * <p>Vanilla draws the effect stack of the inventory at
 * {@code leftPos + imageWidth + 2}, which is exactly the column our tab buttons
 * occupy: they are placed at {@code leftPos + imageWidth} with a width of
 * {@link PlayerStatusTabButton#WIDTH}. Forge exposes this placement through
 * {@link ScreenEvent.RenderInventoryMobEffects}, so the stack can be pushed to the
 * right of the tab column without reimplementing the wheel.</p>
 *
 * <p>Only {@link InventoryScreen} needs the shift: it is the sole screen that both
 * shows the tabs and extends {@code EffectRenderingInventoryScreen}. The mod's own
 * status screens extend {@code AbstractContainerScreen} and never draw the stack.</p>
 *
 * @since 1.0
 */
@Mod.EventBusSubscriber(modid = Alaya_core.MODID, value = Dist.CLIENT)
public final class EffectOverlayEvents {
	/**
	 * Gap in pixels kept between the tab column and the effect stack.
	 */
	private static final int GAP = 2;

	/**
	 * Width of the effect stack in compact (icon-only) mode, as drawn by vanilla.
	 */
	private static final int COMPACT_STACK_WIDTH = 33;

	/**
	 * Width of the effect stack in full mode, where each entry also shows its name
	 * and remaining time.
	 */
	private static final int FULL_STACK_WIDTH = 120;

	private EffectOverlayEvents() {
	}

	/**
	 * Shifts the effect stack past the tab column.
	 *
	 * <p>The offset is clamped to the space that is actually free. Vanilla decides
	 * whether the stack fits <em>before</em> this event is processed, so a fixed offset
	 * on a narrow window would draw the icons past the screen edge; shifting as far as
	 * possible keeps them visible while removing as much overlap as the window allows.</p>
	 *
	 * @param event the effect placement event, fired before the stack is drawn
	 */
	@SubscribeEvent
	public static void onRenderInventoryMobEffects(ScreenEvent.RenderInventoryMobEffects event) {
		if (!(event.getScreen() instanceof InventoryScreen)) {
			return;
		}

		int desired = PlayerStatusTabButton.WIDTH + GAP;
		int stackWidth = event.isCompact() ? COMPACT_STACK_WIDTH : FULL_STACK_WIDTH;
		int freeSpace = event.getAvailableSpace() - stackWidth;

		if (freeSpace <= 0) {
			// No room at all; vanilla would have no place to draw the stack either.
			return;
		}

		event.addHorizontalOffset(Math.min(desired, freeSpace));
	}
}
