package dev.kodin.make.item;

import dev.kodin.make.energy.EnergyStorage;
import net.minecraft.world.item.ItemStack;

final class StackEnergyStorage implements EnergyStorage {
	private final ItemStack stack;
	private final long capacity;

	StackEnergyStorage(ItemStack stack, long capacity) {
		this.stack = stack;
		this.capacity = capacity;
	}

	@Override
	public long amount() {
		return Math.clamp(stack.getOrDefault(ModComponents.ENERGY, 0L), 0, capacity);
	}

	@Override
	public long capacity() {
		return capacity;
	}

	@Override
	public long insert(long maxAmount, boolean simulate) {
		long inserted = Math.min(Math.max(0, maxAmount), capacity - amount());
		if (!simulate && inserted > 0) {
			stack.set(ModComponents.ENERGY, amount() + inserted);
		}
		return inserted;
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		long extracted = Math.min(Math.max(0, maxAmount), amount());
		if (!simulate && extracted > 0) {
			stack.set(ModComponents.ENERGY, amount() - extracted);
		}
		return extracted;
	}
}
