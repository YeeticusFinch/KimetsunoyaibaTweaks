package com.lerdorf.kimetsunoyaibamultiplayer.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A thin, directional red fascia that changes its texture at connections.
 *
 * <p>The local north side faces the player when the block is placed. The
 * regular fascia uses edge textures beside non-air, non-fluid horizontal
 * neighbors, and uses the extended texture when supported from below.</p>
 */
public class RedFasciaBlock extends Block {
    public static final DirectionProperty FACING =
        DirectionProperty.create("facing", Direction.Plane.HORIZONTAL);
    public static final EnumProperty<Part> PART =
        EnumProperty.create("part", Part.class);

    private static final VoxelShape NORTH_SOUTH_SHAPE =
        Block.box(0.0D, 0.0D, 6.4D, 16.0D, 16.0D, 9.6D);
    private static final VoxelShape EAST_WEST_SHAPE =
        Block.box(6.4D, 0.0D, 0.0D, 9.6D, 16.0D, 16.0D);

    public RedFasciaBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(PART, Part.MIDDLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState().setValue(FACING, facing);
        return state.setValue(PART, getPart(context.getLevel(), pos, facing));
    }

    @Override
    public BlockState updateShape(
        BlockState state,
        Direction direction,
        BlockState facingState,
        LevelAccessor level,
        BlockPos currentPos,
        BlockPos facingPos
    ) {
        Direction facing = state.getValue(FACING);
        return state.setValue(PART, getPart(level, currentPos, facing));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        CollisionContext context
    ) {
        return getFasciaShape(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(
        BlockState state,
        BlockGetter level,
        BlockPos pos,
        CollisionContext context
    ) {
        return getFasciaShape(state.getValue(FACING));
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    private static VoxelShape getFasciaShape(Direction facing) {
        return facing.getAxis() == Direction.Axis.X
            ? EAST_WEST_SHAPE
            : NORTH_SOUTH_SHAPE;
    }

    private static Part getPart(BlockGetter level, BlockPos pos, Direction facing) {
        boolean supported = !level.getBlockState(pos.below()).isAir();
        boolean eastConnected = isConnectionBlock(
            level.getBlockState(pos.relative(facing.getClockWise()))
        );
        boolean westConnected = isConnectionBlock(
            level.getBlockState(pos.relative(facing.getCounterClockWise()))
        );

        Part part = supported ? Part.MIDDLE_EXTENDED : Part.MIDDLE;
        if (eastConnected) {
            part = Part.LEFT;
        }
        if (westConnected) {
            part = Part.RIGHT;
        }
        return part;
    }

    private static boolean isConnectionBlock(BlockState state) {
        return !state.isAir()
            && state.getFluidState().isEmpty()
            && !(state.getBlock() instanceof RedFasciaBlock);
    }

    public enum Part implements StringRepresentable {
        LEFT("left"),
        RIGHT("right"),
        MIDDLE("middle"),
        MIDDLE_EXTENDED("middle_extended");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
