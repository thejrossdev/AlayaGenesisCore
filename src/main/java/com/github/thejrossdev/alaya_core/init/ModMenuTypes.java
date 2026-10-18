package com.github.thejrossdev.alaya_core.init;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.common.menu.StatusContainer;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenuTypes {
	private static final DeferredRegister<MenuType<?>> MENU_TYPES =
			DeferredRegister.create(ForgeRegistries.MENU_TYPES, Alaya_core.MODID);

	public static final RegistryObject<MenuType<StatusContainer>> STATUS =
			MENU_TYPES.register("status",
					() -> IForgeMenuType.create((windowId, inventory, data) ->
							new StatusContainer(windowId, inventory, data.readEnum(StatusTab.class))));

	private ModMenuTypes() {
	}

	public static void register(IEventBus eventBus) {
		MENU_TYPES.register(eventBus);
	}
}
