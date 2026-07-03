package dev.kodin.make;

import dev.kodin.make.block.ModBlocks;
import dev.kodin.make.item.ModCreativeTab;
import dev.kodin.make.block.entity.ModBlockEntities;
import dev.kodin.make.energy.MakeEnergyApi;
import dev.kodin.make.item.ModComponents;
import dev.kodin.make.item.ModItems;
import dev.kodin.make.menu.ModMenus;
import dev.kodin.make.recipe.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MakeMod implements ModInitializer {
	public static final String MOD_ID = "make";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModComponents.initialize();
		ModItems.initialize();
		ModBlocks.initialize();
		ModCreativeTab.initialize();
		ModBlockEntities.initialize();
		ModMenus.initialize();
		ModRecipes.initialize();
		MakeEnergyApi.initialize();
		LOGGER.info("Make 0.1.0 initialized");
	}
}
