package dev.kodin.make.menu;

import dev.kodin.make.block.entity.BlockDrillBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class BlockDrillMenu extends AbstractContainerMenu {
	private static final int STORAGE_SLOTS = BlockDrillBlockEntity.STORAGE_SIZE;
	private final Container container;
	private final ContainerData data;

	public BlockDrillMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(STORAGE_SLOTS), new SimpleContainerData(4));
	}

	public BlockDrillMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
		super(ModMenus.BLOCK_DRILL, containerId);
		checkContainerSize(container, STORAGE_SLOTS);
		checkContainerDataCount(data, 4);
		this.container = container;
		this.data = data;
		container.startOpen(inventory.player);

		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new Slot(container, column + row * 9, 17 + column * 18, 20 + row * 18) {
					@Override
					public boolean mayPlace(ItemStack stack) {
						return false;
					}
				});
			}
		}
		addStandardInventorySlots(inventory, 17, 96);
		addDataSlots(data);
	}

	public int energy() {
		return data.get(0);
	}

	public int capacity() {
		return data.get(1);
	}

	public int progress() {
		return data.get(2);
	}

	public int drillY() {
		return data.get(3);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack original = slot.getItem().copy();
		ItemStack stack = slot.getItem();
		if (index < STORAGE_SLOTS) {
			if (!moveItemStackTo(stack, STORAGE_SLOTS, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return container.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		container.stopOpen(player);
	}
}
