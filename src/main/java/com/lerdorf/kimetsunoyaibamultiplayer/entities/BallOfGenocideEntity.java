package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.Biokineses;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.MovementHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.KNYGravity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Titanic Globe: a server-authoritative rolling ball that follows its owner.
 *
 * <p>The entity origin is the owner's local "bottom" point. Its bounding box
 * therefore places the sphere's center one radius along local gravity-up.</p>
 */
public final class BallOfGenocideEntity extends Mob implements GeoEntity {
    public static final double RADIUS = 3.675D;
    public static final double DIAMETER = RADIUS * 2.0D;
    public static final float DAMAGE = 6.0F;
    public static final int DESPAWN_ANIMATION_TICKS = 10;
    private static final int ATTACHMENT_DAMAGE_INTERVAL = 10;
    private static final double MAX_ROLL_SPEED = 0.85D;
    private static final double ROLL_ACCELERATION = 0.12D;
    private static final double ROLL_DECELERATION = 0.08D;
    private static final float IMPACT_EXPLOSION_POWER = 3.0F;
    private static final DustParticleOptions FORMATION_DARK_RED_DUST =
        new DustParticleOptions(new Vector3f(0.36F, 0.005F, 0.005F), 4.0F);

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> DATA_ACTIVE =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DESPAWNING =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_ROTATION_X =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ROTATION_Y =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ROTATION_Z =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ROTATION_W =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_UP_X =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_UP_Y =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_UP_Z =
        SynchedEntityData.defineId(BallOfGenocideEntity.class, EntityDataSerializers.FLOAT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Quaternionf rotation = new Quaternionf();
    private final Quaternionf previousRotation = new Quaternionf();
    private final Quaternionf clientRotation = new Quaternionf();
    private final Quaternionf previousClientRotation = new Quaternionf();
    private final Quaternionf targetClientRotation = new Quaternionf();
    private final Map<UUID, Attachment> attachments = new HashMap<>();
    private final Map<UUID, Integer> attachmentDamageCooldowns = new HashMap<>();
    private final Set<BlockPos> impactBlocks = new HashSet<>();

    private FleshVineEntity grappleVine;
    private Vec3 grappleAnchor;
    private double grappleLength;
    private Vec3 previousOwnerPosition;
    private Vec3 rollingVelocity = Vec3.ZERO;
    private int lifetime = 220;
    private int despawnTicks;
    private boolean clientRotationInitialized;

    public BallOfGenocideEntity(EntityType<? extends BallOfGenocideEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setInvulnerable(true);
        setNoAi(true);
        setNoGravity(true);
        setSilent(true);
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 1.0D)
            .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.0D);
    }

    public void initialize(LivingEntity owner, int lifetime) {
        CombatGravityFrame.inheritVisual(this, owner);
        entityData.set(DATA_OWNER, Optional.of(owner.getUUID()));
        entityData.set(DATA_DESPAWNING, false);
        setGravityUp(GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize());
        setPos(owner.getX(), owner.getY(), owner.getZ());
        previousOwnerPosition = owner.position();
        updateBallBounds(getGravityUp());
        setYRot(owner.getYRot());
        yRotO = getYRot();
        xRotO = getXRot();
        setLifetime(Math.max(1, lifetime));
        rollingVelocity = Vec3.ZERO;
        despawnTicks = 0;
        impactBlocks.clear();
        setOldPosAndRot();
        writeRotation();
    }

    public void setActive(boolean active) {
        entityData.set(DATA_ACTIVE, active);
    }

    public boolean isActive() {
        return entityData.get(DATA_ACTIVE);
    }

    public boolean isDespawning() {
        return entityData.get(DATA_DESPAWNING);
    }

    public void beginDespawn() {
        if (isDespawning()) {
            return;
        }
        entityData.set(DATA_DESPAWNING, true);
        entityData.set(DATA_ACTIVE, false);
        despawnTicks = 0;
        rollingVelocity = Vec3.ZERO;
        clearGrapple();
    }

    public void setLifetime(int lifetime) {
        this.lifetime = Math.max(1, lifetime);
    }

    public int getLifetime() {
        return lifetime;
    }

    public Vec3 getGravityUp() {
        Vec3 up = new Vec3(entityData.get(DATA_UP_X), entityData.get(DATA_UP_Y),
            entityData.get(DATA_UP_Z));
        return up.lengthSqr() < 1.0E-8D ? new Vec3(0.0D, 1.0D, 0.0D) : up.normalize();
    }

    public LivingEntity getOwner() {
        UUID ownerId = entityData.get(DATA_OWNER).orElse(null);
        if (ownerId == null) {
            return null;
        }
        if (level() instanceof ServerLevel serverLevel
            && serverLevel.getEntity(ownerId) instanceof LivingEntity living) {
            return living;
        }
        return level().getPlayerByUUID(ownerId);
    }

    /**
     * Starts or removes the flesh tether used by the wrecking-ball control.
     */
    public void launchTentacle(LivingEntity owner) {
        if (!(level() instanceof ServerLevel serverLevel) || !isActive()) {
            return;
        }
        if (grappleAnchor != null) {
            clearGrapple();
            return;
        }

        Vec3 eye = owner.position().add(GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, owner.getEyeHeight(), 0.0D)));
        Vec3 direction = GravityDirectionHelper.getLookDirection(owner).normalize();
        Vec3 end = eye.add(direction.scale(32.0D));
        BlockHitResult hit = serverLevel.clip(new ClipContext(eye, end,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        Vec3 anchor = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : end;
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 center = position().add(up.scale(RADIUS));

        grappleAnchor = anchor;
        grappleLength = Math.max(4.0D, center.distanceTo(anchor));
        grappleVine = ModEntities.FLESH_VINE.get().create(serverLevel);
        if (grappleVine != null) {
            CombatGravityFrame.inheritVisual(grappleVine, owner);
            grappleVine.initializeTransition(position(), owner, owner.getRandom().nextInt(),
                0.35D, 20);
            grappleVine.updateTransition(position(), anchor, List.of(position(), anchor));
            serverLevel.addFreshEntity(grappleVine);
        }
    }

    public Quaternionf getInterpolatedRotation(float partialTick) {
        return new Quaternionf(previousClientRotation).slerp(clientRotation, partialTick);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_OWNER, Optional.empty());
        entityData.define(DATA_ACTIVE, false);
        entityData.define(DATA_DESPAWNING, false);
        entityData.define(DATA_ROTATION_X, 0.0F);
        entityData.define(DATA_ROTATION_Y, 0.0F);
        entityData.define(DATA_ROTATION_Z, 0.0F);
        entityData.define(DATA_ROTATION_W, 1.0F);
        entityData.define(DATA_UP_X, 0.0F);
        entityData.define(DATA_UP_Y, 1.0F);
        entityData.define(DATA_UP_Z, 0.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (accessor == DATA_ROTATION_X || accessor == DATA_ROTATION_Y
            || accessor == DATA_ROTATION_Z || accessor == DATA_ROTATION_W) {
            Quaternionf synced = readRotation();
            if (!clientRotationInitialized) {
                previousClientRotation.set(synced);
                clientRotation.set(synced);
                targetClientRotation.set(synced);
                clientRotationInitialized = true;
            } else {
                targetClientRotation.set(synced);
            }
        }
    }

    @Override
    public void registerControllers(ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "ball", 0, state -> {
            if (isDespawning()) {
                return state.setAndContinue(RawAnimation.begin().thenPlay("despawn"));
            }
            if (tickCount < 20) {
                return state.setAndContinue(RawAnimation.begin().thenPlay("spawn"));
            }
            // Rolling is applied by the renderer from the synchronized
            // quaternion. Do not also play the bone-rotation roll animation,
            // or the two rotations would compound around different pivots.
            return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void tick() {
        if (level().isClientSide()) {
            // Run vanilla client interpolation so movement packets from the
            // server are applied instead of leaving the rendered globe at
            // its spawn position.
            super.tick();
            if (!clientRotationInitialized) {
                Quaternionf synced = readRotation();
                previousClientRotation.set(synced);
                clientRotation.set(synced);
                targetClientRotation.set(synced);
                clientRotationInitialized = true;
            }
            if (clientRotationInitialized) {
                previousClientRotation.set(clientRotation);
                clientRotation.slerp(targetClientRotation, 0.5F).normalize();
            }
            LivingEntity owner = getOwner();
            if (owner != null && owner.isAlive() && owner.level() == level()) {
                Vec3 ownerPosition = owner.position();
                setPos(ownerPosition.x, ownerPosition.y, ownerPosition.z);
                updateBallBounds(getGravityUp());
            }
            return;
        }

        baseTick();
        setNoGravity(true);

        if (!isDespawning() && tickCount >= getLifetime()) {
            beginDespawn();
        }

        LivingEntity owner = getOwner();
        if (isDespawning()) {
            if (owner != null && owner.isAlive() && owner.level() == level()) {
                Vec3 despawnUp = GravityDirectionHelper.localToWorld(owner,
                    new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                setGravityUp(despawnUp);
                Vec3 ownerPosition = owner.position();
                setPos(ownerPosition.x, ownerPosition.y, ownerPosition.z);
                updateBallBounds(despawnUp);
            }
            despawnTicks++;
            if (despawnTicks >= DESPAWN_ANIMATION_TICKS) {
                discard();
            }
            return;
        }
        if (owner == null || !owner.isAlive() || owner.level() != level()) {
            beginDespawn();
            return;
        }
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        setGravityUp(up);
        if (level() instanceof ServerLevel serverLevel) {
            int age = tickCount - 1;
            playFormationSounds(serverLevel, owner, age);
            if (age == 10) {
                spawnFormationBurst(serverLevel);
            }
        }

        Vec3 ownerPosition = owner.position();
        if (previousOwnerPosition == null) {
            previousOwnerPosition = ownerPosition;
        }
        Vec3 movement = ownerPosition.subtract(previousOwnerPosition);
        previousOwnerPosition = ownerPosition;
        KNYGravity.setWorldVelocity(this, Vec3.ZERO);
        setPos(ownerPosition.x, ownerPosition.y, ownerPosition.z);
        hasImpulse = true;
        updateBallBounds(up);
        Vec3 localMovement = GravityDirectionHelper.worldToLocal(owner, movement);
        if (localMovement.x * localMovement.x + localMovement.z * localMovement.z > 1.0E-8D) {
            setYRot((float) Math.toDegrees(Math.atan2(-localMovement.x, localMovement.z)));
            yRotO = getYRot();
        } else {
            setYRot(owner.getYRot());
            yRotO = getYRot();
        }

        if (isActive()) {
            Vec3 desiredRollingVelocity = movement.subtract(up.scale(movement.dot(up)));
            rollingVelocity = updateRollingVelocity(desiredRollingVelocity);
            roll(rollingVelocity, up);
            if (rollingVelocity.lengthSqr() > 0.0025D) {
                playRollingSounds((ServerLevel) level(), rollingVelocity.length());
                breakImpactBlocks((ServerLevel) level(), up);
            }
        } else {
            rollingVelocity = updateRollingVelocity(Vec3.ZERO);
        }

        updateGrapple(owner, up);
        if (isActive()) {
            captureTargets((ServerLevel) level(), owner, up);
            updateAttachments((ServerLevel) level(), owner, up);
        }
    }

    private void roll(Vec3 horizontalMovement, Vec3 up) {
        double distance = horizontalMovement.length();
        if (distance < 1.0E-6D) {
            return;
        }

        Vec3 direction = horizontalMovement.scale(1.0D / distance);
        Vec3 axis = up.cross(direction);
        if (axis.lengthSqr() < 1.0E-8D) {
            return;
        }

        previousRotation.set(rotation);
        float angle = (float) (distance / RADIUS);
        axis = axis.normalize();
        Quaternionf delta = new Quaternionf().fromAxisAngleRad(
            (float) axis.x, (float) axis.y, (float) axis.z, angle);
        rotation.premul(delta).normalize();
        writeRotation();
    }

    private Vec3 updateRollingVelocity(Vec3 desiredVelocity) {
        double desiredSpeed = desiredVelocity.length();
        if (desiredSpeed > MAX_ROLL_SPEED) {
            desiredVelocity = desiredVelocity.scale(MAX_ROLL_SPEED / desiredSpeed);
        }
        Vec3 difference = desiredVelocity.subtract(rollingVelocity);
        double distance = difference.length();
        if (distance < 1.0E-8D) {
            return desiredVelocity;
        }
        double adjustment = desiredVelocity.lengthSqr() > rollingVelocity.lengthSqr()
            ? ROLL_ACCELERATION : ROLL_DECELERATION;
        return distance <= adjustment
            ? desiredVelocity
            : rollingVelocity.add(difference.scale(adjustment / distance));
    }

    private void breakImpactBlocks(ServerLevel level, Vec3 up) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }
        Vec3 direction = rollingVelocity.normalize();
        Vec3 side = up.cross(direction);
        if (side.lengthSqr() < 1.0E-8D) {
            return;
        }
        side = side.normalize();
        Vec3 base = position();
        for (double forward = RADIUS - 0.5D; forward <= RADIUS + 1.25D; forward += 1.0D) {
            for (double height = 2.1D; height <= RADIUS * 2.0D + 0.5D; height += 1.0D) {
                for (double lateral = -RADIUS + 0.5D; lateral <= RADIUS - 0.5D; lateral += 1.0D) {
                    Vec3 sample = base.add(direction.scale(forward))
                        .add(up.scale(height)).add(side.scale(lateral));
                    BlockPos blockPos = BlockPos.containing(sample);
                    BlockState state = level.getBlockState(blockPos);
                    if (state.isAir() || !state.isSolidRender(level, blockPos)
                        || isIndestructible(state)) {
                        continue;
                    }
                    if (impactBlocks.add(blockPos)) {
                        Vec3 explosion = Vec3.atCenterOf(blockPos);
                        level.explode(this, explosion.x, explosion.y, explosion.z,
                            IMPACT_EXPLOSION_POWER, Level.ExplosionInteraction.BLOCK);
                    }
                }
            }
        }
    }

    private static boolean isIndestructible(BlockState state) {
        return state.is(Blocks.BEDROCK)
            || state.is(Blocks.BARRIER)
            || state.is(Blocks.OBSIDIAN)
            || state.is(Blocks.CRYING_OBSIDIAN)
            || state.is(Blocks.NETHERITE_BLOCK)
            || state.is(Blocks.REINFORCED_DEEPSLATE)
            || state.is(Blocks.END_PORTAL_FRAME)
            || state.is(Blocks.END_PORTAL)
            || state.is(Blocks.END_GATEWAY)
            || state.is(Blocks.COMMAND_BLOCK)
            || state.is(Blocks.CHAIN_COMMAND_BLOCK)
            || state.is(Blocks.REPEATING_COMMAND_BLOCK);
    }

    private void captureTargets(ServerLevel level, LivingEntity owner, Vec3 up) {
        Vec3 center = position().add(up.scale(RADIUS));
        AABB searchBox = getBoundingBox().inflate(0.25D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, searchBox,
            candidate -> candidate != owner && candidate.isAlive() && !candidate.isSpectator()
                && !attachments.containsKey(candidate.getUUID()))) {
            Vec3 targetCenter = target.position().add(GravityDirectionHelper.localToWorld(target,
                new Vec3(0.0D, target.getBbHeight() * 0.5D, 0.0D)));
            Vec3 relative = targetCenter.subtract(center);
            if (relative.lengthSqr() < 1.0E-8D) {
                Vec3 reference = Math.abs(up.y) < 0.9D
                    ? new Vec3(0.0D, 1.0D, 0.0D)
                    : new Vec3(1.0D, 0.0D, 0.0D);
                relative = up.cross(reference);
            }
            // Keep the target slightly inside the globe surface. The
            // target's own half-height is accounted for when its origin is
            // written in updateAttachments().
            relative = relative.normalize().scale(RADIUS * 0.94D);
            Vector3f local = new Quaternionf(rotation).conjugate()
                .transform(new Vector3f((float) relative.x, (float) relative.y, (float) relative.z));
            attachments.put(target.getUUID(), new Attachment(target, local));
            attachmentDamageCooldowns.put(target.getUUID(), 0);
        }
    }

    private void updateAttachments(ServerLevel level, LivingEntity owner, Vec3 up) {
        Vec3 center = position().add(up.scale(RADIUS));
        List<UUID> removed = new ArrayList<>();
        for (Map.Entry<UUID, Attachment> entry : attachments.entrySet()) {
            UUID targetId = entry.getKey();
            LivingEntity target = entry.getValue().entity();
            if (!target.isAlive() || target.isSpectator() || target.level() != level) {
                removed.add(entry.getKey());
                continue;
            }

            Vector3f worldOffset = new Vector3f(entry.getValue().localOffset());
            rotation.transform(worldOffset);
            Vec3 targetCenter = center.add(worldOffset.x, worldOffset.y, worldOffset.z);
            double halfHeight = target.getBbHeight() * 0.5D;
            Vec3 targetUp = GravityDirectionHelper.localToWorld(target,
                new Vec3(0.0D, 1.0D, 0.0D));
            target.setPos(targetCenter.x - targetUp.x * halfHeight,
                targetCenter.y - targetUp.y * halfHeight,
                targetCenter.z - targetUp.z * halfHeight);
            KNYGravity.setWorldVelocity(target, Vec3.ZERO);
            target.hasImpulse = true;
            int cooldown = attachmentDamageCooldowns.getOrDefault(targetId, 0);
            if (cooldown > 0) {
                attachmentDamageCooldowns.put(targetId, cooldown - 1);
            } else {
                if (Damager.hurt(owner, target, DAMAGE, true)) {
                    playImpactSounds(level, target);
                }
                attachmentDamageCooldowns.put(targetId, ATTACHMENT_DAMAGE_INTERVAL);
            }
        }
        for (UUID targetId : removed) {
            attachments.remove(targetId);
            attachmentDamageCooldowns.remove(targetId);
        }
    }

    private void playFormationSounds(ServerLevel level, LivingEntity owner, int age) {
        if (age > 10) {
            return;
        }
        Vec3 origin = position().add(getGravityUp().scale(RADIUS));
        if (age == 0) {
            Biokineses.playBiokinesesSound(level, origin, "entity.warden.emerge",
                1.0F, 1.2F);
        }
        if (age % 3 == 0) {
            Biokineses.playBiokinesesSound(level, origin, "block.honey_block.slide",
                1.0F, 0.55F);
            Biokineses.playBiokinesesSound(level, origin, "block.sculk.spread",
                1.0F, 0.8F);
        }
        if (age % 2 == 0) {
            Biokineses.playBiokinesesSound(level, origin, "block.nether_wart_block.break",
                1.0F, 0.65F);
        }
        if (age == 5) {
            Biokineses.playBiokinesesSound(level, origin, "entity.evoker_fangs.attack",
                1.0F, 0.65F);
        } else if (age == 9) {
            Biokineses.playBiokinesesSound(level, origin, "entity.ravager.roar",
                1.0F, 0.55F);
        } else if (age == 10) {
            Biokineses.playBiokinesesSound(level, origin, "entity.wither.spawn",
                1.0F, 0.6F);
        }
    }

    private void spawnFormationBurst(ServerLevel level) {
        Vec3 center = position().add(getGravityUp().scale(RADIUS));
        for (int index = 0; index < 96; index++) {
            Vec3 direction;
            do {
                direction = new Vec3(getRandom().nextDouble() * 2.0D - 1.0D,
                    getRandom().nextDouble() * 2.0D - 1.0D,
                    getRandom().nextDouble() * 2.0D - 1.0D);
            } while (direction.lengthSqr() > 1.0D || direction.lengthSqr() < 1.0E-8D);
            double distance = Math.cbrt(getRandom().nextDouble()) * RADIUS;
            Vec3 point = center.add(direction.normalize().scale(distance));
            level.sendParticles(FORMATION_DARK_RED_DUST, point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        for (int index = 0; index < 18; index++) {
            Vec3 direction = new Vec3(getRandom().nextDouble() * 2.0D - 1.0D,
                getRandom().nextDouble() * 2.0D - 1.0D,
                getRandom().nextDouble() * 2.0D - 1.0D).normalize();
            Vec3 point = center.add(direction.scale(
                RADIUS * (0.65D + getRandom().nextDouble() * 0.35D)));
            level.sendParticles(ParticleTypes.EXPLOSION, point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void playRollingSounds(ServerLevel level, double speed) {
        Vec3 origin = position().add(getGravityUp().scale(RADIUS));
        float intensity = (float) Math.max(0.0D, Math.min(1.0D, (speed - 0.05D) / 0.8D));
        Biokineses.playBiokinesesSound(level, origin, "entity.ravager.step",
            1.0F, 0.6F + intensity * 0.25F);
        Biokineses.playBiokinesesSound(level, origin, "block.slime_block.step",
            0.9F, 0.55F + intensity * 0.25F);
        Biokineses.playBiokinesesSound(level, origin, "entity.warden.step",
            0.85F, 0.65F);
    }

    private void playImpactSounds(ServerLevel level, LivingEntity target) {
        Vec3 origin = target.position().add(GravityDirectionHelper.localToWorld(target,
            new Vec3(0.0D, target.getBbHeight() * 0.5D, 0.0D)));
        Biokineses.playBiokinesesSound(level, origin, "entity.hoglin.attack",
            1.0F, 0.85F);
        Biokineses.playBiokinesesSound(level, origin, "entity.generic.eat",
            1.0F, 0.6F + getRandom().nextFloat() * 0.25F);
        Biokineses.playBiokinesesSound(level, origin, "entity.player.attack.crit",
            1.0F, 0.9F);
    }

    private void updateGrapple(LivingEntity owner, Vec3 up) {
        if (grappleAnchor == null) {
            return;
        }
        Vec3 center = position().add(up.scale(RADIUS));
        Vec3 toAnchor = grappleAnchor.subtract(center);
        double distance = toAnchor.length();
        if (distance < 1.0E-6D) {
            return;
        }
        if (grappleVine != null && grappleVine.isAlive()) {
            grappleVine.updateTransition(position(), grappleAnchor, List.of(position(), grappleAnchor));
        }

        Vec3 radial = toAnchor.scale(1.0D / distance);
        Vec3 ownerVelocity = KNYGravity.getWorldVelocity(owner);
        double correction = (distance - grappleLength) * 0.12D
            - ownerVelocity.dot(radial) * 0.08D;
        if (correction > 0.0D) {
            KNYGravity.setWorldVelocity(owner, ownerVelocity.add(radial.scale(correction)));
            owner.hasImpulse = true;
        }
    }

    private void clearGrapple() {
        if (grappleVine != null && grappleVine.isAlive()) {
            grappleVine.discard();
        }
        grappleVine = null;
        grappleAnchor = null;
        grappleLength = 0.0D;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            LivingEntity owner = getOwner();
            if (owner != null) {
                MovementHelper.resetStepHeight(owner);
            }
        }
        clearGrapple();
        attachments.clear();
        attachmentDamageCooldowns.clear();
        impactBlocks.clear();
        super.remove(reason);
    }

    private Quaternionf readRotation() {
        return new Quaternionf(
            entityData.get(DATA_ROTATION_X),
            entityData.get(DATA_ROTATION_Y),
            entityData.get(DATA_ROTATION_Z),
            entityData.get(DATA_ROTATION_W)).normalize();
    }

    private void writeRotation() {
        entityData.set(DATA_ROTATION_X, rotation.x);
        entityData.set(DATA_ROTATION_Y, rotation.y);
        entityData.set(DATA_ROTATION_Z, rotation.z);
        entityData.set(DATA_ROTATION_W, rotation.w);
    }

    private void setGravityUp(Vec3 up) {
        entityData.set(DATA_UP_X, (float) up.x);
        entityData.set(DATA_UP_Y, (float) up.y);
        entityData.set(DATA_UP_Z, (float) up.z);
    }

    private void updateBallBounds(Vec3 up) {
        Vec3 center = position().add(up.scale(RADIUS));
        setBoundingBox(new AABB(center.x - RADIUS, center.y - RADIUS, center.z - RADIUS,
            center.x + RADIUS, center.y + RADIUS, center.z + RADIUS));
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
    public boolean canCollideWith(Entity entity) {
        return false;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        entityData.get(DATA_OWNER).ifPresent(owner -> tag.putUUID("Owner", owner));
        tag.putBoolean("Active", isActive());
        tag.putBoolean("Despawning", isDespawning());
        tag.putInt("Lifetime", getLifetime());
        tag.putFloat("RotationX", rotation.x);
        tag.putFloat("RotationY", rotation.y);
        tag.putFloat("RotationZ", rotation.z);
        tag.putFloat("RotationW", rotation.w);
        Vec3 up = getGravityUp();
        tag.putDouble("UpX", up.x);
        tag.putDouble("UpY", up.y);
        tag.putDouble("UpZ", up.z);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            entityData.set(DATA_OWNER, Optional.of(tag.getUUID("Owner")));
        }
        setActive(tag.getBoolean("Active"));
        entityData.set(DATA_DESPAWNING, tag.getBoolean("Despawning"));
        setLifetime(tag.getInt("Lifetime"));
        rotation.set(tag.getFloat("RotationX"), tag.getFloat("RotationY"),
            tag.getFloat("RotationZ"), tag.getFloat("RotationW")).normalize();
        previousRotation.set(rotation);
        Vec3 savedUp = new Vec3(tag.getDouble("UpX"), tag.getDouble("UpY"),
            tag.getDouble("UpZ"));
        setGravityUp(savedUp.lengthSqr() < 1.0E-8D
            ? new Vec3(0.0D, 1.0D, 0.0D) : savedUp.normalize());
        writeRotation();
    }

    private record Attachment(LivingEntity entity, Vector3f localOffset) {
    }
}
