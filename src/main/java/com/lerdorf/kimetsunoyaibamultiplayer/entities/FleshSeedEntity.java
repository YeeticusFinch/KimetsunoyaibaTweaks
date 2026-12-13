package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.KnYEffects;
import com.lerdorf.kimetsunoyaibamultiplayer.util.EntityTagHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * A destructible Flesh Seeds sphere and its connected spikes.
 *
 * <p>The server owns the seed positions, target selection, spike directions,
 * and tether state.  The client only receives the compact visual description
 * and procedurally renders the sphere and its spikes.</p>
 */
public class FleshSeedEntity extends Mob {
    public static final int RISE_TICKS = 30;
    public static final int SPIKE_LAUNCH_TICKS = 5;
    public static final int LIFETIME_TICKS = 250;
    public static final double SPIKE_MAX_LENGTH = 10.0D;
    public static final double TARGET_RADIUS = 10.0D;
    private static final float SPIKE_DAMAGE = 4.0F;

    private static final int STAGE_RISING = 0;
    private static final int STAGE_SPIKES = 1;

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> DATA_SEED =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SLOT =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STAGE =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_GROUND_X =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_GROUND_Y =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_GROUND_Z =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_AURA_X =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_AURA_Y =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_AURA_Z =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_TARGET_HEIGHT =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SPIKE_PROGRESS =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<CompoundTag> DATA_SPIKES =
        SynchedEntityData.defineId(FleshSeedEntity.class, EntityDataSerializers.COMPOUND_TAG);

    private static final Map<UUID, Vec3> LOCKED_POSITIONS = new HashMap<>();
    private final Set<UUID> damagedSpikeTargets = new HashSet<>();

