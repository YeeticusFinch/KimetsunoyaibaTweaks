package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.Optional;
import java.util.UUID;

/** Server-authoritative visual arm used by Beast Breathing's Ninth Fang. */
public final class NinthFangArmEntity extends Entity {
    public static final int CHARGE = 0;
    public static final int SWING = 1;
    public static final int RECOVERY = 2;

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> DATA_OWNER_ID =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PHASE =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_START_X =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_START_Y =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_START_Z =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_END_X =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_END_Y =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_END_Z =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_WIDTH =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_SEGMENTS =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> DATA_HELD_ITEM =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> DATA_LIFETIME =
        SynchedEntityData.defineId(NinthFangArmEntity.class, EntityDataSerializers.INT);

    public NinthFangArmEntity(EntityType<? extends NinthFangArmEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setInvulnerable(true);
        setSilent(true);
        setNoGravity(true);
    }

    public void initialize(LivingEntity owner, Vec3 start, Vec3 end, int lifetime,
                           float width, int segments) {
        entityData.set(DATA_OWNER, Optional.of(owner.getUUID()));
        entityData.set(DATA_OWNER_ID, owner.getId());
        entityData.set(DATA_HELD_ITEM, owner.getMainHandItem().copy());
        entityData.set(DATA_WIDTH, width);
        entityData.set(DATA_SEGMENTS, segments);
        entityData.set(DATA_LIFETIME, lifetime);
        setPhase(CHARGE);
        updatePath(start, end);
        setPos(start.x, start.y, start.z);
        setOldPosAndRot();
    }

    public void updatePath(Vec3 start, Vec3 end) {
        set(DATA_START_X, start.x);
        set(DATA_START_Y, start.y);
        set(DATA_START_Z, start.z);
        set(DATA_END_X, end.x);
        set(DATA_END_Y, end.y);
        set(DATA_END_Z, end.z);
        setPos(start.x, start.y, start.z);
        setOldPosAndRot();
    }

    public void updateHeldItem(ItemStack stack) {
        entityData.set(DATA_HELD_ITEM, stack == null ? ItemStack.EMPTY : stack.copy());
    }

    /**
     * Restarts the visual lifetime when a new Ninth Fang reuses this arm
     * entity during its recovery/dragging phase.
     */
    public void resetLifetime(int lifetime) {
        entityData.set(DATA_LIFETIME, lifetime);
        tickCount = 0;
    }

    public void setPhase(int phase) {
        entityData.set(DATA_PHASE, phase);
    }

    private void set(EntityDataAccessor<Float> accessor, double value) {
        entityData.set(accessor, (float) value);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(DATA_OWNER, Optional.empty());
        entityData.define(DATA_OWNER_ID, -1);
        entityData.define(DATA_PHASE, CHARGE);
        entityData.define(DATA_START_X, 0.0F);
        entityData.define(DATA_START_Y, 0.0F);
        entityData.define(DATA_START_Z, 0.0F);
        entityData.define(DATA_END_X, 0.0F);
        entityData.define(DATA_END_Y, 0.0F);
        entityData.define(DATA_END_Z, 0.0F);
        entityData.define(DATA_WIDTH, 0.4F);
        entityData.define(DATA_SEGMENTS, 4);
        entityData.define(DATA_HELD_ITEM, ItemStack.EMPTY);
        entityData.define(DATA_LIFETIME, 1);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount >= getLifetime()) {
            discard();
        }
    }

    public int getPhase() {
        return entityData.get(DATA_PHASE);
    }

    public int getOwnerId() {
        return entityData.get(DATA_OWNER_ID);
    }

    public UUID getOwnerUuid() {
        return entityData.get(DATA_OWNER).orElse(null);
    }

    public LivingEntity getOwner() {
        Entity entity = getOwnerId() >= 0 ? level().getEntity(getOwnerId()) : null;
        if (entity instanceof LivingEntity living) {
            return living;
        }
        UUID uuid = getOwnerUuid();
        Entity player = uuid == null ? null : level().getPlayerByUUID(uuid);
        return player instanceof LivingEntity living ? living : null;
    }

    public Vec3 getStart() {
        return new Vec3(entityData.get(DATA_START_X), entityData.get(DATA_START_Y),
            entityData.get(DATA_START_Z));
    }

    public Vec3 getEnd() {
        return new Vec3(entityData.get(DATA_END_X), entityData.get(DATA_END_Y),
            entityData.get(DATA_END_Z));
    }

    public float getWidth() {
        return entityData.get(DATA_WIDTH);
    }

    public int getSegments() {
        return entityData.get(DATA_SEGMENTS);
    }

    public ItemStack getHeldItem() {
        return entityData.get(DATA_HELD_ITEM);
    }

    public int getLifetime() {
        return entityData.get(DATA_LIFETIME);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        UUID owner = getOwnerUuid();
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putInt("OwnerId", getOwnerId());
        tag.putInt("Phase", getPhase());
        tag.putFloat("Width", getWidth());
        tag.putInt("Segments", getSegments());
        tag.putInt("Lifetime", getLifetime());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            entityData.set(DATA_OWNER, Optional.of(tag.getUUID("Owner")));
        }
        entityData.set(DATA_OWNER_ID, tag.getInt("OwnerId"));
        setPhase(tag.getInt("Phase"));
        entityData.set(DATA_WIDTH, tag.getFloat("Width"));
        entityData.set(DATA_SEGMENTS, tag.getInt("Segments"));
        entityData.set(DATA_LIFETIME, tag.getInt("Lifetime"));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
