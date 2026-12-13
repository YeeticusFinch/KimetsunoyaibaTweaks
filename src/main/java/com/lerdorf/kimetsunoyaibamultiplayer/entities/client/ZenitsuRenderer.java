package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.ZenitsuEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Biped Geo renderer for Zenitsu, using the base mod's Zenitsu texture. */
public class ZenitsuRenderer extends GeoEntityRenderer<ZenitsuEntity> {
    public ZenitsuRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<ZenitsuEntity>() {
            @Override
            public ResourceLocation getModelResource(ZenitsuEntity entity) {
                return ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "geo/biped.geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(ZenitsuEntity entity) {
                if (entity != null && entity.isDemonized()
                    && entity.getDemonizedTextureOverride() != null) {
                    return entity.getDemonizedTextureOverride();
                }
                return ResourceLocation.fromNamespaceAndPath(
                    "kimetsunoyaiba", "textures/entities/zenitsu2.png");
            }

            @Override
            public ResourceLocation getAnimationResource(ZenitsuEntity entity) {
                if (entity != null && entity.isDeadOrDying()) {
                    return ResourceLocation.fromNamespaceAndPath(
                        "kimetsunoyaiba", "animations/biped.animation.json");
                }
                String namespace = entity.getCurrentAnimationNamespace();
                if (namespace == null || namespace.isEmpty()) {
                    namespace = KimetsunoyaibaMultiplayer.MODID;
                }
                return ResourceLocation.fromNamespaceAndPath(namespace, "animations/biped.animation.json");
            }
        });

        this.addRenderLayer(new GeoArmorLayer<>(this));
        this.addRenderLayer(new GeoEquipmentLayer<>(this));
        this.addRenderLayer(new GeoSwordDisplayLayer<>(this));
        this.addRenderLayer(new SkinLayersGeoLayer<>(this));
        this.addRenderLayer(new com.lerdorf.kimetsunoyaibamultiplayer.client.BiokinesesGeoAnchorLayer<>(this));
        this.addRenderLayer(new DemonSlayerDemonEyesLayer<>(this, "geo/biped.geo.json", "animations/biped.animation.json"));
        this.scaleHeight = 1.0F;
        this.scaleWidth = 1.0F;
    }

    @Override
    protected float getDeathMaxRotation(ZenitsuEntity entity) {
        return 0.0F;
    }
}
