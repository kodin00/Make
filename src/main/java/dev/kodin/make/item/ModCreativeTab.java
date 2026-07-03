package dev.kodin.make.item;

import dev.kodin.make.MakeMod;
import dev.kodin.make.block.ModBlocks;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTab {
	public static final CreativeModeTab MAKE = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			MakeMod.id("make"),
			FabricCreativeModeTab.builder()
					.title(Component.translatable("itemGroup.make"))
					.icon(() -> new ItemStack(ModBlocks.WATER_WHEEL_GENERATOR))
					.displayItems((parameters, output) -> {
						output.accept(ModBlocks.WATER_WHEEL_GENERATOR);
						output.accept(ModBlocks.ENERGY_CABLE);
						output.accept(ModBlocks.BATTERY);
						output.accept(ModBlocks.ELECTRIC_FURNACE);
						output.accept(ModBlocks.CRUSHER);
						output.accept(ModBlocks.BLOCK_DRILL);
						output.accept(ModItems.POWERED_DRILL);
					})
					.build()
	);

	private ModCreativeTab() {
	}

	public static void initialize() {
	}
}
