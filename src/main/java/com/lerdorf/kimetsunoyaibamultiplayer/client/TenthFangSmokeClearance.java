package com.lerdorf.kimetsunoyaibamultiplayer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Client-side counter-effect for Tenth Fang. Particle packets cannot be retracted
 * from the server, so smoke-like particles are rejected and already spawned
 * particles are culled while a whirling user is nearby.
 */
public final class TenthFangSmokeClearance {
    private static final long STALE_MILLIS = 5000L;
    private static final double CLEAR_RADIUS = 6.0D;
    private static final Map<UUID, Long> ACTIVE_USERS = new HashMap<>();

    private TenthFangSmokeClearance() {
    }

    public static void setActive(UUID entityId, boolean active) {
        if (entityId == null) {
            return;
        }
        synchronized (ACTIVE_USERS) {
            if (active) {
                ACTIVE_USERS.put(entityId, System.currentTimeMillis());
            } else {
                ACTIVE_USERS.remove(entityId);
            }
        }
    }

    public static boolean shouldSuppress(ParticleOptions particle, double x, double y, double z) {
        return isSmokeLike(particle) && isInsideActiveClearanceZone(x, y, z);
    }

    public static void clearExistingSmokeParticles(Object particleEngine) {
        if (!hasActiveUsers()) {
            return;
        }

        try {
            for (Field field : particleEngine.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                Object value = field.get(particleEngine);
                if (!(value instanceof Map<?, ?> particleMap)) {
                    continue;
                }
                for (Object queue : particleMap.values()) {
                    if (queue instanceof Collection<?> particles) {
                        particles.removeIf(particle -> particle instanceof Particle smoke
                            && isSmokeLike(smoke)
                            && isInsideActiveClearanceZone(
                                coordinate(smoke, "getX", "x"),
                                coordinate(smoke, "getY", "y"),
                                coordinate(smoke, "getZ", "z")));
                    }
                }
            }
        } catch (Exception ignored) {
            // Particle cleanup is best effort and must never affect rendering.
        }
    }

    private static boolean isSmokeLike(ParticleOptions particle) {
        if (particle == null) {
            return false;
        }
        if (particle.getType() == ParticleTypes.SMOKE
                || particle.getType() == ParticleTypes.LARGE_SMOKE
                || particle.getType() == ParticleTypes.CAMPFIRE_COSY_SMOKE
                || particle.getType() == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE) {
            return true;
        }

        ResourceLocation id = ForgeRegistries.PARTICLE_TYPES.getKey(particle.getType());
        if (id != null) {
            String path = id.getPath().toLowerCase(Locale.ROOT);
            if (path.contains("smoke") || path.contains("mist") || path.contains("ink")) {
                return true;
            }
        }

        // SwampDemonArt's ink cloud uses a large dark DustParticleOptions.
        return particle instanceof DustParticleOptions dust && dust.getScale() >= 4.0F;
    }

    private static boolean isSmokeLike(Particle particle) {
        String name = particle.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        if (name.contains("smoke")
            || name.contains("mist")
            || name.contains("ink")
            || name.contains("campfire")) {
            return true;
        }
        if (!name.contains("dustparticle")) {
            return false;
        }

        // Existing swamp ink is a large dark dust particle; mist clouds are
        // cyan dust particles. Read the rendered particle values rather than
        // removing every unrelated dust effect in the clearance radius.
        try {
            float red = particleFloat(particle, "rCol");
            float green = particleFloat(particle, "gCol");
            float blue = particleFloat(particle, "bCol");
            float size = particleFloat(particle, "quadSize");
            boolean darkInk = red < 0.35F && green < 0.45F && blue < 0.45F && size > 1.0F;
            boolean cyanMist = red > 0.35F && green > 0.5F && blue > 0.5F;
            return darkInk || cyanMist;
        } catch (Exception ignored) {
            // If mappings change, clearing a dust particle is safer than
            // leaving an obscuring cloud in the counter's hit area.
            return true;
        }
    }

    private static boolean isInsideActiveClearanceZone(double x, double y, double z) {
        if (Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)) {
            return false;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return false;
        }

        long now = System.currentTimeMillis();
        synchronized (ACTIVE_USERS) {
            ACTIVE_USERS.entrySet().removeIf(entry -> now - entry.getValue() > STALE_MILLIS);
            for (UUID entityId : ACTIVE_USERS.keySet()) {
                Entity entity = findEntity(level, entityId);
                if (entity != null && entity.distanceToSqr(x, y, z) <= CLEAR_RADIUS * CLEAR_RADIUS) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasActiveUsers() {
        synchronized (ACTIVE_USERS) {
            long now = System.currentTimeMillis();
            ACTIVE_USERS.entrySet().removeIf(entry -> now - entry.getValue() > STALE_MILLIS);
            return !ACTIVE_USERS.isEmpty();
        }
    }

    private static Entity findEntity(ClientLevel level, UUID entityId) {
        for (Entity entity : level.entitiesForRendering()) {
            if (entityId.equals(entity.getUUID())) {
                return entity;
            }
        }
        return null;
    }

    private static double coordinate(Particle particle, String methodName, String fieldName) {
        try {
            Method method = particle.getClass().getMethod(methodName);
            return ((Number) method.invoke(particle)).doubleValue();
        } catch (Exception ignored) {
            try {
                Field field = Particle.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.getDouble(particle);
            } catch (Exception ignoredField) {
                return Double.NaN;
            }
        }
    }

    private static float particleFloat(Particle particle, String fieldName) throws ReflectiveOperationException {
        Field field = Particle.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.getFloat(particle);
    }
}
