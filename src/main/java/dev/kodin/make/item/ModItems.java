package dev.kodin.make.item;

import dev.kodin.make.MakeMod;
import dev.kodin.make.energy.EnergyStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public final class ModItems {
	public static final Item POWERED_DRILL = register(
			"powered_drill",
			properties -> new PoweredDrillItem(properties
					.stacksTo(1)
					.pickaxe(ToolMaterial.DIAMOND, 1.0F, -2.8F)
					.component(ModComponents.ENERGY, 0L))
	);

	private ModItems() {
	}

	private static Item register(String name, java.util.function.Function<Item.Properties, Item> factory) {
		var id = MakeMod.id(name);
		var key = ResourceKey.create(Registries.ITEM, id);
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
	}

	public static EnergyStorage drillEnergy(net.minecraft.world.item.ItemStack stack) {
		return new StackEnergyStorage(stack, PoweredDrillItem.CAPACITY);
	}

	public static void initialize() {
	}
}
