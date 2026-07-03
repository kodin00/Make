package dev.kodin.make.block;

import com.mojang.serialization.MapCodec;
import dev.kodin.make.block.entity.BatteryBlockEntity;
import dev.kodin.make.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public final class BatteryBlock extends EnergyMachineBlock {
	public static final MapCodec<BatteryBlock> CODEC = simpleCodec(BatteryBlock::new);

	public BatteryBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BatteryBlock> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new BatteryBlockEntity(pos, state);
	}

	@Override
	public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
		if (!level.isClientSide() && !player.isCreative()) {
			ItemStack drop = new ItemStack(this);
			if (blockEntity instanceof BatteryBlockEntity battery) {
				drop.set(dev.kodin.make.item.ModComponents.ENERGY, battery.amount());
			}
			popResource(level, pos, drop);
		}
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.BATTERY, BatteryBlockEntity::serverTick);
	}
}
