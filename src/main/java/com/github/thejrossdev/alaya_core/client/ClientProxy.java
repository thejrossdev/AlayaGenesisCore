package com.github.thejrossdev.alaya_core.client;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.client.gui.AlayaContainerScreen;
import com.github.thejrossdev.alaya_core.client.gui.AttributesScreen;
import com.github.thejrossdev.alaya_core.client.gui.LevelingScreen;
import com.github.thejrossdev.alaya_core.common.menu.StatusContainer;
import com.github.thejrossdev.alaya_core.init.ModKeyBindings;
import com.github.thejrossdev.alaya_core.init.ModMenuTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client-only setup: screen factory and key bindings registration. */
@Mod.EventBusSubscriber(modid = Alaya_core.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientProxy {
	private ClientProxy() {
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> MenuScreens.register(ModMenuTypes.STATUS.get(), ClientProxy::createScreen));
	}

	@SubscribeEvent
	public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(ModKeyBindings.OPEN_STATUS);
	}

	private static AlayaContainerScreen<StatusContainer> createScreen(StatusContainer menu, Inventory inventory, Component title) {
		return switch (menu.getTab()) {
			case ATTRIBUTES -> new AttributesScreen(menu, inventory, title);
			case LEVELING, INVENTORY -> new LevelingScreen(menu, inventory, title);
		};
	}
}
