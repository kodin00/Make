package dev.kodin.make.energy;

/**
 * A simple, side-aware energy capability. Implementations must never insert or
 * extract more than requested, and simulated operations must not mutate state.
 */
public interface EnergyStorage {
	long amount();

	long capacity();

	long insert(long maxAmount, boolean simulate);

	long extract(long maxAmount, boolean simulate);
}
