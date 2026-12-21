package com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts;

import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtForm;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtTechnique;
import com.lerdorf.kimetsunoyaibamultiplayer.api.KnYAPI;
import com.lerdorf.kimetsunoyaibamultiplayer.demonranking.DemonRankingSavedData;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.ModEffects;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.FleshVineEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.KNYGravity;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BiokinesesAuraSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.particles.ModParticles;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.SoundHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.util.EntityTagHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Iterator;

/**
 * Tamayo's Blood Demon Art.
 *
 * Most techniques hinder, confuse, and expose a target instead of simply
 * injuring it; the Muzan curse is the deliberate lethal exception.
 */
public final class BloodBewitchment {
    public static final String ART_ID = "blood_bewitchment";

    public static final int FORM_VISUAL_DREAM = 4050;
    public static final int FORM_MAGICAL_AROMA = 4051;
    public static final int FORM_ALTERED_NATURE = 4052;
    public static final int FORM_FLESH_SEEDS = 4053;

    private static final int AURA_GROW_TICKS = 20;
    private static final int AURA_HOLD_TICKS = 120;
    private static final int AURA_LIFETIME_TICKS = AURA_GROW_TICKS + AURA_HOLD_TICKS;
    private static final double AURA_MAX_RADIUS = 15.0D;
    private static final int AURA_EFFECT_DURATION = 100;
    private static final int CURSE_DURATION_TICKS = 60;
    private static final int[] CURSE_VINE_TICKS = {20, 25, 30, 35, 40, 45, 50};

