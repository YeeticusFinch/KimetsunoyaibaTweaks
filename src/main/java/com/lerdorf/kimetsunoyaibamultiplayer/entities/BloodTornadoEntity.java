package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.Biokineses;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.KNYGravity;
import com.lerdorf.kimetsunoyaibamultiplayer.particles.ModParticles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Server-authoritative animated tornado used by Merciless Punishment. */
public final class BloodTornadoEntity extends Mob implements GeoEntity {
    private static final double SPEED = 1.0D;
    private static final double GRAVITY_ACCELERATION = 0.08D;
    private static final float DAMAGE = 8.0F;
    private static final double HORIZONTAL_KNOCKBACK = 0.45D;
    private static final double UPWARD_KNOCKBACK = 0.65D;

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DATA_DIRECTION_X =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DIRECTION_Y =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DIRECTION_Z =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_UP_X =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_UP_Y =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_UP_Z =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_CLIMBING =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_NO_GRAVITY =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_EXPLOSIVE =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_LIFETIME =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ORBITING =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_ORBIT_X =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ORBIT_Y =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ORBIT_Z =
        SynchedEntityData.defineId(BloodTornadoEntity.class, EntityDataSerializers.FLOAT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private Vec3 direction = Vec3.ZERO;
    private Vec3 gravityUp = new Vec3(0.0D, 1.0D, 0.0D);
    private int ticksAlive;
    private int lifetime = 21;
    private boolean climbing;
    private boolean explosionTriggered;
    private UUID explosiveAuraId;
    private final Set<UUID> damagedTargets = new HashSet<>();

    public BloodTornadoEntity(EntityType<? extends BloodTornadoEntity> type, Level level) {
        super(type, level);
        this.noPhysics = false;
        this.setInvulnerable(true);
        this.setNoAi(true);
        this.setNoGravity(false);
        this.setSilent(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 1.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.0D);
    }

    public void initialize(Vec3 position, Vec3 direction, LivingEntity owner, int lifetime) {
        setPos(position.x, position.y, position.z);
        setGravityUp(owner == null ? new Vec3(0.0D, 1.0D, 0.0D)
            : GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize());
        setDirection(direction);
        setOwner(owner == null ? null : owner.getUUID());
        this.lifetime = Math.max(1, lifetime);
        entityData.set(DATA_LIFETIME, this.lifetime);
        entityData.set(DATA_ORBITING, false);
        explosiveAuraId = null;
        setOldPosAndRot();
    }

    public void initializeNoGravity(Vec3 position, Vec3 direction, LivingEntity owner, int lifetime) {
        initialize(position, direction, owner, lifetime);
        entityData.set(DATA_NO_GRAVITY, true);
        setNoGravity(true);
    }

    /** Initializes the explosive blood tornado variant used by Merciless Punishment. */
    public void initializeExplosive(Vec3 position, Vec3 direction, LivingEntity owner,
                                    int lifetime) {
        initialize(position, direction, owner, lifetime);
        entityData.set(DATA_EXPLOSIVE, true);
        explosiveAuraId = UUID.randomUUID();
    }

    public boolean isExplosive() {
        return entityData.get(DATA_EXPLOSIVE);
    }

    /** Forces the explosive variant to detonate before its normal lifetime expires. */
    public void triggerExplosion() {
        if (!isExplosive()) {
            discard();
            return;
        }
        explode();
    }

    /** Holds this tornado at a server-controlled orbit position. */
    public void setOrbitPosition(Vec3 position) {
        entityData.set(DATA_ORBIT_X, (float) position.x);
        entityData.set(DATA_ORBIT_Y, (float) position.y);
        entityData.set(DATA_ORBIT_Z, (float) position.z);
        entityData.set(DATA_ORBITING, true);
        setPos(position.x, position.y, position.z);
        setDirection(Vec3.ZERO);
        KNYGravity.setWorldVelocity(this, Vec3.ZERO);
        climbing = false;
        entityData.set(DATA_CLIMBING, false);
        entityData.set(DATA_NO_GRAVITY, true);
        setNoGravity(true);
        hasImpulse = true;
    }

    private void setOwner(UUID ownerId) {
        entityData.set(DATA_OWNER, Optional.ofNullable(ownerId));
    }

    private void setDirection(Vec3 direction) {
        Vec3 tangent = direction.subtract(gravityUp.scale(direction.dot(gravityUp)));
        this.direction = tangent.lengthSqr() < 1.0E-8D ? Vec3.ZERO : tangent.normalize();
        entityData.set(DATA_DIRECTION_X, (float) this.direction.x);
        entityData.set(DATA_DIRECTION_Y, (float) this.direction.y);
        entityData.set(DATA_DIRECTION_Z, (float) this.direction.z);
    }

    private void setGravityUp(Vec3 up) {
        gravityUp = up.lengthSqr() < 1.0E-8D ? new Vec3(0.0D, 1.0D, 0.0D) : up.normalize();
        entityData.set(DATA_UP_X, (float) gravityUp.x);
        entityData.set(DATA_UP_Y, (float) gravityUp.y);
        entityData.set(DATA_UP_Z, (float) gravityUp.z);
    }

    private Vec3 getTravelDirection() {
        if (!level().isClientSide()) {
            return direction;
        }
        return new Vec3(entityData.get(DATA_DIRECTION_X), entityData.get(DATA_DIRECTION_Y),
            entityData.get(DATA_DIRECTION_Z));
    }

    private Vec3 getGravityUp() {
        if (!level().isClientSide()) {
            return gravityUp;
        }
        return new Vec3(entityData.get(DATA_UP_X), entityData.get(DATA_UP_Y),
            entityData.get(DATA_UP_Z)).normalize();
    }

    private LivingEntity getOwner() {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        UUID ownerId = entityData.get(DATA_OWNER).orElse(null);
        return ownerId != null && serverLevel.getEntity(ownerId) instanceof LivingEntity owner
            ? owner
            : null;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_OWNER, Optional.empty());
        entityData.define(DATA_DIRECTION_X, 0.0F);
        entityData.define(DATA_DIRECTION_Y, 0.0F);
        entityData.define(DATA_DIRECTION_Z, 0.0F);
        entityData.define(DATA_UP_X, 0.0F);
        entityData.define(DATA_UP_Y, 1.0F);
        entityData.define(DATA_UP_Z, 0.0F);
        entityData.define(DATA_CLIMBING, false);
        entityData.define(DATA_NO_GRAVITY, false);
        entityData.define(DATA_EXPLOSIVE, false);
        entityData.define(DATA_LIFETIME, 21);
        entityData.define(DATA_ORBITING, false);
        entityData.define(DATA_ORBIT_X, 0.0F);
        entityData.define(DATA_ORBIT_Y, 0.0F);
        entityData.define(DATA_ORBIT_Z, 0.0F);
    }

