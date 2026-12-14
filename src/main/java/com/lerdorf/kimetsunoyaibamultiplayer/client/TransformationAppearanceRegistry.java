package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry for visual transformations.  Server-side transformation IDs remain
 * namespaced entity IDs; this registry only describes their client appearance.
 */
public final class TransformationAppearanceRegistry {
    private static final Map<ResourceLocation, TransformationAppearance> APPEARANCES =
        new ConcurrentHashMap<>();

    private TransformationAppearanceRegistry() {
    }

    public static void register(TransformationAppearance appearance) {
        APPEARANCES.put(appearance.id(), appearance);
        TransformationPlayerModelFactory.invalidate(appearance.id());
    }

    public static TransformationAppearance get(ResourceLocation id) {
        return id == null ? null : APPEARANCES.get(id);
    }

    public static List<ResourceLocation> ids() {
        return new ArrayList<>(APPEARANCES.keySet());
    }

    /**
     * Registers the appearances shipped by this mod.  Base-mod resources are
     * deliberately represented by resource locations and are only read when
     * the base mod is present.
     */
    public static void registerDefaults() {
        String own = KimetsunoyaibaMultiplayer.MODID;
        register("kanroji", "geo/biped_kanroji.geo.json", 0.95F,
            "textures/entity/kanroji.png", "textures/entity/oni_kanroji.png");
        register("muichiro", "geo/biped.geo.json", 0.8F,
            "textures/entity/tokito.png");
        register("daughter", "geo/biped_female_2.geo.json", 0.85F,
            "textures/entity/daughter.png", "textures/entity/ryoko.png");
        register("demon_slayer", "geo/biped.geo.json", 1.0F,
            numberedTextures(own, "textures/entity/mob_slayer_", 1, 6));
        register("demon_slayer_female", "geo/biped_female.geo.json", 1.0F,
            numberedTextures(own, "textures/entity/slayer_female_", 1, 9));
        register("kanae", "kimetsunoyaiba:geo/biped_kanae.geo.json", 1.0F,
            "kimetsunoyaiba:textures/entities/kanae.png", "textures/entity/oni_kanae.png");
        register("kanawo", "kimetsunoyaiba:geo/biped_kanawo.geo.json", 1.0F,
            "kimetsunoyaiba:textures/entities/kanawo.png", "textures/entity/oni_kanawo.png");
        register("kazumi", "geo/biped_civilian.geo.json", 1.0F,
            "textures/entity/kazumi.png");
        register("kiriya", "geo/biped_ubuyashiki_kid.geo.json", 1.0F,
            "textures/entity/kiriya.png");
        register("kiyoshi", "geo/biped_civilian.geo.json", 1.0F,
            "textures/entity/kiyoshi.png");
        register("kyogai", "geo/biped_kyogai.geo.json", 1.0F,
            "textures/entity/kyogai.png");
        register("rui", "geo/biped_rui.geo.json", 1.0F,
            "textures/entity/oni_rui.png");
        register("mother", "geo/biped_female_2.geo.json", 1.0F,
            "textures/entity/mother.png");
        register("rui_father", "geo/rui_father.geo.json", 1.30F,
            "textures/entity/rui_father.png", "textures/entity/rui_father_molted.png");
        registerNezuko();
        register("tamayo", "geo/biped_tamayo.geo.json", 1.0F,
            "textures/entity/tamayo.png");
        register("yushiro", "geo/biped_yushiro.json", 1.0F,
            "textures/entity/yushiro.png");
        register("zenitsu", "kimetsunoyaiba:geo/biped.geo.json", 1.0F,
            "kimetsunoyaiba:textures/entities/zenitsu2.png");
        register("inosuke", "geo/biped_inosuke.geo.json", 1.0F,
            "textures/entity/inosuke.png");

        // The named demon variants share the native biped mesh and differ only
        // by skin in the source entity renderers.
        register("demon_ari", "geo/biped_demon_0.geo.json", 1.0F,
            "textures/entity/demon_ari.png");
        register("demon_efe", "geo/biped_demon_0.geo.json", 1.0F,
            "textures/entity/demon_efe.png");
        register("demon_kai", "geo/biped_demon_0.geo.json", 1.0F,
            "textures/entity/demon_kai.png");
        register("demon_makena", "geo/biped_demon_0.geo.json", 1.0F,
            "textures/entity/demon_makena.png");
        register("demon_noor", "geo/biped_demon_0.geo.json", 1.0F,
            "textures/entity/demon_noor.png");
        register("demon_sunny", "geo/biped_demon_0.geo.json", 1.0F,
            "textures/entity/demon_sunny.png");
        register("demon_zuri", "geo/biped_demon_0.geo.json", 1.0F,
            "textures/entity/demon_zuri.png");
        register("demon_pillager", "geo/biped_pillager.geo.json", 1.0F,
            "textures/entity/demon_pillager.png");
        register("demon_villager", "geo/biped_villager.geo.json", 1.0F,
            "textures/entity/demon_villager.png");
        register("demon_vindicator", "geo/biped_pillager.geo.json", 1.0F,
            "textures/entity/demon_pillager.png");

        // Base-mod transformations use the same resource locations as the
        // base renderer.  The entity IDs do not always match their dynamic
        // texture names (for example, the Akaza entity uses oni_akaza2.png).
        // Keeping these registrations data-only means this mod still loads
        // when the optional base mod is absent.
        registerBase("inosuke", "inosuke");
        registerBase("muzan", "oni_muzan");
        registerBase("muzan_2", "oni_muzan2");
        registerBase("akaza", "oni_akaza2");
        registerBase("doma", "oni_doma");
        registerBase("kokushibo", "oni_kokushibo");
        registerBase("gyutaro", "oni_gyutaro");
        registerBase("tanjiro", "tanjiro");
        registerBase("tanjiro_demon", "oni_tanjiro");
    }

