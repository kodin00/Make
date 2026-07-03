package dev.kodin.make.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public final class ElectricFurnaceBlockEntity extends BaseEnergyContainerBlockEntity {
	public static final long ENERGY_PER_TICK = 20;

	public ElectricFurnaceBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.ELECTRIC_FURNACE, pos, state, 4_000, 256, ENERGY_PER_TICK);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.make.electric_furnace");
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		return 0;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot == INPUT_SLOT;
	}

	private Optional<RecipeHolder<net.minecraft.world.item.crafting.SmeltingRecipe>> recipe(Level level) {
		if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
			return serverLevel.recipeAccess().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(getItem(INPUT_SLOT)), level);
		}
		return Optional.empty();
	}

	@Override
	public boolean isDemandingEnergy() {
		return level != null && recipe(level).filter(this::canCraft).isPresent();
	}

	@Override
	public long requestedEnergy() {
		return isDemandingEnergy() ? Math.max(0, ENERGY_PER_TICK - energy.amount()) : 0;
	}

	private boolean canCraft(RecipeHolder<? extends AbstractCookingRecipe> holder) {
		ItemStack result = holder.value().assemble(new SingleRecipeInput(getItem(INPUT_SLOT)));
		ItemStack output = getItem(OUTPUT_SLOT);
		return !result.isEmpty() && (output.isEmpty()
				|| ItemStack.isSameItemSameComponents(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize());
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, ElectricFurnaceBlockEntity entity) {
		var recipe = entity.recipe(level);
		if (recipe.isEmpty() || !entity.canCraft(recipe.get())) {
			entity.resetProgress();
			EnergyNetworkManager.processConnected(level, pos);
			return;
		}
		entity.totalProgress = Math.max(20, recipe.get().value().cookingTime() / 2);
		if (entity.energy.extract(ENERGY_PER_TICK, true) == ENERGY_PER_TICK) {
			entity.energy.extract(ENERGY_PER_TICK, false);
			entity.progress++;
			if (entity.progress >= entity.totalProgress) {
				ItemStack result = recipe.get().value().assemble(new SingleRecipeInput(entity.getItem(INPUT_SLOT)));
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
