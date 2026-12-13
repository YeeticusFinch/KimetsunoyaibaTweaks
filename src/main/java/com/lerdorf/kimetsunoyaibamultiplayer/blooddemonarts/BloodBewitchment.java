package com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts;

import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtForm;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtTechnique;
import com.lerdorf.kimetsunoyaibamultiplayer.api.KnYAPI;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.KNYGravity;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BiokinesesAuraSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.SoundHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

/**
 * Tamayo's Blood Demon Art.
 *
 * The art is deliberately effect-based rather than damage-based: Tamayo's
 * techniques hinder, confuse, and expose a target instead of simply injuring it.
 */
public final class BloodBewitchment {
    public static final String ART_ID = "blood_bewitchment";

    public static final int FORM_VISUAL_DREAM = 4050;
    public static final int FORM_MAGICAL_AROMA = 4051;
    public static final int FORM_ALTERED_NATURE = 4052;
    public static final int FORM_FLESH_SEEDS = 4053;

    private BloodBewitchment() {
    }

    public static void register() {
        if (!BloodDemonArtRegistry.isRegistered(ART_ID)) {
            KnYAPI.registerBloodDemonArt(ART_ID, "Blood Demon Art: Blood Bewitchment", createTechnique());
        }
    }

    public static BloodDemonArtTechnique createTechnique() {
        return new BloodDemonArtTechnique(
            "Blood Demon Art: Blood Bewitchment",
            List.of(
                new BloodDemonArtForm(
                    FORM_VISUAL_DREAM,
                    "Scent of Illusory Blood, Visual Dream",
                    "Beautiful flower-like hallucinations hinder the target's vision.",
                    8,
                    BloodBewitchment::visualDream
                ),
                new BloodDemonArtForm(
                    FORM_MAGICAL_AROMA,
                    "Magical Aroma of Daylight",
                    "A truth-serum-like aroma clouds the target's thoughts and weakens them.",
                    10,
                    BloodBewitchment::magicalAroma
                ),
                new BloodDemonArtForm(
                    FORM_ALTERED_NATURE,
                    "Smell of Illusory Blood - Altered Nature",
                    "An inhibiting hallucination leaves the target confused and clumsy.",
                    8,
                    BloodBewitchment::alteredNature
                ),
                new BloodDemonArtForm(
                    FORM_FLESH_SEEDS,
                    "Flesh Seeds",
                    "Create a dark aura of rising flesh seeds that ensnare nearby enemies.",
                    12,
                    BloodBewitchment::fleshSeeds
                )
            ),
            0xD46A9A
        );
    }

