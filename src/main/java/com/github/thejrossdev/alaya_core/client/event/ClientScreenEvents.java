package com.github.thejrossdev.alaya_core.client.event;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.client.gui.ScreenTabs;
import com.github.thejrossdev.alaya_core.client.screen.AlayaCenterScreen;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.init.ModKeyBindings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Injects status tabs into the vanilla inventory screen and opens the status
 * window from the key binding.
 *
 * <p>The window is a plain client screen, so it can be opened from anywhere: the
 * tabs in the inventory, the key binding, or any other place that decides to show
 * the status of the player.</p>
 */
@Mod.EventBusSubscriber(modid = Alaya_core.MODID, value = Dist.CLIENT)
public final class ClientScreenEvents {
	private ClientScreenEvents() {
	}

	@SubscribeEvent
	public static void onScreenInit(ScreenEvent.Init.Post event) {
		if (!(event.getScreen() instanceof InventoryScreen inventoryScreen)) {
			return;
		}
		AbstractContainerScreen<?> containerScreen = inventoryScreen;
		event.addListener(tabButton(StatusTab.INVENTORY, true, containerScreen, 0));
		event.addListener(tabButton(StatusTab.LEVELING, false, containerScreen, 1));
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.screen != null) {
			return;
		}

		while (ModKeyBindings.OPEN_STATUS.consumeClick()) {
			minecraft.setScreen(new AlayaCenterScreen(StatusTab.LEVELING));
		}
	}

	private static ScreenTabs tabButton(StatusTab tab, boolean selected,
										AbstractContainerScreen<?> screen, int index) {
		return new ScreenTabs(tab, selected,
				screen.getXSize() + ScreenTabs.COLUMN_GAP,
				4 + index * ScreenTabs.ROW_STEP,
				screen::getGuiLeft, screen::getGuiTop,
				button -> openStatus(tab));
	}

	/**
	 * Opens the status window on a tab.
	 *
	 * @param tab the tab to show
	 */
	private static void openStatus(StatusTab tab) {
		if (tab == StatusTab.INVENTORY) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		minecraft.setScreen(new AlayaCenterScreen(tab));
	}
}
