package dev.kodin.make.block.entity;

import dev.kodin.make.energy.EnergyBuffer;
import dev.kodin.make.energy.EnergyDemand;
import dev.kodin.make.energy.EnergyStorage;
import dev.kodin.make.item.ModComponents;
import dev.kodin.make.menu.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public abstract class BaseEnergyContainerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, EnergyStorage, EnergyDemand {
	protected static final int INPUT_SLOT = 0;
	protected static final int OUTPUT_SLOT = 1;
	protected final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
	protected final EnergyBuffer energy;
	protected int progress;
	protected int totalProgress;
	private final int[] inputSlots = {INPUT_SLOT};
	private final int[] outputSlots = {OUTPUT_SLOT};
	private final int[] allSlots = {INPUT_SLOT, OUTPUT_SLOT};

	protected final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> (int) energy.amount();
				case 1 -> (int) energy.capacity();
				case 2 -> progress;
				case 3 -> totalProgress;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> energy.setAmount(value);
				case 2 -> progress = value;
				case 3 -> totalProgress = value;
				default -> {
				}
			}
		}

		@Override
		public int getCount() {
			return 4;
		}
	};

	protected BaseEnergyContainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
											 long capacity, long maxInsert, long maxExtract) {
		super(type, pos, state);
		this.energy = new EnergyBuffer(capacity, maxInsert, maxExtract, ignored -> setChanged());
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		for (int i = 0; i < Math.min(this.items.size(), items.size()); i++) {
			this.items.set(i, items.get(i));
		}
	}

	@Override
	public int getContainerSize() {
		return items.size();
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
		return energy.extract(maxAmount, simulate);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, items);
		energy.setAmount(input.getLongOr("energy", 0));
		progress = input.getIntOr("progress", 0);
		totalProgress = input.getIntOr("total_progress", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putLong("energy", energy.amount());
		output.putInt("progress", progress);
		output.putInt("total_progress", totalProgress);
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		energy.setAmount(components.getOrDefault(ModComponents.ENERGY, 0L));
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		builder.set(ModComponents.ENERGY, energy.amount());
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider lookup) {
		return saveWithoutMetadata(lookup);
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new MachineMenu(containerId, inventory, this, data);
	}

	@Override
	public int[] getSlotsForFace(Direction direction) {
		return direction == Direction.DOWN ? outputSlots : inputSlots;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
		return slot == INPUT_SLOT && canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
		return slot == OUTPUT_SLOT && direction == Direction.DOWN;
	}

	public boolean isDemandingEnergy() {
		return false;
	}

	@Override
	public long requestedEnergy() {
		return isDemandingEnergy() ? Math.max(0, energy.capacity() - energy.amount()) : 0;
	}

	protected void resetProgress() {
		if (progress != 0 || totalProgress != 0) {
			progress = 0;
			totalProgress = 0;
			setChanged();
		}
	}
}
