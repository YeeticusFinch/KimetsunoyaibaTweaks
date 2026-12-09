package com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks;
import com.lerdorf.kimetsunoyaibamultiplayer.util.FamiliarEntityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class FamiliarCageBlockEntity extends BlockEntity {
    private static final String FAMILIAR_TAG = "FamiliarEntity";
    private CompoundTag familiarTag;

    public FamiliarCageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FAMILIAR_CAGE.get(), pos, state);
    }

    public boolean isOccupied() {
        return familiarTag != null;
    }

    @Nullable
    public CompoundTag getFamiliarTag() {
        return familiarTag == null ? null : familiarTag.copy();
    }

    public boolean capture(Entity entity, Player owner) {
        if (isOccupied() || !FamiliarEntityHelper.isOwnedQuestFamiliar(entity)
            || !(entity instanceof net.minecraft.world.entity.TamableAnimal tamable)
            || !owner.getUUID().equals(tamable.getOwnerUUID())) {
            return false;
        }

        CompoundTag tag = new CompoundTag();
        entity.saveWithoutId(tag);
        tag.putString("id", EntityType.getKey(entity.getType()).toString());
        familiarTag = tag;
        entity.discard();
        setChanged();
        sync();
        return true;
    }

    @Nullable
    public Entity release(Level level) {
        if (familiarTag == null) {
            return null;
        }
        Entity entity = EntityType.create(familiarTag.copy(), level).orElse(null);
        if (entity == null) {
            return null;
        }
        familiarTag = null;
        setChanged();
        sync();
        return entity;
    }

    public void setFamiliarTag(@Nullable CompoundTag tag) {
        familiarTag = tag == null ? null : tag.copy();
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (familiarTag != null) {
            tag.put(FAMILIAR_TAG, familiarTag.copy());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        familiarTag = tag.contains(FAMILIAR_TAG) ? tag.getCompound(FAMILIAR_TAG).copy() : null;
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
