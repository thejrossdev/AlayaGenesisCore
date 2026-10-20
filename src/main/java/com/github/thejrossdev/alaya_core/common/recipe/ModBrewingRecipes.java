package com.github.thejrossdev.alaya_core.common.recipe;

import com.github.thejrossdev.alaya_core.Alaya_core;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Registers the mod's brewing recipes.
 *
 * <p>Forge collects brewing recipes in {@code BrewingRecipeRegistry}, which the
 * brewing stand consults for every bottle. Registration must happen after the
 * potion registry has been populated, which is what
 * {@link FMLCommonSetupEvent} guarantees.</p>
 *
 * @since 1.0
 */
@Mod.EventBusSubscriber(modid = Alaya_core.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModBrewingRecipes {
	private ModBrewingRecipes() {
	}

	/**
	 * Adds the curse-breaking draught to the brewing stand.
	 *
	 * @param event the common setup event
	 */
	@SubscribeEvent
	public static void onCommonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> BrewingRecipeRegistry.addRecipe(CurseBreakBrewingRecipe.create()));
	}
}
