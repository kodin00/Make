package dev.kodin.make.block.entity;

import dev.kodin.make.energy.MakeEnergyApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class BatteryBlockEntity extends BaseEnergyContainerBlockEntity {
	public static final long CAPACITY = 100_000;

	public BatteryBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.BATTERY, pos, state, CAPACITY, 256, 256);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.make.battery");
	}

	@Override
	public int[] getSlotsForFace(Direction direction) {
		return new int[]{INPUT_SLOT};
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		var storage = MakeEnergyApi.ITEM.find(stack, null);
		return slot == INPUT_SLOT && storage != null && storage.amount() < storage.capacity();
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
		var storage = MakeEnergyApi.ITEM.find(stack, null);
		return slot == INPUT_SLOT && direction == Direction.DOWN && storage != null && storage.amount() >= storage.capacity();
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, BatteryBlockEntity entity) {
		ItemStack stack = entity.getItem(INPUT_SLOT);
		var itemEnergy = MakeEnergyApi.ITEM.find(stack, null);
		if (itemEnergy != null) {
			MakeEnergyApi.transfer(entity, itemEnergy, 64);
		}
		EnergyNetworkManager.processConnected(level, pos);
	}
}
