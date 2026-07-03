package dev.kodin.make.block.entity;

import dev.kodin.make.block.ModBlocks;
import dev.kodin.make.energy.EnergyStorage;
import dev.kodin.make.energy.EnergyDemand;
import dev.kodin.make.energy.MakeEnergyApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class EnergyNetworkManager {
	public static final long NETWORK_THROUGHPUT = 256;
	private static final Map<Level, Map<Long, Long>> PROCESSED = new WeakHashMap<>();

	private EnergyNetworkManager() {
	}

	public static void processConnected(Level level, BlockPos endpointPos) {
		if (level.isClientSide()) {
			return;
		}
		for (Direction direction : Direction.values()) {
			BlockPos adjacent = endpointPos.relative(direction);
			if (level.isLoaded(adjacent) && level.getBlockState(adjacent).is(ModBlocks.ENERGY_CABLE)) {
				processNetwork(level, adjacent);
				return;
			}
		}
	}

	private static void processNetwork(Level level, BlockPos start) {
		Set<BlockPos> cables = new HashSet<>();
		Set<BlockPos> endpoints = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		queue.add(start.immutable());
		long root = start.asLong();

		while (!queue.isEmpty()) {
			BlockPos cable = queue.removeFirst();
			if (!cables.add(cable) || !level.isLoaded(cable)) {
				continue;
			}
			root = Math.min(root, cable.asLong());
			for (Direction direction : Direction.values()) {
				BlockPos neighbor = cable.relative(direction);
				if (!level.isLoaded(neighbor)) {
					continue;
				}
				if (level.getBlockState(neighbor).is(ModBlocks.ENERGY_CABLE)) {
					if (!cables.contains(neighbor)) {
						queue.add(neighbor.immutable());
					}
				} else if (MakeEnergyApi.BLOCK.find(level, neighbor, direction.getOpposite()) != null) {
					endpoints.add(neighbor.immutable());
				}
			}
		}

		long gameTime = level.getGameTime();
		Map<Long, Long> processedForLevel = PROCESSED.computeIfAbsent(level, ignored -> new java.util.HashMap<>());
		if (processedForLevel.getOrDefault(root, Long.MIN_VALUE) == gameTime) {
			return;
		}
		processedForLevel.put(root, gameTime);
		if (processedForLevel.size() > 4096) {
			processedForLevel.entrySet().removeIf(entry -> entry.getValue() < gameTime - 2);
		}

		List<EnergyStorage> generators = new ArrayList<>();
		List<EnergyStorage> batteries = new ArrayList<>();
		List<DemandTarget> consumers = new ArrayList<>();
		for (BlockPos pos : endpoints) {
			EnergyStorage storage = lookupAnySide(level, pos);
			if (storage == null) {
				continue;
			}
			if (level.getBlockEntity(pos) instanceof WaterWheelGeneratorBlockEntity) {
				generators.add(storage);
			} else if (level.getBlockEntity(pos) instanceof BatteryBlockEntity) {
				batteries.add(storage);
			} else {
				var blockEntity = level.getBlockEntity(pos);
				long requested = blockEntity instanceof EnergyDemand demand
						? demand.requestedEnergy()
						: Math.max(0, storage.capacity() - storage.amount());
				if (requested > 0) {
					consumers.add(new DemandTarget(storage, requested));
				}
			}
		}

		long remaining = NETWORK_THROUGHPUT;
		long before = remaining;
		remaining = transferToDemands(generators, consumers, remaining);
		remaining = transferMany(generators, batteries, remaining);
		remaining = transferToDemands(batteries, consumers, remaining);
		setCablePower(level, cables, remaining < before);
	}

	private static EnergyStorage lookupAnySide(Level level, BlockPos pos) {
		for (Direction direction : Direction.values()) {
			EnergyStorage storage = MakeEnergyApi.BLOCK.find(level, pos, direction);
			if (storage != null) {
				return storage;
			}
		}
		return null;
	}

	private static long transferMany(List<EnergyStorage> sources, List<EnergyStorage> targets, long remaining) {
		for (EnergyStorage target : targets) {
			for (EnergyStorage source : sources) {
				if (remaining <= 0) {
					return 0;
				}
				long moved = MakeEnergyApi.transfer(source, target, remaining);
				remaining -= moved;
			}
		}
		return remaining;
	}

	private static long transferToDemands(List<EnergyStorage> sources, List<DemandTarget> targets, long remaining) {
		for (DemandTarget target : targets) {
			for (EnergyStorage source : sources) {
				if (remaining <= 0 || target.remaining <= 0) {
					break;
				}
				long moved = MakeEnergyApi.transfer(source, target.storage, Math.min(remaining, target.remaining));
				remaining -= moved;
				target.remaining -= moved;
			}
		}
		return remaining;
	}

	private static void setCablePower(Level level, Set<BlockPos> cables, boolean powered) {
		for (BlockPos cable : cables) {
			BlockState state = level.getBlockState(cable);
			if (state.is(ModBlocks.ENERGY_CABLE)
					&& state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED) != powered) {
				level.setBlock(cable, dev.kodin.make.block.EnergyCableBlock.setPowered(state, powered),
						net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
			}
		}
	}

	private static final class DemandTarget {
		private final EnergyStorage storage;
		private long remaining;

		private DemandTarget(EnergyStorage storage, long remaining) {
			this.storage = storage;
			this.remaining = remaining;
		}
	}
}
