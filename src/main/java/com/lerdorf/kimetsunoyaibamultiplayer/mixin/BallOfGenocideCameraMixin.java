package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lerdorf.kimetsunoyaibamultiplayer.client.BiokinesesAuraRenderer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BallOfGenocideEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Temporarily gives the globe's owner enough third-person distance to see the
 * full ball and raises the camera slightly while the globe exists.
 */
@Mixin(Camera.class)
public abstract class BallOfGenocideCameraMixin {
    private static final double CAMERA_DISTANCE_MULTIPLIER = 3.0D;
    private static final double CAMERA_UP_OFFSET = 1.0D;

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @WrapOperation(
        method = "setup",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;getMaxZoom(D)D"
        )
    )
    private double enlargeGlobeCameraDistance(Camera camera, double distance,
                                               Operation<Double> original) {
        Entity focusedEntity = Minecraft.getInstance().cameraEntity;
        if (isGlobeActive(focusedEntity)) {
            return original.call(camera, distance * CAMERA_DISTANCE_MULTIPLIER);
        }
        return original.call(camera, distance);
    }

    @Inject(method = "setup", at = @At("TAIL"))
    private void raiseGlobeThirdPersonCamera(BlockGetter level, Entity entity,
                                              boolean thirdPerson, boolean inverseView,
                                              float partialTick, CallbackInfo callbackInfo) {
        if (!thirdPerson || !isGlobeActive(entity)) {
            return;
        }

        Vec3 up = GravityDirectionHelper.localToWorld(entity,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 cameraPosition = ((Camera) (Object) this).getPosition();
        setPosition(cameraPosition.x + up.x * CAMERA_UP_OFFSET,
            cameraPosition.y + up.y * CAMERA_UP_OFFSET,
            cameraPosition.z + up.z * CAMERA_UP_OFFSET);
    }

    private static boolean isGlobeActive(Entity entity) {
        if (!(entity instanceof Player player) || player.level() == null) {
            return false;
        }

        AABB searchArea = player.getBoundingBox().inflate(512.0D);
        boolean globeActive = player.level().getEntitiesOfClass(BallOfGenocideEntity.class, searchArea,
            globe -> globe.isAlive() && globe.getOwner() != null
                && player.getUUID().equals(globe.getOwner().getUUID())).stream().findAny().isPresent();
        return globeActive || BiokinesesAuraRenderer.isCoreActive(player.getId());
    }
}
