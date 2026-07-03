package dev.kodin.make.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record CrushingRecipeInput(ItemStack item) implements RecipeInput {
	@Override
	public ItemStack getItem(int index) {
		return index == 0 ? item : ItemStack.EMPTY;
	}

	@Override
	public int size() {
		return 1;
	}
}
