package com.github.thejrossdev.alaya_core.common.recipe;

import com.github.thejrossdev.alaya_core.init.ModPotions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import org.jetbrains.annotations.NotNull;

/**
 * Brewing recipe of the curse-breaking draught.
 *
 * <p>Implemented as a custom {@link IBrewingRecipe} instead of the generic
 * {@code BrewingRecipeRegistry.addRecipe(ItemStack...)} helper because the helper
 * matches inputs by item only. Every potion shares the same item
 * ({@code minecraft:potion}), so a plain recipe could not tell an
 * {@code awkward} base apart from a water bottle. This implementation compares the
 * potion type instead.</p>
 *
 * <p>Recipe: {@code awkward potion + amethyst shard -> curse_break}.</p>
 *
 * <p>Amethyst is used because vanilla already binds a ghast tear to awkward potions
 * (regeneration), and {@code BrewingRecipeRegistry} returns the first match, so a
 * custom recipe on a taken ingredient would never fire.</p>
 *
 * @since 1.0
 */
public class CurseBreakBrewingRecipe implements IBrewingRecipe {
	private final Potion inputPotion = Potions.AWKWARD;
	private final Potion outputPotion;

	/**
	 * Creates the recipe bound to the registered output potion.
	 *
	 * @param outputPotion the potion produced by this recipe
	 */
	public CurseBreakBrewingRecipe(@NotNull Potion outputPotion) {
		this.outputPotion = outputPotion;
	}

	/**
	 * Accepts a potion of the required base type.
	 *
	 * @param input the stack in a bottle slot
	 * @return {@code true} for an awkward potion
	 */
	@Override
	public boolean isInput(@NotNull ItemStack input) {
		return input.is(Items.POTION) && PotionUtils.getPotion(input) == this.inputPotion;
	}

	/**
	 * Accepts an amethyst shard as the brewing ingredient.
	 *
	 * @param ingredient the stack in the ingredient slot
	 * @return {@code true} for an amethyst shard
	 */
	@Override
	public boolean isIngredient(@NotNull ItemStack ingredient) {
		return ingredient.is(Items.AMETHYST_SHARD);
	}

	/**
	 * Produces the cleansing draught.
	 *
	 * @param input the potion being brewed
	 * @param ingredient the brewing ingredient
	 * @return the brewed draught, or an empty stack when the pair does not match
	 */
	@Override
	public ItemStack getOutput(@NotNull ItemStack input, @NotNull ItemStack ingredient) {
		if (!isInput(input) || !isIngredient(ingredient)) {
			return ItemStack.EMPTY;
		}

		ItemStack output = new ItemStack(Items.POTION);
		return PotionUtils.setPotion(output, this.outputPotion);
	}

	/**
	 * Creates the recipe using the registered output potion.
	 *
	 * @return a recipe instance, or {@code null} when the potion is not registered yet
	 */
	public static CurseBreakBrewingRecipe create() {
		Potion potion = ModPotions.CURSE_BREAK.get();
		return new CurseBreakBrewingRecipe(potion);
	}
}
