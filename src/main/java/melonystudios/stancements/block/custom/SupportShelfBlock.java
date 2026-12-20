package melonystudios.stancements.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.stream.Stream;

public class SupportShelfBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<SupportShelfBlock> CODEC = simpleCodec(SupportShelfBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final VoxelShape NORTH_SHAPE = Stream.of(Shapes.box(0, 0.8125, 0, 1, 1, 1),
            Shapes.box(0.125, 0.5625, 0.6875, 0.25, 0.8125, 1),
            Shapes.box(0.75, 0.5625, 0.6875, 0.875, 0.8125, 1)).reduce((shape, shape1) -> Shapes.join(shape, shape1, BooleanOp.OR)).get();
    public static final VoxelShape SOUTH_SHAPE = Stream.of(Shapes.box(0, 0.8125, 0, 1, 1, 1),
            Shapes.box(0.75, 0.5625, 0, 0.875, 0.8125, 0.3125),
            Shapes.box(0.125, 0.5625, 0, 0.25, 0.8125, 0.3125)).reduce((shape, shape1) -> Shapes.join(shape, shape1, BooleanOp.OR)).get();
    public static final VoxelShape EAST_SHAPE = Stream.of(Shapes.box(0, 0.8125, 0, 1, 1, 1),
            Shapes.box(0.6875, 0.5625, 0.75, 1, 0.8125, 0.875),
            Shapes.box(0.6875, 0.5625, 0.125, 1, 0.8125, 0.25)).reduce((shape, shape1) -> Shapes.join(shape, shape1, BooleanOp.OR)).get();
    public static final VoxelShape WEST_SHAPE = Stream.of(Shapes.box(0, 0.8125, 0, 1, 1, 1),
            Shapes.box(0, 0.5625, 0.125, 0.3125, 0.8125, 0.25),
            Shapes.box(0, 0.5625, 0.75, 0.3125, 0.8125, 0.875)).reduce((shape, shape1) -> Shapes.join(shape, shape1, BooleanOp.OR)).get();

    @Override
    protected MapCodec<? extends SupportShelfBlock> codec() {
        return CODEC;
    }

    public SupportShelfBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection()).setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> NORTH_SHAPE;
            case EAST -> EAST_SHAPE;
            case WEST -> WEST_SHAPE;
            default -> SOUTH_SHAPE;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }
}
