package com.lerdorf.kimetsunoyaibamultiplayer.events;

import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.api.Bone;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneStatus;
import com.lerdorf.kimetsunoyaibamultiplayer.config.InjuryConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.injury.BoneStatusManager;
import com.lerdorf.kimetsunoyaibamultiplayer.integration.customnpcs.executors.BaseModBreathingExecutor;
import com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem;
import com.lerdorf.kimetsunoyaibamultiplayer.particles.ModParticles;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.InjuryImpactPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * Applies the optional gameplay consequences of persistent bone injuries.
 */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class InjuryPenaltyHandler {
    private static final UUID LEG_MOVEMENT_MODIFIER_UUID =
        UUID.fromString("55bd86f5-819f-4af7-9ff4-735d61b97b9d");
    private static final UUID RIGHT_ARM_ATTACK_MODIFIER_UUID =
        UUID.fromString("f7f025e0-0ea1-4a04-9a1f-6b5fdc13f60d");
    private static final String FORCED_CRAWL_TAG = "KnYInjuryForcedCrawl";
    private static final ThreadLocal<Boolean> OFFHAND_ATTACK =
        ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> INJURY_EXEMPT_ATTACK =
        ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> APPLYING_PENALTY_DAMAGE =
        ThreadLocal.withInitial(() -> false);

    private InjuryPenaltyHandler() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        try {
            LivingEntity entity = event.getEntity();
            if (entity.level().isClientSide()) {
                return;
            }
            if (!InjuryConfig.enableInjuryPenalties) {
                removeMovementPenalty(entity);
                removeAttackPenalty(entity);
                stopForcedCrawl(entity);
                return;
            }

            enforceSeveredEquipment(entity);
            enforceHeadPenalty(entity);
            enforceLegCrawl(entity);
            updateLegMovementPenalty(entity);
            updateAttackPenalty(entity);
        } catch (Exception exception) {
            System.err.println("[InjuryPenaltyHandler] Living tick failed: " + exception.getMessage());
        }
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        try {
            LivingEntity entity = event.getEntity();
            if (entity.level().isClientSide() || !InjuryConfig.enableInjuryPenalties) {
                return;
            }

            if (bothLegsSevered(entity)) {
                entity.setDeltaMovement(entity.getDeltaMovement().x, 0.0D,
                    entity.getDeltaMovement().z);
                return;
            }

            double jumpMultiplier = jumpMultiplier(entity);
            if (jumpMultiplier < 1.0D) {
                entity.setDeltaMovement(entity.getDeltaMovement().x,
                    entity.getDeltaMovement().y * jumpMultiplier,
                    entity.getDeltaMovement().z);
            }

            applyJumpInjuryPenalty(entity, Bone.LEFT_LEG);
            applyJumpInjuryPenalty(entity, Bone.RIGHT_LEG);
        } catch (Exception exception) {
            System.err.println("[InjuryPenaltyHandler] Jump penalty failed: " + exception.getMessage());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttackEntity(AttackEntityEvent event) {
        try {
            Player player = event.getEntity();
            if (!InjuryConfig.enableInjuryPenalties) {
                return;
            }

            if (!handleAttackAttempt(player, false)) {
                event.setCanceled(true);
                return;
            }
        } catch (Exception exception) {
            System.err.println("[InjuryPenaltyHandler] Attack penalty failed: " + exception.getMessage());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        try {
            Player player = event.getEntity();
            if (!InjuryConfig.enableInjuryPenalties) {
                return;
            }

            if (!handleAttackAttempt(player, false)) {
                event.setCanceled(true);
                return;
            }
        } catch (Exception exception) {
            System.err.println("[InjuryPenaltyHandler] Mining penalty failed: " + exception.getMessage());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        try {
            if (!InjuryConfig.enableInjuryPenalties) {
                return;
            }

            Player player = event.getEntity();
            BoneStatus status = BoneStatusManager.getBoneStatus(player, Bone.RIGHT_ARM);
            if (status.getValue() < BoneStatus.BROKEN.getValue()) {
                event.setCanceled(true);
                return;
            }

            float multiplier = switch (status) {
                case BROKEN -> 0.5F;
                case DISLOCATED -> 0.75F;
                case INJURED -> 0.9F;
                default -> 1.0F;
            };
            if (multiplier < 1.0F) {
                event.setNewSpeed(event.getNewSpeed() * multiplier);
            }
        } catch (Exception exception) {
            System.err.println("[InjuryPenaltyHandler] Break speed penalty failed: "
                + exception.getMessage());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        try {
            if (!InjuryConfig.enableInjuryPenalties
                || isOffhandAttackContext() || isInjuryExemptAttack()) {
                return;
            }
            if (event.getSource().getEntity() instanceof LivingEntity attacker
                && BoneStatusManager.getStatus(attacker, Bone.RIGHT_ARM)
                    < BoneStatus.BROKEN.getValue()) {
                event.setCanceled(true);
            }
        } catch (Exception exception) {
            System.err.println("[InjuryPenaltyHandler] Living attack penalty failed: " + exception.getMessage());
        }
    }

    /**
     * Returns true when the client should replace a disabled right-hand attack
     * with an offhand sword attack.
     */
    public static boolean shouldUseOffhandAttack(LivingEntity entity) {
        return InjuryConfig.enableInjuryPenalties
            && BoneStatusManager.getStatus(entity, Bone.RIGHT_ARM)
                < BoneStatus.BROKEN.getValue()
            && BoneStatusManager.getStatus(entity, Bone.LEFT_ARM)
                >= BoneStatus.BROKEN.getValue()
            && isSword(entity.getOffhandItem());
    }

    public static boolean isSword(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof SwordItem
            || stack.getItem() instanceof BreathingSwordItem
            || SwordRegistry.getSword(stack.getItem()) != null
            || BaseModBreathingExecutor.isBaseModNichirinSword(stack.getItem());
    }

    /**
     * Called by custom offhand combat packets while their synchronous damage
     * calls are being performed.
     */
    public static void beginOffhandAttack() {
        OFFHAND_ATTACK.set(true);
    }

    public static void endOffhandAttack() {
        OFFHAND_ATTACK.set(false);
    }

    public static boolean isOffhandAttackContext() {
        return OFFHAND_ATTACK.get();
    }

    public static void beginInjuryExemptAttack() {
        INJURY_EXEMPT_ATTACK.set(true);
    }

    public static void endInjuryExemptAttack() {
        INJURY_EXEMPT_ATTACK.set(false);
    }

    public static boolean isInjuryExemptAttack() {
        return INJURY_EXEMPT_ATTACK.get();
    }

    /**
     * Validates an attack attempt. Offhand attacks bypass a disabled right arm;
     * normal attacks do not.
     */
    public static boolean handleAttackAttempt(LivingEntity entity, boolean offhand) {
        if (!InjuryConfig.enableInjuryPenalties) {
            return true;
        }
        int rightArm = BoneStatusManager.getStatus(entity, Bone.RIGHT_ARM);
        if (!offhand && rightArm < BoneStatus.BROKEN.getValue()) {
            return false;
        }
        if (offhand && BoneStatusManager.getStatus(entity, Bone.LEFT_ARM)
                < BoneStatus.BROKEN.getValue()) {
            return false;
        }
        return true;
    }

    /**
     * Returns the damage multiplier for Damager-driven attacks.
     */
    public static float getAttackDamageMultiplier(LivingEntity entity) {
        if (!InjuryConfig.enableInjuryPenalties || entity == null) {
            return 1.0F;
        }
        if (isInjuryExemptAttack()) {
            return 1.0F;
        }
        Bone attackBone = isOffhandAttackContext() ? Bone.LEFT_ARM : Bone.RIGHT_ARM;
        return switch (BoneStatusManager.getBoneStatus(entity, attackBone)) {
            case SEVERED, INCAPACITATED -> 0.0F;
            case BROKEN -> 0.5F;
            case DISLOCATED -> 0.75F;
            case INJURED -> 0.9F;
            default -> 1.0F;
        };
    }

    private static void enforceSeveredEquipment(LivingEntity entity) {
        if (BoneStatusManager.getBoneStatus(entity, Bone.RIGHT_ARM) == BoneStatus.SEVERED) {
            dropHand(entity, InteractionHand.MAIN_HAND);
        }
        if (BoneStatusManager.getBoneStatus(entity, Bone.LEFT_ARM) == BoneStatus.SEVERED) {
            dropHand(entity, InteractionHand.OFF_HAND);
        }
        if (isLegSevered(entity, Bone.LEFT_LEG) || isLegSevered(entity, Bone.RIGHT_LEG)) {
            dropEquipment(entity, EquipmentSlot.LEGS);
            dropEquipment(entity, EquipmentSlot.FEET);
        }
    }

    private static void enforceHeadPenalty(LivingEntity entity) {
        if (BoneStatusManager.getBoneStatus(entity, Bone.HEAD) == BoneStatus.SEVERED
            && !Damager.isDemon(entity) && entity.isAlive()) {
            entity.kill();
        }
    }

    private static void enforceLegCrawl(LivingEntity entity) {
        if (bothLegsSevered(entity)) {
            entity.getPersistentData().putBoolean(FORCED_CRAWL_TAG, true);
            entity.setSwimming(true);
            entity.setPose(Pose.SWIMMING);
        } else {
            stopForcedCrawl(entity);
        }
    }

    private static void stopForcedCrawl(LivingEntity entity) {
        if (!entity.getPersistentData().getBoolean(FORCED_CRAWL_TAG)) {
            return;
        }
        entity.getPersistentData().remove(FORCED_CRAWL_TAG);
        entity.setSwimming(false);
        if (entity.getPose() == Pose.SWIMMING) {
            entity.setPose(Pose.STANDING);
        }
    }

    private static void updateLegMovementPenalty(LivingEntity entity) {
        AttributeInstance movement = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement == null) {
            return;
        }
        removeMovementPenalty(entity);

        double penalty = legMovementPenalty(entity, Bone.LEFT_LEG)
            + legMovementPenalty(entity, Bone.RIGHT_LEG);
        if (penalty > 0.0D) {
            movement.addTransientModifier(new AttributeModifier(
                LEG_MOVEMENT_MODIFIER_UUID,
                "Injury leg movement penalty",
                -Math.min(0.9D, penalty),
                AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private static void removeMovementPenalty(LivingEntity entity) {
        AttributeInstance movement = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement != null && movement.getModifier(LEG_MOVEMENT_MODIFIER_UUID) != null) {
            movement.removeModifier(LEG_MOVEMENT_MODIFIER_UUID);
        }
    }

    private static void updateAttackPenalty(LivingEntity entity) {
        AttributeInstance attackDamage = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage == null) {
            return;
        }
        removeAttackPenalty(entity);

        double multiplierReduction = switch (BoneStatusManager.getBoneStatus(entity, Bone.RIGHT_ARM)) {
            case BROKEN -> 0.5D;
            case DISLOCATED -> 0.25D;
            case INJURED -> 0.10D;
            default -> 0.0D;
        };
        if (multiplierReduction > 0.0D) {
            attackDamage.addTransientModifier(new AttributeModifier(
                RIGHT_ARM_ATTACK_MODIFIER_UUID,
                "Injury right arm attack penalty",
                -multiplierReduction,
                AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private static void removeAttackPenalty(LivingEntity entity) {
        AttributeInstance attackDamage = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null
            && attackDamage.getModifier(RIGHT_ARM_ATTACK_MODIFIER_UUID) != null) {
            attackDamage.removeModifier(RIGHT_ARM_ATTACK_MODIFIER_UUID);
        }
    }

    private static double legMovementPenalty(LivingEntity entity, Bone bone) {
        return switch (BoneStatusManager.getBoneStatus(entity, bone)) {
            case SEVERED -> 0.70D;
            case INCAPACITATED -> 0.60D;
            case BROKEN -> 0.45D;
            case DISLOCATED -> 0.25D;
            case INJURED -> 0.10D;
            default -> 0.0D;
        };
    }

    private static double jumpMultiplier(LivingEntity entity) {
        double reduction = 0.0D;
        reduction += jumpReduction(entity, Bone.LEFT_LEG);
        reduction += jumpReduction(entity, Bone.RIGHT_LEG);
        return Math.max(0.0D, 1.0D - reduction);
    }

    private static double jumpReduction(LivingEntity entity, Bone bone) {
        return switch (BoneStatusManager.getBoneStatus(entity, bone)) {
            case SEVERED -> 0.50D;
            case INCAPACITATED -> 0.40D;
            case BROKEN -> 0.25D;
            case DISLOCATED -> 0.10D;
            case INJURED -> 0.05D;
            default -> 0.0D;
        };
    }

    private static void applyJumpInjuryPenalty(LivingEntity entity, Bone bone) {
        float damage = bonePenaltyDamage(entity, bone);
        if (damage <= 0.0F) {
            return;
        }

        BoneStatus status = BoneStatusManager.getBoneStatus(entity, bone);
        if (hurtForPenalty(entity, damage)) {
            playBonePenaltyFeedback(entity, bone, status);
        }
    }

    private static float bonePenaltyDamage(LivingEntity entity, Bone bone) {
        return switch (BoneStatusManager.getBoneStatus(entity, bone)) {
            case BROKEN -> 2.0F;
            case DISLOCATED -> 1.0F;
            case INJURED -> 0.5F;
            default -> 0.0F;
        };
    }

    private static boolean hurtForPenalty(LivingEntity entity, float amount) {
        if (amount <= 0.0F || !entity.isAlive() || APPLYING_PENALTY_DAMAGE.get()) {
            return false;
        }
        APPLYING_PENALTY_DAMAGE.set(true);
        try {
            return entity.hurt(entity.damageSources().generic(), amount);
        } finally {
            APPLYING_PENALTY_DAMAGE.set(false);
        }
    }

    private static void playBonePenaltyFeedback(LivingEntity entity, Bone bone, BoneStatus status) {
        if (!InjuryConfig.enableInjuryVisualEffects) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 bonePosition = getBonePosition(entity, bone);
        switch (status) {
            case INJURED -> serverLevel.sendParticles(
                ModParticles.BLOOD.get(),
                bonePosition.x, bonePosition.y, bonePosition.z,
                6, 0.08D, 0.12D, 0.08D, 0.02D);
            case DISLOCATED -> serverLevel.playSound(
                null, bonePosition.x, bonePosition.y, bonePosition.z,
                SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0F, 1.0F);
            case BROKEN -> {
                serverLevel.sendParticles(
                    ParticleTypes.CRIT,
                    bonePosition.x, bonePosition.y, bonePosition.z,
                    8, 0.12D, 0.12D, 0.12D, 0.04D);
                serverLevel.playSound(
                    null, bonePosition.x, bonePosition.y, bonePosition.z,
                    SoundEvents.GENERIC_BIG_FALL, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            default -> {
                // Healthy, incapacitated, and severed bones do not inflict this damage.
            }
        }

        if (entity instanceof ServerPlayer player) {
            ModNetworking.sendToPlayer(new InjuryImpactPacket(status), player);
        }
    }

    private static Vec3 getBonePosition(LivingEntity entity, Bone bone) {
        double width = entity.getBbWidth() * 0.45D;
        double height = entity.getBbHeight();
        double yaw = Math.toRadians(entity.getYRot());
        Vec3 side = new Vec3(Math.cos(yaw), 0.0D, Math.sin(yaw));
        double sideOffset = switch (bone) {
            case RIGHT_ARM, RIGHT_LEG -> width;
            case LEFT_ARM, LEFT_LEG -> -width;
            default -> 0.0D;
        };
        double verticalOffset = switch (bone) {
            case HEAD -> height * 0.88D;
            case BODY -> height * 0.55D;
            case RIGHT_ARM, LEFT_ARM -> height * 0.62D;
            case RIGHT_LEG, LEFT_LEG -> height * 0.28D;
        };
        return entity.position()
            .add(side.scale(sideOffset))
            .add(0.0D, verticalOffset, 0.0D);
    }

    private static boolean bothLegsSevered(LivingEntity entity) {
        return BoneStatusManager.getBoneStatus(entity, Bone.LEFT_LEG) == BoneStatus.SEVERED
            && BoneStatusManager.getBoneStatus(entity, Bone.RIGHT_LEG) == BoneStatus.SEVERED;
    }

    private static boolean isLegSevered(LivingEntity entity, Bone bone) {
        return BoneStatusManager.getBoneStatus(entity, bone) == BoneStatus.SEVERED;
    }

    private static void dropHand(LivingEntity entity, InteractionHand hand) {
        ItemStack stack = entity.getItemInHand(hand);
        if (stack.isEmpty()) {
            return;
        }
        drop(entity, stack);
        entity.setItemInHand(hand, ItemStack.EMPTY);
    }

    private static void dropEquipment(LivingEntity entity, EquipmentSlot slot) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (stack.isEmpty()) {
            return;
        }
        drop(entity, stack);
        entity.setItemSlot(slot, ItemStack.EMPTY);
    }

    private static void drop(LivingEntity entity, ItemStack stack) {
        if (entity instanceof Player player) {
            player.drop(stack.copy(), true);
        } else {
            entity.spawnAtLocation(stack.copy());
        }
    }
}
