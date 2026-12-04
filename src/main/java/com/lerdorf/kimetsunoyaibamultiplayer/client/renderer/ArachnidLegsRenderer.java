package com.lerdorf.kimetsunoyaibamultiplayer.client.renderer;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * Renderer for arachnid legs. The item is equipped in the legs slot, but the
 * model's root is attached to the humanoid torso bone.
 */
public class ArachnidLegsRenderer extends GeoArmorRenderer<ArachnidLegsItem> {
    public ArachnidLegsRenderer() {
        super(new Model());
    }

    @Override
    public GeoBone getBodyBone() {
        return getGeoModel().getBone("armorBody").orElse(null);
    }

    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot currentSlot) {
        if (currentSlot == EquipmentSlot.LEGS) {
            // The spider model is intentionally rooted at armorBody and has
            // no armorLeftLeg/armorRightLeg bones.
            setAllBonesVisible(true);
            return;
        }
        super.applyBoneVisibilityBySlot(currentSlot);
    }

    private static final class Model extends GeoModel<ArachnidLegsItem> {
        @Override
        public ResourceLocation getModelResource(ArachnidLegsItem item) {
            return ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID,
                "geo/arachnid_legs.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(ArachnidLegsItem item) {
            return ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID,
                "textures/armor/arachnid_legs.png");
        }

        @Override
        public ResourceLocation getAnimationResource(ArachnidLegsItem item) {
            return ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID,
                "animations/arachnid_legs.animation.json");
        }
    }
}