    private static void register(String path, String model, float scale, String... textures) {
        List<ResourceLocation> parsedTextures = new ArrayList<>();
        for (String texture : textures) {
            parsedTextures.add(texture.contains(":")
                ? ResourceLocation.parse(texture)
                : ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, texture));
        }
        register(path, model, scale, parsedTextures);
    }

    private static void register(String path, String model, float scale,
                                 List<ResourceLocation> textures) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
            KimetsunoyaibaMultiplayer.MODID, path);
        ResourceLocation modelId = model.contains(":")
            ? ResourceLocation.parse(model)
            : ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, model);
        register(new TransformationAppearance(id, modelId, textures, scale));
    }

    private static List<ResourceLocation> numberedTextures(String namespace, String prefix,
                                                            int first, int last) {
        List<ResourceLocation> result = new ArrayList<>();
        for (int index = first; index <= last; index++) {
            result.add(ResourceLocation.fromNamespaceAndPath(namespace, prefix + index + ".png"));
        }
        return result;
    }

    private static void register(String path, String model, float scale,
                                 ResourceLocation... textures) {
        register(path, model, scale, List.of(textures));
    }

    private static void registerBase(String path, String textureName) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaiba", path);
        ResourceLocation model = ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaiba", "geo/biped.geo.json");
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaiba", "textures/entities/" + textureName + ".png");
        register(new TransformationAppearance(id, model, List.of(texture), 1.0F));
    }

    private static void registerNezuko() {
        String namespace = KimetsunoyaibaMultiplayer.MODID;
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, "nezuko");
        ResourceLocation normalModel = ResourceLocation.fromNamespaceAndPath(
            namespace, "geo/nezuko.geo.json");
        ResourceLocation smallModel = ResourceLocation.fromNamespaceAndPath(
            namespace, "geo/nezuko_small.geo.json");
        ResourceLocation awakenedModel = ResourceLocation.fromNamespaceAndPath(
            namespace, "geo/nezuko_awakened.geo.json");

        register(new TransformationAppearance(
            id,
            normalModel,
            List.of(
                ResourceLocation.fromNamespaceAndPath(namespace, "textures/entity/nezuko.png"),
                ResourceLocation.fromNamespaceAndPath(namespace, "textures/entity/nezuko_small.png"),
                ResourceLocation.fromNamespaceAndPath(namespace, "textures/entity/nezuko_awakened.png")
            ),
            0.85F,
            Map.of(1, smallModel, 2, awakenedModel),
            Map.of(1, 0.50F, 2, 1.0F)
        ));
    }
}
