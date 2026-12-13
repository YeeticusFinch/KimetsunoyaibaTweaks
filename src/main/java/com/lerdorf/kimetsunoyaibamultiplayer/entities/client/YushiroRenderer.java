package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.YushiroEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Yushiro renderer using the mod's dedicated model and texture resources. */
public class YushiroRenderer extends GeoEntityRenderer<YushiroEntity> {
    public YushiroRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<YushiroEntity>() {
            @Override
            public ResourceLocation getModelResource(YushiroEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, "geo/biped_yushiro.json");
            }

            @Override
            public ResourceLocation getTextureResource(YushiroEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, "textures/entity/yushiro.png");
            }

            @Override
            public ResourceLocation getAnimationResource(YushiroEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, "animations/biped.animation.json");
            }
        });
        this.addRenderLayer(new GeoEquipmentLayer<>(this));
        this.addRenderLayer(new SkinLayersGeoLayer<>(this));
        this.addRenderLayer(new AlliedDemonEyesLayer<>(
            this,
            ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "geo/biped_yushiro.json"),
            ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "textures/entity/yushiro_eyes.png"),
            ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "animations/biped.animation.json")
        ));
        this.scaleHeight = 1.0F;
        this.scaleWidth = 1.0F;
    }
}
