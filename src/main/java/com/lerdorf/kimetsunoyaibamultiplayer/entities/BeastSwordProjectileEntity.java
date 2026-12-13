package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.EnhancedBeastForms;
import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.ModSounds;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.SoundHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Thrown Beast sword that returns once, then restores its complete ItemStack. */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BeastSwordProjectileEntity extends ThrowableItemProjectile {
    private static final int TELEPORT_RETURN_TICKS = 180;
    private static final int MAX_RETURN_TICKS = 600;
    private static final int GRADUAL_RETURN_TICKS = 20;
    private static final int SHARP_RETURN_TICKS = 40;
    private static final int FLYING_SOUND_INTERVAL_TICKS = 3;
    public static final double VISUAL_SPIN_RADIANS_PER_TICK = 1.92D;
    private static final double[] CURVE_RADII = {0.5D, 0.7D, 0.9D, 1.1D};
    private static final EntityDataAccessor<Float> ROTATION_AXIS_X =
        SynchedEntityData.defineId(BeastSwordProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROTATION_AXIS_Y =
        SynchedEntityData.defineId(BeastSwordProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROTATION_AXIS_Z =
        SynchedEntityData.defineId(BeastSwordProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROTATION_SPEED =
        SynchedEntityData.defineId(BeastSwordProjectileEntity.class, EntityDataSerializers.FLOAT);
    private static final float DAMAGE = 10.0F;
    private boolean bouncedBack;
    private boolean restored;
    private boolean damageApplied;
    private boolean dualWield;
    private int returnTicks;
    private final List<BeastBezierCurveEntity> visualCurves = new ArrayList<>();
    private CompoundTag storedSwordTag = new CompoundTag();

    public BeastSwordProjectileEntity(EntityType<? extends BeastSwordProjectileEntity> type, Level level) {
        super(type, level);
    }

    public BeastSwordProjectileEntity(EntityType<? extends BeastSwordProjectileEntity> type,
                                      LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    public void setSwordStack(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        this.storedSwordTag = copy.save(new CompoundTag());
        this.setItem(copy);
    }

    public void setDualWield(boolean dualWield) {
        this.dualWield = dualWield;
    }

    public void initializeRotationAxis(Vec3 motion, LivingEntity gravityOwner) {
        final Vec3[] axis = {new Vec3(1.0D, 0.0D, 0.0D)};
        CombatGravityFrame.run(gravityOwner, () -> {
            Vec3 localMotion = CombatGravityFrame.local(motion);
            Vec3 localRight = localMotion.cross(new Vec3(0.0D, 1.0D, 0.0D));
            if (localRight.lengthSqr() < 1.0E-6D) {
                localRight = new Vec3(1.0D, 0.0D, 0.0D);
            }
            axis[0] = CombatGravityFrame.world(localRight.normalize());
        });
        setRotationAxis(axis[0]);
        double driftSpeed = 0.018D + level().random.nextDouble() * 0.032D;
        if (level().random.nextBoolean()) {
            driftSpeed = -driftSpeed;
        }
        entityData.set(ROTATION_SPEED, (float) driftSpeed);
    }

    public Vec3 getRotationAxis() {
        return new Vec3(entityData.get(ROTATION_AXIS_X), entityData.get(ROTATION_AXIS_Y),
            entityData.get(ROTATION_AXIS_Z));
    }

    public double getRotationSpeed() {
        return entityData.get(ROTATION_SPEED);
    }

    private void setRotationAxis(Vec3 axis) {
        Vec3 normalized = axis.lengthSqr() < 1.0E-6D
            ? new Vec3(1.0D, 0.0D, 0.0D) : axis.normalize();
        entityData.set(ROTATION_AXIS_X, (float) normalized.x);
        entityData.set(ROTATION_AXIS_Y, (float) normalized.y);
        entityData.set(ROTATION_AXIS_Z, (float) normalized.z);
    }

    public boolean hasBouncedBack() {
        return this.bouncedBack;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.IRON_SWORD;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ROTATION_AXIS_X, 1.0F);
        entityData.define(ROTATION_AXIS_Y, 0.0F);
        entityData.define(ROTATION_AXIS_Z, 0.0F);
        entityData.define(ROTATION_SPEED, 0.05F);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && !this.level().hasChunkAt(this.blockPosition())) {
            forceReturnToOwner();
        }

        if (this.bouncedBack && !this.level().isClientSide) {
            Entity owner = this.getOwner();
            if (!(owner instanceof LivingEntity livingOwner) || !livingOwner.isAlive()) {
                dropSword();
                return;
            }

            if (++this.returnTicks >= MAX_RETURN_TICKS) {
                dropSword();
                return;
            }
            if (this.returnTicks == TELEPORT_RETURN_TICKS) {
                forceReturnToOwner();
                return;
            }

            Vec3 toOwner = livingOwner.getEyePosition().subtract(this.position());
            if (toOwner.lengthSqr() <= 2.25D) {
                restoreToOwner(livingOwner);
                return;
            }

            Vec3 desired = toOwner.normalize();
            Vec3 current = GravityDirectionHelper.localToWorld(this, this.getDeltaMovement());
            Vec3 currentDirection = current.lengthSqr() < 1.0E-6D
                ? desired : current.normalize();
            Vec3 curvedDirection = currentDirection.lerp(desired,
                returnTurnStrength(this.returnTicks));
            if (curvedDirection.lengthSqr() < 1.0E-6D) {
                curvedDirection = desired;
            }
            Vec3 velocityWorld = curvedDirection.normalize().scale(1.8D);
            Vec3 velocityLocal = GravityDirectionHelper.worldToLocal(this, velocityWorld);
            this.setDeltaMovement(velocityLocal);
            this.setYRot((float) (Math.atan2(velocityLocal.z, velocityLocal.x)
                * 180.0D / Math.PI) - 90.0F);
            this.setXRot((float) (-(Math.atan2(velocityLocal.y,
                Math.sqrt(velocityLocal.x * velocityLocal.x
                    + velocityLocal.z * velocityLocal.z)) * 180.0D / Math.PI)));
        }

        super.tick();
        if (!this.level().isClientSide && !this.isRemoved()) {
            if (this.tickCount % FLYING_SOUND_INTERVAL_TICKS == 0
                    && this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                SoundHelper.playAt(serverLevel, this.position(), ModSounds.BLADE_FLYING.get(),
                    SoundSource.PLAYERS, 32.0D, 1.0F, 1.0F);
            }
            updateRotationAxis();
            updateVisualCurves();
        }
        if (!this.level().isClientSide && !this.level().hasChunkAt(this.blockPosition())) {
            forceReturnToOwner();
        }
    }

    /**
     * Keeps the initial return arc readable, then makes missed returns recover
     * decisively instead of orbiting around the owner.
     */
    private static double returnTurnStrength(int ticks) {
        if (ticks <= GRADUAL_RETURN_TICKS) {
            double progress = ticks / (double) GRADUAL_RETURN_TICKS;
            return 0.04D + progress * 0.08D;
        }
        if (ticks <= SHARP_RETURN_TICKS) {
            double progress = (ticks - GRADUAL_RETURN_TICKS)
                / (double) (SHARP_RETURN_TICKS - GRADUAL_RETURN_TICKS);
            return 0.12D + progress * 0.60D;
        }

        double progress = Math.min(1.0D,
            (ticks - SHARP_RETURN_TICKS) / (double) SHARP_RETURN_TICKS);
        return 0.72D + progress * 0.20D;
    }

    private void updateVisualCurves() {
        if (this.visualCurves.isEmpty()) {
            for (int index = 0; index < CURVE_RADII.length; index++) {
                BeastBezierCurveEntity curve = BeastBezierCurveEntity.create(
                    this.level(), this.position(), currentCurveAxis(), CURVE_RADII[index],
                    0.0D, MAX_RETURN_TICKS + 600);
                CombatGravityFrame.inheritFixedGravity(curve, this);
                curve.setWhiteColor(index % 2 == 1);
                this.level().addFreshEntity(curve);
                this.visualCurves.add(curve);
            }
        }

        Vec3 axis = currentCurveAxis();
        double phase = this.tickCount * VISUAL_SPIN_RADIANS_PER_TICK;
        for (int index = 0; index < this.visualCurves.size(); index++) {
            BeastBezierCurveEntity curve = this.visualCurves.get(index);
            if (curve.isAlive()) {
                curve.setCurve(this.position(), axis, CURVE_RADII[index], phase);
            }
        }
    }

    private Vec3 currentCurveAxis() {
        Vec3 axis = getRotationAxis();
        return axis.lengthSqr() < 1.0E-6D ? new Vec3(1.0D, 0.0D, 0.0D) : axis.normalize();
    }

    private void updateRotationAxis() {
        Vec3 motion = GravityDirectionHelper.localToWorld(this, this.getDeltaMovement());
        if (motion.lengthSqr() < 1.0E-6D) {
            return;
        }
        motion = motion.normalize();
        Vec3 axis = getRotationAxis();
        axis = axis.subtract(motion.scale(axis.dot(motion)));
        if (axis.lengthSqr() < 1.0E-6D) {
            axis = motion.cross(GravityDirectionHelper.getLocalUp(this));
            if (axis.lengthSqr() < 1.0E-6D) {
                axis = motion.cross(new Vec3(1.0D, 0.0D, 0.0D));
            }
        }
        axis = axis.normalize();
        double angle = getRotationSpeed();
        Vec3 rotated = axis.scale(Math.cos(angle))
            .add(motion.cross(axis).scale(Math.sin(angle)))
            .add(motion.scale(motion.dot(axis) * (1.0D - Math.cos(angle))));
        setRotationAxis(rotated);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        for (BeastBezierCurveEntity curve : this.visualCurves) {
            if (curve.isAlive()) {
                curve.discard();
            }
        }
        this.visualCurves.clear();
        super.remove(reason);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide || this.restored) {
            return;
        }

        Entity hitEntity = result.getEntity();
        Entity owner = this.getOwner();
        if (this.bouncedBack) {
            if (hitEntity == owner && owner instanceof LivingEntity livingOwner) {
                restoreToOwner(livingOwner);
            }
            return;
        }

        if (!this.damageApplied && hitEntity instanceof LivingEntity target
                && hitEntity != owner && owner instanceof LivingEntity attacker) {
            this.damageApplied = true;
            EnhancedBeastForms.hurtWithBeastBleeding(attacker, target, DAMAGE, true, this.dualWield);
        }
        beginReturn(randomTangentialVelocity(this.getDeltaMovement()));
    }

    @Override
    protected void onHit(HitResult result) {
        if (this.level().isClientSide || this.restored) {
            return;
        }

        if (result instanceof EntityHitResult entityHit) {
            onHitEntity(entityHit);
            return;
        }
        if (this.bouncedBack) {
            if (result instanceof BlockHitResult blockHit) {
                beginReturn(returnBlockBounceVelocity(blockHit));
            }
            return;
        } else {
            Vec3 bounceVelocity = result instanceof BlockHitResult blockHit
                ? blockBounceVelocity(blockHit)
                : randomTangentialVelocity(this.getDeltaMovement());
            beginReturn(bounceVelocity);
        }
    }

    private void beginReturn() {
        beginReturn(null);
    }

    private void beginReturn(Vec3 initialVelocity) {
        if (this.bouncedBack || this.restored) {
            if (this.bouncedBack && initialVelocity != null) {
                this.setDeltaMovement(GravityDirectionHelper.worldToLocal(this, initialVelocity));
            }
            return;
        }
        this.bouncedBack = true;
        this.returnTicks = 0;
        this.setNoGravity(true);
        Entity owner = this.getOwner();
        Vec3 returnDirection = initialVelocity != null && initialVelocity.lengthSqr() > 1.0E-6D
            ? initialVelocity.normalize()
            : owner == null
            ? GravityDirectionHelper.localToWorld(this, this.getDeltaMovement()).reverse().normalize()
            : owner.getEyePosition().subtract(this.position()).normalize();
        if (returnDirection.lengthSqr() < 1.0E-6D) {
            returnDirection = GravityDirectionHelper.localToWorld(this, new Vec3(0.0D, 0.0D, 1.0D));
        }
        this.setDeltaMovement(GravityDirectionHelper.worldToLocal(this, returnDirection.scale(1.8D)));
    }

    private Vec3 randomTangentialVelocity(Vec3 incoming) {
        final Vec3[] result = {new Vec3(0.0D, 1.0D, 0.0D)};
        CombatGravityFrame.run(this, () -> {
            // Projectile velocity is already stored in local coordinates.
            Vec3 localIncoming = incoming;
            Vec3 side = localIncoming.cross(new Vec3(0.0D, 1.0D, 0.0D));
            if (side.lengthSqr() < 1.0E-6D) {
                side = new Vec3(level().random.nextDouble() - 0.5D, 0.0D,
                    level().random.nextDouble() - 0.5D);
            }
            side = side.normalize();
            Vec3 localVelocity = side.scale(level().random.nextBoolean() ? 1.0D : -1.0D)
                .add(0.0D, 0.35D + level().random.nextDouble() * 0.65D, 0.0D)
                .normalize().scale(1.25D + level().random.nextDouble() * 0.55D);
            result[0] = GravityDirectionHelper.localToWorld(this, localVelocity);
        });
        return result[0];
    }

    private Vec3 blockBounceVelocity(BlockHitResult hit) {
        final Vec3[] result = {new Vec3(0.0D, 1.0D, 0.0D)};
        Vec3 normal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
        CombatGravityFrame.run(this, () -> {
            Vec3 localNormal = GravityDirectionHelper.worldToLocal(this, normal);
            localNormal = new Vec3(localNormal.x, Math.max(0.0D, localNormal.y), localNormal.z);
            Vec3 tangent = new Vec3(level().random.nextDouble() - 0.5D, 0.0D,
                level().random.nextDouble() - 0.5D);
            if (tangent.lengthSqr() < 1.0E-6D) {
                tangent = new Vec3(1.0D, 0.0D, 0.0D);
            }
            Vec3 localVelocity = localNormal.scale(0.9D).add(tangent.normalize().scale(0.55D))
                .add(0.0D, level().random.nextDouble() * 0.55D, 0.0D);
            if (localVelocity.lengthSqr() < 1.0E-6D) {
                localVelocity = new Vec3(0.0D, 1.0D, 0.0D);
            }
            result[0] = GravityDirectionHelper.localToWorld(this,
                localVelocity.normalize().scale(1.4D));
        });
        return result[0];
    }

    private Vec3 returnBlockBounceVelocity(BlockHitResult hit) {
        Vec3 current = GravityDirectionHelper.localToWorld(this, this.getDeltaMovement());
        Vec3 faceNormal = Vec3.atLowerCornerOf(hit.getDirection().getNormal()).normalize();
        Vec3 reflected = current.subtract(faceNormal.scale(2.0D * current.dot(faceNormal)));
        Vec3 tangent = current.subtract(faceNormal.scale(current.dot(faceNormal)));
        if (tangent.lengthSqr() < 1.0E-6D) {
            tangent = new Vec3(level().random.nextDouble() - 0.5D,
                level().random.nextDouble() - 0.5D,
                level().random.nextDouble() - 0.5D);
            tangent = tangent.subtract(faceNormal.scale(tangent.dot(faceNormal)));
        }
        if (tangent.lengthSqr() < 1.0E-6D) {
            tangent = faceNormal.cross(GravityDirectionHelper.getLocalUp(this));
            if (tangent.lengthSqr() < 1.0E-6D) {
                tangent = faceNormal.cross(new Vec3(1.0D, 0.0D, 0.0D));
            }
        }
        double faceImpulse = 0.25D + level().random.nextDouble() * 0.45D;
        double tangentImpulse = 0.1D + level().random.nextDouble() * 0.25D;
        return reflected.scale(0.65D)
            .add(faceNormal.scale(faceImpulse))
            .add(tangent.normalize().scale(tangentImpulse));
    }

    private void forceReturnToOwner() {
        if (this.restored) {
            return;
        }
        Entity owner = this.getOwner();
        if (!(owner instanceof LivingEntity livingOwner) || !livingOwner.isAlive()) {
            dropSword();
            return;
        }
        boolean wasReturning = this.bouncedBack;
        this.bouncedBack = true;
        if (!wasReturning) {
            this.returnTicks = 0;
        }
        this.setNoGravity(true);
        Vec3 ownerEye = livingOwner.getEyePosition();
        this.teleportTo(ownerEye.x, ownerEye.y, ownerEye.z);
        this.setDeltaMovement(Vec3.ZERO);
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (!(event.getLevel() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }
        var chunkPos = event.getChunk().getPos();
        var min = new net.minecraft.core.BlockPos(chunkPos.getMinBlockX(), level.getMinBuildHeight(),
            chunkPos.getMinBlockZ());
        var max = new net.minecraft.core.BlockPos(chunkPos.getMaxBlockX() + 1,
            level.getMaxBuildHeight() + 1, chunkPos.getMaxBlockZ() + 1);
        var searchBox = new net.minecraft.world.phys.AABB(min, max);
        List<BeastSwordProjectileEntity> projectiles = new ArrayList<>(
            level.getEntitiesOfClass(BeastSwordProjectileEntity.class, searchBox));
        for (BeastSwordProjectileEntity projectile : projectiles) {
            projectile.forceReturnToOwner();
        }
    }

    private void restoreToOwner(LivingEntity owner) {
        if (this.restored) {
            return;
        }
        this.restored = true;
        ItemStack sword = getStoredSword();
        boolean placed = false;

        if (owner instanceof Player player) {
            if (player.getMainHandItem().isEmpty()) {
                player.setItemSlot(EquipmentSlot.MAINHAND, sword.copy());
                placed = true;
            } else if (player.getOffhandItem().isEmpty()) {
                player.setItemSlot(EquipmentSlot.OFFHAND, sword.copy());
                placed = true;
            } else {
                placed = player.getInventory().add(sword);
            }
        } else if (owner.getMainHandItem().isEmpty()) {
            owner.setItemSlot(EquipmentSlot.MAINHAND, sword.copy());
            placed = true;
        } else if (owner.getOffhandItem().isEmpty()) {
            owner.setItemSlot(EquipmentSlot.OFFHAND, sword.copy());
            placed = true;
        }

        if (!placed) {
            dropStackAt(sword, owner.getX(), owner.getY(), owner.getZ());
        }
        owner.level().playSound(null, owner.blockPosition(), ModSounds.BEAST_BLADE_CATCH.get(),
            SoundSource.PLAYERS, 1.0F, 1.0F);
        this.discard();
    }

    private void dropSword() {
        if (this.restored) {
            return;
        }
        this.restored = true;
        dropStack(getStoredSword());
        this.level().playSound(null, this.blockPosition(), SoundEvents.ITEM_PICKUP,
            SoundSource.NEUTRAL, 0.8F, 0.7F);
        this.discard();
    }

    private void dropStack(ItemStack stack) {
        dropStackAt(stack, this.getX(), this.getY(), this.getZ());
    }

    private void dropStackAt(ItemStack stack, double x, double y, double z) {
        if (stack.isEmpty()) {
            this.discard();
            return;
        }
        ItemEntity itemEntity = new ItemEntity(this.level(), x, y, z, stack);
        itemEntity.setDefaultPickUpDelay();
        this.level().addFreshEntity(itemEntity);
    }

    private ItemStack getStoredSword() {
        if (!this.storedSwordTag.isEmpty()) {
            return ItemStack.of(this.storedSwordTag.copy());
        }
        return this.getItem().copy();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("SwordItem", this.getStoredSword().save(new CompoundTag()));
        tag.putBoolean("BouncedBack", this.bouncedBack);
        tag.putBoolean("Restored", this.restored);
        tag.putBoolean("DamageApplied", this.damageApplied);
        tag.putBoolean("DualWield", this.dualWield);
        tag.putInt("ReturnTicks", this.returnTicks);
        Vec3 rotationAxis = getRotationAxis();
        tag.putFloat("RotationAxisX", (float) rotationAxis.x);
        tag.putFloat("RotationAxisY", (float) rotationAxis.y);
        tag.putFloat("RotationAxisZ", (float) rotationAxis.z);
        tag.putFloat("RotationSpeed", (float) getRotationSpeed());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SwordItem")) {
            this.storedSwordTag = tag.getCompound("SwordItem").copy();
            this.setItem(ItemStack.of(this.storedSwordTag.copy()));
        }
        this.bouncedBack = tag.getBoolean("BouncedBack");
        this.restored = tag.getBoolean("Restored");
        this.damageApplied = tag.getBoolean("DamageApplied");
        this.dualWield = tag.getBoolean("DualWield");
        this.returnTicks = tag.getInt("ReturnTicks");
        setRotationAxis(new Vec3(tag.getFloat("RotationAxisX"), tag.getFloat("RotationAxisY"),
            tag.getFloat("RotationAxisZ")));
        if (tag.contains("RotationSpeed")) {
            entityData.set(ROTATION_SPEED, tag.getFloat("RotationSpeed"));
        }
        if (this.bouncedBack) {
            this.setNoGravity(true);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
