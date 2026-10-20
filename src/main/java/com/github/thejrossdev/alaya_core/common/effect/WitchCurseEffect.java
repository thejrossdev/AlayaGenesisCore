package com.github.thejrossdev.alaya_core.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Permanent witch curse: a harmful effect that never expires and never deals
 * damage. It only cripples the victim, so a cursed player stays alive but
 * fights worse, moves slower and is markedly less lucky.
 *
 * <p>The effect carries no tick logic — {@link #isDurationEffectTick(int, int)}
 * always returns {@code false}. All of its behaviour is expressed through the
 * attribute modifiers registered in the constructor.</p>
 *
 * <p>Milk must not cure the curse, so {@link #getCurativeItems()} returns an empty
 * list. Forge consults that list from
 * {@code LivingEntity#curePotionEffects(ItemStack)}, which is why a milk bucket
 * has no effect here. The list is stored in the effect instance's NBT, so the
 * behaviour survives saving and loading.</p>
 *
 * @since 1.0
 */
public class WitchCurseEffect extends MobEffect {
	/** Attack damage penalty; vanilla multiplies it by {@code amplifier + 1}. */
	private static final double ATTACK_DAMAGE_PENALTY = -0.30D;
	/** Movement speed penalty; vanilla multiplies it by {@code amplifier + 1}. */
	private static final double MOVEMENT_SPEED_PENALTY = -0.15D;
	/** Flat luck penalty, shown in vanilla as worse loot and fishing results. */
	private static final double LUCK_PENALTY = -3.0D;

	private static final String ATTACK_DAMAGE_MODIFIER_ID = "6d1f0f7a-3f1c-4a0e-9d1b-5a5a1c9b3e01";
	private static final String MOVEMENT_SPEED_MODIFIER_ID = "6d1f0f7a-3f1c-4a0e-9d1b-5a5a1c9b3e02";
	private static final String LUCK_MODIFIER_ID = "6d1f0f7a-3f1c-4a0e-9d1b-5a5a1c9b3e03";

	/**
	 * Creates the curse effect with its attribute penalties attached.
	 *
	 * @param color packed {@code 0xRRGGBB} tint used for particles and the potion
	 */
	public WitchCurseEffect(int color) {
		super(MobEffectCategory.HARMFUL, color);

		this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_MODIFIER_ID,
				ATTACK_DAMAGE_PENALTY, AttributeModifier.Operation.MULTIPLY_TOTAL);
		this.addAttributeModifier(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED_MODIFIER_ID,
				MOVEMENT_SPEED_PENALTY, AttributeModifier.Operation.MULTIPLY_TOTAL);
		this.addAttributeModifier(Attributes.LUCK, LUCK_MODIFIER_ID,
				LUCK_PENALTY, AttributeModifier.Operation.ADDITION);
	}

	/**
	 * Declares that no item can cure the curse.
	 *
	 * <p>Leaving the list empty is what makes milk ineffective. The only way to
	 * remove the effect is {@code WitchCurseManager#clearCurse}, which is invoked by
	 * the curse-breaking potion's instant effect or by killing the caster.</p>
	 *
	 * @return a fresh mutable empty list, so Forge may add curative items safely
	 */
	@NotNull
	@Override
	public List<ItemStack> getCurativeItems() {
		return new ArrayList<>();
	}

	/**
	 * Disables all periodic logic for this effect.
	 *
	 * @param duration remaining duration, ignored
	 * @param amplifier effect amplifier, ignored
	 * @return always {@code false}
	 */
	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return false;
	}
}
