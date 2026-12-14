package com.lerdorf.kimetsunoyaibamultiplayer.client;

import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Client-side visual data for a player transformation.
 *
 * <p>The model is a GeckoLib Bedrock geometry resource.  It is converted to a
 * native {@code PlayerModel} by {@link TransformationPlayerModelFactory}; it
 * is never rendered as an entity.</p>
 */
public record TransformationAppearance(
    ResourceLocation id,
    ResourceLocation model,
    List<ResourceLocation> textures,
    float scale,
    Map<Integer, ResourceLocation> skinModels,
    Map<Integer, Float> skinScales
) {
    public TransformationAppearance {
        if (id == null || model == null) {
            throw new IllegalArgumentException("Transformation appearance id and model are required");
        }
        textures = textures == null ? List.of() : List.copyOf(textures);
        skinModels = skinModels == null ? Map.of() : Map.copyOf(skinModels);
        skinScales = skinScales == null ? Map.of() : Map.copyOf(skinScales);
        if (scale <= 0.0F || !Float.isFinite(scale)) {
            throw new IllegalArgumentException("Transformation appearance scale must be positive");
        }
        for (Float skinScale : skinScales.values()) {
            if (skinScale == null || skinScale <= 0.0F || !Float.isFinite(skinScale)) {
                throw new IllegalArgumentException("Transformation skin scale must be positive");
            }
        }
    }

    public TransformationAppearance(ResourceLocation id, ResourceLocation model,
                                     List<ResourceLocation> textures, float scale) {
        this(id, model, textures, scale, Collections.emptyMap(), Collections.emptyMap());
    }

    public TransformationAppearance(ResourceLocation id, ResourceLocation model,
                                     List<ResourceLocation> textures, float scale,
                                     Map<Integer, ResourceLocation> skinModels) {
        this(id, model, textures, scale, skinModels, Collections.emptyMap());
    }

    public ResourceLocation modelForSkin(int skinIndex) {
        return skinModels.getOrDefault(Math.max(0, skinIndex), model);
    }

    public float scaleForSkin(int skinIndex) {
        return skinScales.getOrDefault(Math.max(0, skinIndex), scale);
    }

    public ResourceLocation textureForSkin(int skinIndex) {
        if (textures.isEmpty()) {
            return null;
        }
        return textures.get(Math.min(Math.max(0, skinIndex), textures.size() - 1));
    }
}
