package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.InosukeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** GeckoLib renderer for the mod's Inosuke entity. */
public class InosukeRenderer extends GeoEntityRenderer<InosukeEntity> {
    public InosukeRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<InosukeEntity>() {
            @Override
            public ResourceLocation getModelResource(InosukeEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, "geo/biped_inosuke.geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(InosukeEntity entity) {
                if (entity != null && entity.isDemonized()
                    && entity.getDemonizedTextureOverride() != null) {
                    return entity.getDemonizedTextureOverride();
                }
                return ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, "textures/entity/inosuke.png");
            }

            @Override
            public ResourceLocation getAnimationResource(InosukeEntity entity) {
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
        this.addRenderLayer(new DemonSlayerDemonEyesLayer<>(this, "geo/biped_inosuke.geo.json",
            "animations/biped.animation.json"));
    }

    @Override
    protected float getDeathMaxRotation(InosukeEntity entity) {
        return 0.0F;
    }
}
