package com.lerdorf.kimetsunoyaibamultiplayer.api;

/**
 * Injury state for one of a biped's bones.
 *
 * The numeric order is intentional: higher values are healthier and satisfy
 * more ability requirements.
 */
public enum BoneStatus {
    SEVERED(0),
    INCAPACITATED(1),
    BROKEN(2),
    DISLOCATED(3),
    INJURED(4),
    HEALTHY(5);

    private final int value;

    BoneStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static BoneStatus fromValue(int value) {
        int clamped = Math.max(SEVERED.value, Math.min(HEALTHY.value, value));
        for (BoneStatus status : values()) {
            if (status.value == clamped) {
                return status;
            }
        }
        return HEALTHY;
    }
}
