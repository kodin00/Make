package dev.kodin.make.block;

import com.mojang.serialization.MapCodec;
import dev.kodin.make.block.entity.BlockDrillBlockEntity;
import dev.kodin.make.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

public final class BlockDrillBlock extends EnergyMachineBlock {
	public static final MapCodec<BlockDrillBlock> CODEC = simpleCodec(BlockDrillBlock::new);

	public BlockDrillBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.LIT, false));
	}

	@Override
	protected MapCodec<? extends BlockDrillBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
		builder.add(BlockStateProperties.LIT);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new BlockDrillBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
			Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide()
				? null
				: createTickerHelper(type, ModBlockEntities.BLOCK_DRILL, BlockDrillBlockEntity::serverTick);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(BlockStateProperties.LIT)) {
			return;
		}
		level.addParticle(ParticleTypes.ELECTRIC_SPARK,
				pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
				pos.getY() + 0.15,
				pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
				0, -0.05, 0);
		if (random.nextInt(45) == 0) {
			level.playLocalSound(pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.3F, 0.65F, false);
		}
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (level.getBlockEntity(pos) instanceof BlockDrillBlockEntity drill) {
			drill.removeShaft(level);
		}
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}
}