    private static void visualDream(LivingEntity caster, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity target = resolveCrosshairTarget(caster, serverLevel, 40.0D);
        if (target == null) {
            return;
        }

        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, false, true, true));
        spawnFlowerIllusion(serverLevel, target);
        playVisualDreamSounds(serverLevel, target);
        com.lerdorf.kimetsunoyaibamultiplayer.entities.VisualDreamRibbonEntity visual =
            com.lerdorf.kimetsunoyaibamultiplayer.entities.VisualDreamRibbonEntity.create(
                serverLevel, caster, target,
                com.lerdorf.kimetsunoyaibamultiplayer.entities.VisualDreamRibbonEntity.DEFAULT_LIFETIME);
        if (visual != null) {
            serverLevel.addFreshEntity(visual);
        }
    }

    private static void playVisualDreamSounds(ServerLevel level, LivingEntity target) {
        Vec3 origin = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
        SoundHelper.playAt(level, origin, SoundEvents.ILLUSIONER_CAST_SPELL,
            SoundSource.HOSTILE, 40.0D, 0.72F, 0.68F);
        SoundHelper.playAt(level, origin, SoundEvents.ENCHANTMENT_TABLE_USE,
            SoundSource.HOSTILE, 40.0D, 0.48F, 1.55F);
    }

    private static void magicalAroma(LivingEntity caster, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity target = resolveTarget(caster, level);
        if (target == null) {
            return;
        }

        target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 240, 1, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 240, 1, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240, 0, false, true, true));
        target.getPersistentData().putLong(
            "BloodBewitchmentTruthSerumUntil",
            level.getGameTime() + 240L
        );
        spawnAroma(serverLevel, target, ParticleTypes.ENCHANT);
    }

    private static void alteredNature(LivingEntity caster, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity target = resolveTarget(caster, level);
        if (target == null) {
            return;
        }

        target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 260, 1, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 1, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 260, 0, false, true, true));
        spawnAroma(serverLevel, target, ParticleTypes.NOTE);
    }

    private static void fleshSeeds(LivingEntity caster, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 targetPoint =
            com.lerdorf.kimetsunoyaibamultiplayer.entities.FleshSeedEntity.spawnSeeds(caster);
        if (targetPoint == null) {
            return;
        }

        ModNetworking.sendToNearby(new BiokinesesAuraSyncPacket(
                UUID.randomUUID(), true, true, BiokinesesAuraTexture.DARK, targetPoint, -1,
                KNYGravity.getGravityDirection(caster), 0.9F, 15.0F, 10.0D, 2.0D,
                0.0F, 0.0F,
                com.lerdorf.kimetsunoyaibamultiplayer.entities.FleshSeedEntity.LIFETIME_TICKS),
            serverLevel, targetPoint.x, targetPoint.y, targetPoint.z, 128.0D);
    }

    private static LivingEntity resolveTarget(LivingEntity caster, Level level) {
        if (caster instanceof Mob mob) {
            LivingEntity target = mob.getTarget();
            if (target != null && target.isAlive() && target != caster) {
                return target;
            }
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return null;
        }

        Vec3 start = caster.getEyePosition();
        Vec3 end = start.add(caster.getViewVector(1.0F).scale(24.0D));
        HitResult blockHit = serverLevel.clip(new ClipContext(
            start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster
        ));
        double maxDistance = blockHit.getType() == HitResult.Type.BLOCK
            ? start.distanceToSqr(blockHit.getLocation()) : Double.MAX_VALUE;

        LivingEntity closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : serverLevel.getEntitiesOfClass(
            LivingEntity.class,
            new AABB(start, end).inflate(1.0D),
            entity -> entity != caster && entity.isAlive()
        )) {
            java.util.Optional<Vec3> hit = candidate.getBoundingBox().inflate(0.3D).clip(start, end);
            if (hit.isPresent()) {
                double distance = start.distanceToSqr(hit.get());
                if (distance < closestDistance && distance <= maxDistance) {
                    closestDistance = distance;
                    closest = candidate;
                }
            }
        }
        return closest;
    }

    private static LivingEntity resolveCrosshairTarget(LivingEntity caster, ServerLevel level,
                                                       double range) {
        Vec3 start = caster.getEyePosition();
        Vec3 end = start.add(caster.getViewVector(1.0F).normalize().scale(range));
        HitResult blockHit = level.clip(new ClipContext(
            start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster
        ));
        double blockDistance = blockHit.getType() == HitResult.Type.BLOCK
            ? start.distanceToSqr(blockHit.getLocation()) : range * range;

        LivingEntity closest = null;
        double closestDistance = blockDistance;
        for (LivingEntity candidate : level.getEntitiesOfClass(
            LivingEntity.class,
            new AABB(start, end).inflate(1.0D),
            entity -> entity != caster && entity.isAlive() && !entity.isSpectator()
        )) {
            java.util.Optional<Vec3> hit = candidate.getBoundingBox().inflate(0.2D).clip(start, end);
            if (hit.isPresent()) {
                double distance = start.distanceToSqr(hit.get());
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closest = candidate;
                }
            }
        }
        return closest;
    }

    private static void spawnFlowerIllusion(ServerLevel level, LivingEntity target) {
        for (int i = 0; i < 36; i++) {
            double angle = (Math.PI * 2.0D * i) / 18.0D;
            double radius = 0.65D + (i % 3) * 0.18D;
            double x = target.getX() + Math.cos(angle) * radius;
            double y = target.getY(0.45D) + ((i % 5) * 0.18D);
            double z = target.getZ() + Math.sin(angle) * radius;
            level.sendParticles(ParticleTypes.ENCHANT, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            if (i % 3 == 0) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 1,
                    0.02D, 0.02D, 0.02D, 0.0D);
            }
        }
    }

    private static void spawnAroma(ServerLevel level, LivingEntity target,
                                   net.minecraft.core.particles.SimpleParticleType particle) {
        level.sendParticles(particle, target.getX(), target.getY(0.55D), target.getZ(),
            24, 0.6D, 0.7D, 0.6D, 0.04D);
    }
}
