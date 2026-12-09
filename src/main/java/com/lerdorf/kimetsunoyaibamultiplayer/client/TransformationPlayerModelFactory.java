package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.HumanoidArm;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Converts Bedrock/GeckoLib geometry into native ModelPart geometry.
 *
 * <p>The resulting model is a real PlayerModel.  Vanilla calls setupAnim on
 * it, and all normal player render layers continue to receive the same model
 * part rotations and arm anchors.</p>
 */
public final class TransformationPlayerModelFactory {
    private static final Map<String, LayerDefinition> MESHES = new ConcurrentHashMap<>();

    private TransformationPlayerModelFactory() {
    }

    public static PlayerModel<AbstractClientPlayer> create(TransformationAppearance appearance,
                                                            int skinIndex,
                                                            boolean slim) {
        ResourceLocation model = appearance.modelForSkin(skinIndex);
        String key = model + "|" + slim;
        LayerDefinition definition = MESHES.computeIfAbsent(key,
            ignored -> loadMesh(model, slim));
        return new PlayerModel<>(definition.bakeRoot(), slim);
    }

    public static void invalidate(ResourceLocation appearanceId) {
        // Model resources may be replaced by a resource pack.  Removing all
        // entries is intentional: a skin can point at a per-skin model.
        MESHES.clear();
    }

    /**
     * Renders one transformed first-person arm.  RenderArmEvent has already
     * applied vanilla's camera/arm placement, so only the native arm part is
     * rendered here; the held item remains vanilla/Punchy-owned.
     */
    public static void renderFirstPersonArm(PlayerModel<AbstractClientPlayer> model,
                                            AbstractClientPlayer player,
                                            HumanoidArm arm,
                                            PoseStack poseStack,
                                            MultiBufferSource buffers,
                                            int packedLight,
                                            ResourceLocation texture,
                                            float scale) {
        model.setupAnim(player, 0.0F, 0.0F, 0.0F,
            player.getYRot(), player.getXRot());
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        // Match the native player renderer's texture pipeline. In particular,
        // entitySolid() drops transparent skin pixels used by several
        // transformation textures in first person.
        RenderType renderType = model.renderType(texture);
        (arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm).render(
            poseStack, buffers.getBuffer(renderType), packedLight,
            OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    private static LayerDefinition loadMesh(ResourceLocation location, boolean slim) {
        try {
            Resource resource = Minecraft.getInstance().getResourceManager()
                .getResource(location).orElseThrow();
            try (Reader reader = resource.openAsReader()) {
                JsonObject document = JsonParser.parseReader(reader).getAsJsonObject();
                JsonArray geometries = GsonHelper.getAsJsonArray(document, "minecraft:geometry");
                if (geometries.size() == 0) {
                    throw new JsonParseException("No minecraft:geometry entries");
                }
                JsonObject geometry = geometries.get(0).getAsJsonObject();
                JsonObject description = GsonHelper.getAsJsonObject(geometry, "description");
                int textureWidth = GsonHelper.getAsInt(description, "texture_width", 64);
                int textureHeight = GsonHelper.getAsInt(description, "texture_height", 64);
                return buildMesh(geometry, textureWidth, textureHeight, slim);
            }
        } catch (Exception exception) {
            System.err.println("[KnY-MP] Failed to convert transformation model "
                + location + ": " + exception);
            return fallbackMesh(slim);
        }
    }

    private static LayerDefinition fallbackMesh(boolean slim) {
        return LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(0.0F), slim),
            64, 64);
    }

