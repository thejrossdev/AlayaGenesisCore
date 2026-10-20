package com.github.thejrossdev.alaya_core.init;

import com.github.thejrossdev.alaya_core.Alaya_core;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Potion registry for the witch curse feature.
 *
 * <p>A potion only declares which effects it carries. The brewing recipe that
 * produces it is registered separately during common setup, because Forge routes
 * brewing through {@code BrewingRecipeRegistry} rather than through the potion
 * registry.</p>
 *
 * @since 1.0
 */
public final class ModPotions {
	private static final DeferredRegister<Potion> POTIONS =
			DeferredRegister.create(ForgeRegistries.POTIONS, Alaya_core.MODID);

	/**
	 * The cleansing draught. Its single effect is instant, so drinking it applies
	 * {@code CurseBreakEffect} once instead of granting a timed buff.
	 */
	public static final RegistryObject<Potion> CURSE_BREAK =
			POTIONS.register("curse_break", () -> new Potion(
					new MobEffectInstance(ModMobEffects.CURSE_BREAK.get(), 1)));

	private ModPotions() {
	}

	/**
	 * Attaches the deferred register to the mod event bus.
	 *
	 * @param eventBus the mod event bus supplied by Forge
	 */
	public static void register(IEventBus eventBus) {
		POTIONS.register(eventBus);
	}
}
