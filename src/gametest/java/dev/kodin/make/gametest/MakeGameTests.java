package dev.kodin.make.gametest;

import dev.kodin.make.block.ModBlocks;
import dev.kodin.make.block.entity.BatteryBlockEntity;
import dev.kodin.make.block.entity.BlockDrillBlockEntity;
import dev.kodin.make.block.entity.WaterWheelGeneratorBlockEntity;
import dev.kodin.make.item.ModComponents;
import dev.kodin.make.item.ModItems;
import dev.kodin.make.item.PoweredDrillItem;
import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.lang.reflect.Method;

public final class MakeGameTests implements CustomTestMethodInvoker {
	@GameTest
	public void batteryClampsStoredEnergy(GameTestHelper context) {
		BlockPos relative = new BlockPos(1, 1, 1);
		context.setBlock(relative, ModBlocks.BATTERY);
		BatteryBlockEntity battery = (BatteryBlockEntity) context.getLevel().getBlockEntity(context.absolutePos(relative));
		context.assertTrue(battery != null, "Battery block entity was not created");
		context.assertTrue(battery.insert(200_000, false) == 256, "Battery must enforce its per-tick insertion limit");
		context.assertTrue(battery.amount() == 256, "Battery stored an unexpected amount");
		context.succeed();
	}

	@GameTest
	public void submergedGeneratorPowersCableAndBattery(GameTestHelper context) {
		BlockPos generatorRelative = new BlockPos(1, 2, 1);
		BlockPos cableRelative = new BlockPos(2, 2, 1);
		BlockPos batteryRelative = new BlockPos(3, 2, 1);
		context.setBlock(generatorRelative, ModBlocks.WATER_WHEEL_GENERATOR.defaultBlockState()
				.setValue(BlockStateProperties.WATERLOGGED, true));
		context.setBlock(cableRelative, ModBlocks.ENERGY_CABLE);
		context.setBlock(batteryRelative, ModBlocks.BATTERY);

		BlockPos generatorPos = context.absolutePos(generatorRelative);
		WaterWheelGeneratorBlockEntity generator =
				(WaterWheelGeneratorBlockEntity) context.getLevel().getBlockEntity(generatorPos);
		BatteryBlockEntity battery =
				(BatteryBlockEntity) context.getLevel().getBlockEntity(context.absolutePos(batteryRelative));
		context.assertTrue(generator != null && battery != null, "Energy block entities were not created");

		context.runAfterDelay(2, () -> {
			context.assertTrue(generator.generationRate() == 20, "A waterlogged generator must generate at least 20 E/t");
			context.assertTrue(battery.amount() >= 20, "Cable network did not transfer generated energy into the battery");
			context.assertTrue(context.getBlockState(cableRelative).getValue(BlockStateProperties.POWERED),
					"Cable did not show its powered state while transferring energy");
			context.succeed();
		});
	}

	@GameTest
	public void generatorBesideWaterDoesNotRun(GameTestHelper context) {
		BlockPos generatorRelative = new BlockPos(1, 2, 1);
		context.setBlock(generatorRelative, ModBlocks.WATER_WHEEL_GENERATOR);
		context.setBlock(new BlockPos(1, 2, 0), net.minecraft.world.level.block.Blocks.WATER);
		WaterWheelGeneratorBlockEntity generator = (WaterWheelGeneratorBlockEntity) context.getLevel()
				.getBlockEntity(context.absolutePos(generatorRelative));
		context.runAfterDelay(2, () -> {
			context.assertTrue(generator != null && generator.generationRate() == 0,
					"A generator beside water must remain inactive until it is waterlogged");
			context.succeed();
		});
	}