    private static final Map<UUID, AromaAura> ACTIVE_AROMAS = new HashMap<>();
    private static final Map<UUID, MuzanCurse> ACTIVE_CURSES = new HashMap<>();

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
        target.getPersistentData().putLong(
            "BloodBewitchmentTruthSerumUntil",
            level.getGameTime() + 240L
        );
        spawnAroma(serverLevel, target, ParticleTypes.ENCHANT);
        startAromaAura(caster, target, serverLevel);
    }

    private static void startAromaAura(LivingEntity caster, LivingEntity target, ServerLevel level) {
        ACTIVE_AROMAS.put(UUID.randomUUID(), new AromaAura(
            caster.getUUID(), target.getUUID(), target.position(), level, level.getGameTime()));
        level.sendParticles(ParticleTypes.CLOUD, target.getX(), target.getY(0.15D), target.getZ(),
            18, 0.7D, 0.12D, 0.7D, 0.03D);
    }

    /**
     * Called once per server tick by the common event handler.
     */
    public static void tickServer(MinecraftServer server) {
        tickAuras(server);
        tickCurses(server);
    }

    public static void clearServerState() {
        ACTIVE_AROMAS.clear();
        for (MuzanCurse curse : ACTIVE_CURSES.values()) {
            discardCurseVines(curse);
        }
        ACTIVE_CURSES.clear();
    }

    private static void tickAuras(MinecraftServer server) {
        Iterator<Map.Entry<UUID, AromaAura>> iterator = ACTIVE_AROMAS.entrySet().iterator();
        while (iterator.hasNext()) {
            AromaAura aura = iterator.next().getValue();
            ServerLevel level = aura.level;
            long elapsed = level.getGameTime() - aura.startTick;
            if (elapsed >= AURA_LIFETIME_TICKS) {
                iterator.remove();
                continue;
            }

            LivingEntity target = findLivingEntity(server, aura.targetId);
            LivingEntity caster = findLivingEntity(server, aura.casterId);
            Vec3 center = target == null ? aura.origin : target.position();
            double radius = Math.min(AURA_MAX_RADIUS,
                AURA_MAX_RADIUS * Math.min(1.0D, Math.max(0.0D, elapsed / (double) AURA_GROW_TICKS)));

            if (radius > 0.25D && elapsed % 2L == 0L) {
                spawnAuraParticles(level, center, radius);
            }

            if (radius <= 0.25D) {
                continue;
            }

            AABB bounds = new AABB(center, center).inflate(radius, radius + 2.0D, radius);
            for (LivingEntity affected : level.getEntitiesOfClass(LivingEntity.class, bounds,
                entity -> entity.isAlive() && !entity.isSpectator()
                    && entity.position().distanceToSqr(center) <= radius * radius
                    && isHostileInAroma(entity, caster, target))) {
                applyAromaEffects(affected);
                scheduleDialogue(aura, affected, level.getGameTime());
            }
        }
    }

    private static void spawnAuraParticles(ServerLevel level, Vec3 center, double radius) {
        int samples = Math.max(4, (int) Math.ceil(radius * 1.5D));
        for (int i = 0; i < samples; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(level.random.nextDouble()) * radius;
            double x = center.x + Math.cos(angle) * distance;
            double z = center.z + Math.sin(angle) * distance;
            int groundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.minecraft.util.Mth.floor(x), net.minecraft.util.Mth.floor(z));
            level.sendParticles(ModParticles.MIST_PARTICLE.get(), x, groundY + 0.08D, z,
                1, 0.18D, 0.04D, 0.18D, 0.01D);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, x, groundY + 0.35D, z,
                    1, 0.16D, 0.08D, 0.16D, 0.01D);
            }
        }
    }

    private static boolean isHostileInAroma(LivingEntity entity, LivingEntity caster,
                                             LivingEntity selectedTarget) {
        if (entity == caster || entity.isSpectator()) {
            return false;
        }
        if (entity == selectedTarget) {
            return true;
        }
        if (entity instanceof Player) {
            return Damager.isDemon(entity);
        }
        if (entity instanceof Monster) {
            return true;
        }
        return entity instanceof Mob mob && (Damager.isDemon(entity) || mob.getTarget() != null);
    }

    private static void applyAromaEffects(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.GLOWING,
            AURA_EFFECT_DURATION, 0, false, true, true));
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
            AURA_EFFECT_DURATION, 4, false, true, true));
        entity.addEffect(new MobEffectInstance(ModEffects.LIGHTNESS.get(),
            AURA_EFFECT_DURATION, 0, false, true, true));
        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
            AURA_EFFECT_DURATION, 19, false, true, true));
    }

    private static void scheduleDialogue(AromaAura aura, LivingEntity entity, long gameTime) {
        long next = aura.nextDialogueTick.computeIfAbsent(entity.getUUID(),
            ignored -> gameTime + 20L + aura.level.random.nextInt(21));
        if (gameTime < next) {
            return;
        }
        String dialogue = chooseDialogue(entity);
        broadcastDialogue(aura.level, entity, dialogue);
        handlePotentialMuzanCurse(entity, dialogue);
        aura.nextDialogueTick.put(entity.getUUID(), gameTime + 20L + aura.level.random.nextInt(21));
    }

    private static String chooseDialogue(LivingEntity entity) {
        List<String> lines = new ArrayList<>();
        String name = entity.getName().getString();
        lines.add("My name is " + name + ".");
        lines.add("My health is " + Math.ceil(entity.getHealth()) + "/"
            + Math.ceil(entity.getMaxHealth()) + ".");
        if (Damager.isDemon(entity)) {
            lines.add(isGoodDemon(entity)
                ? "I have turned against Muzan and will protect good people."
                : "I serve Muzan Kibutsuji.");
            lines.add(isGoodDemon(entity)
                ? "I mean no harm to humans."
                : "I intend to hunt anyone who stands in my way.");
        } else {
            lines.add("I am not one of Muzan's demons.");
        }
        if (entity instanceof Mob mob) {
            LivingEntity currentTarget = mob.getTarget();
            lines.add(currentTarget == null
                ? "I am targeting no one."
                : "My current target is " + currentTarget.getName().getString() + ".");
        }
        return lines.get(entity.level().random.nextInt(lines.size()));
    }

    private static void broadcastDialogue(ServerLevel level, LivingEntity speaker, String message) {
        Component formatted = Component.literal("<" + speaker.getName().getString() + "> " + message);
        double radiusSquared = 50.0D * 50.0D;
        for (ServerPlayer player : level.players()) {
            if (player.position().distanceToSqr(speaker.position()) <= radiusSquared) {
                player.sendSystemMessage(formatted);
            }
        }
    }

    /**
     * Applies the short Muzan curse when an eligible demon player speaks the
     * trigger words while affected by Magical Aroma of Daylight.
     */
    public static void handlePotentialMuzanCurse(LivingEntity speaker, String message) {
        if (speaker == null || message == null || !isInsideAroma(speaker)
            || !isEligibleForMuzanCurse(speaker)) {
            return;
        }
        String lower = message.toLowerCase(Locale.ROOT);
        if (!lower.contains("muzan") && !lower.contains("kibutsuji")) {
            return;
        }
        applyMuzanCurse(speaker);
    }

    private static boolean isInsideAroma(LivingEntity entity) {
        for (AromaAura aura : ACTIVE_AROMAS.values()) {
            if (aura.level != entity.level()) {
                continue;
            }
            long elapsed = aura.level.getGameTime() - aura.startTick;
            if (elapsed < 0L || elapsed >= AURA_LIFETIME_TICKS) {
                continue;
            }
            LivingEntity target = aura.level.getEntity(aura.targetId) instanceof LivingEntity living
                ? living : null;
            Vec3 center = target == null ? aura.origin : target.position();
            double radius = Math.min(AURA_MAX_RADIUS,
                AURA_MAX_RADIUS * Math.min(1.0D, Math.max(0.0D, elapsed / (double) AURA_GROW_TICKS)));
            if (radius > 0.25D && entity.position().distanceToSqr(center) <= radius * radius) {
                return true;
            }
        }
        return false;
    }

    public static boolean isGoodDemon(LivingEntity entity) {
        return entity != null
            && (entity.getPersistentData().getBoolean("good_demon")
                || entity.getPersistentData().getBoolean("kisatsutai"));
    }

    private static boolean isEligibleForMuzanCurse(LivingEntity entity) {
        if (!Damager.isDemon(entity) || isGoodDemon(entity)) {
            return false;
        }
        if (entity instanceof ServerPlayer player) {
            return DemonRankingSavedData.get(player.serverLevel()).getRankOf(player.getUUID()) == null;
        }
        return !EntityTagHelper.isTwelveKizuki(entity);
    }

    private static void applyMuzanCurse(LivingEntity target) {
        if (ACTIVE_CURSES.containsKey(target.getUUID())) {
            return;
        }
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        MuzanCurse curse = new MuzanCurse(target.getUUID(), level, level.getGameTime());
        ACTIVE_CURSES.put(target.getUUID(), curse);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
            CURSE_DURATION_TICKS, 9, false, false, false));
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS,
            CURSE_DURATION_TICKS, 0, false, false, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
            CURSE_DURATION_TICKS, 19, false, false, false));
        Vec3 origin = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        Biokineses.playBiokinesesSound(level, origin, "entity.elder_guardian.curse", 1.0F, 0.75F);
        Biokineses.playBiokinesesSound(level, origin, "entity.ravager.roar", 1.0F, 1.0F);
    }

    private static void tickCurses(MinecraftServer server) {
        Iterator<Map.Entry<UUID, MuzanCurse>> iterator = ACTIVE_CURSES.entrySet().iterator();
        while (iterator.hasNext()) {
            MuzanCurse curse = iterator.next().getValue();
            LivingEntity target = findLivingEntity(server, curse.targetId);
            if (target == null || target.level() != curse.level || !target.isAlive()) {
                discardCurseVines(curse);
                iterator.remove();
                continue;
            }

            long elapsed = curse.level.getGameTime() - curse.startTick;
            for (int index = 0; index < CURSE_VINE_TICKS.length; index++) {
                if (!curse.spawnedVines.contains(index) && elapsed >= CURSE_VINE_TICKS[index]) {
                    spawnCurseVine(curse, target);
                    curse.spawnedVines.add(index);
                    if (!target.isAlive()) {
                        break;
                    }
                }
            }

            if (elapsed >= CURSE_DURATION_TICKS - 1 && !curse.finalPhase) {
                curse.finalPhase = true;
                target.die(target.damageSources().genericKill());
                if (target.isAlive()) {
                    target.kill();
                }
                discardCurseVines(curse);
            }
            if (elapsed >= CURSE_DURATION_TICKS) {
                discardCurseVines(curse);
                iterator.remove();
            }
        }
    }

    private static void spawnCurseVine(MuzanCurse curse, LivingEntity target) {
        FleshVineEntity vine = ModEntities.FLESH_VINE.get().create(curse.level);
        if (vine == null) {
            return;
        }
        double x = (curse.level.random.nextDouble() - 0.5D) * target.getBbWidth();
        double y = curse.level.random.nextDouble() * target.getBbHeight();
        double z = (curse.level.random.nextDouble() - 0.5D) * target.getBbWidth();
        Vec3 start = target.position().add(x, y, z);
        Vec3 direction = new Vec3(
            curse.level.random.nextDouble() * 2.0D - 1.0D,
            curse.level.random.nextDouble() * 1.2D - 0.25D,
            curse.level.random.nextDouble() * 2.0D - 1.0D);
        if (direction.lengthSqr() < 1.0E-6D) {
            direction = new Vec3(0.0D, 1.0D, 0.0D);
        } else {
            direction = direction.normalize();
        }
        double length = 1.0D + curse.level.random.nextDouble() * 3.0D;
        Vec3 end = start.add(direction.scale(length));
        vine.initializeCharge(start, end, target,
            curse.level.random.nextInt(), 0.32D, 28);
        vine.setMouthCount(1);
        curse.level.addFreshEntity(vine);
        curse.vines.add(vine.getUUID());

        target.invulnerableTime = 0;
        target.hurt(curse.level.damageSources().magic(), 3.0F);
        curse.level.sendParticles(ModParticles.BLOOD.get(), start.x, start.y, start.z,
            12, 0.18D, 0.18D, 0.18D, 0.04D);
        Biokineses.playBiokinesesSound(curse.level, start, "block.hanging_roots.break", 0.8F, 0.8F);
        Biokineses.playBiokinesesSound(curse.level, end, "entity.evoker_fangs.attack", 0.8F, 1.1F);
    }

    private static void discardCurseVines(MuzanCurse curse) {
        for (UUID vineId : curse.vines) {
            if (curse.level.getEntity(vineId) instanceof FleshVineEntity vine) {
                vine.discard();
            }
        }
        curse.vines.clear();
    }

    public static void onCurseTargetDeath(LivingEntity entity) {
        if (entity == null) {
            return;
        }
        MuzanCurse curse = ACTIVE_CURSES.get(entity.getUUID());
        if (curse != null) {
            discardCurseVines(curse);
        }
    }

    private static LivingEntity findLivingEntity(MinecraftServer server, UUID id) {
        if (server == null || id == null) {
            return null;
        }
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntity(id) instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    private static final class AromaAura {
        private final UUID casterId;
        private final UUID targetId;
        private final Vec3 origin;
        private final ServerLevel level;
        private final long startTick;
        private final Map<UUID, Long> nextDialogueTick = new HashMap<>();

        private AromaAura(UUID casterId, UUID targetId, Vec3 origin, ServerLevel level, long startTick) {
            this.casterId = casterId;
            this.targetId = targetId;
            this.origin = origin;
            this.level = level;
            this.startTick = startTick;
        }
    }

    private static final class MuzanCurse {
        private final UUID targetId;
        private final ServerLevel level;
        private final long startTick;
        private final Set<Integer> spawnedVines = new HashSet<>();
        private final List<UUID> vines = new ArrayList<>();
        private boolean finalPhase;

        private MuzanCurse(UUID targetId, ServerLevel level, long startTick) {
            this.targetId = targetId;
            this.level = level;
            this.startTick = startTick;
        }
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