    @Override
    public void registerControllers(software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "spin", 0,
            state -> state.setAndContinue(RawAnimation.begin().thenLoop("spin"))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void tick() {
        baseTick();
        boolean noGravity = entityData.get(DATA_NO_GRAVITY);
        setNoGravity(noGravity);

        int age = ticksAlive++;
        int activeLifetime = Math.max(1, entityData.get(DATA_LIFETIME));
        if (age >= activeLifetime) {
            if (isExplosive()) {
                explode();
            } else {
                discard();
            }
            return;
        }

        Vec3 up = getGravityUp();
        if (level().isClientSide()) {
            climbing = entityData.get(DATA_CLIMBING);
        }
        Vec3 currentVelocity = KNYGravity.getWorldVelocity(this);
        double normalVelocity = currentVelocity.dot(up);
        Vec3 travelDirection = getTravelDirection();
        Vec3 horizontalMovement = travelDirection.scale(SPEED);
        if (entityData.get(DATA_ORBITING)) {
            Vec3 orbitPosition = new Vec3(entityData.get(DATA_ORBIT_X),
                entityData.get(DATA_ORBIT_Y), entityData.get(DATA_ORBIT_Z));
            setPos(orbitPosition.x, orbitPosition.y, orbitPosition.z);
            KNYGravity.setWorldVelocity(this, Vec3.ZERO);
        } else if (noGravity) {
            KNYGravity.setWorldVelocity(this, horizontalMovement);
            move(MoverType.SELF, horizontalMovement);
        } else if (hitsWall(horizontalMovement, up)) {
            // Let normal collision resolution place the tornado against the wall,
            // then switch its synchronized trajectory to gravity-relative up.
            if (!climbing) {
                move(MoverType.SELF, horizontalMovement);
            }
            climbing = true;
            entityData.set(DATA_CLIMBING, true);
            normalVelocity = 0.0D;
            horizontalMovement = up.scale(SPEED);
        } else if (climbing) {
            // Keep the original forward direction and leave the wall as soon as
            // the next forward movement is no longer blocked.
            climbing = false;
            entityData.set(DATA_CLIMBING, false);
            normalVelocity = 0.0D;
        } else if (isSupported(up) && normalVelocity <= 0.0D) {
            normalVelocity = 0.0D;
        } else {
            normalVelocity -= GRAVITY_ACCELERATION;
        }
        Vec3 movement = horizontalMovement.add(up.scale(normalVelocity));
        KNYGravity.setWorldVelocity(this, movement);
        move(MoverType.SELF, movement);
        hasImpulse = true;

        if (level().isClientSide()) {
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level();
        if (isExplosive() && explosiveAuraId != null) {
            Biokineses.updateExplosiveBloodTornadoAura(serverLevel, this, explosiveAuraId, age);
        }
        spawnImpact(serverLevel, position());
        if (age % 2 == 0) {
            LivingEntity owner = getOwner();
            Vec3 soundOrigin = owner == null ? position() : owner.position();
            if (getRandom().nextBoolean()) {
                Biokineses.playBiokinesesSound(serverLevel, soundOrigin,
                    "entity.shulker_bullet.hit", 1.0F,
                    0.6F + getRandom().nextFloat() * 0.2F);
            } else {
                // Minecraft's vanilla dirt-breaking sound is registered as grass.break.
                Biokineses.playBiokinesesSound(serverLevel, soundOrigin,
                    "block.grass.break", 1.0F,
                    0.8F + getRandom().nextFloat() * 0.1F);
            }
            damageNearby(serverLevel);
        }

    }

    private void damageNearby(ServerLevel serverLevel) {
        LivingEntity owner = getOwner();
        if (owner == null) {
            return;
        }

        AABB damageBox = getBoundingBox().inflate(0.5D);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, damageBox,
            candidate -> candidate.isAlive() && !candidate.isSpectator()
                && !candidate.getUUID().equals(owner.getUUID()))) {
            if (Damager.hurt(owner, target, DAMAGE, true)) {
                spawnImpact(serverLevel, target.position().add(
                    GravityDirectionHelper.localToWorld(target,
                        new Vec3(0.0D, target.getBbHeight() * 0.5D, 0.0D))));
                launchTarget(target);
                if (isExplosive() && damagedTargets.add(target.getUUID())
                    && damagedTargets.size() >= 3) {
                    explode();
                    return;
                }
            }
        }
    }