    public FleshSeedEntity(EntityType<? extends FleshSeedEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
        setNoAi(true);
        setPersistenceRequired();
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 10.0D)
            .add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_OWNER, Optional.empty());
        entityData.define(DATA_SEED, 0);
        entityData.define(DATA_SLOT, 0);
        entityData.define(DATA_STAGE, STAGE_RISING);
        entityData.define(DATA_GROUND_X, 0.0F);
        entityData.define(DATA_GROUND_Y, 0.0F);
        entityData.define(DATA_GROUND_Z, 0.0F);
        entityData.define(DATA_AURA_X, 0.0F);
        entityData.define(DATA_AURA_Y, 0.0F);
        entityData.define(DATA_AURA_Z, 0.0F);
        entityData.define(DATA_TARGET_HEIGHT, 1.0F);
        entityData.define(DATA_SPIKE_PROGRESS, 0.0F);
        entityData.define(DATA_SPIKES, new CompoundTag());
    }

    public void initialize(Vec3 ground, Vec3 auraCenter, LivingEntity owner, int seed,
                           int slot, double targetHeight) {
        entityData.set(DATA_OWNER, Optional.ofNullable(owner == null ? null : owner.getUUID()));
        entityData.set(DATA_SEED, seed);
        entityData.set(DATA_SLOT, slot);
        entityData.set(DATA_STAGE, STAGE_RISING);
        entityData.set(DATA_GROUND_X, (float) ground.x);
        entityData.set(DATA_GROUND_Y, (float) ground.y);
        entityData.set(DATA_GROUND_Z, (float) ground.z);
        entityData.set(DATA_AURA_X, (float) auraCenter.x);
        entityData.set(DATA_AURA_Y, (float) auraCenter.y);
        entityData.set(DATA_AURA_Z, (float) auraCenter.z);
        entityData.set(DATA_TARGET_HEIGHT, (float) Mth.clamp(targetHeight, 1.0D, 4.0D));
        entityData.set(DATA_SPIKE_PROGRESS, 0.0F);
        entityData.set(DATA_SPIKES, new CompoundTag());
        setHealth(getMaxHealth());
        Vec3 position = getSpherePosition(0.0F);
        setPos(position.x, position.y, position.z);
        setOldPosAndRot();
    }

    @Override
    public void tick() {
        super.tick();

        if (tickCount >= LIFETIME_TICKS) {
            discard();
            return;
        }

        if (level().isClientSide) {
            return;
        }

        if (!(level() instanceof ServerLevel serverLevel)) {
            discard();
            return;
        }

        if (getStage() == STAGE_RISING) {
            Vec3 position = getSpherePosition(0.0F);
            setPos(position.x, position.y, position.z);
            setDeltaMovement(Vec3.ZERO);
            if (tickCount >= RISE_TICKS) {
                launchSpikes(serverLevel);
            }
        } else {
            Vec3 position = getSpherePosition(0.0F);
            setPos(position.x, position.y, position.z);
            setDeltaMovement(Vec3.ZERO);
        }

        if (getStage() == STAGE_SPIKES) {
            int elapsed = Math.max(0, tickCount - RISE_TICKS);
            setSpikeProgress(Math.min(1.0F, elapsed / (float) SPIKE_LAUNCH_TICKS));
            damageSpikeHits(serverLevel, getSpikeProgress());
            refreshAttachedTargets(serverLevel);
        }

        if (getSlot() == 0 && tickCount % 2 == 0) {
            spawnAuraParticles(serverLevel);
        }
    }

    private void launchSpikes(ServerLevel level) {
        if (getStage() == STAGE_SPIKES) {
            return;
        }

        LivingEntity owner = getOwner(level);
        RandomSource random = RandomSource.create(getSeed() * 31L + 0x5EEDL);
        LivingEntity target = findNearbyEnemy(level, owner);
        List<Spike> spikes = new ArrayList<>(5);

        for (int index = 0; index < 5; index++) {
            Vec3 direction = randomDirection(random);
            UUID targetId = null;
            double length = 2.0D + random.nextDouble() * (SPIKE_MAX_LENGTH - 2.0D);
            if (index == 0 && target != null) {
                Vec3 targetPoint = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
                Vec3 toTarget = targetPoint.subtract(getSpherePosition(0.0F));
                if (toTarget.lengthSqr() > 1.0E-8D) {
                    direction = toTarget.normalize();
                    length = Math.min(SPIKE_MAX_LENGTH, toTarget.length());
                }
                targetId = target.getUUID();
            }
            spikes.add(new Spike(direction, length, targetId));
            Vec3 origin = getSpherePosition(0.0F);
            level.playSound(null, origin.x, origin.y, origin.z,
                SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 0.55F,
                0.85F + random.nextFloat() * 0.25F);
        }

        setSpikes(spikes);
        setStage(STAGE_SPIKES);
        setSpikeProgress(0.0F);
    }

    private void damageSpikeHits(ServerLevel level, float progress) {
        if (progress <= 0.0F) {
            return;
        }

        LivingEntity owner = getOwner(level);
        if (owner == null || !owner.isAlive()) {
            return;
        }

        Vec3 origin = getSpherePosition(0.0F);
        double clampedProgress = Mth.clamp(progress, 0.0F, 1.0F);
        for (Spike spike : getSpikes()) {
            Vec3 endpoint = getSpikeEndpoint(spike, 0.0F);
            Vec3 currentEnd = origin.lerp(endpoint, clampedProgress);
            if (currentEnd.distanceToSqr(origin) < 1.0E-8D) {
                continue;
            }

            AABB search = new AABB(origin, currentEnd).inflate(0.25D);
            for (LivingEntity candidate : level.getEntitiesOfClass(
                LivingEntity.class, search,
                entity -> entity != owner && entity != this && entity.isAlive()
                    && !entity.isSpectator() && !damagedSpikeTargets.contains(entity.getUUID())
                    && isEnemy(owner, entity)
            )) {
                if (candidate.getBoundingBox().inflate(0.2D).clip(origin, currentEnd).isPresent()
                    && Damager.hurt(owner, candidate, SPIKE_DAMAGE, true)) {
                    damagedSpikeTargets.add(candidate.getUUID());
                }
            }
        }
    }

    private LivingEntity findNearbyEnemy(ServerLevel level, LivingEntity owner) {
        if (owner == null || !owner.isAlive()) {
            return null;
        }

        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        Vec3 origin = getSpherePosition(0.0F);
        AABB search = new AABB(origin, origin).inflate(TARGET_RADIUS);
        for (LivingEntity candidate : level.getEntitiesOfClass(
            LivingEntity.class, search,
            entity -> entity != owner && entity.isAlive() && !entity.isSpectator()
                && isEnemy(owner, entity)
        )) {
            double distance = origin.distanceToSqr(candidate.position());
            if (distance < nearestDistance && distance <= TARGET_RADIUS * TARGET_RADIUS) {
                nearest = candidate;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private static boolean isEnemy(LivingEntity owner, LivingEntity candidate) {
        if (owner == null || candidate == null || owner == candidate) {
            return false;
        }
        if (Damager.isAngry(owner, candidate)) {
            return true;
        }
        if (owner instanceof Mob mob && mob.getTarget() == candidate) {
            return true;
        }

        // Tamayo and Yushiro are allied demons. Their art must not ensnare
        // demon slayers, but it should work against demons.
        if (owner.getPersistentData().getBoolean("kisatsutai")) {
            return EntityTagHelper.isDemon(candidate);
        }
        return Damager.isDemon(owner) && EntityTagHelper.isDemonSlayer(candidate);
    }

    private static Vec3 randomDirection(RandomSource random) {
        Vec3 direction;
        do {
            direction = new Vec3(
                random.nextDouble() * 2.0D - 1.0D,
                random.nextDouble() * 2.0D - 1.0D,
                random.nextDouble() * 2.0D - 1.0D
            );
        } while (direction.lengthSqr() < 1.0E-5D);
        return direction.normalize();
    }

    private void refreshAttachedTargets(ServerLevel level) {
        for (Spike spike : getSpikes()) {
            if (spike.targetId() == null) {
                continue;
            }
            Entity entity = level.getEntity(spike.targetId());
            if (entity instanceof LivingEntity target && target.isAlive()) {
                target.setDeltaMovement(Vec3.ZERO);
                net.minecraft.world.effect.MobEffect immovable = KnYEffects.getImmvableEffect();
                if (immovable != null) {
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        immovable, 4, 0, false, false, false));
                }
            }
        }
    }

    private void spawnAuraParticles(ServerLevel level) {
        Vec3 center = getAuraCenter();
        RandomSource random = level.random;
        for (int index = 0; index < 26; index++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = 2.0D + random.nextDouble() * 13.0D;
            double y = center.y - 0.2D + random.nextDouble() * 4.0D;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SQUID_INK,
                x, y, z, 1, 0.08D, 0.12D, 0.08D, 0.0D);
            if (index % 4 == 0) {
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
                    x, y, z, 1, 0.12D, 0.1D, 0.12D, 0.0D);
            }
        }
    }

    public Vec3 getSpherePosition(float partialTick) {
        Vec3 ground = getGroundPosition();
        float progress = getStage() == STAGE_SPIKES
            ? 1.0F
            : Mth.clamp((tickCount - 1.0F + partialTick) / RISE_TICKS, 0.0F, 1.0F);
        return ground.add(0.0D, getTargetHeight() * progress, 0.0D);
    }

    public Vec3 getGroundPosition() {
        return new Vec3(
            entityData.get(DATA_GROUND_X),
            entityData.get(DATA_GROUND_Y),
            entityData.get(DATA_GROUND_Z)
        );
    }

    public Vec3 getAuraCenter() {
        return new Vec3(
            entityData.get(DATA_AURA_X),
            entityData.get(DATA_AURA_Y),
            entityData.get(DATA_AURA_Z)
        );
    }

    public Vec3 getSpikeEndpoint(Spike spike, float partialTick) {
        Vec3 origin = getSpherePosition(partialTick);
        if (spike.targetId() != null && findEntityByUuid(spike.targetId()) instanceof LivingEntity target
            && target.isAlive()) {
            return target.getPosition(partialTick).add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        }
        return origin.add(spike.direction().scale(spike.length()));
    }

    private Entity findEntityByUuid(UUID uuid) {
        if (level() instanceof ServerLevel serverLevel) {
            return serverLevel.getEntity(uuid);
        }
        return level().getEntities((Entity) null, getBoundingBox().inflate(TARGET_RADIUS + 2.0D),
                entity -> uuid.equals(entity.getUUID()))
            .stream()
            .findFirst()
            .orElse(null);
    }

    public List<Spike> getSpikes() {
        List<Spike> result = new ArrayList<>();
        ListTag list = entityData.get(DATA_SPIKES).getList("Spikes", 10);
        for (int index = 0; index < list.size(); index++) {
            CompoundTag tag = list.getCompound(index);
            UUID target = tag.hasUUID("Target") ? tag.getUUID("Target") : null;
            Vec3 direction = new Vec3(tag.getDouble("Dx"), tag.getDouble("Dy"), tag.getDouble("Dz"));
            if (direction.lengthSqr() < 1.0E-8D) {
                direction = new Vec3(0.0D, 1.0D, 0.0D);
            } else {
                direction = direction.normalize();
            }
            result.add(new Spike(direction, tag.getDouble("Length"), target));
        }
        return result;
    }

    private void setSpikes(List<Spike> spikes) {
        CompoundTag data = new CompoundTag();
        ListTag list = new ListTag();
        for (Spike spike : spikes) {
            CompoundTag tag = new CompoundTag();
            tag.putDouble("Dx", spike.direction().x);
            tag.putDouble("Dy", spike.direction().y);
            tag.putDouble("Dz", spike.direction().z);
            tag.putDouble("Length", Mth.clamp(spike.length(), 0.1D, SPIKE_MAX_LENGTH));
            if (spike.targetId() != null) {
                tag.putUUID("Target", spike.targetId());
            }
            list.add(tag);
        }
        data.put("Spikes", list);
        entityData.set(DATA_SPIKES, data);
    }

    public boolean hasSpikeTarget(UUID targetId) {
        if (getStage() != STAGE_SPIKES || targetId == null) {
            return false;
        }
        return getSpikes().stream().anyMatch(spike -> targetId.equals(spike.targetId()));
    }

    public static Vec3 getEnsnarePosition(LivingEntity target) {
        if (target == null || target.level().isClientSide) {
            return null;
        }

        boolean attached = !target.level().getEntitiesOfClass(
            FleshSeedEntity.class,
            target.getBoundingBox().inflate(TARGET_RADIUS + 1.0D),
            seed -> seed.isAlive() && seed.hasSpikeTarget(target.getUUID())
        ).isEmpty();
        if (!attached) {
            LOCKED_POSITIONS.remove(target.getUUID());
            return null;
        }
        return LOCKED_POSITIONS.computeIfAbsent(target.getUUID(), ignored -> target.position());
    }

    public static Vec3 getSpikeOrigin(FleshSeedEntity seed) {
        return seed.getSpherePosition(0.0F);
    }

    public int getSeed() {
        return entityData.get(DATA_SEED);
    }

    public int getSlot() {
        return entityData.get(DATA_SLOT);
    }

    public int getStage() {
        return entityData.get(DATA_STAGE);
    }

    public float getTargetHeight() {
        return entityData.get(DATA_TARGET_HEIGHT);
    }

    public float getSpikeProgress() {
        return entityData.get(DATA_SPIKE_PROGRESS);
    }

    private void setStage(int stage) {
        entityData.set(DATA_STAGE, stage);
    }

    private void setSpikeProgress(float progress) {
        entityData.set(DATA_SPIKE_PROGRESS, Mth.clamp(progress, 0.0F, 1.0F));
    }

    private LivingEntity getOwner(ServerLevel level) {
        UUID ownerId = entityData.get(DATA_OWNER).orElse(null);
        Entity owner = ownerId == null ? null : level.getEntity(ownerId);
        return owner instanceof LivingEntity living ? living : null;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide) {
            discard();
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Seed", getSeed());
        tag.putInt("Slot", getSlot());
        tag.putInt("Stage", getStage());
        tag.putDouble("GroundX", getGroundPosition().x);
        tag.putDouble("GroundY", getGroundPosition().y);
        tag.putDouble("GroundZ", getGroundPosition().z);
        tag.putDouble("AuraX", getAuraCenter().x);
        tag.putDouble("AuraY", getAuraCenter().y);
        tag.putDouble("AuraZ", getAuraCenter().z);
        tag.putFloat("TargetHeight", getTargetHeight());
        tag.put("Spikes", entityData.get(DATA_SPIKES).copy());
        entityData.get(DATA_OWNER).ifPresent(owner -> tag.putUUID("Owner", owner));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(DATA_SEED, tag.getInt("Seed"));
        entityData.set(DATA_SLOT, tag.getInt("Slot"));
        entityData.set(DATA_STAGE, tag.getInt("Stage"));
        entityData.set(DATA_GROUND_X, (float) tag.getDouble("GroundX"));
        entityData.set(DATA_GROUND_Y, (float) tag.getDouble("GroundY"));
        entityData.set(DATA_GROUND_Z, (float) tag.getDouble("GroundZ"));
        entityData.set(DATA_AURA_X, (float) tag.getDouble("AuraX"));
        entityData.set(DATA_AURA_Y, (float) tag.getDouble("AuraY"));
        entityData.set(DATA_AURA_Z, (float) tag.getDouble("AuraZ"));
        entityData.set(DATA_TARGET_HEIGHT, tag.getFloat("TargetHeight"));
        entityData.set(DATA_SPIKES, tag.getCompound("Spikes"));
        entityData.set(DATA_OWNER, tag.hasUUID("Owner")
            ? Optional.of(tag.getUUID("Owner")) : Optional.empty());
    }

    public record Spike(Vec3 direction, double length, UUID targetId) {
    }

    /**
     * Creates the twenty seeds after selecting the first block/entity up to
     * fifty blocks in front of the caster.
     */
    public static Vec3 spawnSeeds(LivingEntity caster) {
        if (!(caster.level() instanceof ServerLevel level)) {
            return null;
        }

        Vec3 targetPoint = findTargetPoint(level, caster);
        RandomSource random = level.random;
        for (int index = 0; index < 20; index++) {
            double x = targetPoint.x - 10.0D + random.nextDouble() * 20.0D;
            double z = targetPoint.z - 10.0D + random.nextDouble() * 20.0D;
            int surfaceY = level.getHeight(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mth.floor(x), Mth.floor(z)
            );
            Vec3 ground = new Vec3(x, surfaceY, z);
            FleshSeedEntity seed = ModEntities.FLESH_SEED.get().create(level);
            if (seed == null) {
                continue;
            }
            seed.initialize(
                ground,
                targetPoint,
                caster,
                random.nextInt(),
                index,
                1.0D + random.nextDouble() * 3.0D
            );
            level.addFreshEntity(seed);
        }

        level.playSound(null, targetPoint.x, targetPoint.y, targetPoint.z,
            SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 0.7F);
        level.playSound(null, targetPoint.x, targetPoint.y, targetPoint.z,
            SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.8F);
        return targetPoint;
    }

    private static Vec3 findTargetPoint(ServerLevel level, LivingEntity caster) {
        Vec3 start = caster.getEyePosition();
        Vec3 direction = caster.getViewVector(1.0F).normalize();
        Vec3 end = start.add(direction.scale(50.0D));
        BlockHitResult blockHit = level.clip(new ClipContext(
            start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster
        ));

        Vec3 point = blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getLocation() : end;
        double closestDistance = start.distanceToSqr(point);
        AABB search = new AABB(start, end).inflate(1.0D);
        for (Entity candidate : level.getEntities(
            caster, search,
            entity -> entity.isAlive() && !entity.isSpectator() && entity.isPickable()
        )) {
            Optional<Vec3> hit = candidate.getBoundingBox().inflate(0.1D).clip(start, end);
            if (hit.isPresent()) {
                double distance = start.distanceToSqr(hit.get());
                if (distance < closestDistance) {
                    closestDistance = distance;
                    point = hit.get();
                }
            }
        }
        return point;
    }
}
