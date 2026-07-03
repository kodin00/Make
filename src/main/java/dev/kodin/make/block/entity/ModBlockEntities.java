package dev.kodin.make.block.entity;

import dev.kodin.make.MakeMod;
import dev.kodin.make.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static final BlockEntityType<WaterWheelGeneratorBlockEntity> WATER_WHEEL_GENERATOR =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MakeMod.id("water_wheel_generator"),
					FabricBlockEntityTypeBuilder.create(WaterWheelGeneratorBlockEntity::new, ModBlocks.WATER_WHEEL_GENERATOR).build());
	public static final BlockEntityType<BatteryBlockEntity> BATTERY =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MakeMod.id("battery"),
					FabricBlockEntityTypeBuilder.create(BatteryBlockEntity::new, ModBlocks.BATTERY).build());
	public static final BlockEntityType<ElectricFurnaceBlockEntity> ELECTRIC_FURNACE =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MakeMod.id("electric_furnace"),
					FabricBlockEntityTypeBuilder.create(ElectricFurnaceBlockEntity::new, ModBlocks.ELECTRIC_FURNACE).build());
	public static final BlockEntityType<CrusherBlockEntity> CRUSHER =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MakeMod.id("crusher"),
					FabricBlockEntityTypeBuilder.create(CrusherBlockEntity::new, ModBlocks.CRUSHER).build());
	public static final BlockEntityType<BlockDrillBlockEntity> BLOCK_DRILL =
			Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, MakeMod.id("block_drill"),
					FabricBlockEntityTypeBuilder.create(BlockDrillBlockEntity::new, ModBlocks.BLOCK_DRILL).build());

	private ModBlockEntities() {
	}

	public static void initialize() {
		ItemStorage.SIDED.registerForBlockEntities(
				(blockEntity, direction) -> ContainerStorage.of((net.minecraft.world.Container) blockEntity, direction),
				BATTERY, ELECTRIC_FURNACE, CRUSHER, BLOCK_DRILL
		);
	}
}
