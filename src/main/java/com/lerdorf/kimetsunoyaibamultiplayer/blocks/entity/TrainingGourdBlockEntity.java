package com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.TrainingGourdBlock;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.TrainingGourdSize;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TrainingGourdBlockEntity extends BlockEntity {
    public TrainingGourdBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRAINING_GOURD.get(), pos, state);
    }

    @Override
    public AABB getRenderBoundingBox() {
        // The gargantuan model extends several blocks above its base.
        return new AABB(worldPosition).inflate(1.0D, 3.0D, 1.0D);
    }

    public double getRenderYOffset() {
        return getBlockState().getBlock() instanceof TrainingGourdBlock gourd
            && gourd.getGourdSize() == TrainingGourdSize.GARGANTUAN ? 1.0D : 0.25D;
    }
}