    private void explode() {
        if (explosionTriggered || !(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        explosionTriggered = true;
        Vec3 origin = position();
        LivingEntity owner = getOwner();
        if (explosiveAuraId != null) {
            Biokineses.clearExplosiveBloodTornadoAura(serverLevel, this, explosiveAuraId);
        }
        Biokineses.startExplosiveBloodTornadoExplosion(serverLevel, owner, origin, gravityUp);
        discard();
    }

    private void launchTarget(LivingEntity target) {
        Vec3 targetCenter = target.position().add(GravityDirectionHelper.localToWorld(target,
            new Vec3(0.0D, target.getBbHeight() * 0.5D, 0.0D)));
        Vec3 away = targetCenter.subtract(position());
        Vec3 horizontal = away.subtract(gravityUp.scale(away.dot(gravityUp)));
        if (horizontal.lengthSqr() < 1.0E-8D) {
            horizontal = direction.scale(-1.0D);
        } else {
            horizontal = horizontal.normalize();
        }
        Vec3 current = KNYGravity.getWorldVelocity(target);
        Vec3 retained = current.scale(0.35D);
        Vec3 horizontalVelocity = horizontal.scale(HORIZONTAL_KNOCKBACK);
        Vec3 upward = gravityUp.scale(UPWARD_KNOCKBACK);
        KNYGravity.setWorldVelocity(target, retained.add(horizontalVelocity).add(upward));
        target.hasImpulse = true;
    }

    private boolean isSupported(Vec3 up) {
        Vec3 start = position().add(up.scale(0.25D));
        Vec3 end = position().subtract(up.scale(0.5D));
        net.minecraft.world.level.ClipContext context = new net.minecraft.world.level.ClipContext(
            start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
            net.minecraft.world.level.ClipContext.Fluid.NONE, this);
        return level().clip(context).getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
    }

    private boolean hitsWall(Vec3 movement, Vec3 up) {
        if (movement.lengthSqr() < 1.0E-8D) {
            return false;
        }
        // Lift the probe slightly away from the supporting surface so normal
        // ground contact is not mistaken for a vertical wall.
        AABB movedBox = getBoundingBox().move(movement).move(up.scale(0.05D));
        if (level().noCollision(this, movedBox)) {
            return false;
        }

        Vec3 start = position();
        Vec3 end = start.add(movement);
        BlockHitResult hit = level().clip(new ClipContext(start, end,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 normal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
            if (Math.abs(normal.dot(up)) < 0.5D) {
                return true;
            }
        }

        // The tornado is wider than the center ray, so a blocked destination is
        // still a wall impact when the ray misses an edge of the block.
        return true;
    }

    private static void spawnImpact(ServerLevel level, Vec3 position) {
        level.sendParticles(ModParticles.BLACKRED_IMPACT.get(),
            position.x, position.y, position.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ticksAlive = tag.getInt("TicksAlive");
        lifetime = Math.max(1, tag.getInt("Lifetime"));
        entityData.set(DATA_LIFETIME, lifetime);
        entityData.set(DATA_EXPLOSIVE, tag.getBoolean("Explosive"));
        if (isExplosive() && explosiveAuraId == null) {
            explosiveAuraId = UUID.randomUUID();
        }
        if (tag.hasUUID("Owner")) {
            setOwner(tag.getUUID("Owner"));
        }
        setGravityUp(new Vec3(tag.getDouble("UpX"), tag.getDouble("UpY"), tag.getDouble("UpZ")));
        setDirection(new Vec3(tag.getDouble("DirectionX"), tag.getDouble("DirectionY"),
            tag.getDouble("DirectionZ")));
        climbing = tag.getBoolean("Climbing");
        entityData.set(DATA_CLIMBING, climbing);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TicksAlive", ticksAlive);
        tag.putInt("Lifetime", lifetime);
        tag.putBoolean("Explosive", isExplosive());
        UUID ownerId = entityData.get(DATA_OWNER).orElse(null);
        if (ownerId != null) {
            tag.putUUID("Owner", ownerId);
        }
        tag.putDouble("DirectionX", direction.x);
        tag.putDouble("DirectionY", direction.y);
        tag.putDouble("DirectionZ", direction.z);
        tag.putDouble("UpX", gravityUp.x);
        tag.putDouble("UpY", gravityUp.y);
        tag.putDouble("UpZ", gravityUp.z);
        tag.putBoolean("Climbing", climbing);
    }
}
