package dev.kodin.make.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class WaterWheelGeneratorBlockEntity extends BaseEnergyContainerBlockEntity {
	public static final long CAPACITY = 1_000;
	public static final long ENERGY_PER_FACE = 20;
	private int generationRate;

	public WaterWheelGeneratorBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.WATER_WHEEL_GENERATOR, pos, state, CAPACITY, 0, 256);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.make.water_wheel_generator");
	}

	@Override
	public boolean canPlaceItem(int slot, net.minecraft.world.item.ItemStack stack) {
		return false;
	}

	@Override
	public long insert(long maxAmount, boolean simulate) {
		return 0;
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		long availableAboveLiveReserve = Math.max(0, energy.amount() - generationRate);
		return energy.extract(Math.min(maxAmount, availableAboveLiveReserve), simulate);
	}

	public int generationRate() {
		return generationRate;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, WaterWheelGeneratorBlockEntity entity) {
		int waterFaces = 0;
		if (state.getValue(BlockStateProperties.WATERLOGGED)) {
			for (Direction direction : Direction.values()) {
				if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)) {
					waterFaces++;
				}
			}
		}
		entity.generationRate = state.getValue(BlockStateProperties.WATERLOGGED)
				? (int) Math.min(80, (1 + waterFaces) * ENERGY_PER_FACE)
				: 0;
		entity.energy.setAmount(entity.energy.amount() + entity.generationRate);

		boolean active = entity.generationRate > 0;
		if (state.getValue(BlockStateProperties.LIT) != active) {
			level.setBlock(pos, state.setValue(BlockStateProperties.LIT, active), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
		}
		EnergyNetworkManager.processConnected(level, pos);
	}
}
