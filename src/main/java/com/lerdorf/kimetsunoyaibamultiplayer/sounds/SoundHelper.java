package com.lerdorf.kimetsunoyaibamultiplayer.sounds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/** Server-side sound playback with an explicit listener radius. */
public final class SoundHelper {
    private SoundHelper() {
    }

    public static void playAt(ServerLevel level, Vec3 position, SoundEvent sound,
                              SoundSource source, double radius, float volume, float pitch) {
        var holder = ForgeRegistries.SOUND_EVENTS.getHolder(sound).orElse(null);
        if (holder == null) {
            return;
        }
        double radiusSquared = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player.position().distanceToSqr(position) <= radiusSquared) {
                player.connection.send(new ClientboundSoundPacket(holder, source,
                    position.x, position.y, position.z, volume, pitch, level.random.nextLong()));
            }
        }
    }

    public static void playAt(ServerLevel level, Entity entity, SoundEvent sound,
                              SoundSource source, double radius) {
        playAt(level, entity.position(), sound, source, radius, 1.0F, 1.0F);
    }
}
