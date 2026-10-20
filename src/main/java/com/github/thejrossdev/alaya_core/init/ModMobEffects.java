package com.github.thejrossdev.alaya_core.init;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.common.effect.CurseBreakEffect;
import com.github.thejrossdev.alaya_core.common.effect.WitchCurseEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Mob effect registry for the witch curse feature.
 *
 * <p>Effects are registered here rather than inside behaviour classes, following
 * the registry-ownership rule of the project.</p>
 *
 * @since 1.0
 */
public final class ModMobEffects {
	private static final DeferredRegister<MobEffect> MOB_EFFECTS =
			DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Alaya_core.MODID);

	/** Deep violet tint shared by the curse particles and its potion. */
	private static final int CURSE_COLOR = 0x4B1F6F;
	/** Pale green tint used by the cleansing draught. */
	private static final int CURSE_BREAK_COLOR = 0x9BE8C8;

	/**
	 * The permanent witch curse. Duration is always
	 * {@link net.minecraft.world.effect.MobEffectInstance#INFINITE_DURATION}.
	 */
	public static final RegistryObject<MobEffect> WITCH_CURSE =
			MOB_EFFECTS.register("witch_curse", () -> new WitchCurseEffect(CURSE_COLOR));

	/**
	 * Instant payload of the curse-breaking draught; removes
	 * {@link #WITCH_CURSE} when applied.
	 */
	public static final RegistryObject<MobEffect> CURSE_BREAK =
			MOB_EFFECTS.register("curse_break", () -> new CurseBreakEffect(CURSE_BREAK_COLOR));

	private ModMobEffects() {
	}

	/**
	 * Attaches the deferred register to the mod event bus.
	 *
	 * @param eventBus the mod event bus supplied by Forge
	 */
	public static void register(IEventBus eventBus) {
		MOB_EFFECTS.register(eventBus);
	}
}
