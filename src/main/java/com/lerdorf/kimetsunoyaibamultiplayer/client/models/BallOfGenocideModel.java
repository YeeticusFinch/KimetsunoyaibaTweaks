package com.lerdorf.kimetsunoyaibamultiplayer.client.models;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BallOfGenocideEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** GeckoLib model for Titanic Globe, Ball of Genocide. */
public final class BallOfGenocideModel extends GeoModel<BallOfGenocideEntity> {
    @Override
    public ResourceLocation getModelResource(BallOfGenocideEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
            KimetsunoyaibaMultiplayer.MODID, "geo/ball_of_genocide.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BallOfGenocideEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
            KimetsunoyaibaMultiplayer.MODID, "textures/entity/ball_of_genocide.png");
    }

    @Override
    public ResourceLocation getAnimationResource(BallOfGenocideEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
            KimetsunoyaibaMultiplayer.MODID, "animations/ball_of_genocide.animation.json");
    }
}
