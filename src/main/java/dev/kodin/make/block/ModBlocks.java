package dev.kodin.make.block;

import dev.kodin.make.MakeMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public final class ModBlocks {
	public static final Block WATER_WHEEL_GENERATOR = register("water_wheel_generator", WaterWheelGeneratorBlock::new);
	public static final Block ENERGY_CABLE = register("energy_cable", EnergyCableBlock::new);
	public static final Block BATTERY = register("battery", BatteryBlock::new);
	public static final Block ELECTRIC_FURNACE = register("electric_furnace", ElectricFurnaceBlock::new);
	public static final Block CRUSHER = register("crusher", CrusherBlock::new);
	public static final Block BLOCK_DRILL = register("block_drill", BlockDrillBlock::new);
	public static final Block DRILL_SHAFT = registerWithoutItem("drill_shaft", DrillShaftBlock::new);

	private ModBlocks() {
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory) {
		var id = MakeMod.id(name);
		var blockKey = ResourceKey.create(Registries.BLOCK, id);
		var itemKey = ResourceKey.create(Registries.ITEM, id);
		var properties = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).setId(blockKey);
		var block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties));
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		return block;
	}

	private static Block registerWithoutItem(String name, Function<BlockBehaviour.Properties, Block> factory) {
		var id = MakeMod.id(name);
		var blockKey = ResourceKey.create(Registries.BLOCK, id);
		var properties = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)
				.setId(blockKey)
				.strength(-1.0F, 3_600_000.0F)
				.noLootTable();
		return Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties));
	}

	public static void initialize() {
	}
}
