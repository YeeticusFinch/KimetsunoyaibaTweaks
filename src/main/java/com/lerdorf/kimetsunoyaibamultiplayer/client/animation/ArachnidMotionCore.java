package com.lerdorf.kimetsunoyaibamultiplayer.client.animation;

/**
 * Procedural animation state for ONE wearer. This class does not sample Minecraft
 * or register events. Its owner must update it exactly once per CLIENT tick with
 * that tick's actual position displacement, and only read sample() while rendering.
 *
 * Input movement is in blocks per tick. Angles returned here are animation-JSON
 * degrees, not GeoBone radians. Target bounce/extend come from the owner's existing
 * gameplay/landing state. Do not call update() from a MoLang value supplier.
 */
public final class ArachnidMotionCore {
    private static final double DT = 1.0 / 20.0;
    private static final double MIN_MOVEMENT = 0.001;
    private static final double SPEED_RESPONSE = 0.10;
    private static final double MOVEMENT_RESPONSE = 0.08;
    private static final double TILT_RESPONSE = 0.12;
    private static final double BOUNCE_RESPONSE = 0.10;

    private final double referenceSpeed;
    private final double maxTiltDegrees;

    private Frame previous = Frame.ZERO;
    private Frame current = Frame.ZERO;

    /** 0.22 is an adjustable reference speed, not a required Minecraft constant. */
    public ArachnidMotionCore() {
        this(0.22, 35.0);
    }

    public ArachnidMotionCore(double referenceSpeed, double maxTiltDegrees) {
        if (!Double.isFinite(referenceSpeed) || referenceSpeed <= 0.0
                || !Double.isFinite(maxTiltDegrees) || maxTiltDegrees < 0.0) {
            throw new IllegalArgumentException("Invalid animation tuning values");
        }

        this.referenceSpeed = referenceSpeed;
        this.maxTiltDegrees = maxTiltDegrees;
    }

    /**
     * Call once per client tick after measuring displacement. On first observation,
     * teleport, dimension change, or a gap in sampling, reseed the owner's position
     * cache and call reset() instead of interpreting the gap as one tick of motion.
     */
    public void update(double dx, double dy, double dz, double bodyYawDegrees,
                       boolean onGround, double targetBounce, double targetExtend) {
        previous = current;

        double yaw = Math.toRadians(bodyYawDegrees);
        double forward = -dx * Math.sin(yaw) + dz * Math.cos(yaw);
        double side = -dx * Math.cos(yaw) - dz * Math.sin(yaw);
        double up = dy;
        double h2 = forward * forward + side * side;
        double horizontal = Math.sqrt(h2);

        double targetRate = horizontal > MIN_MOVEMENT
                ? horizontal / referenceSpeed : 0.0;
        double rate = smooth(current.playbackRate(), targetRate, SPEED_RESPONSE);

        // Exponential smoothing approaches zero asymptotically; snap the tiny tail.
        if (targetRate == 0.0 && rate < 0.0001) {
            rate = 0.0;
        }

        double targetPitch = 0.0;
        double targetRoll = 0.0;

        // This is a movement-derived slope estimate, not a terrain-plane solver.
        // Grounding excludes ordinary jump/fall trajectories from the estimate.
        if (onGround && horizontal > MIN_MOVEMENT) {
            targetPitch = clamp(-Math.toDegrees(Math.atan2(up * forward, h2)),
                    -maxTiltDegrees, maxTiltDegrees);
            targetRoll = clamp(Math.toDegrees(Math.atan2(up * side, h2)),
                    -maxTiltDegrees, maxTiltDegrees);
        }

        // Preserve the existing narrow-hallway compression target while
        // constraining landing extension to its 0.8 maximum.
        targetExtend = clamp(targetExtend, -0.6, 0.8);
        double extendResponse = targetExtend > current.extend() ? 0.04 : 0.18;

        current = new Frame(
                current.gaitTime() + rate * DT,
                rate,
                smooth(current.forwardSpeed(), forward, MOVEMENT_RESPONSE),
                smooth(current.sideSpeed(), side, MOVEMENT_RESPONSE),
                smooth(current.upSpeed(), up, MOVEMENT_RESPONSE),
                smooth(current.bodyPitch(), targetPitch, TILT_RESPONSE),
                smooth(current.bodyRoll(), targetRoll, TILT_RESPONSE),
                smooth(current.bounce(), targetBounce, BOUNCE_RESPONSE),
                smooth(current.extend(), targetExtend, extendResponse));
    }

    /** A pure read: repeated calls never advance phase, resample, or smooth again. */
    public Frame sample(double partialTick) {
        double t = clamp(partialTick, 0.0, 1.0);

        return new Frame(
                lerp(previous.gaitTime(), current.gaitTime(), t),
                lerp(previous.playbackRate(), current.playbackRate(), t),
                lerp(previous.forwardSpeed(), current.forwardSpeed(), t),
                lerp(previous.sideSpeed(), current.sideSpeed(), t),
                lerp(previous.upSpeed(), current.upSpeed(), t),
                lerp(previous.bodyPitch(), current.bodyPitch(), t),
                lerp(previous.bodyRoll(), current.bodyRoll(), t),
                lerp(previous.bounce(), current.bounce(), t),
                lerp(previous.extend(), current.extend(), t));
    }

    public void reset() {
        previous = current = Frame.ZERO;
    }

    public double getReferenceSpeed() {
        return referenceSpeed;
    }

    /** Use this when the existing landing detector captures the actual drop. */
    public static double landingPeak(double dropBlocks) {
        return dropBlocks >= 20.0 ? 0.8 : dropBlocks >= 10.0 ? 0.4 : 0.0;
    }

    private static double smooth(double value, double target, double responseSeconds) {
        return value + (target - value) * (1.0 - Math.exp(-DT / responseSeconds));
    }

    private static double lerp(double from, double to, double t) {
        return from + (to - from) * t;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public record Frame(double gaitTime, double playbackRate,
                        double forwardSpeed, double sideSpeed, double upSpeed,
                        double bodyPitch, double bodyRoll,
                        double bounce, double extend) {
        private static final Frame ZERO = new Frame(0, 0, 0, 0, 0, 0, 0, 0, 0);
    }
}
