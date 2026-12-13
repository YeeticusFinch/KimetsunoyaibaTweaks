package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.sounds.SoundHelper;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Optional;
import java.util.UUID;

/**
 * Synchronized carrier for Blood Bewitchment's Visual Dream ribbons.
 *
 * <p>The carrier has no visible model of its own. Its client renderer creates
 * the four smooth procedural ribbons, while the server periodically places
 * petal particles along the same deterministic paths.</p>
 */
public class VisualDreamRibbonEntity extends Entity {
    public static final int DEFAULT_LIFETIME = 200;
    private static final ResourceLocation FLOWER_PARTICLE = ResourceLocation.fromNamespaceAndPath(
        "kimetsunoyaiba", "particle_flower");
    private static final double RIBBON_RADIUS = 4.48D;

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
        SynchedEntityData.defineId(VisualDreamRibbonEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Optional<UUID>> DATA_TARGET =
        SynchedEntityData.defineId(VisualDreamRibbonEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> DATA_LIFETIME =
        SynchedEntityData.defineId(VisualDreamRibbonEntity.class, EntityDataSerializers.INT);

    private net.minecraft.util.RandomSource spinRandom;
    private int nextSpinTick = 10;

    public VisualDreamRibbonEntity(EntityType<? extends VisualDreamRibbonEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setInvisible(true);
        setInvulnerable(true);
        setSilent(true);
        setNoGravity(true);
    }

    public static VisualDreamRibbonEntity create(ServerLevel level, LivingEntity owner,
                                                 LivingEntity target, int lifetime) {
        VisualDreamRibbonEntity visual = ModEntities.VISUAL_DREAM_RIBBON.get().create(level);
        if (visual == null) {
            return null;
        }
        visual.setOwnerUuid(owner.getUUID());
        visual.setTargetUuid(target.getUUID());
        visual.setLifetime(lifetime);
        visual.spinRandom = net.minecraft.util.RandomSource.create(level.random.nextLong());
        visual.nextSpinTick = 10 + visual.spinRandom.nextInt(21);
        visual.setPos(target.getX(), target.getY(), target.getZ());
        return visual;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(DATA_OWNER, Optional.empty());
        entityData.define(DATA_TARGET, Optional.empty());
        entityData.define(DATA_LIFETIME, DEFAULT_LIFETIME);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }

        if (tickCount >= getLifetime()) {
            discard();
            return;
        }

        LivingEntity owner = getOwner();
        LivingEntity target = getTarget();
        if (owner == null || !owner.isAlive() || target == null || !target.isAlive()) {
            discard();
            return;
        }

        setPos(target.getX(), target.getY(), target.getZ());
        if (tickCount >= nextSpinTick) {
            spinTarget(target);
            nextSpinTick = tickCount + 10 + spinRandom.nextInt(21);
        }
        if (tickCount % 2 == 0 && level() instanceof ServerLevel serverLevel) {
            spawnRibbonParticles(serverLevel, owner, target);
        }
    }

    private void spinTarget(LivingEntity target) {
        if (spinRandom == null) {
            spinRandom = net.minecraft.util.RandomSource.create(level().random.nextLong());
        }
        float newYaw = spinRandom.nextFloat() * 360.0F;
        target.setYRot(newYaw);
        if (target instanceof Mob mob) {
            mob.setYHeadRot(newYaw);
            mob.yBodyRot = newYaw;
            mob.setTarget(null);
            mob.getNavigation().stop();

            if (mob instanceof PathfinderMob pathfinder) {
                Vec3 randomPathTarget = LandRandomPos.getPos(pathfinder, 10, 7);
                if (randomPathTarget != null) {
                    pathfinder.getNavigation().moveTo(
                        randomPathTarget.x, randomPathTarget.y, randomPathTarget.z, 1.0D);
                }
            }
        }
        if (level() instanceof ServerLevel serverLevel) {
            Vec3 origin = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
            SoundHelper.playAt(serverLevel, origin, SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.HOSTILE, 32.0D, 0.16F,
                1.45F + spinRandom.nextFloat() * 0.35F);
        }
    }

    private void spawnRibbonParticles(ServerLevel level, LivingEntity owner, LivingEntity target) {
        Vec3 center = getRibbonCenter(owner, target);
        double age = tickCount;
        var flowerParticle = ForgeRegistries.PARTICLE_TYPES.getValue(FLOWER_PARTICLE);
        for (int ribbon = 0; ribbon < 4; ribbon++) {
            Vec3 point = getRibbonPoint(center, ribbon, 0.18D + ((tickCount / 2) % 20) / 20.0D, age);
            float[] color = ribbonColor(ribbon);
            level.sendParticles(new DustParticleOptions(
                    new org.joml.Vector3f(color[0], color[1], color[2]), 0.85F),
                point.x, point.y, point.z, 1, 0.07D, 0.07D, 0.07D, 0.01D);
            if (flowerParticle instanceof SimpleParticleType simpleParticle) {
                level.sendParticles(simpleParticle,
                    point.x, point.y, point.z, 1, 0.07D, 0.07D, 0.07D, 0.01D);
            }
            if ((tickCount + ribbon) % 3 == 0) {
                level.sendParticles(ParticleTypes.CHERRY_LEAVES,
                    point.x, point.y, point.z, 1, 0.12D, 0.08D, 0.12D, 0.01D);
            }
        }
    }

    public Vec3 getRibbonCenter(float partialTick) {
        LivingEntity owner = getOwner();
        LivingEntity target = getTarget();
        if (owner == null) {
            return position();
        }
        return getRibbonCenter(owner, target);
    }

    private static Vec3 getRibbonCenter(LivingEntity owner, LivingEntity target) {
        if (target != null) {
            return target.getEyePosition(1.0F);
        }
        return owner.getEyePosition(1.0F);
    }

    /**
     * Returns a smooth, deterministic point on one of the four distorted
     * horizontal circles. No per-frame random allocation is needed, so server
     * particles and client geometry stay visually coherent.
     */
    public static Vec3 getRibbonPoint(Vec3 center, int ribbon, double progress, double age) {
        double phase = ribbon * Math.PI * 0.5D;
        double angle = progress * Math.PI * 2.0D + age * 0.075D + phase;
        double wobbleTime = age * 0.32D;
        double wobble = Math.sin(angle * 3.0D + ribbon * 1.31D + wobbleTime) * 0.78D
            + Math.cos(angle * 5.0D - ribbon * 0.77D - wobbleTime * 1.37D) * 0.45D;
        double radius = RIBBON_RADIUS + wobble;
        double x = Math.cos(angle) * radius
            + Math.sin(angle * 2.0D + ribbon) * 0.18D;
        double z = Math.sin(angle) * radius
            + Math.cos(angle * 3.0D - ribbon) * 0.18D;
        double y = Math.sin(angle * 2.0D + ribbon * 0.63D) * 0.38D
            + Math.cos(angle * 5.0D + ribbon * 1.17D) * 0.14D
            + Math.sin(age * 0.11D + ribbon * 1.9D) * 0.10D
            + (ribbon - 1.5D) * 0.30D;
        return center.add(x, y, z);
    }

    public LivingEntity getOwner() {
        UUID uuid = entityData.get(DATA_OWNER).orElse(null);
        Entity entity = uuid == null ? null : findEntityByUuid(uuid);
        return entity instanceof LivingEntity living ? living : null;
    }

    public LivingEntity getTarget() {
        UUID uuid = entityData.get(DATA_TARGET).orElse(null);
        Entity entity = uuid == null ? null : findEntityByUuid(uuid);
        return entity instanceof LivingEntity living ? living : null;
    }

    private Entity findEntityByUuid(UUID uuid) {
        if (level() instanceof ServerLevel serverLevel) {
            return serverLevel.getEntity(uuid);
        }
        return level().getEntities((Entity) null, new AABB(position(), position()).inflate(64.0D),
                entity -> uuid.equals(entity.getUUID()))
            .stream()
            .findFirst()
            .orElse(null);
    }

    public void setOwnerUuid(UUID uuid) {
        entityData.set(DATA_OWNER, Optional.ofNullable(uuid));
    }

    public void setTargetUuid(UUID uuid) {
        entityData.set(DATA_TARGET, Optional.ofNullable(uuid));
    }

    public UUID getOwnerUuid() {
        return entityData.get(DATA_OWNER).orElse(null);
    }

    public UUID getTargetUuid() {
        return entityData.get(DATA_TARGET).orElse(null);
    }

    public void setLifetime(int lifetime) {
        entityData.set(DATA_LIFETIME, Math.max(1, lifetime));
    }

    public int getLifetime() {
        return entityData.get(DATA_LIFETIME);
    }

    public static float[] ribbonColor(int ribbon) {
        return switch (Math.floorMod(ribbon, 4)) {
            case 0 -> new float[] {1.0F, 0.88F, 0.06F}; // yellow
            case 1 -> new float[] {0.48F, 1.0F, 0.04F}; // lime green
            case 2 -> new float[] {1.0F, 0.04F, 0.52F}; // hot pink
            default -> new float[] {0.66F, 0.10F, 1.0F}; // purple
        };
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (getOwnerUuid() != null) {
            tag.putUUID("Owner", getOwnerUuid());
        }
        if (getTargetUuid() != null) {
            tag.putUUID("Target", getTargetUuid());
        }
        tag.putInt("Lifetime", getLifetime());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            setOwnerUuid(tag.getUUID("Owner"));
        }
        if (tag.hasUUID("Target")) {
            setTargetUuid(tag.getUUID("Target"));
        }
        if (tag.contains("Lifetime")) {
            setLifetime(tag.getInt("Lifetime"));
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 32768.0D;
    }
}
