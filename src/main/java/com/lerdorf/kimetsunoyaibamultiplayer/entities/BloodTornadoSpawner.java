package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.Biokineses;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Spawns the server-side Blood Tornado entity. */
public final class BloodTornadoSpawner {
    private BloodTornadoSpawner() {
    }

    public static BloodTornadoEntity spawn(ServerLevel level, Vec3 position, Vec3 direction,
                                           LivingEntity owner, int lifetime) {
        return spawn(level, position, direction, owner, lifetime, false);
    }

    public static BloodTornadoEntity spawnNoGravity(ServerLevel level, Vec3 position, Vec3 direction,
                                                    LivingEntity owner, int lifetime) {
        return spawn(level, position, direction, owner, lifetime, true);
    }

    public static BloodTornadoEntity spawnExplosive(ServerLevel level, Vec3 position,
                                                     Vec3 direction, LivingEntity owner,
                                                     int lifetime) {
        BloodTornadoEntity tornado = ModEntities.BLOOD_TORNADO.get().create(level);
        if (tornado == null) {
            return null;
        }
        tornado.initializeExplosive(position, direction, owner, lifetime);
        level.addFreshEntity(tornado);
        com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
            .inheritFixedGravity(tornado, owner);
        if (owner != null) {
            Biokineses.playBiokinesesSound(level, owner.position(),
                "entity.warden.sonic_boom", 1.0F, 0.7F);
            Biokineses.playBiokinesesSound(level, owner.position(),
                "item.trident.riptide_3", 1.0F, 0.6F);
        }
        return tornado;
    }

    private static BloodTornadoEntity spawn(ServerLevel level, Vec3 position, Vec3 direction,
                                            LivingEntity owner, int lifetime, boolean noGravity) {
        BloodTornadoEntity tornado = ModEntities.BLOOD_TORNADO.get().create(level);
        if (tornado == null) {
            return null;
        }
        if (noGravity) {
            tornado.initializeNoGravity(position, direction, owner, lifetime);
        } else {
            tornado.initialize(position, direction, owner, lifetime);
        }
        level.addFreshEntity(tornado);
        com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
            .inheritFixedGravity(tornado, owner);
        if (owner != null) {
            Biokineses.playBiokinesesSound(level, owner.position(),
                "entity.warden.sonic_boom", 1.0F, 0.75F);
            Biokineses.playBiokinesesSound(level, owner.position(),
                "item.trident.riptide_3", 1.0F, 0.65F);
        }
        return tornado;
    }
}