    private static LayerDefinition buildMesh(JsonObject geometry, int textureWidth,
                                             int textureHeight, boolean slim) {
        MeshDefinition mesh = PlayerModel.createMesh(new CubeDeformation(0.0F), slim);
        PartDefinition root = mesh.getRoot();

        // PlayerModel owns these parts and uses them for skin layers.  Full
        // transformation geometry must not leave the vanilla mesh behind.
        for (String name : List.of("head", "hat", "body", "jacket", "right_arm",
            "right_sleeve", "left_arm", "left_sleeve", "right_leg", "right_pants",
            "left_leg", "left_pants", "ear", "cloak")) {
            root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
        }

        Map<String, Bone> bones = readBones(GsonHelper.getAsJsonArray(geometry, "bones"));
        Set<String> built = new HashSet<>();
        for (String anchor : List.of("head", "body", "right_arm", "left_arm",
            "right_leg", "left_leg")) {
            Bone bone = bones.get(anchor);
            PartPose pose = anchorPose(anchor, bone);
            PartDefinition anchorPart = root.addOrReplaceChild(anchor,
                CubeListBuilder.create(), pose);
            if (bone != null) {
                buildBone(anchorPart, bone, anchor, anchor, textureWidth, textureHeight,
                    bones, built);
            }
        }

        // Non-standard bones (hair, horns, tails, etc.) remain attached to the
        // closest humanoid anchor instead of being silently discarded.
        for (Bone bone : bones.values()) {
            if (built.contains(bone.name)) {
                continue;
            }
            String anchor = anchorFor(bone.name);
            PartDefinition anchorPart = root.getChild(anchor);
            buildBone(anchorPart, bone, bone.name, anchor, textureWidth, textureHeight,
                bones, built);
        }

        return LayerDefinition.create(mesh, textureWidth, textureHeight);
    }

    private static Map<String, Bone> readBones(JsonArray jsonBones) {
        Map<String, Bone> result = new HashMap<>();
        for (JsonElement element : jsonBones) {
            JsonObject json = element.getAsJsonObject();
            String name = GsonHelper.getAsString(json, "name");
            result.put(name, new Bone(name,
                GsonHelper.getAsString(json, "parent", null),
                vector(json, "pivot", new float[] {0.0F, 0.0F, 0.0F}),
                vector(json, "rotation", new float[] {0.0F, 0.0F, 0.0F}),
                GsonHelper.getAsFloat(json, "inflate", 0.0F),
                GsonHelper.getAsJsonArray(json, "cubes", new JsonArray())));
        }
        return result;
    }

