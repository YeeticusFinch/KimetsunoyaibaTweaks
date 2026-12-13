package com.lerdorf.kimetsunoyaibamultiplayer.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Red lantern with its supporting post and a centered body hitbox.
 */
public class RedLanternBlock extends HangingLampBlock {
    private static final VoxelShape BODY_SHAPE =
        box(1.2D, 1.2D, 1.2D, 14.8D, 14.8D, 14.8D);

    public RedLanternBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                               CollisionContext context) {
        return combinedShape(state, level, pos, context);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return combinedShape(state, level, pos, context);
    }

    private VoxelShape combinedShape(BlockState state, BlockGetter level, BlockPos pos,
                                     CollisionContext context) {
        return Shapes.or(super.getShape(state, level, pos, context), BODY_SHAPE);
    }
}
