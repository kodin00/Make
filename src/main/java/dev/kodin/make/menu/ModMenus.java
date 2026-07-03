package dev.kodin.make.menu;

import dev.kodin.make.MakeMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
	public static final MenuType<MachineMenu> MACHINE = Registry.register(
			BuiltInRegistries.MENU,
			MakeMod.id("machine"),
			new MenuType<>(MachineMenu::new, FeatureFlagSet.of())
	);
	public static final MenuType<BlockDrillMenu> BLOCK_DRILL = Registry.register(
			BuiltInRegistries.MENU,
			MakeMod.id("block_drill"),
			new MenuType<>(BlockDrillMenu::new, FeatureFlagSet.of())
	);

	private ModMenus() {
	}

	public static void initialize() {
	}
}
