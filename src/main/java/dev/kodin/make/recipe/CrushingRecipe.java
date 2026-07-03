package dev.kodin.make.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public record CrushingRecipe(Ingredient ingredient, ItemStackTemplate result, int processingTime, int energyPerTick)
		implements Recipe<CrushingRecipeInput> {
	public static final MapCodec<CrushingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(CrushingRecipe::ingredient),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(CrushingRecipe::result),
			com.mojang.serialization.Codec.INT.fieldOf("processing_time").forGetter(CrushingRecipe::processingTime),
			com.mojang.serialization.Codec.INT.fieldOf("energy_per_tick").forGetter(CrushingRecipe::energyPerTick)
	).apply(instance, CrushingRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CrushingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, CrushingRecipe::ingredient,
			ItemStackTemplate.STREAM_CODEC, CrushingRecipe::result,
			ByteBufCodecs.VAR_INT, CrushingRecipe::processingTime,
			ByteBufCodecs.VAR_INT, CrushingRecipe::energyPerTick,
			CrushingRecipe::new
	);

	public CrushingRecipe {
		if (processingTime <= 0 || energyPerTick <= 0) {
			throw new IllegalArgumentException("Crushing time and energy must be positive");
		}
	}

	@Override
	public boolean matches(CrushingRecipeInput input, Level level) {
		return ingredient.test(input.item());
	}

	@Override
	public ItemStack assemble(CrushingRecipeInput input) {
		return result.create();
	}

	@Override
	public RecipeSerializer<? extends Recipe<CrushingRecipeInput>> getSerializer() {
		return ModRecipes.CRUSHING_SERIALIZER;
	}

	@Override
	public RecipeType<? extends Recipe<CrushingRecipeInput>> getType() {
		return ModRecipes.CRUSHING_TYPE;
	}

	@Override
	public @Nullable RecipeBookCategory recipeBookCategory() {
		return null;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean showNotification() {
		return true;
	}

	@Override
	public String group() {
		return "make_crushing";
	}
}
