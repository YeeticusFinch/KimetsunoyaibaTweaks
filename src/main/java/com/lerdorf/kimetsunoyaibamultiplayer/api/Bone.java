package com.lerdorf.kimetsunoyaibamultiplayer.api;

/**
 * Biped bones tracked by the injury system.
 */
public enum Bone {
    HEAD("head"),
    BODY("body"),
    RIGHT_ARM("right_arm"),
    LEFT_ARM("left_arm"),
    RIGHT_LEG("right_leg"),
    LEFT_LEG("left_leg");

    private final String nbtKey;

    Bone(String nbtKey) {
        this.nbtKey = nbtKey;
    }

    public String getNbtKey() {
        return nbtKey;
    }
}
