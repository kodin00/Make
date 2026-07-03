package dev.kodin.make.recipe;

import dev.kodin.make.MakeMod;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class ModRecipes {
	public static final RecipeSerializer<CrushingRecipe> CRUSHING_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			MakeMod.id("crushing"),
			new RecipeSerializer<>(CrushingRecipe.CODEC, CrushingRecipe.STREAM_CODEC)
	);
	public static final RecipeType<CrushingRecipe> CRUSHING_TYPE = Registry.register(
			BuiltInRegistries.RECIPE_TYPE,
			MakeMod.id("crushing"),
			new RecipeType<>() {
			}
	);

	private ModRecipes() {
	}

	public static void initialize() {
		RecipeSynchronization.synchronizeRecipeSerializer(CRUSHING_SERIALIZER);
	}
}
