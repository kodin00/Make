package dev.kodin.make.block;

import com.mojang.serialization.MapCodec;
import dev.kodin.make.energy.MakeEnergyApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class EnergyCableBlock extends Block {
	public static final MapCodec<EnergyCableBlock> CODEC = simpleCodec(EnergyCableBlock::new);
	private static final BooleanProperty[] CONNECTIONS = {
			BlockStateProperties.DOWN, BlockStateProperties.UP, BlockStateProperties.NORTH,
			BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST
	};
	private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);

	public EnergyCableBlock(BlockBehaviour.Properties properties) {
		super(properties.noOcclusion());
		BlockState state = stateDefinition.any().setValue(BlockStateProperties.POWERED, false);
		for (BooleanProperty property : CONNECTIONS) {
			state = state.setValue(property, false);
		}
		registerDefaultState(state);
	}

	@Override
	protected MapCodec<? extends EnergyCableBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONNECTIONS).add(BlockStateProperties.POWERED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = defaultBlockState();
		for (Direction direction : Direction.values()) {
			state = state.setValue(property(direction), canConnect(context.getLevel(), context.getClickedPos().relative(direction), direction.getOpposite()));
		}
		return state;
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
									 Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		return state.setValue(property(direction), canConnect(level, neighborPos, direction.getOpposite()));
	}

	private static boolean canConnect(LevelReader level, BlockPos pos, Direction side) {
		if (level.getBlockState(pos).is(ModBlocks.ENERGY_CABLE)) {
			return true;
		}
		if (level instanceof net.minecraft.world.level.Level actualLevel) {
			return MakeEnergyApi.BLOCK.find(actualLevel, pos, side) != null;
		}
		return false;
	}

	private static BooleanProperty property(Direction direction) {
		return switch (direction) {
			case DOWN -> BlockStateProperties.DOWN;
			case UP -> BlockStateProperties.UP;
			case NORTH -> BlockStateProperties.NORTH;
			case SOUTH -> BlockStateProperties.SOUTH;
			case WEST -> BlockStateProperties.WEST;
			case EAST -> BlockStateProperties.EAST;
		};
	}

	public static BlockState setPowered(BlockState state, boolean powered) {
		return state.setValue(BlockStateProperties.POWERED, powered);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return CORE;
	}
}
