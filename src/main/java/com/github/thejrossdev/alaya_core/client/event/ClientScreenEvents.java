package com.github.thejrossdev.alaya_core.client.event;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.init.ModKeyBindings;
import com.github.thejrossdev.alaya_core.client.gui.button.PlayerStatusTabButton;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.init.ModPayloadHandlers;
import com.github.thejrossdev.alaya_core.network.SwitchStatusTabPacket;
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
 * screen from the key binding.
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
		event.addListener(tabButton(StatusTab.ATTRIBUTES, false, containerScreen, 2));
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
			ModPayloadHandlers.INSTANCE.sendToServer(new SwitchStatusTabPacket(StatusTab.LEVELING));
		}
	}

	private static PlayerStatusTabButton tabButton(StatusTab tab, boolean selected,
			AbstractContainerScreen<?> screen, int index) {
		return new PlayerStatusTabButton(tab, selected, screen.getXSize(), 4 + index * 22,
				screen::getGuiLeft, screen::getGuiTop,
				button -> ModPayloadHandlers.INSTANCE.sendToServer(new SwitchStatusTabPacket(tab)));
	}
}
