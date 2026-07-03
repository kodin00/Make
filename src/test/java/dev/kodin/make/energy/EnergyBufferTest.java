package dev.kodin.make.energy;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class EnergyBufferTest {
	@Test
	void clampsInsertionAndExtraction() {
		EnergyBuffer buffer = new EnergyBuffer(100, 40, 25, ignored -> {
		});

		assertEquals(40, buffer.insert(80, false));
		assertEquals(40, buffer.amount());
		assertEquals(25, buffer.extract(80, false));
		assertEquals(15, buffer.amount());
		assertEquals(0, buffer.insert(-10, false));
		assertEquals(0, buffer.extract(-10, false));
	}

	@Test
	void simulationNeverMutates() {
		AtomicLong changes = new AtomicLong();
		EnergyBuffer buffer = new EnergyBuffer(100, 100, 100, ignored -> changes.incrementAndGet());
		buffer.setAmount(30);
		long baseline = changes.get();

		assertEquals(70, buffer.insert(100, true));
		assertEquals(30, buffer.extract(100, true));
		assertEquals(30, buffer.amount());
		assertEquals(baseline, changes.get());
	}

	@Test
	void transferConservesEnergy() {
		EnergyBuffer source = new EnergyBuffer(100, 100, 100, ignored -> {
		});
		EnergyBuffer target = new EnergyBuffer(25, 25, 25, ignored -> {
		});
		source.setAmount(80);
		target.setAmount(10);

		assertEquals(15, MakeEnergyApi.transfer(source, target, 60));
		assertEquals(65, source.amount());
		assertEquals(25, target.amount());
		assertEquals(90, source.amount() + target.amount());
	}
}
