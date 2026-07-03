package dev.kodin.make.energy;

import dev.kodin.make.MakeMod;
import dev.kodin.make.block.entity.ModBlockEntities;
import dev.kodin.make.item.ModItems;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.minecraft.core.Direction;

public final class MakeEnergyApi {
	public static final BlockApiLookup<EnergyStorage, Direction> BLOCK =
			BlockApiLookup.get(MakeMod.id("energy_storage"), EnergyStorage.class, Direction.class);
	public static final ItemApiLookup<EnergyStorage, Void> ITEM =
			ItemApiLookup.get(MakeMod.id("item_energy_storage"), EnergyStorage.class, Void.class);

	private MakeEnergyApi() {
	}

	public static void initialize() {
		BLOCK.registerSelf(
				ModBlockEntities.WATER_WHEEL_GENERATOR,
				ModBlockEntities.BATTERY,
				ModBlockEntities.ELECTRIC_FURNACE,
				ModBlockEntities.CRUSHER,
				ModBlockEntities.BLOCK_DRILL
		);
		ITEM.registerForItems((stack, ignored) -> ModItems.drillEnergy(stack), ModItems.POWERED_DRILL);
	}

	public static long transfer(EnergyStorage source, EnergyStorage target, long limit) {
		long extractable = source.extract(limit, true);
		long acceptable = target.insert(extractable, true);
		long extracted = source.extract(acceptable, false);
		return target.insert(extracted, false);
	}
}
