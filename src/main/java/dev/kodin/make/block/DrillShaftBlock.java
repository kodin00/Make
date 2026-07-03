package dev.kodin.make.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class DrillShaftBlock extends Block {
	public static final MapCodec<DrillShaftBlock> CODEC = simpleCodec(DrillShaftBlock::new);
	public static final BooleanProperty HEAD = BooleanProperty.create("head");
	private static final VoxelShape SHAFT_SHAPE = Block.box(6, 0, 6, 10, 16, 10);
	private static final VoxelShape HEAD_SHAPE = Block.box(4, 0, 4, 12, 16, 12);

	public DrillShaftBlock(BlockBehaviour.Properties properties) {
		super(properties.noOcclusion());
		registerDefaultState(stateDefinition.any().setValue(HEAD, false));
	}

	@Override
	protected MapCodec<? extends DrillShaftBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HEAD);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(HEAD) ? HEAD_SHAPE : SHAFT_SHAPE;
	}
}
