package com.github.thejrossdev.alaya_core.common.effect;

import com.github.thejrossdev.alaya_core.common.features.curse.WitchCurseManager;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Instant payload of the curse-breaking draught.
 *
 * <p>The effect is instant, so vanilla applies it through
 * {@link #applyInstantenousEffect(Entity, Entity, LivingEntity, int, double)}
 * instead of a ticking instance. That keeps the ritual out of the effect list:
 * a player who drinks the draught without being cursed simply sees nothing
 * happen and keeps no lingering buff.</p>
 *
 * @since 1.0
 */
public class CurseBreakEffect extends MobEffect {
	/**
	 * Creates the instant curse-breaking effect.
	 *
	 * @param color packed {@code 0xRRGGBB} tint used for the potion and particles
	 */
	public CurseBreakEffect(int color) {
		super(MobEffectCategory.BENEFICIAL, color);
	}

	/**
	 * Marks the effect as instant so vanilla never stores it as a timed instance.
	 *
	 * @return always {@code true}
	 */
	@Override
	public boolean isInstantenous() {
		return true;
	}

	/**
	 * Lifts the curse from the affected entity, if it has one.
	 *
	 * @param source the entity that caused the effect, usually the drinker
	 * @param indirectSource the thrower of a splash potion, may be {@code null}
	 * @param livingEntity the entity the effect lands on
	 * @param amplifier effect amplifier, ignored
	 * @param health scale factor used by vanilla instant effects, ignored
	 */
	@Override
	public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirectSource,
										LivingEntity livingEntity, int amplifier, double health) {
		WitchCurseManager.clearCurse(livingEntity);
	}
}
