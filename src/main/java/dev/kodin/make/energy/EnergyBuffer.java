package dev.kodin.make.energy;

import java.util.Objects;
import java.util.function.LongConsumer;

public final class EnergyBuffer implements EnergyStorage {
	private final long capacity;
	private final long maxInsert;
	private final long maxExtract;
	private final LongConsumer changed;
	private long amount;

	public EnergyBuffer(long capacity, long maxInsert, long maxExtract, LongConsumer changed) {
		if (capacity < 0 || maxInsert < 0 || maxExtract < 0) {
			throw new IllegalArgumentException("Energy limits must be non-negative");
		}
		this.capacity = capacity;
		this.maxInsert = maxInsert;
		this.maxExtract = maxExtract;
		this.changed = Objects.requireNonNull(changed);
	}

	@Override
	public long amount() {
		return amount;
	}

	@Override
	public long capacity() {
		return capacity;
	}

	@Override
	public long insert(long maxAmount, boolean simulate) {
		long inserted = Math.min(Math.max(0, maxAmount), Math.min(maxInsert, capacity - amount));
		if (!simulate && inserted > 0) {
			amount += inserted;
			changed.accept(amount);
		}
		return inserted;
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		long extracted = Math.min(Math.max(0, maxAmount), Math.min(maxExtract, amount));
		if (!simulate && extracted > 0) {
			amount -= extracted;
			changed.accept(amount);
		}
		return extracted;
	}

	public void setAmount(long amount) {
		this.amount = Math.clamp(amount, 0, capacity);
		changed.accept(this.amount);
	}
}
