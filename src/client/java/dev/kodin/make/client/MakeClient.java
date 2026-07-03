package dev.kodin.make.client;

import dev.kodin.make.menu.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public final class MakeClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(ModMenus.MACHINE, MachineScreen::new);
		MenuScreens.register(ModMenus.BLOCK_DRILL, BlockDrillScreen::new);
	}
}
