package com.lerdorf.kimetsunoyaibamultiplayer.client;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Quaternionf;

/**
 * Keyframe definitions for first-person sword swing animations
 */
public class FirstPersonSwordKeyframes {

    /**
     * Represents a single keyframe in a first-person animation
     * @param progress Animation progress (0.0 to 1.0)
     * @param translation Offset translation (x, y, z) in block units
     * @param rotation Rotation (pitch, yaw, roll) in degrees
     */
	public record FPKeyframe(
		    float progress,
		    Vec3 translation,
		    Quaternionf rotation
		) {}


    // Animation keyframe registry
    public static final Map<String, List<FPKeyframe>> ANIMATION_KEYFRAMES = new HashMap<>();

    static {

        // sword_none - exported from Blender
        ANIMATION_KEYFRAMES.put("sword_none", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.10f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.20f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.30f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.40f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.50f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.60f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.70f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.80f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.90f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f))
        ));

        // guard - exported from Blender
        ANIMATION_KEYFRAMES.put("guard", List.of(
                    new FPKeyframe(0.00f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.10f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.20f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.30f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.40f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.50f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.60f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.70f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.80f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.90f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(1.00f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f))
        ));

        // guard_0 - exported from Blender
        ANIMATION_KEYFRAMES.put("guard_0", List.of(
                    new FPKeyframe(0.00f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.10f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.20f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.30f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.40f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.50f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.60f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.70f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.80f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.90f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(1.00f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f))
        ));

        // guard_1 - exported from Blender
        ANIMATION_KEYFRAMES.put("guard_1", List.of(
                    new FPKeyframe(0.00f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.10f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.20f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.30f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.40f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.50f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.60f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.70f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.80f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(0.90f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f)),
                    new FPKeyframe(1.00f, new Vec3(-0.22146, 0.00000, -0.09659), new Quaternionf(0.012328f, -0.276530f, 0.300701f, 0.912665f))
        ));

        // guard_2 - exported from Blender
        ANIMATION_KEYFRAMES.put("guard_2", List.of(
                    new FPKeyframe(0.00f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.10f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.20f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.30f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.40f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.50f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.60f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.70f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.80f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(0.90f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f)),
                    new FPKeyframe(1.00f, new Vec3(-0.14887, 0.00000, -0.09659), new Quaternionf(-0.025183f, -0.132754f, 0.367028f, 0.920344f))
        ));

        // guard_3 - exported from Blender
        ANIMATION_KEYFRAMES.put("guard_3", List.of(
                    new FPKeyframe(0.00f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.10f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.20f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.30f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.40f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.50f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.60f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.70f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.80f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(0.90f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f)),
                    new FPKeyframe(1.00f, new Vec3(-0.14887, 0.15204, -0.09659), new Quaternionf(0.023513f, -0.133060f, 0.669449f, 0.730466f))
        ));

        // guard_4 - exported from Blender
        ANIMATION_KEYFRAMES.put("guard_4", List.of(
                    new FPKeyframe(0.00f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.10f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.20f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.30f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.40f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.50f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.60f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.70f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.80f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(0.90f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f)),
                    new FPKeyframe(1.00f, new Vec3(-0.61484, 0.49914, -0.20870), new Quaternionf(0.147657f, 0.176479f, -0.940190f, 0.251189f))
        ));

        // guard_5 - exported from Blender
        ANIMATION_KEYFRAMES.put("guard_5", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.10f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.20f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.30f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.40f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.50f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.60f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.70f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.80f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(0.90f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f)),
                    new FPKeyframe(1.00f, new Vec3(0.03865, 0.15204, -0.20870), new Quaternionf(0.066889f, -0.085005f, 0.705295f, 0.700613f))
        ));

        // beast10 - exported from Blender
        ANIMATION_KEYFRAMES.put("beast10", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.10f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.707080f, 0.006171f, -0.707080f, 0.006171f)),
                    new FPKeyframe(0.20f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.037415f, -0.706116f, 0.037415f, 0.706116f)),
                    new FPKeyframe(0.30f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.730227f, 0.032305f, -0.681641f, 0.033023f)),
                    new FPKeyframe(0.40f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.025931f, -0.730481f, 0.038970f, 0.681327f)),
                    new FPKeyframe(0.50f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.730680f, 0.019556f, -0.680961f, 0.044914f)),
                    new FPKeyframe(0.60f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.013179f, -0.730823f, 0.050855f, 0.680543f)),
                    new FPKeyframe(0.70f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.730910f, 0.006801f, -0.680073f, 0.056792f)),
                    new FPKeyframe(0.80f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.000422f, -0.730941f, 0.062724f, 0.679552f)),
                    new FPKeyframe(0.90f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(-0.730917f, -0.005957f, -0.678978f, 0.068652f)),
                    new FPKeyframe(1.00f, new Vec3(0.19012, 0.00000, -0.31098), new Quaternionf(0.012335f, -0.730837f, 0.074574f, 0.678354f))
        ));

        // love_fourth_form_short - exported from Blender
        ANIMATION_KEYFRAMES.put("love_fourth_form_short", List.of(
            new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
            new FPKeyframe(0.05f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.09f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.14f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.18f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.23f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.27f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.32f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.36f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.41f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.45f, new Vec3(-0.11885, 0.85583, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.50f, new Vec3(-0.11885, 0.61671, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.55f, new Vec3(-0.11885, 0.17264, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.59f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.64f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.68f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.73f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.77f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.82f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.86f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.91f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(0.95f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f)),
            new FPKeyframe(1.00f, new Vec3(-0.11885, -0.06647, -0.24643), new Quaternionf(0.500000f, 0.500000f, -0.500000f, 0.500000f))
        ));

    	// sword_to_left - exported from Blender
        ANIMATION_KEYFRAMES.put("sword_to_left", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.10f, new Vec3(0.02676, 0.43142, -0.74701), new Quaternionf(-0.348336f, 0.306236f, -0.516152f, 0.720047f)),
                    new FPKeyframe(0.20f, new Vec3(-1.08186, 0.09552, -0.87348), new Quaternionf(-0.646784f, 0.595343f, -0.205401f, 0.430171f)),
                    new FPKeyframe(0.30f, new Vec3(-1.49478, -0.04221, -0.75194), new Quaternionf(-0.681438f, 0.632329f, -0.176629f, 0.323426f)),
                    new FPKeyframe(0.40f, new Vec3(-1.57447, -0.04221, -0.65439), new Quaternionf(-0.681438f, 0.632329f, -0.176629f, 0.323426f)),
                    new FPKeyframe(0.50f, new Vec3(-1.05898, -0.66932, -0.53272), new Quaternionf(-0.622809f, 0.418807f, -0.110294f, 0.651571f)),
                    new FPKeyframe(0.60f, new Vec3(-0.54220, -0.59971, -0.38754), new Quaternionf(-0.343195f, 0.208052f, -0.054791f, 0.914292f)),
                    new FPKeyframe(0.70f, new Vec3(-0.22874, -0.43372, -0.24420), new Quaternionf(-0.152929f, 0.079637f, -0.020972f, 0.984800f)),
                    new FPKeyframe(0.80f, new Vec3(-0.06778, -0.23560, -0.12018), new Quaternionf(-0.054474f, 0.022127f, -0.005827f, 0.998253f)),
                    new FPKeyframe(0.90f, new Vec3(-0.00847, -0.06961, -0.03296), new Quaternionf(-0.011018f, 0.002696f, -0.000710f, 0.999935f)),
                    new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f))
        ));
    	
    	// sword_to_right - exported from Blender
        ANIMATION_KEYFRAMES.put("sword_to_right", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.10f, new Vec3(-0.89961, 0.22056, -0.41600), new Quaternionf(-0.188875f, -0.311717f, 0.690602f, 0.624682f)),
                    new FPKeyframe(0.20f, new Vec3(-0.76362, 0.28783, -0.80604), new Quaternionf(-0.224597f, -0.412749f, 0.667038f, 0.578148f)),
                    new FPKeyframe(0.30f, new Vec3(-0.39844, 0.39560, -0.79449), new Quaternionf(-0.333398f, -0.631805f, 0.525928f, 0.461592f)),
                    new FPKeyframe(0.40f, new Vec3(-0.15568, 0.42763, -0.65744), new Quaternionf(-0.425458f, -0.736859f, 0.411532f, 0.326598f)),
                    new FPKeyframe(0.50f, new Vec3(0.87736, 0.42926, -0.59879), new Quaternionf(-0.560846f, -0.784671f, 0.243435f, 0.102390f)),
                    new FPKeyframe(0.60f, new Vec3(0.84728, 0.41454, -0.57826), new Quaternionf(-0.558468f, -0.781344f, 0.242403f, 0.137316f)),
                    new FPKeyframe(0.70f, new Vec3(0.64990, 0.31797, -0.44355), new Quaternionf(-0.513227f, -0.718048f, 0.222766f, 0.413980f)),
                    new FPKeyframe(0.80f, new Vec3(0.36587, 0.17901, -0.24970), new Quaternionf(-0.311544f, -0.435877f, 0.135226f, 0.833466f)),
                    new FPKeyframe(0.90f, new Vec3(0.11072, 0.05417, -0.07557), new Quaternionf(-0.079033f, -0.110574f, 0.034304f, 0.990127f)),
                    new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f))
        ));
    	
        // sword_overhead - exported from Blender
        ANIMATION_KEYFRAMES.put("sword_overhead", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.10f, new Vec3(-0.64150, -0.48116, -0.83365), new Quaternionf(-0.801652f, 0.164599f, -0.062499f, 0.571274f)),
                    new FPKeyframe(0.20f, new Vec3(-0.65025, -0.59357, -0.83365), new Quaternionf(-0.816382f, 0.154133f, -0.069168f, 0.552250f)),
                    new FPKeyframe(0.30f, new Vec3(-0.64945, -0.60914, -0.83269), new Quaternionf(-0.816689f, 0.146463f, -0.069694f, 0.553814f)),
                    new FPKeyframe(0.40f, new Vec3(-0.64386, -0.63792, -0.82600), new Quaternionf(-0.812682f, 0.142209f, -0.070739f, 0.560643f)),
                    new FPKeyframe(0.50f, new Vec3(-0.62870, -0.67420, -0.80782), new Quaternionf(-0.800436f, 0.138918f, -0.072389f, 0.578588f)),
                    new FPKeyframe(0.60f, new Vec3(-0.59915, -0.71232, -0.77243), new Quaternionf(-0.774641f, 0.133889f, -0.074682f, 0.613537f)),
                    new FPKeyframe(0.70f, new Vec3(-0.55045, -0.74658, -0.71407), new Quaternionf(-0.726954f, 0.123815f, -0.077504f, 0.670970f)),
                    new FPKeyframe(0.80f, new Vec3(-0.47780, -0.77131, -0.62702), new Quaternionf(-0.643938f, 0.104331f, -0.080311f, 0.753664f)),
                    new FPKeyframe(0.90f, new Vec3(-0.37640, -0.78081, -0.50554), new Quaternionf(-0.507313f, 0.070262f, -0.081661f, 0.855002f)),
                    new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f))
        ));
    	
    	// sword_to_upper - exported from Blender
    	ANIMATION_KEYFRAMES.put("sword_to_upper", List.of(
    	            new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
    	            new FPKeyframe(0.10f, new Vec3(-0.71904, -0.68868, -0.99152), new Quaternionf(-0.109726f, -0.535391f, 0.825303f, 0.142096f)),
    	            new FPKeyframe(0.20f, new Vec3(-0.48858, -0.25634, -0.99152), new Quaternionf(-0.110118f, -0.571160f, 0.801254f, 0.140151f)),
    	            new FPKeyframe(0.30f, new Vec3(-0.20478, 0.27603, -0.99152), new Quaternionf(-0.121867f, -0.677879f, 0.713163f, 0.130486f)),
    	            new FPKeyframe(0.40f, new Vec3(0.01690, 0.69188, -0.99152), new Quaternionf(-0.160201f, -0.806340f, 0.562045f, 0.090868f)),
    	            new FPKeyframe(0.50f, new Vec3(0.10490, 0.85695, -0.99152), new Quaternionf(-0.183981f, -0.838205f, 0.508575f, 0.070113f)),
    	            new FPKeyframe(0.60f, new Vec3(0.10490, 0.85695, -0.99152), new Quaternionf(-0.183981f, -0.838205f, 0.508575f, 0.070113f)),
    	            new FPKeyframe(0.70f, new Vec3(0.10490, 0.85695, -0.99152), new Quaternionf(-0.183981f, -0.838205f, 0.508575f, 0.070113f)),
    	            new FPKeyframe(0.80f, new Vec3(0.10490, 0.85695, -0.99152), new Quaternionf(-0.183981f, -0.838205f, 0.508575f, 0.070113f)),
    	            new FPKeyframe(0.90f, new Vec3(0.53617, 0.56290, -0.52283), new Quaternionf(-0.125760f, -0.572955f, 0.347636f, 0.731475f)),
    	            new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f))
    	));
    	
    	// ragnaraku1 - exported from Blender
    	ANIMATION_KEYFRAMES.put("ragnaraku1", List.of(
    	            new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
    	            new FPKeyframe(0.10f, new Vec3(-0.16663, 0.22761, -0.00068), new Quaternionf(-0.233536f, -0.233536f, 0.235028f, 0.914158f)),
    	            new FPKeyframe(0.20f, new Vec3(-0.36180, 0.54577, -0.00640), new Quaternionf(-0.500000f, -0.500000f, 0.500000f, 0.500000f)),
    	            new FPKeyframe(0.30f, new Vec3(-0.36180, 0.61930, -0.08260), new Quaternionf(0.695016f, 0.695017f, -0.009765f, 0.183872f)),
    	            new FPKeyframe(0.40f, new Vec3(-0.36180, 0.64502, -0.20999), new Quaternionf(0.504344f, 0.504344f, 0.495618f, 0.495618f)),
    	            new FPKeyframe(0.50f, new Vec3(-0.36180, 0.64807, -0.26660), new Quaternionf(0.020518f, 0.020518f, 0.706809f, 0.706809f)),
    	            new FPKeyframe(0.60f, new Vec3(-0.36039, 0.64598, -0.13574), new Quaternionf(-0.491198f, -0.491198f, 0.508650f, 0.508650f)),
    	            new FPKeyframe(0.70f, new Vec3(-0.35200, 0.63352, 0.07826), new Quaternionf(-0.691768f, -0.691768f, 0.014854f, 0.206622f)),
    	            new FPKeyframe(0.80f, new Vec3(-0.33027, 0.60126, 0.19065), new Quaternionf(0.512917f, 0.512917f, 0.486740f, 0.486740f)),
    	            new FPKeyframe(0.90f, new Vec3(-0.15750, 0.28931, 0.09532), new Quaternionf(0.259905f, 0.259905f, 0.246641f, 0.896698f)),
    	            new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f))
    	));
        
    	// ragnaraku2 - exported from Blender
    	ANIMATION_KEYFRAMES.put("ragnaraku2", List.of(
    	            new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
    	            new FPKeyframe(0.10f, new Vec3(0.06095, 0.04219, -0.28709), new Quaternionf(-0.125479f, 0.000000f, -0.000000f, 0.992096f)),
    	            new FPKeyframe(0.20f, new Vec3(0.13235, 0.19253, -0.62334), new Quaternionf(-0.277959f, 0.000000f, -0.000000f, 0.960593f)),
    	            new FPKeyframe(0.30f, new Vec3(0.09992, 0.43809, -0.46605), new Quaternionf(-0.083636f, 0.000000f, -0.000000f, 0.996496f)),
    	            new FPKeyframe(0.40f, new Vec3(0.03817, 0.68173, -0.16654), new Quaternionf(0.324147f, 0.000000f, -0.000000f, 0.946007f)),
    	            new FPKeyframe(0.50f, new Vec3(0.00040, 0.80544, 0.01662), new Quaternionf(0.521850f, 0.000000f, -0.000000f, 0.853037f)),
    	            new FPKeyframe(0.60f, new Vec3(0.00000, 0.80667, 0.01858), new Quaternionf(0.523645f, 0.000000f, -0.000000f, 0.851937f)),
    	            new FPKeyframe(0.70f, new Vec3(0.00000, 0.80667, 0.01858), new Quaternionf(0.523645f, 0.000000f, -0.000000f, 0.851937f)),
    	            new FPKeyframe(0.80f, new Vec3(0.00000, 0.80667, 0.01858), new Quaternionf(0.523645f, 0.000000f, -0.000000f, 0.851937f)),
    	            new FPKeyframe(0.90f, new Vec3(0.00000, 0.80667, 0.01858), new Quaternionf(0.523645f, 0.000000f, -0.000000f, 0.851937f)),
    	            new FPKeyframe(1.00f, new Vec3(0.00000, 0.80667, 0.01858), new Quaternionf(0.523645f, 0.000000f, -0.000000f, 0.851937f))
    	));
        
    	// ragnaraku3 - exported from Blender
        ANIMATION_KEYFRAMES.put("ragnaraku3", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.10f, new Vec3(-0.03068, 0.67769, -0.15025), new Quaternionf(0.508784f, 0.000000f, -0.000000f, 0.860895f)),
                    new FPKeyframe(0.20f, new Vec3(-0.12964, 0.26167, -0.63779), new Quaternionf(-0.088686f, 0.000000f, -0.000000f, 0.996060f)),
                    new FPKeyframe(0.30f, new Vec3(-0.25162, -0.25113, -1.09190), new Quaternionf(-0.657488f, 0.000000f, -0.000000f, 0.753465f)),
                    new FPKeyframe(0.40f, new Vec3(-0.35263, -0.67576, -1.30910), new Quaternionf(-0.782371f, 0.000000f, -0.000000f, 0.622813f)),
                    new FPKeyframe(0.50f, new Vec3(-0.39462, -0.85231, -1.35992), new Quaternionf(-0.800919f, 0.000000f, -0.000000f, 0.598773f)),
                    new FPKeyframe(0.60f, new Vec3(-0.39462, -0.85231, -1.35992), new Quaternionf(-0.800919f, 0.000000f, -0.000000f, 0.598773f)),
                    new FPKeyframe(0.70f, new Vec3(-0.39462, -0.85231, -1.35992), new Quaternionf(-0.800919f, 0.000000f, -0.000000f, 0.598773f)),
                    new FPKeyframe(0.80f, new Vec3(-0.39462, -0.85231, -1.35992), new Quaternionf(-0.800919f, 0.000000f, -0.000000f, 0.598773f)),
                    new FPKeyframe(0.90f, new Vec3(-0.39462, -0.85231, -1.35992), new Quaternionf(-0.800919f, 0.000000f, -0.000000f, 0.598773f)),
                    new FPKeyframe(1.00f, new Vec3(-0.00182, -0.23033, -0.10074), new Quaternionf(-0.061031f, 0.000000f, -0.000000f, 0.998136f))
        ));
        
        // speed_attack_sword - exported from Blender
        ANIMATION_KEYFRAMES.put("speed_attack_sword", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.10f, new Vec3(0.00000, -0.21232, 0.11065), new Quaternionf(-0.712352f, 0.000000f, -0.000000f, 0.701823f)),
                    new FPKeyframe(0.20f, new Vec3(0.00000, -0.23946, -0.18785), new Quaternionf(-0.717189f, 0.000000f, -0.000000f, 0.696878f)),
                    new FPKeyframe(0.30f, new Vec3(0.00000, -0.25341, -0.58061), new Quaternionf(-0.719660f, 0.000000f, -0.000000f, 0.694326f)),
                    new FPKeyframe(0.40f, new Vec3(0.00000, -0.25854, -0.92262), new Quaternionf(-0.720568f, 0.000000f, -0.000000f, 0.693384f)),
                    new FPKeyframe(0.50f, new Vec3(0.00000, -0.25927, -1.06885), new Quaternionf(-0.720698f, 0.000000f, -0.000000f, 0.693249f)),
                    new FPKeyframe(0.60f, new Vec3(0.00000, -0.25927, -1.06885), new Quaternionf(-0.720698f, 0.000000f, -0.000000f, 0.693249f)),
                    new FPKeyframe(0.70f, new Vec3(0.00000, -0.25927, -1.06885), new Quaternionf(-0.720698f, 0.000000f, -0.000000f, 0.693249f)),
                    new FPKeyframe(0.80f, new Vec3(0.00000, -0.46053, -0.95769), new Quaternionf(-0.665035f, 0.000000f, -0.000000f, 0.746813f)),
                    new FPKeyframe(0.90f, new Vec3(0.00000, -0.41322, -0.37623), new Quaternionf(-0.273546f, 0.000000f, -0.000000f, 0.961859f)),
                    new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f))
        ));

		// speed_attack_sword - exported from Blender (alternate animation)
		ANIMATION_KEYFRAMES.put("speed_attack_sword_2", List.of(
		            new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
		            new FPKeyframe(0.05f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(-0.707107f, 0.000000f, -0.000000f, 0.707107f)),
		            new FPKeyframe(0.10f, new Vec3(0.00000, 0.00000, -0.02050), new Quaternionf(-0.706955f, 0.000000f, -0.000000f, 0.707259f)),
		            new FPKeyframe(0.15f, new Vec3(0.00000, 0.00000, -0.07545), new Quaternionf(-0.706502f, 0.000000f, -0.000000f, 0.707711f)),
		            new FPKeyframe(0.20f, new Vec3(0.00000, 0.00000, -0.15500), new Quaternionf(-0.705755f, 0.000000f, -0.000000f, 0.708456f)),
		            new FPKeyframe(0.25f, new Vec3(0.00000, 0.00000, -0.24932), new Quaternionf(-0.704717f, 0.000000f, -0.000000f, 0.709489f)),
		            new FPKeyframe(0.30f, new Vec3(0.00000, 0.00000, -0.34856), new Quaternionf(-0.703392f, 0.000000f, -0.000000f, 0.710802f)),
		            new FPKeyframe(0.35f, new Vec3(0.00000, 0.00000, -0.44287), new Quaternionf(-0.701784f, 0.000000f, -0.000000f, 0.712390f)),
		            new FPKeyframe(0.40f, new Vec3(0.00000, 0.00000, -0.52242), new Quaternionf(-0.699895f, 0.000000f, -0.000000f, 0.714246f)),
		            new FPKeyframe(0.45f, new Vec3(0.00000, 0.00000, -0.57737), new Quaternionf(-0.697728f, 0.000000f, -0.000000f, 0.716362f)),
		            new FPKeyframe(0.50f, new Vec3(0.00000, 0.00000, -0.59788), new Quaternionf(-0.695286f, 0.000000f, -0.000000f, 0.718733f)),
		            new FPKeyframe(0.55f, new Vec3(0.00000, 0.00000, -0.59766), new Quaternionf(-0.692569f, 0.000000f, -0.000000f, 0.721352f)),
		            new FPKeyframe(0.60f, new Vec3(0.00000, 0.00000, -0.59700), new Quaternionf(-0.689579f, 0.000000f, -0.000000f, 0.724210f)),
		            new FPKeyframe(0.65f, new Vec3(0.00000, 0.00000, -0.59593), new Quaternionf(-0.686318f, 0.000000f, -0.000000f, 0.727302f)),
		            new FPKeyframe(0.70f, new Vec3(0.00000, 0.00000, -0.59444), new Quaternionf(-0.682785f, 0.000000f, -0.000000f, 0.730620f)),
		            new FPKeyframe(0.75f, new Vec3(0.00000, 0.00000, -0.59254), new Quaternionf(-0.678981f, 0.000000f, -0.000000f, 0.734156f)),
		            new FPKeyframe(0.80f, new Vec3(0.00000, 0.00000, -0.59026), new Quaternionf(-0.674908f, 0.000000f, -0.000000f, 0.737902f)),
		            new FPKeyframe(0.85f, new Vec3(0.00000, 0.00000, -0.58759), new Quaternionf(-0.670564f, 0.000000f, -0.000000f, 0.741852f)),
		            new FPKeyframe(0.90f, new Vec3(0.00000, 0.00000, -0.58454), new Quaternionf(-0.665951f, 0.000000f, -0.000000f, 0.745995f)),
		            new FPKeyframe(0.95f, new Vec3(0.00000, 0.00000, -0.58113), new Quaternionf(-0.661068f, 0.000000f, -0.000000f, 0.750326f)),
		            new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.57737), new Quaternionf(-0.655917f, 0.000000f, -0.000000f, 0.754833f))
		));
		
		// summon - exported from Blender
		ANIMATION_KEYFRAMES.put("summon", List.of(
		            new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
		            new FPKeyframe(0.02f, new Vec3(0.00000, 0.08837, -0.01590), new Quaternionf(0.072047f, 0.000000f, -0.000000f, 0.997401f)),
		            new FPKeyframe(0.03f, new Vec3(0.00000, 0.29910, -0.05381), new Quaternionf(0.253483f, 0.000000f, -0.000000f, 0.967340f)),
		            new FPKeyframe(0.05f, new Vec3(0.00000, 0.55062, -0.09905), new Quaternionf(0.466638f, 0.000000f, -0.000000f, 0.884448f)),
		            new FPKeyframe(0.07f, new Vec3(0.00000, 0.76136, -0.13696), new Quaternionf(0.620716f, 0.000000f, -0.000000f, 0.784036f)),
		            new FPKeyframe(0.08f, new Vec3(0.00000, 0.84973, -0.15286), new Quaternionf(0.675590f, 0.000000f, -0.000000f, 0.737277f)),
		            new FPKeyframe(0.10f, new Vec3(0.00000, 0.84945, -0.15281), new Quaternionf(0.675426f, 0.000000f, -0.000000f, 0.737428f)),
		            new FPKeyframe(0.12f, new Vec3(0.00000, 0.84862, -0.15266), new Quaternionf(0.674937f, 0.000000f, -0.000000f, 0.737876f)),
		            new FPKeyframe(0.13f, new Vec3(0.00000, 0.84724, -0.15241), new Quaternionf(0.674129f, 0.000000f, -0.000000f, 0.738614f)),
		            new FPKeyframe(0.15f, new Vec3(0.00000, 0.84534, -0.15207), new Quaternionf(0.673008f, 0.000000f, -0.000000f, 0.739635f)),
		            new FPKeyframe(0.17f, new Vec3(0.00000, 0.84292, -0.15163), new Quaternionf(0.671578f, 0.000000f, -0.000000f, 0.740934f)),
		            new FPKeyframe(0.18f, new Vec3(0.00000, 0.83999, -0.15111), new Quaternionf(0.669843f, 0.000000f, -0.000000f, 0.742503f)),
		            new FPKeyframe(0.20f, new Vec3(0.00000, 0.83657, -0.15049), new Quaternionf(0.667807f, 0.000000f, -0.000000f, 0.744334f)),
		            new FPKeyframe(0.22f, new Vec3(0.00000, 0.83267, -0.14979), new Quaternionf(0.665474f, 0.000000f, -0.000000f, 0.746421f)),
		            new FPKeyframe(0.23f, new Vec3(0.00000, 0.82829, -0.14900), new Quaternionf(0.662845f, 0.000000f, -0.000000f, 0.748757f)),
		            new FPKeyframe(0.25f, new Vec3(0.00000, 0.82347, -0.14813), new Quaternionf(0.659923f, 0.000000f, -0.000000f, 0.751334f)),
		            new FPKeyframe(0.27f, new Vec3(0.00000, 0.81819, -0.14718), new Quaternionf(0.656710f, 0.000000f, -0.000000f, 0.754143f)),
		            new FPKeyframe(0.28f, new Vec3(0.00000, 0.81248, -0.14616), new Quaternionf(0.653208f, 0.000000f, -0.000000f, 0.757178f)),
		            new FPKeyframe(0.30f, new Vec3(0.00000, 0.80635, -0.14505), new Quaternionf(0.649419f, 0.000000f, -0.000000f, 0.760431f)),
		            new FPKeyframe(0.32f, new Vec3(0.00000, 0.79981, -0.14388), new Quaternionf(0.645343f, 0.000000f, -0.000000f, 0.763893f)),
		            new FPKeyframe(0.33f, new Vec3(0.00000, 0.79287, -0.14263), new Quaternionf(0.640983f, 0.000000f, -0.000000f, 0.767555f)),
		            new FPKeyframe(0.35f, new Vec3(0.00000, 0.78554, -0.14131), new Quaternionf(0.636339f, 0.000000f, -0.000000f, 0.771410f)),
		            new FPKeyframe(0.37f, new Vec3(0.00000, 0.77784, -0.13993), new Quaternionf(0.631412f, 0.000000f, -0.000000f, 0.775447f)),
		            new FPKeyframe(0.38f, new Vec3(0.00000, 0.76977, -0.13847), new Quaternionf(0.626204f, 0.000000f, -0.000000f, 0.779659f)),
		            new FPKeyframe(0.40f, new Vec3(0.00000, 0.76136, -0.13696), new Quaternionf(0.620716f, 0.000000f, -0.000000f, 0.784036f)),
		            new FPKeyframe(0.42f, new Vec3(0.00000, 0.75260, -0.13539), new Quaternionf(0.614948f, 0.000000f, -0.000000f, 0.788568f)),
		            new FPKeyframe(0.43f, new Vec3(0.00000, 0.74352, -0.13375), new Quaternionf(0.608903f, 0.000000f, -0.000000f, 0.793245f)),
		            new FPKeyframe(0.45f, new Vec3(0.00000, 0.73413, -0.13206), new Quaternionf(0.602582f, 0.000000f, -0.000000f, 0.798057f)),
		            new FPKeyframe(0.47f, new Vec3(0.00000, 0.72443, -0.13032), new Quaternionf(0.595987f, 0.000000f, -0.000000f, 0.802994f)),
		            new FPKeyframe(0.48f, new Vec3(0.00000, 0.71443, -0.12852), new Quaternionf(0.589120f, 0.000000f, -0.000000f, 0.808046f)),
		            new FPKeyframe(0.50f, new Vec3(0.00000, 0.70416, -0.12667), new Quaternionf(0.581983f, 0.000000f, -0.000000f, 0.813201f)),
		            new FPKeyframe(0.52f, new Vec3(0.00000, 0.69363, -0.12478), new Quaternionf(0.574580f, 0.000000f, -0.000000f, 0.818449f)),
		            new FPKeyframe(0.53f, new Vec3(0.00000, 0.68283, -0.12283), new Quaternionf(0.566913f, 0.000000f, -0.000000f, 0.823778f)),
		            new FPKeyframe(0.55f, new Vec3(0.00000, 0.67179, -0.12085), new Quaternionf(0.558986f, 0.000000f, -0.000000f, 0.829177f)),
		            new FPKeyframe(0.57f, new Vec3(0.00000, 0.66052, -0.11882), new Quaternionf(0.550804f, 0.000000f, -0.000000f, 0.834634f)),
		            new FPKeyframe(0.58f, new Vec3(0.00000, 0.64903, -0.11676), new Quaternionf(0.542371f, 0.000000f, -0.000000f, 0.840139f)),
		            new FPKeyframe(0.60f, new Vec3(0.00000, 0.63734, -0.11465), new Quaternionf(0.533693f, 0.000000f, -0.000000f, 0.845678f)),
		            new FPKeyframe(0.62f, new Vec3(0.00000, 0.62544, -0.11251), new Quaternionf(0.524775f, 0.000000f, -0.000000f, 0.851241f)),
		            new FPKeyframe(0.63f, new Vec3(0.00000, 0.61336, -0.11034), new Quaternionf(0.515623f, 0.000000f, -0.000000f, 0.856815f)),
		            new FPKeyframe(0.65f, new Vec3(0.00000, 0.60111, -0.10813), new Quaternionf(0.506246f, 0.000000f, -0.000000f, 0.862389f)),
		            new FPKeyframe(0.67f, new Vec3(0.00000, 0.58870, -0.10590), new Quaternionf(0.496650f, 0.000000f, -0.000000f, 0.867951f)),
		            new FPKeyframe(0.68f, new Vec3(0.00000, 0.57614, -0.10364), new Quaternionf(0.486844f, 0.000000f, -0.000000f, 0.873489f)),
		            new FPKeyframe(0.70f, new Vec3(0.00000, 0.56345, -0.10136), new Quaternionf(0.476837f, 0.000000f, -0.000000f, 0.878992f)),
		            new FPKeyframe(0.72f, new Vec3(0.00000, 0.55062, -0.09905), new Quaternionf(0.466638f, 0.000000f, -0.000000f, 0.884448f)),
		            new FPKeyframe(0.73f, new Vec3(0.00000, 0.53769, -0.09673), new Quaternionf(0.456259f, 0.000000f, -0.000000f, 0.889847f)),
		            new FPKeyframe(0.75f, new Vec3(0.00000, 0.52465, -0.09438), new Quaternionf(0.445710f, 0.000000f, -0.000000f, 0.895177f)),
		            new FPKeyframe(0.77f, new Vec3(0.00000, 0.51153, -0.09202), new Quaternionf(0.435002f, 0.000000f, -0.000000f, 0.900429f)),
		            new FPKeyframe(0.78f, new Vec3(0.00000, 0.49833, -0.08964), new Quaternionf(0.424149f, 0.000000f, -0.000000f, 0.905593f)),
		            new FPKeyframe(0.80f, new Vec3(0.00000, 0.48506, -0.08726), new Quaternionf(0.413162f, 0.000000f, -0.000000f, 0.910658f)),
		            new FPKeyframe(0.82f, new Vec3(0.00000, 0.47174, -0.08486), new Quaternionf(0.402055f, 0.000000f, -0.000000f, 0.915616f)),
		            new FPKeyframe(0.83f, new Vec3(0.00000, 0.45838, -0.08246), new Quaternionf(0.390841f, 0.000000f, -0.000000f, 0.920458f)),
		            new FPKeyframe(0.85f, new Vec3(0.00000, 0.44498, -0.08005), new Quaternionf(0.379536f, 0.000000f, -0.000000f, 0.925177f)),
		            new FPKeyframe(0.87f, new Vec3(0.00000, 0.43157, -0.07764), new Quaternionf(0.368154f, 0.000000f, -0.000000f, 0.929765f)),
		            new FPKeyframe(0.88f, new Vec3(0.00000, 0.41816, -0.07522), new Quaternionf(0.356709f, 0.000000f, -0.000000f, 0.934216f)),
		            new FPKeyframe(0.90f, new Vec3(0.00000, 0.40475, -0.07281), new Quaternionf(0.345217f, 0.000000f, -0.000000f, 0.938523f)),
		            new FPKeyframe(0.92f, new Vec3(0.00000, 0.39135, -0.07040), new Quaternionf(0.333694f, 0.000000f, -0.000000f, 0.942681f)),
		            new FPKeyframe(0.93f, new Vec3(0.00000, 0.37799, -0.06800), new Quaternionf(0.322155f, 0.000000f, -0.000000f, 0.946687f)),
		            new FPKeyframe(0.95f, new Vec3(0.00000, 0.36467, -0.06560), new Quaternionf(0.310617f, 0.000000f, -0.000000f, 0.950535f)),
		            new FPKeyframe(0.97f, new Vec3(0.00000, 0.35140, -0.06321), new Quaternionf(0.299094f, 0.000000f, -0.000000f, 0.954224f)),
		            new FPKeyframe(0.98f, new Vec3(0.00000, 0.33820, -0.06084), new Quaternionf(0.287604f, 0.000000f, -0.000000f, 0.957749f)),
		            new FPKeyframe(1.00f, new Vec3(0.00000, 0.32507, -0.05848), new Quaternionf(0.276161f, 0.000000f, -0.000000f, 0.961111f))
		));

		// beast4 - exported from Blender
		ANIMATION_KEYFRAMES.put("beast4", List.of(
		            new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
		            new FPKeyframe(0.03f, new Vec3(0.01774, 0.00000, 0.00002), new Quaternionf(0.000602f, -0.000956f, -0.012936f, 0.999916f)),
		            new FPKeyframe(0.07f, new Vec3(0.06588, 0.00000, 0.00018), new Quaternionf(0.002993f, -0.004874f, -0.048062f, 0.998828f)),
		            new FPKeyframe(0.10f, new Vec3(0.13683, 0.00000, 0.00061), new Quaternionf(0.008045f, -0.013325f, -0.099807f, 0.994885f)),
		            new FPKeyframe(0.13f, new Vec3(0.22298, 0.00000, 0.00145), new Quaternionf(0.016612f, -0.027845f, -0.162435f, 0.986186f)),
		            new FPKeyframe(0.17f, new Vec3(0.31673, 0.00000, 0.00283), new Quaternionf(0.029516f, -0.049919f, -0.230122f, 0.971432f)),
		            new FPKeyframe(0.20f, new Vec3(0.41049, 0.00000, 0.00489), new Quaternionf(0.047571f, -0.081013f, -0.297254f, 0.950165f)),
		            new FPKeyframe(0.23f, new Vec3(0.49664, 0.00000, 0.00777), new Quaternionf(0.071654f, -0.122699f, -0.358714f, 0.922570f)),
		            new FPKeyframe(0.27f, new Vec3(0.56759, 0.00000, 0.01160), new Quaternionf(0.102801f, -0.176830f, -0.409869f, 0.888915f)),
		            new FPKeyframe(0.30f, new Vec3(0.61573, 0.00000, 0.01651), new Quaternionf(0.142264f, -0.245630f, -0.446112f, 0.848770f)),
		            new FPKeyframe(0.33f, new Vec3(0.63347, 0.00000, 0.02265), new Quaternionf(0.191342f, -0.331414f, -0.461940f, 0.800103f)),
		            new FPKeyframe(0.37f, new Vec3(0.63342, 0.00000, 0.03071), new Quaternionf(0.250726f, -0.435407f, -0.448686f, 0.739080f)),
		            new FPKeyframe(0.40f, new Vec3(0.63311, 0.00000, 0.04009), new Quaternionf(0.312355f, -0.543469f, -0.407384f, 0.664164f)),
		            new FPKeyframe(0.43f, new Vec3(0.63225, 0.00000, 0.04901), new Quaternionf(0.363800f, -0.633788f, -0.351816f, 0.584968f)),
		            new FPKeyframe(0.47f, new Vec3(0.63058, 0.00000, 0.05568), new Quaternionf(0.396826f, -0.691848f, -0.302868f, 0.521676f)),
		            new FPKeyframe(0.50f, new Vec3(0.62782, 0.00000, 0.05830), new Quaternionf(0.408411f, -0.712235f, -0.282192f, 0.496275f)),
		            new FPKeyframe(0.53f, new Vec3(0.47263, 0.00000, -0.06913), new Quaternionf(0.053969f, -0.369767f, -0.628785f, 0.681901f)),
		            new FPKeyframe(0.57f, new Vec3(0.14809, 0.00000, -0.30074), new Quaternionf(-0.455909f, 0.334845f, -0.647438f, 0.510734f)),
		            new FPKeyframe(0.60f, new Vec3(-0.17575, 0.00000, -0.45115), new Quaternionf(-0.556912f, 0.491518f, -0.536511f, 0.400519f)),
		            new FPKeyframe(0.63f, new Vec3(-0.45416, 0.00000, -0.49737), new Quaternionf(-0.617799f, 0.551939f, -0.465643f, 0.311231f)),
		            new FPKeyframe(0.67f, new Vec3(-0.67603, 0.04099, -0.49726), new Quaternionf(-0.642849f, 0.563585f, -0.432106f, 0.287058f)),
		            new FPKeyframe(0.70f, new Vec3(-0.83942, 0.08199, -0.49648), new Quaternionf(-0.658963f, 0.606474f, -0.372157f, 0.243837f)),
		            new FPKeyframe(0.73f, new Vec3(-0.94313, 0.08195, -0.34285), new Quaternionf(-0.638747f, 0.743583f, -0.192867f, 0.043467f)),
		            new FPKeyframe(0.77f, new Vec3(-0.97970, 0.08183, -0.17967), new Quaternionf(0.545170f, -0.812641f, -0.042212f, 0.201548f)),
		            new FPKeyframe(0.80f, new Vec3(-0.97921, 0.08164, -0.16776), new Quaternionf(0.468695f, -0.797373f, -0.210840f, 0.316334f)),
		            new FPKeyframe(0.83f, new Vec3(-0.97775, 0.08138, -0.16603), new Quaternionf(0.436009f, -0.783614f, -0.279340f, 0.343242f)),
		            new FPKeyframe(0.87f, new Vec3(-0.97535, 0.08105, -0.16586), new Quaternionf(0.432607f, -0.777500f, -0.288397f, 0.353796f)),
		            new FPKeyframe(0.90f, new Vec3(-0.97204, 0.08064, -0.16552), new Quaternionf(0.429249f, -0.771464f, -0.297613f, 0.363339f)),
		            new FPKeyframe(0.93f, new Vec3(-0.96784, 0.08017, -0.16502), new Quaternionf(0.425956f, -0.765546f, -0.307012f, 0.371812f)),
		            new FPKeyframe(0.97f, new Vec3(-0.96278, 0.07964, -0.16436), new Quaternionf(0.422751f, -0.759787f, -0.316623f, 0.379150f)),
		            new FPKeyframe(1.00f, new Vec3(-0.95688, 0.07904, -0.16354), new Quaternionf(0.419658f, -0.754226f, -0.326478f, 0.385282f))
		));
		
		// beast4_flipped - exported from Blender (just incase beast4 looks inverted on the left hand, here's a flipped variant)
		ANIMATION_KEYFRAMES.put("beast4_flipped", List.of(
		            new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
		            new FPKeyframe(0.03f, new Vec3(-0.01774, 0.00000, 0.00002), new Quaternionf(0.000602f, 0.000956f, 0.012936f, 0.999916f)),
		            new FPKeyframe(0.07f, new Vec3(-0.06588, 0.00000, 0.00018), new Quaternionf(0.002993f, 0.004875f, 0.048062f, 0.998828f)),
		            new FPKeyframe(0.10f, new Vec3(-0.13683, 0.00000, 0.00061), new Quaternionf(0.008045f, 0.013325f, 0.099807f, 0.994885f)),
		            new FPKeyframe(0.13f, new Vec3(-0.22298, 0.00000, 0.00145), new Quaternionf(0.016612f, 0.027845f, 0.162435f, 0.986186f)),
		            new FPKeyframe(0.17f, new Vec3(-0.31673, 0.00000, 0.00283), new Quaternionf(0.029516f, 0.049919f, 0.230122f, 0.971432f)),
		            new FPKeyframe(0.20f, new Vec3(-0.41049, 0.00000, 0.00489), new Quaternionf(0.047571f, 0.081013f, 0.297255f, 0.950165f)),
		            new FPKeyframe(0.23f, new Vec3(-0.49664, 0.00000, 0.00777), new Quaternionf(0.071654f, 0.122699f, 0.358714f, 0.922570f)),
		            new FPKeyframe(0.27f, new Vec3(-0.56759, 0.00000, 0.01160), new Quaternionf(0.102801f, 0.176830f, 0.409869f, 0.888915f)),
		            new FPKeyframe(0.30f, new Vec3(-0.61573, 0.00000, 0.01651), new Quaternionf(0.142264f, 0.245630f, 0.446112f, 0.848770f)),
		            new FPKeyframe(0.33f, new Vec3(-0.63347, 0.00000, 0.02265), new Quaternionf(0.191342f, 0.331414f, 0.461940f, 0.800103f)),
		            new FPKeyframe(0.37f, new Vec3(-0.63342, 0.00000, 0.03071), new Quaternionf(0.250726f, 0.435407f, 0.448686f, 0.739079f)),
		            new FPKeyframe(0.40f, new Vec3(-0.63311, 0.00000, 0.04009), new Quaternionf(0.312355f, 0.543469f, 0.407384f, 0.664164f)),
		            new FPKeyframe(0.43f, new Vec3(-0.63225, 0.00000, 0.04901), new Quaternionf(0.363800f, 0.633788f, 0.351816f, 0.584968f)),
		            new FPKeyframe(0.47f, new Vec3(-0.63058, 0.00000, 0.05568), new Quaternionf(0.396826f, 0.691848f, 0.302868f, 0.521676f)),
		            new FPKeyframe(0.50f, new Vec3(-0.62782, 0.00000, 0.05830), new Quaternionf(0.408411f, 0.712235f, 0.282192f, 0.496275f)),
		            new FPKeyframe(0.53f, new Vec3(-0.38711, 0.00000, -0.06913), new Quaternionf(0.053969f, 0.369767f, 0.628785f, 0.681901f)),
		            new FPKeyframe(0.57f, new Vec3(-0.14808, 0.00000, -0.30074), new Quaternionf(-0.455909f, -0.334846f, 0.647438f, 0.510734f)),
		            new FPKeyframe(0.60f, new Vec3(-0.30112, 0.00000, -0.45115), new Quaternionf(-0.556912f, -0.491518f, 0.536510f, 0.400519f)),
		            new FPKeyframe(0.63f, new Vec3(-0.45416, 0.00000, -0.49737), new Quaternionf(-0.617799f, -0.551938f, 0.465643f, 0.311231f)),
		            new FPKeyframe(0.67f, new Vec3(0.14003, 0.04099, -0.49726), new Quaternionf(-0.642849f, -0.563585f, 0.432106f, 0.287058f)),
		            new FPKeyframe(0.70f, new Vec3(0.83942, 0.08199, -0.49648), new Quaternionf(-0.658963f, -0.606473f, 0.372158f, 0.243837f)),
		            new FPKeyframe(0.73f, new Vec3(0.96216, 0.08195, -0.34285), new Quaternionf(-0.638746f, -0.743583f, 0.192867f, 0.043467f)),
		            new FPKeyframe(0.77f, new Vec3(0.97970, 0.08183, -0.17967), new Quaternionf(0.545170f, 0.812642f, 0.042211f, 0.201548f)),
		            new FPKeyframe(0.80f, new Vec3(0.97921, 0.08164, -0.16776), new Quaternionf(0.468695f, 0.797373f, 0.210840f, 0.316334f)),
		            new FPKeyframe(0.83f, new Vec3(0.97775, 0.08138, -0.16603), new Quaternionf(0.436009f, 0.783613f, 0.279340f, 0.343242f)),
		            new FPKeyframe(0.87f, new Vec3(0.97535, 0.08105, -0.16586), new Quaternionf(0.432607f, 0.777500f, 0.288397f, 0.353796f)),
		            new FPKeyframe(0.90f, new Vec3(0.97204, 0.08064, -0.16552), new Quaternionf(0.429249f, 0.771464f, 0.297613f, 0.363339f)),
		            new FPKeyframe(0.93f, new Vec3(0.96784, 0.08017, -0.16502), new Quaternionf(0.425956f, 0.765546f, 0.307012f, 0.371812f)),
		            new FPKeyframe(0.97f, new Vec3(0.96278, 0.07964, -0.16436), new Quaternionf(0.422751f, 0.759787f, 0.316624f, 0.379151f)),
		            new FPKeyframe(1.00f, new Vec3(0.95688, 0.07904, -0.16354), new Quaternionf(0.419658f, 0.754226f, 0.326478f, 0.385282f))
		));

        // beast10left - exported from Blender
        ANIMATION_KEYFRAMES.put("beast10left", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.10f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(-0.707046f, -0.022287f, 0.706789f, 0.006168f)),
                    new FPKeyframe(0.20f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(-0.016116f, 0.707214f, -0.012336f, 0.706708f)),
                    new FPKeyframe(0.30f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(-0.707328f, -0.009944f, 0.706574f, 0.018502f)),
                    new FPKeyframe(0.40f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(-0.003771f, 0.707387f, -0.024668f, 0.706385f)),
                    new FPKeyframe(0.50f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(-0.707393f, 0.002402f, 0.706143f, 0.030831f)),
                    new FPKeyframe(0.60f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(0.008575f, 0.707345f, -0.036992f, 0.705847f)),
                    new FPKeyframe(0.70f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(-0.707244f, 0.014748f, 0.705498f, 0.043150f)),
                    new FPKeyframe(0.80f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(0.020919f, 0.707088f, -0.049305f, 0.705094f)),
                    new FPKeyframe(0.90f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(-0.706879f, 0.027088f, 0.704637f, 0.055456f)),
                    new FPKeyframe(1.00f, new Vec3(-0.08448, 0.00000, -0.31098), new Quaternionf(0.033256f, 0.706615f, -0.061603f, 0.704126f))
        ));

        // brambles - exported from Blender
        ANIMATION_KEYFRAMES.put("brambles", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.02f, new Vec3(0.22002, -0.06117, -0.00000), new Quaternionf(-0.284419f, -0.238865f, 0.008805f, 0.928424f)),
                    new FPKeyframe(0.03f, new Vec3(0.44005, -0.12235, -0.00000), new Quaternionf(-0.528134f, -0.444585f, 0.016350f, 0.723292f)),
                    new FPKeyframe(0.05f, new Vec3(0.44005, -0.12235, 0.00014), new Quaternionf(-0.528167f, -0.446653f, 0.016324f, 0.721994f)),
                    new FPKeyframe(0.07f, new Vec3(0.44005, -0.12235, 0.00055), new Quaternionf(-0.528195f, -0.448646f, 0.016244f, 0.720738f)),
                    new FPKeyframe(0.08f, new Vec3(0.44005, -0.12235, 0.00122), new Quaternionf(-0.528221f, -0.450564f, 0.016113f, 0.719524f)),
                    new FPKeyframe(0.10f, new Vec3(0.44005, -0.12235, 0.00214), new Quaternionf(-0.528243f, -0.452410f, 0.015932f, 0.718353f)),
                    new FPKeyframe(0.12f, new Vec3(0.44005, -0.12235, 0.00331), new Quaternionf(-0.528263f, -0.454184f, 0.015704f, 0.717223f)),
                    new FPKeyframe(0.13f, new Vec3(0.44005, -0.12235, 0.00470), new Quaternionf(-0.528280f, -0.455889f, 0.015430f, 0.716133f)),
                    new FPKeyframe(0.15f, new Vec3(0.44005, -0.12235, 0.00632), new Quaternionf(-0.528295f, -0.457526f, 0.015112f, 0.715085f)),
                    new FPKeyframe(0.17f, new Vec3(0.44005, -0.12235, 0.00815), new Quaternionf(-0.528308f, -0.459095f, 0.014754f, 0.714076f)),
                    new FPKeyframe(0.18f, new Vec3(0.44005, -0.12235, 0.01017), new Quaternionf(-0.528319f, -0.460600f, 0.014355f, 0.713107f)),
                    new FPKeyframe(0.20f, new Vec3(0.44005, -0.12235, 0.01239), new Quaternionf(-0.528328f, -0.462041f, 0.013919f, 0.712176f)),
                    new FPKeyframe(0.22f, new Vec3(0.44005, -0.12235, 0.01479), new Quaternionf(-0.528335f, -0.463420f, 0.013448f, 0.711283f)),
                    new FPKeyframe(0.23f, new Vec3(0.44005, -0.12235, 0.01736), new Quaternionf(-0.528341f, -0.464737f, 0.012942f, 0.710428f)),
                    new FPKeyframe(0.25f, new Vec3(0.44005, -0.12235, 0.02009), new Quaternionf(-0.528346f, -0.465996f, 0.012406f, 0.709609f)),
                    new FPKeyframe(0.27f, new Vec3(0.44005, -0.12235, 0.02298), new Quaternionf(-0.528350f, -0.467196f, 0.011839f, 0.708826f)),
                    new FPKeyframe(0.28f, new Vec3(0.44005, -0.12235, 0.02600), new Quaternionf(-0.528353f, -0.468340f, 0.011245f, 0.708078f)),
                    new FPKeyframe(0.30f, new Vec3(0.44005, -0.12235, 0.02915), new Quaternionf(-0.528355f, -0.469428f, 0.010625f, 0.707365f)),
                    new FPKeyframe(0.32f, new Vec3(0.44005, -0.12235, 0.03243), new Quaternionf(-0.528355f, -0.470463f, 0.009982f, 0.706686f)),
                    new FPKeyframe(0.33f, new Vec3(0.44005, -0.12235, 0.03581), new Quaternionf(-0.528356f, -0.471446f, 0.009316f, 0.706040f)),
                    new FPKeyframe(0.35f, new Vec3(0.44005, -0.12235, 0.03930), new Quaternionf(-0.528355f, -0.472377f, 0.008631f, 0.705426f)),
                    new FPKeyframe(0.37f, new Vec3(0.44005, -0.12235, 0.04287), new Quaternionf(-0.528354f, -0.473259f, 0.007929f, 0.704844f)),
                    new FPKeyframe(0.38f, new Vec3(0.44005, -0.12235, 0.04653), new Quaternionf(-0.528353f, -0.474093f, 0.007210f, 0.704292f)),
                    new FPKeyframe(0.40f, new Vec3(0.44005, -0.12235, 0.05025), new Quaternionf(-0.528351f, -0.474880f, 0.006478f, 0.703770f)),
                    new FPKeyframe(0.42f, new Vec3(0.44005, -0.12235, 0.05404), new Quaternionf(-0.528349f, -0.475622f, 0.005733f, 0.703277f)),
                    new FPKeyframe(0.43f, new Vec3(0.44005, -0.12235, 0.05788), new Quaternionf(-0.528346f, -0.476319f, 0.004979f, 0.702813f)),
                    new FPKeyframe(0.45f, new Vec3(0.44005, -0.12235, 0.06175), new Quaternionf(-0.528342f, -0.476974f, 0.004217f, 0.702376f)),
                    new FPKeyframe(0.47f, new Vec3(0.44005, -0.12235, 0.06566), new Quaternionf(-0.528339f, -0.477587f, 0.003449f, 0.701966f)),
                    new FPKeyframe(0.48f, new Vec3(0.44005, -0.12235, 0.06959), new Quaternionf(-0.528335f, -0.478160f, 0.002677f, 0.701582f)),
                    new FPKeyframe(0.50f, new Vec3(0.44005, -0.12235, 0.07352), new Quaternionf(-0.528332f, -0.478695f, 0.001904f, 0.701223f)),
                    new FPKeyframe(0.52f, new Vec3(0.44005, -0.12235, 0.07746), new Quaternionf(-0.528328f, -0.479193f, 0.001130f, 0.700887f)),
                    new FPKeyframe(0.53f, new Vec3(0.44005, -0.12235, 0.08139), new Quaternionf(-0.528324f, -0.479654f, 0.000358f, 0.700575f)),
                    new FPKeyframe(0.55f, new Vec3(0.44005, -0.12235, 0.08529), new Quaternionf(-0.528319f, -0.480081f, -0.000410f, 0.700286f)),
                    new FPKeyframe(0.57f, new Vec3(0.44005, -0.12235, 0.08917), new Quaternionf(-0.528315f, -0.480475f, -0.001172f, 0.700018f)),
                    new FPKeyframe(0.58f, new Vec3(0.44005, -0.12235, 0.09301), new Quaternionf(-0.528310f, -0.480837f, -0.001926f, 0.699772f)),
                    new FPKeyframe(0.60f, new Vec3(0.44005, -0.12235, 0.09679), new Quaternionf(-0.528306f, -0.481168f, -0.002670f, 0.699545f)),
                    new FPKeyframe(0.62f, new Vec3(0.44005, -0.12235, 0.10052), new Quaternionf(-0.528301f, -0.481470f, -0.003402f, 0.699337f)),
                    new FPKeyframe(0.63f, new Vec3(0.44005, -0.12235, 0.10418), new Quaternionf(-0.528297f, -0.481745f, -0.004120f, 0.699148f)),
                    new FPKeyframe(0.65f, new Vec3(0.44005, -0.12235, 0.10775), new Quaternionf(-0.528292f, -0.481993f, -0.004823f, 0.698976f)),
                    new FPKeyframe(0.67f, new Vec3(0.44005, -0.12235, 0.11124), new Quaternionf(-0.528287f, -0.482215f, -0.005508f, 0.698821f)),
                    new FPKeyframe(0.68f, new Vec3(0.44005, -0.12235, 0.11462), new Quaternionf(-0.528283f, -0.482414f, -0.006173f, 0.698681f)),
                    new FPKeyframe(0.70f, new Vec3(0.44005, -0.12235, 0.11789), new Quaternionf(-0.528279f, -0.482590f, -0.006816f, 0.698557f)),
                    new FPKeyframe(0.72f, new Vec3(0.44005, -0.12235, 0.12105), new Quaternionf(-0.528274f, -0.482746f, -0.007436f, 0.698446f)),
                    new FPKeyframe(0.73f, new Vec3(0.44005, -0.12235, 0.12407), new Quaternionf(-0.528270f, -0.482881f, -0.008030f, 0.698349f)),
                    new FPKeyframe(0.75f, new Vec3(0.44005, -0.12235, 0.12695), new Quaternionf(-0.528266f, -0.482998f, -0.008596f, 0.698265f)),
                    new FPKeyframe(0.77f, new Vec3(0.44005, -0.12235, 0.12968), new Quaternionf(-0.528262f, -0.483099f, -0.009133f, 0.698191f)),
                    new FPKeyframe(0.78f, new Vec3(0.44005, -0.12235, 0.13225), new Quaternionf(-0.528259f, -0.483183f, -0.009638f, 0.698129f)),
                    new FPKeyframe(0.80f, new Vec3(0.44005, -0.12235, 0.13465), new Quaternionf(-0.528255f, -0.483253f, -0.010109f, 0.698076f)),
                    new FPKeyframe(0.82f, new Vec3(0.44005, -0.12235, 0.13687), new Quaternionf(-0.528252f, -0.483310f, -0.010545f, 0.698033f)),
                    new FPKeyframe(0.83f, new Vec3(0.44005, -0.12235, 0.13890), new Quaternionf(-0.528249f, -0.483355f, -0.010944f, 0.697997f)),
                    new FPKeyframe(0.85f, new Vec3(0.44005, -0.12235, 0.14073), new Quaternionf(-0.528247f, -0.483390f, -0.011303f, 0.697969f)),
                    new FPKeyframe(0.87f, new Vec3(0.44005, -0.12235, 0.14234), new Quaternionf(-0.528245f, -0.483416f, -0.011620f, 0.697948f)),
                    new FPKeyframe(0.88f, new Vec3(0.44005, -0.12235, 0.14374), new Quaternionf(-0.528243f, -0.483434f, -0.011894f, 0.697932f)),
                    new FPKeyframe(0.90f, new Vec3(0.44005, -0.12235, 0.14490), new Quaternionf(-0.528241f, -0.483447f, -0.012123f, 0.697921f)),
                    new FPKeyframe(0.92f, new Vec3(0.44005, -0.12235, 0.14582), new Quaternionf(-0.528240f, -0.483454f, -0.012304f, 0.697914f)),
                    new FPKeyframe(0.93f, new Vec3(0.44005, -0.12235, 0.14650), new Quaternionf(-0.528239f, -0.483457f, -0.012436f, 0.697910f)),
                    new FPKeyframe(0.95f, new Vec3(0.44005, -0.12235, 0.14691), new Quaternionf(-0.528238f, -0.483458f, -0.012517f, 0.697908f)),
                    new FPKeyframe(0.97f, new Vec3(0.44005, -0.12235, 0.14705), new Quaternionf(-0.528238f, -0.483458f, -0.012544f, 0.697908f)),
                    new FPKeyframe(0.98f, new Vec3(0.22002, -0.06117, 0.07352), new Quaternionf(-0.286654f, -0.262353f, -0.006807f, 0.921387f)),
                    new FPKeyframe(1.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f))
        ));

        // left_brambles - exported from Blender
        ANIMATION_KEYFRAMES.put("left_brambles", List.of(
                    new FPKeyframe(0.00f, new Vec3(0.00000, 0.00000, -0.00000), new Quaternionf(0.000000f, 0.000000f, -0.000000f, 1.000000f)),
                    new FPKeyframe(0.02f, new Vec3(-0.08213, 0.04614, -0.05429), new Quaternionf(-0.270029f, 0.000000f, -0.000000f, 0.962852f)),
                    new FPKeyframe(0.03f, new Vec3(-0.19016, 0.09228, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.05f, new Vec3(-0.20743, 0.09228, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.07f, new Vec3(-0.16346, 0.09228, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.08f, new Vec3(-0.19016, 0.14206, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.10f, new Vec3(-0.19016, 0.09228, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.12f, new Vec3(-0.19016, 0.12704, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.13f, new Vec3(-0.20429, 0.07532, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.15f, new Vec3(-0.23724, 0.13426, -0.10858), new Quaternionf(-0.476968f, 0.000000f, -0.000000f, 0.878921f)),
                    new FPKeyframe(0.17f, new Vec3(-0.19016, 0.09228, -0.03018), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.18f, new Vec3(-0.19016, 0.13426, -0.15744), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.20f, new Vec3(-0.20487, 0.07778, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.22f, new Vec3(-0.14529, 0.13426, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.23f, new Vec3(-0.19016, 0.09228, -0.15744), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.25f, new Vec3(-0.19016, 0.13426, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.27f, new Vec3(-0.19016, 0.08302, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.28f, new Vec3(-0.21351, 0.13426, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.30f, new Vec3(-0.19016, 0.09228, -0.10858), new Quaternionf(-0.519996f, 0.000000f, -0.000000f, 0.854169f)),
                    new FPKeyframe(0.32f, new Vec3(-0.10140, 0.09230, -0.08949), new Quaternionf(-0.462025f, -0.319766f, 0.046297f, 0.825917f)),
                    new FPKeyframe(0.33f, new Vec3(0.00385, 0.09245, -0.05383), new Quaternionf(-0.106693f, -0.914417f, 0.133899f, 0.366782f)),
                    new FPKeyframe(0.35f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.37f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.38f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.061997f, -0.985014f, 0.149999f, 0.058339f)),
                    new FPKeyframe(0.40f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.42f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.43f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.45f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.47f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.074315f, -0.976461f, 0.146381f, 0.139908f)),
                    new FPKeyframe(0.48f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.50f, new Vec3(0.08956, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.52f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.53f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.55f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.57f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.58f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.60f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.62f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.63f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.65f, new Vec3(0.03057, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.67f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.68f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.70f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.72f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.73f, new Vec3(0.05140, 0.13086, -0.09473), new Quaternionf(0.026046f, -0.984555f, 0.146197f, 0.092735f)),
                    new FPKeyframe(0.75f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.77f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.78f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.80f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.82f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.83f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.85f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.87f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.88f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.90f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.92f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.93f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.95f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(0.97f, new Vec3(0.05468, 0.13556, -0.03367), new Quaternionf(0.067494f, -0.981869f, 0.149648f, 0.094783f)),
                    new FPKeyframe(0.98f, new Vec3(0.05468, 0.09284, -0.03403), new Quaternionf(0.067515f, -0.982175f, 0.147597f, 0.094812f)),
                    new FPKeyframe(1.00f, new Vec3(0.05468, 0.09470, -0.02912), new Quaternionf(0.064780f, -0.977560f, 0.175580f, 0.096701f))
        ));

        // Left-hand animations reuse the same keyframe curves but render on OFF_HAND.
        ANIMATION_KEYFRAMES.put("left_sword_to_left", ANIMATION_KEYFRAMES.get("sword_to_left"));
        ANIMATION_KEYFRAMES.put("left_sword_to_right", ANIMATION_KEYFRAMES.get("sword_to_right"));
        ANIMATION_KEYFRAMES.put("left_sword_overhead", ANIMATION_KEYFRAMES.get("sword_overhead"));
        ANIMATION_KEYFRAMES.put("double_sword_overhead", ANIMATION_KEYFRAMES.get("sword_overhead"));
        ANIMATION_KEYFRAMES.put("beast2", ANIMATION_KEYFRAMES.get("sword_to_right"));
        ANIMATION_KEYFRAMES.put("breath_beast2", ANIMATION_KEYFRAMES.get("sword_to_left"));
        ANIMATION_KEYFRAMES.put("sprint", ANIMATION_KEYFRAMES.get("sword_none"));
        ANIMATION_KEYFRAMES.put("sprint_senior", ANIMATION_KEYFRAMES.get("sword_none"));

    }
    


    /**
     * Get keyframes for a specific animation
     * @param animationName The animation name
     * @return List of keyframes, or null if not found
     */
    public static List<FPKeyframe> getKeyframes(String animationName) {
        return ANIMATION_KEYFRAMES.get(animationName);
    }

    /**
     * Check if keyframes exist for an animation
     */
    public static boolean hasKeyframes(String animationName) {
        return ANIMATION_KEYFRAMES.containsKey(animationName);
    }

    /**
     * Find the two keyframes to interpolate between at a given progress
     * @param keyframes List of keyframes
     * @param progress Animation progress (0.0 to 1.0)
     * @return Array of [previous, next] keyframes
     */
    public static FPKeyframe[] findFramePair(List<FPKeyframe> keyframes, float progress) {
        if (keyframes == null || keyframes.isEmpty()) {
            return null;
        }

        FPKeyframe prev = keyframes.get(0);
        for (FPKeyframe next : keyframes) {
            if (next.progress() >= progress) {
                return new FPKeyframe[] {prev, next};
            }
            prev = next;
        }
        // If we're past the last keyframe, return the last frame twice
        return new FPKeyframe[] {prev, prev};
    }

    /**
     * Interpolate between two keyframes
     * @param framePair The [previous, next] keyframe pair
     * @param progress Current animation progress
     * @return Interpolated transform as [translation, rotationQuaternion]
     */
    public static Object[] interpolateKeyframes(FPKeyframe[] framePair, float progress) {
        if (framePair == null || framePair.length != 2) {
            return new Object[] { Vec3.ZERO, new Quaternionf() };
        }

        FPKeyframe prev = framePair[0];
        FPKeyframe next = framePair[1];

        // Local interpolation factor
        float localT;
        if (next.progress() == prev.progress()) {
            localT = 0.0f;
        } else {
            localT = Mth.inverseLerp(progress, prev.progress(), next.progress());
            localT = Mth.clamp(localT, 0.0f, 1.0f);
        }

        // Translation → LERP
        Vec3 translation = prev.translation().lerp(next.translation(), localT);

        // Rotation → SLERP
        Quaternionf rotation = new Quaternionf(prev.rotation())
                .slerp(next.rotation(), localT);

        return new Object[] { translation, rotation };
    }


    /**
     * Register custom keyframes for an animation
     * Allows other mods to add their own animations
     */
    public static void registerKeyframes(String animationName, List<FPKeyframe> keyframes) {
        ANIMATION_KEYFRAMES.put(animationName, keyframes);
    }
}
