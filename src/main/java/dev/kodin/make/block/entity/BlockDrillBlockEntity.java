package dev.kodin.make.block.entity;

import dev.kodin.make.block.DrillShaftBlock;
import dev.kodin.make.block.ModBlocks;
import dev.kodin.make.energy.EnergyBuffer;
import dev.kodin.make.energy.EnergyDemand;
import dev.kodin.make.energy.EnergyStorage;
import dev.kodin.make.menu.BlockDrillMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;

public final class BlockDrillBlockEntity extends BaseContainerBlockEntity
		implements WorldlyContainer, EnergyStorage, EnergyDemand {
	public static final int STORAGE_SIZE = 27;
	public static final long CAPACITY = 8_000;
	public static final long ENERGY_PER_BLOCK = 100;
	public static final int TICKS_PER_BLOCK = 20;
	private static final int[] SLOTS = java.util.stream.IntStream.range(0, STORAGE_SIZE).toArray();

	private final NonNullList<ItemStack> items = NonNullList.withSize(STORAGE_SIZE, ItemStack.EMPTY);
	private final EnergyBuffer energy = new EnergyBuffer(CAPACITY, 256, ENERGY_PER_BLOCK, ignored -> setChanged());
	private int drillY = Integer.MIN_VALUE;
	private int progress;
	private boolean stopped;

	private final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> (int) energy.amount();
				case 1 -> (int) energy.capacity();
				case 2 -> progress;
				case 3 -> drillY == Integer.MIN_VALUE ? getBlockPos().getY() - 1 : drillY;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> energy.setAmount(value);
				case 2 -> progress = value;
				case 3 -> drillY = value;
				default -> {
				}
			}
		}

		@Override
		public int getCount() {
			return 4;
		}
	};

	public BlockDrillBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.BLOCK_DRILL, pos, state);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.make.block_drill");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> loaded) {
		for (int i = 0; i < Math.min(items.size(), loaded.size()); i++) {
			items.set(i, loaded.get(i));
		}
	}

	@Override
	public int getContainerSize() {
		return STORAGE_SIZE;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return false;
	}

	@Override
	public int[] getSlotsForFace(Direction direction) {
		return SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
		return true;
	}

	@Override
	public long amount() {
		return energy.amount();
	}

	@Override
	public long capacity() {
		return energy.capacity();
	}

	@Override
	public long insert(long maxAmount, boolean simulate) {
		return energy.insert(maxAmount, simulate);
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		return 0;
	}

	@Override
	public long requestedEnergy() {
		if (!(level instanceof ServerLevel serverLevel) || !canContinue(serverLevel)) {
			return 0;
		}
		return Math.max(0, ENERGY_PER_BLOCK - energy.amount());
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, items);
		energy.setAmount(input.getLongOr("energy", 0));
		drillY = input.getIntOr("drill_y", worldPosition.getY() - 1);
		progress = input.getIntOr("progress", 0);
		stopped = input.getBooleanOr("stopped", false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putLong("energy", energy.amount());
		output.putInt("drill_y", drillY);
		output.putInt("progress", progress);
		output.putBoolean("stopped", stopped);
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new BlockDrillMenu(containerId, inventory, this, data);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider lookup) {
		return saveWithoutMetadata(lookup);
	}

	public void removeShaft(ServerLevel level) {
		for (int y = worldPosition.getY() - 1; y >= level.getMinY(); y--) {
			BlockPos shaftPos = new BlockPos(worldPosition.getX(), y, worldPosition.getZ());
			if (!level.getBlockState(shaftPos).is(ModBlocks.DRILL_SHAFT)) {
				if (y < worldPosition.getY() - 1) {
					break;
				}
				continue;
			}
			level.setBlock(shaftPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, BlockDrillBlockEntity entity) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		if (entity.drillY == Integer.MIN_VALUE) {
			entity.drillY = pos.getY() - 1;
		}

		boolean canWork = entity.canContinue(serverLevel);
		boolean powered = canWork && entity.energy.amount() >= ENERGY_PER_BLOCK;
		entity.setActive(serverLevel, state, powered);

		if (powered) {
			entity.progress++;
			if (entity.progress >= TICKS_PER_BLOCK) {
				entity.mineNext(serverLevel);
				entity.progress = 0;
			}
			entity.setChanged();
		} else if (!canWork && entity.progress != 0) {
			entity.progress = 0;
			entity.setChanged();
		}
		EnergyNetworkManager.processConnected(level, pos);
	}

	private boolean canContinue(ServerLevel level) {
		if (stopped || drillY < level.getMinY()) {
			return false;
		}
		BlockPos target = targetPos();
		if (!level.isLoaded(target)) {
			return false;
		}
		BlockState targetState = level.getBlockState(target);
		if (targetState.is(Blocks.BEDROCK) || targetState.getDestroySpeed(level, target) < 0) {
			stopped = true;
			setChanged();
			return false;
		}
		if (level.getBlockEntity(target) != null) {
			return false;
		}
		return canFitDrops(getDrops(level, target, targetState));
	}

	private void mineNext(ServerLevel level) {
		BlockPos target = targetPos();
		BlockState targetState = level.getBlockState(target);
		List<ItemStack> drops = getDrops(level, target, targetState);
		if (!canFitDrops(drops) || energy.extract(ENERGY_PER_BLOCK, false) != ENERGY_PER_BLOCK) {
			return;
		}

		BlockPos previous = target.above();
		BlockState previousState = level.getBlockState(previous);
		if (previousState.is(ModBlocks.DRILL_SHAFT)) {
			level.setBlock(previous, previousState.setValue(DrillShaftBlock.HEAD, false), Block.UPDATE_CLIENTS);
		}
		level.setBlock(target,
				ModBlocks.DRILL_SHAFT.defaultBlockState().setValue(DrillShaftBlock.HEAD, true),
				Block.UPDATE_ALL);
		insertDrops(drops);
		level.levelEvent(null, 2001, target, Block.getId(targetState));
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
				target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5,
				5, 0.2, 0.2, 0.2, 0.02);
		drillY--;
		setChanged();
	}

	private BlockPos targetPos() {
		return new BlockPos(worldPosition.getX(), drillY, worldPosition.getZ());
	}

	private static List<ItemStack> getDrops(ServerLevel level, BlockPos target, BlockState state) {
		if (state.isAir()) {
			return List.of();
		}
		return Block.getDrops(state, level, target, null, null, new ItemStack(Items.DIAMOND_PICKAXE));
	}

	private boolean canFitDrops(List<ItemStack> drops) {
		NonNullList<ItemStack> copy = NonNullList.withSize(STORAGE_SIZE, ItemStack.EMPTY);
		for (int i = 0; i < STORAGE_SIZE; i++) {
			copy.set(i, items.get(i).copy());
		}
		for (ItemStack drop : drops) {
			if (!insert(copy, drop.copy())) {
				return false;
			}
		}
		return true;
	}

	private void insertDrops(List<ItemStack> drops) {
		for (ItemStack drop : drops) {
			insert(items, drop.copy());
		}
	}

	private static boolean insert(NonNullList<ItemStack> storage, ItemStack incoming) {
		for (ItemStack stored : storage) {
			if (!stored.isEmpty() && ItemStack.isSameItemSameComponents(stored, incoming)) {
				int moved = Math.min(incoming.getCount(), stored.getMaxStackSize() - stored.getCount());
				stored.grow(moved);
				incoming.shrink(moved);
				if (incoming.isEmpty()) {
					return true;
				}
			}
		}
		for (int i = 0; i < storage.size(); i++) {
			if (storage.get(i).isEmpty()) {
				int moved = Math.min(incoming.getCount(), incoming.getMaxStackSize());
				storage.set(i, incoming.copyWithCount(moved));
				incoming.shrink(moved);
				if (incoming.isEmpty()) {
					return true;
				}
			}
		}
		return incoming.isEmpty();
	}

	private void setActive(ServerLevel level, BlockState state, boolean active) {
		if (state.getValue(BlockStateProperties.LIT) != active) {
			level.setBlock(worldPosition, state.setValue(BlockStateProperties.LIT, active), Block.UPDATE_CLIENTS);
		}
	}
}
