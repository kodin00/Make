package dev.kodin.make.menu;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class MachineMenu extends AbstractContainerMenu {
	private static final int MACHINE_SLOTS = 2;
	private final Container container;
	private final ContainerData data;

	public MachineMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(4));
	}

	public MachineMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
		super(ModMenus.MACHINE, containerId);
		checkContainerSize(container, MACHINE_SLOTS);
		checkContainerDataCount(data, 4);
		this.container = container;
		this.data = data;
		container.startOpen(inventory.player);
		addSlot(new Slot(container, 0, 56, 35));
		addSlot(new Slot(container, 1, 116, 35) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		addStandardInventorySlots(inventory, 8, 84);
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

	public int totalProgress() {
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
		if (index < MACHINE_SLOTS) {
			if (!moveItemStackTo(stack, MACHINE_SLOTS, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!moveItemStackTo(stack, 0, 1, false)) {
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