    private static void buildBone(PartDefinition parentPart, Bone bone, String partName,
                                  String anchor, int textureWidth, int textureHeight,
                                  Map<String, Bone> bones, Set<String> built) {
        if (bone == null || built.contains(bone.name)) {
            return;
        }
        built.add(bone.name);

        float[] nativePivot = bone.name.equals(anchor)
            ? nativePivot(anchor, bone)
            : nativePivot(bone.pivot);
        float[] parentPivot = bone.name.equals(anchor)
            ? nativePivot
            : effectivePivot(parentPartName(bone.parent, bones), anchor, bones);

        CubeListBuilder normalCubes = CubeListBuilder.create();
        List<RotatedCube> rotatedCubes = new ArrayList<>();
        int cubeIndex = 0;
        for (JsonElement element : bone.cubes) {
            JsonObject cube = element.getAsJsonObject();
            float[] origin = vector(cube, "origin", new float[] {0.0F, 0.0F, 0.0F});
            float[] size = vector(cube, "size", new float[] {0.0F, 0.0F, 0.0F});
            float inflate = GsonHelper.getAsFloat(cube, "inflate", bone.inflate);
            float[] cubePivot = cube.has("pivot")
                ? vector(cube, "pivot", bone.pivot)
                : null;
            float[] cubeRotation = vector(cube, "rotation", new float[] {0.0F, 0.0F, 0.0F});
            int[] uv = readUv(cube);
            int u = uv[0];
            int v = uv[1];

            float[] nativeOrigin = nativeCubeOrigin(origin, size);
            float[] nativeCubePivot = cubePivot == null
                ? nativePivot
                : nativePivot(cubePivot);
            float localX = nativeOrigin[0] - nativePivot[0];
            float localY = nativeOrigin[1] - nativePivot[1];
            float localZ = nativeOrigin[2] - nativePivot[2];
            float cubeLocalX = nativeOrigin[0] - nativeCubePivot[0];
            float cubeLocalY = nativeOrigin[1] - nativeCubePivot[1];
            float cubeLocalZ = nativeOrigin[2] - nativeCubePivot[2];
            boolean rotated = Math.abs(cubeRotation[0]) > 0.001F
                || Math.abs(cubeRotation[1]) > 0.001F
                || Math.abs(cubeRotation[2]) > 0.001F;
            boolean mirror = GsonHelper.getAsBoolean(cube, "mirror", false);
            CubeListBuilder cubeBuilder = CubeListBuilder.create();
            if (mirror) {
                cubeBuilder.mirror();
            }
            cubeBuilder.texOffs(u, v).addBox(
                cubeLocalX, cubeLocalY, cubeLocalZ, size[0], size[1], size[2],
                new CubeDeformation(inflate));
            if (rotated) {
                String cubeName = partName + "$cube" + cubeIndex++;
                rotatedCubes.add(new RotatedCube(cubeName, cubeBuilder, nativeCubePivot,
                    cubeRotation));
            } else {
                if (mirror) {
                    normalCubes.mirror();
                }
                normalCubes.texOffs(u, v).addBox(
                    localX, localY, localZ, size[0], size[1], size[2],
                    new CubeDeformation(inflate));
                if (mirror) {
                    normalCubes.mirror(false);
                }
            }
        }

        PartDefinition thisPart;
        if (bone.name.equals(anchor)) {
            // The anchor was created with a neutral pose.  Add this bone's
            // geometry as a child at its native pivot without changing the
            // PlayerModel anchor itself.
            thisPart = parentPart.addOrReplaceChild(partName + "$geometry",
                normalCubes, PartPose.offset(
                    nativePivot[0] - parentPivot[0],
                    nativePivot[1] - parentPivot[1],
                    nativePivot[2] - parentPivot[2]));
        } else {
            thisPart = parentPart.addOrReplaceChild(partName, normalCubes,
                PartPose.offsetAndRotation(
                    nativePivot[0] - parentPivot[0],
                    nativePivot[1] - parentPivot[1],
                    nativePivot[2] - parentPivot[2],
                    (float) Math.toRadians(-bone.rotation[0]),
                    (float) Math.toRadians(-bone.rotation[1]),
                (float) Math.toRadians(bone.rotation[2])));
        }

        for (RotatedCube cube : rotatedCubes) {
            thisPart.addOrReplaceChild(cube.name(), cube.builder(),
                PartPose.offsetAndRotation(
                    cube.pivot()[0] - nativePivot[0],
                    cube.pivot()[1] - nativePivot[1],
                    cube.pivot()[2] - nativePivot[2],
                    (float) Math.toRadians(-cube.rotation()[0]),
                    (float) Math.toRadians(-cube.rotation()[1]),
                    (float) Math.toRadians(cube.rotation()[2])));
        }

        for (Bone child : bones.values()) {
            if (bone.name.equals(child.parent) && anchorFor(child.name).equals(anchor)) {
                buildBone(thisPart, child, child.name, anchor, textureWidth, textureHeight,
                    bones, built);
            }
        }
    }

    private static PartPose anchorPose(String anchor, Bone bone) {
        if (bone == null) {
            return PartPose.ZERO;
        }
        float[] pivot = nativePivot(anchor, bone);
        return PartPose.offsetAndRotation(pivot[0], pivot[1], pivot[2],
            (float) Math.toRadians(-bone.rotation[0]),
            (float) Math.toRadians(-bone.rotation[1]),
            (float) Math.toRadians(bone.rotation[2]));
    }

    private static float[] nativePivot(String anchor, Bone bone) {
        float[] pivot = nativePivot(bone.pivot);
        // The root body pivot is part of Bedrock's coordinate convention.  The
        // native PlayerModel body anchor is already at the required origin.
        if ("body".equals(anchor)) {
            return new float[] {0.0F, 0.0F, 0.0F};
        }
        return pivot;
    }

