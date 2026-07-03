package dev.kodin.make.energy;

/**
 * Implemented by energy endpoints that should only receive power while they
 * have useful work to perform.
 */
public interface EnergyDemand {
	long requestedEnergy();
}