	@GameTest(maxTicks = 40)
	public void blockDrillMinesDownAndStoresDrops(GameTestHelper context) {
		BlockPos drillRelative = new BlockPos(2, 3, 2);
		BlockPos targetRelative = drillRelative.below();
		context.setBlock(targetRelative, net.minecraft.world.level.block.Blocks.STONE);
		context.setBlock(drillRelative, ModBlocks.BLOCK_DRILL);
		BlockDrillBlockEntity drill = (BlockDrillBlockEntity) context.getLevel()
				.getBlockEntity(context.absolutePos(drillRelative));
		context.assertTrue(drill != null, "Block Drill block entity was not created");
		context.assertTrue(drill.insert(BlockDrillBlockEntity.ENERGY_PER_BLOCK, false)
				== BlockDrillBlockEntity.ENERGY_PER_BLOCK, "Block Drill did not accept power");

		context.runAfterDelay(BlockDrillBlockEntity.TICKS_PER_BLOCK + 2, () -> {
			context.assertTrue(context.getBlockState(targetRelative).is(ModBlocks.DRILL_SHAFT),
					"Block Drill did not leave a visible shaft");
			boolean foundCobblestone = false;
			for (int slot = 0; slot < drill.getContainerSize(); slot++) {
				if (drill.getItem(slot).is(net.minecraft.world.item.Items.COBBLESTONE)) {
					foundCobblestone = true;
					break;
				}
			}
			context.assertTrue(foundCobblestone, "Block Drill did not store the mined drop");
			context.succeed();
		});
	}

	@GameTest
	public void idleBlockDrillDoesNotDrainBattery(GameTestHelper context) {
		BlockPos batteryRelative = new BlockPos(1, 3, 1);
		BlockPos cableRelative = new BlockPos(2, 3, 1);
		BlockPos drillRelative = new BlockPos(3, 3, 1);
		context.setBlock(batteryRelative, ModBlocks.BATTERY);
		context.setBlock(cableRelative, ModBlocks.ENERGY_CABLE);
		context.setBlock(drillRelative.below(), net.minecraft.world.level.block.Blocks.BEDROCK);
		context.setBlock(drillRelative, ModBlocks.BLOCK_DRILL);
		BatteryBlockEntity battery = (BatteryBlockEntity) context.getLevel()
				.getBlockEntity(context.absolutePos(batteryRelative));
		context.assertTrue(battery != null && battery.insert(256, false) == 256,
				"Battery setup failed");

		context.runAfterDelay(3, () -> {
			context.assertTrue(battery.amount() == 256,
					"An idle machine drained energy that the Battery should preserve");
			context.assertTrue(!context.getBlockState(cableRelative).getValue(BlockStateProperties.POWERED),
					"Cable should not animate when no energy is moving");
			context.succeed();
		});
	}

	@GameTest
	public void poweredDrillMinesThreeByThree(GameTestHelper context) {
		BlockPos centerRelative = new BlockPos(3, 3, 3);
		for (int x = -1; x <= 1; x++) {
			for (int y = -1; y <= 1; y++) {
				context.setBlock(centerRelative.offset(x, y, 0), net.minecraft.world.level.block.Blocks.STONE);
			}
		}
		BlockPos center = context.absolutePos(centerRelative);
		ServerPlayer player = context.makeMockServerPlayerInLevel();
		player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
		player.setPos(center.getX() + 0.5, center.getY() + 0.5, center.getZ() - 2);
		player.setYRot(0);
		player.setXRot(0);
		ItemStack drill = new ItemStack(ModItems.POWERED_DRILL);
		drill.set(ModComponents.ENERGY, 1_000L);
		player.setItemInHand(InteractionHand.MAIN_HAND, drill);
		drill = player.getMainHandItem();

		((PoweredDrillItem) ModItems.POWERED_DRILL).mineBlock(
				drill, context.getLevel(), context.getLevel().getBlockState(center), center, player);

		for (int x = -1; x <= 1; x++) {
			for (int y = -1; y <= 1; y++) {
				if (x != 0 || y != 0) {
					context.assertTrue(context.getBlockState(centerRelative.offset(x, y, 0)).isAir(),
							"Powered Drill did not mine the complete 3x3 plane");
				}
			}
		}
		long remainingEnergy = drill.getOrDefault(ModComponents.ENERGY, 0L);
		context.assertTrue(remainingEnergy == 1_000L - 9 * PoweredDrillItem.ENERGY_PER_BLOCK,
				"Powered Drill energy was " + remainingEnergy + " E after mining nine blocks");
		context.succeed();
	}

	@Override
	public void invokeTestMethod(GameTestHelper context, Method method) throws ReflectiveOperationException {
		method.invoke(this, context);
	}
}