    private static float[] nativePivot(String boneName, Map<String, Bone> bones) {
        Bone bone = bones.get(boneName);
        return bone == null ? new float[] {0.0F, 0.0F, 0.0F} : nativePivot(bone.pivot);
    }

    private static float[] effectivePivot(String boneName, String anchor,
                                          Map<String, Bone> bones) {
        Bone bone = bones.get(boneName);
        if (bone == null) {
            return new float[] {0.0F, 0.0F, 0.0F};
        }
        return boneName.equals(anchor) ? nativePivot(anchor, bone) : nativePivot(bone.pivot);
    }

    private static String parentPartName(String parent, Map<String, Bone> bones) {
        return parent == null || !bones.containsKey(parent) ? "" : parent;
    }

    private static float[] nativePivot(float[] pivot) {
        return new float[] {pivot[0], 24.0F - pivot[1], pivot[2]};
    }

    private static float[] nativeCubeOrigin(float[] origin, float[] size) {
        return new float[] {origin[0], 24.0F - origin[1] - size[1], origin[2]};
    }

    private static String anchorFor(String name) {
        String normalized = name.toLowerCase(java.util.Locale.ROOT);
        if (normalized.contains("head") || normalized.contains("hair")
            || normalized.contains("face") || normalized.contains("eye")) {
            return "head";
        }
        if (normalized.contains("right_arm") || normalized.contains("rightarm")
            || normalized.contains("right_hand")) {
            return "right_arm";
        }
        if (normalized.contains("left_arm") || normalized.contains("leftarm")
            || normalized.contains("left_hand")) {
            return "left_arm";
        }
        if (normalized.contains("right_leg") || normalized.contains("rightleg")
            || normalized.contains("right_foot") || normalized.contains("right_boot")) {
            return "right_leg";
        }
        if (normalized.contains("left_leg") || normalized.contains("leftleg")
            || normalized.contains("left_foot") || normalized.contains("left_boot")) {
            return "left_leg";
        }
        return "body";
    }

    /**
     * Bedrock geometry supports both the compact form ({@code [u, v]}) and a
     * per-face UV object.  Native CubeListBuilder uses one rectangular UV
     * origin for all faces, so use the north face as the closest equivalent
     * when a per-face mapping is supplied.  Most importantly, do not reject
     * the whole mesh just because the resource uses the latter form.
     */
    private static int[] readUv(JsonObject cube) {
        JsonElement element = cube.get("uv");
        if (element == null || element.isJsonNull()) {
            return new int[] {0, 0};
        }

        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            if (array.size() >= 2) {
                return new int[] {array.get(0).getAsInt(), array.get(1).getAsInt()};
            }
            return new int[] {0, 0};
        }

        if (element.isJsonObject()) {
            JsonObject faces = element.getAsJsonObject();
            JsonElement north = faces.get("north");
            if (north == null) {
                for (Map.Entry<String, JsonElement> face : faces.entrySet()) {
                    north = face.getValue();
                    break;
                }
            }
            if (north != null && north.isJsonObject()) {
                JsonElement faceUv = north.getAsJsonObject().get("uv");
                if (faceUv != null && faceUv.isJsonArray()) {
                    JsonArray array = faceUv.getAsJsonArray();
                    if (array.size() >= 2) {
                        return new int[] {array.get(0).getAsInt(), array.get(1).getAsInt()};
                    }
                }
            }
        }

        return new int[] {0, 0};
    }

    private static float[] vector(JsonObject object, String key, float[] fallback) {
        JsonArray array = GsonHelper.getAsJsonArray(object, key, null);
        if (array == null || array.size() < 3) {
            return fallback.clone();
        }
        return new float[] {array.get(0).getAsFloat(), array.get(1).getAsFloat(),
            array.get(2).getAsFloat()};
    }

    private record Bone(String name, String parent, float[] pivot, float[] rotation,
                        float inflate,
                        JsonArray cubes) {
    }

    private record RotatedCube(String name, CubeListBuilder builder, float[] pivot,
                               float[] rotation) {
    }
}
