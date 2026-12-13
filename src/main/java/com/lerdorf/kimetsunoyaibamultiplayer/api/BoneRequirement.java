package com.lerdorf.kimetsunoyaibamultiplayer.api;

import java.util.List;

/**
 * Minimum status required on one bone to use an ability.
 */
public record BoneRequirement(Bone bone, int minimumStatus) {
    public BoneRequirement {
        if (bone == null) {
            throw new IllegalArgumentException("bone cannot be null");
        }
        minimumStatus = Math.max(BoneStatus.SEVERED.getValue(),
            Math.min(BoneStatus.HEALTHY.getValue(), minimumStatus));
    }

    public BoneRequirement(Bone bone, BoneStatus minimumStatus) {
        this(bone, minimumStatus == null
            ? BoneStatus.BROKEN.getValue() : minimumStatus.getValue());
    }

    public static BoneRequirement defaultRightArm() {
        return new BoneRequirement(Bone.RIGHT_ARM, BoneStatus.BROKEN);
    }

    public static List<BoneRequirement> defaults() {
        return List.of(defaultRightArm());
    }
}
