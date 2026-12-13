package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.TamayoEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Tamayo renderer using the mod's dedicated model and texture resources. */
public class TamayoRenderer extends GeoEntityRenderer<TamayoEntity> {
    public TamayoRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<TamayoEntity>() {
            @Override
            public ResourceLocation getModelResource(TamayoEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, "geo/biped_tamayo.geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(TamayoEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, "textures/entity/tamayo.png");
            }

            @Override
            public ResourceLocation getAnimationResource(TamayoEntity entity) {
                return ResourceLocation.fromNamespaceAndPath(
                    KimetsunoyaibaMultiplayer.MODID, "animations/biped.animation.json");
            }
        });
        this.addRenderLayer(new GeoEquipmentLayer<>(this));
        this.addRenderLayer(new AlliedDemonEyesLayer<>(
            this,
            ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "geo/biped_tamayo.geo.json"),
            ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "textures/entity/tamayo_eyes.png"),
            ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "animations/biped.animation.json")
        ));
        this.scaleHeight = 1.0F;
        this.scaleWidth = 1.0F;
    }
}
