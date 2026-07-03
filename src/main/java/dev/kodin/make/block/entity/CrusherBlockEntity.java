package dev.kodin.make.block.entity;

import dev.kodin.make.recipe.CrushingRecipe;
import dev.kodin.make.recipe.CrushingRecipeInput;
import dev.kodin.make.recipe.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public final class CrusherBlockEntity extends BaseEnergyContainerBlockEntity {
	public CrusherBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CRUSHER, pos, state, 6_000, 256, 256);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.make.crusher");
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		return 0;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot == INPUT_SLOT;
	}

	private Optional<RecipeHolder<CrushingRecipe>> recipe(Level level) {
		if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
			return serverLevel.recipeAccess().getRecipeFor(ModRecipes.CRUSHING_TYPE,
					new CrushingRecipeInput(getItem(INPUT_SLOT)), level);
		}
		return Optional.empty();
	}

	@Override
	public boolean isDemandingEnergy() {
		return level != null && recipe(level).filter(this::canCraft).isPresent();
	}

	@Override
	public long requestedEnergy() {
		return recipe(level).filter(this::canCraft)
				.map(holder -> Math.max(0L, holder.value().energyPerTick() - energy.amount()))
				.orElse(0L);
	}

	private boolean canCraft(RecipeHolder<CrushingRecipe> holder) {
		ItemStack result = holder.value().result().create();
		ItemStack output = getItem(OUTPUT_SLOT);
		return !result.isEmpty() && (output.isEmpty()
				|| ItemStack.isSameItemSameComponents(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize());
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, CrusherBlockEntity entity) {
		var recipe = entity.recipe(level);
		if (recipe.isEmpty() || !entity.canCraft(recipe.get())) {
			entity.resetProgress();
			EnergyNetworkManager.processConnected(level, pos);
			return;
		}
		CrushingRecipe value = recipe.get().value();
		entity.totalProgress = value.processingTime();
		if (entity.energy.extract(value.energyPerTick(), true) == value.energyPerTick()) {
			entity.energy.extract(value.energyPerTick(), false);
			entity.progress++;
			if (entity.progress >= entity.totalProgress) {
				ItemStack result = value.result().create();
				entity.getItem(INPUT_SLOT).shrink(1);
				if (entity.getItem(OUTPUT_SLOT).isEmpty()) {
					entity.setItem(OUTPUT_SLOT, result);
				} else {
					entity.getItem(OUTPUT_SLOT).grow(result.getCount());
				}
				entity.progress = 0;
				entity.setChanged();
			}
		}
		EnergyNetworkManager.processConnected(level, pos);
	}
}
