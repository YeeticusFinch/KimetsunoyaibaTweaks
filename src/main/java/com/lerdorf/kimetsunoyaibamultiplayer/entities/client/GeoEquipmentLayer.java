package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import com.lerdorf.kimetsunoyaibamultiplayer.client.EntityCombatStateTracker;
import com.lerdorf.kimetsunoyaibamultiplayer.client.EntityRenderContext;
import com.lerdorf.kimetsunoyaibamultiplayer.client.BiokinesesRenderHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.client.PlayerTransformationAnimatable;
import com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.config.SwordDisplayConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.items.NichirinSwordKanrojiAnimated;
import com.lerdorf.kimetsunoyaibamultiplayer.items.NichirinSwordLoveAnimated;
import com.lerdorf.kimetsunoyaibamultiplayer.items.KyogaiDrumsItem;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import com.lerdorf.kimetsunoyaibamultiplayer.particles.SwordParticleMapping;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.InosukeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

/**
 * Custom GeckoLib item layer for rendering held items (swords, shields, etc.)
 * Works like GeoArmorLayer but for held items.
 */
public class GeoEquipmentLayer<T extends GeoAnimatable> extends BlockAndItemGeoLayer<T> {

    public GeoEquipmentLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    /**
     * Maps GeckoLib bone names to held item stacks
     */
    @Nullable
    @Override
    protected ItemStack getStackForBone(GeoBone bone, T animatable) {
        LivingEntity entity = livingEntity(animatable);
        if (entity == null) {
            return null;
        }
        boolean transformedPlayer = animatable instanceof PlayerTransformationAnimatable;
        String boneName = bone.getName();

        // MAIN HAND
        if (boneName.equals("itemMainHand") || boneName.equals("itemMainHand2") || boneName.equals("itemMainHand3")) {
            ItemStack mainHand = entity.getItemBySlot(EquipmentSlot.MAINHAND);

            // Kyogai's drums are rendered by the armor layer on the body, not in the hand.
            if (mainHand.getItem() instanceof KyogaiDrumsItem) {
                return ItemStack.EMPTY;
            }

            // CRITICAL: Hide nichirin swords when not in combat (render-only, no state modification)
            // When entity is peaceful, sword will be displayed on their back/hip by GeoSwordDisplayLayer
            if (SwordDisplayConfig.enabled &&
                SwordParticleMapping.isKimetsunoyaibaSword(mainHand) &&
                !transformedPlayer &&
                (EntityCombatStateTracker.isCryAnimationActive(entity)
                    || (!EntityCombatStateTracker.isInCombat(entity)
                        && !EntityCombatStateTracker.isInSheathingTransition(entity)))) {
                if (entity.tickCount % 20 == 0) {
                    Log.debug("[GeoEquipmentLayer] Hiding in-hand sword for {} (sheathed display mode)",
                        entity.getType().getDescriptionId());
                }
                return ItemStack.EMPTY; // Hide from hand (render-only)
            }

            return mainHand;
        }

        // OFF HAND
        if (boneName.equals("itemOffHand") || boneName.equals("itemOffHand2") || boneName.equals("itemOffHand3")) {
            ItemStack offhand = entity.getItemBySlot(EquipmentSlot.OFFHAND);
            /*
             * Inosuke's offhand sword is also moved to the body by
             * GeoSwordDisplayLayer. The mainhand branch already suppresses the
             * held sword once combat ends, but the offhand branch used to
             * return the stack unconditionally. That left the left-hand sword
             * rendered on top of its sheath.
             */
            if (isInosukeEntity(entity)
                && SwordDisplayConfig.enabled
                && SwordParticleMapping.isKimetsunoyaibaSword(offhand)
                && (EntityCombatStateTracker.isCryAnimationActive(entity)
                    || (!EntityCombatStateTracker.isInCombat(entity)
                        && !EntityCombatStateTracker.isInSheathingTransition(entity)))) {
                return ItemStack.EMPTY;
            }
            if (offhand.isEmpty()) {
                ItemStack virtualBiokineses = BiokinesesRenderHandler.getVirtualOffhandStack(entity);
                if (!virtualBiokineses.isEmpty()) {
                    return virtualBiokineses;
                }
            }
            return offhand;
        }

        // HEAD (only render *non-armor* head items, like pumpkins)
        if (boneName.equals("Head") || boneName.equals("armorHead")) {
            ItemStack headStack = entity.getItemBySlot(EquipmentSlot.HEAD);
            if (headStack.getItem() instanceof ArmorItem armorItem) {
                // Skip helmets — armor renderer already handles them
                if (armorItem.getEquipmentSlot() == EquipmentSlot.HEAD) {
                    return ItemStack.EMPTY;
                }
            }
            return headStack;
        }

        return null;
    }

    /**
     * Tells GeckoLib how to render each item (perspective transform)
     */
    @NotNull
    @Override
    protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, T animatable) {
        String boneName = bone.getName();
        
        boolean isNichirinSword = false;
        
       

        switch (boneName) {
            case "itemMainHand":
            case "itemMainHand2":
            case "itemMainHand3":
                return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;

            case "itemOffHand":
            case "itemOffHand2":
            case "itemOffHand3":
                return ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

            case "Head":
            case "armorHead":
                return ItemDisplayContext.HEAD;

            default:
                return ItemDisplayContext.NONE;
        }
    }

    /**
     * Applies custom rotation/scale offsets for items before rendering
     */
    @Override
    protected void renderStackForBone(
            PoseStack poseStack,
            GeoBone bone,
            ItemStack stack,
            T animatable,
            MultiBufferSource bufferSource,
            float partialTick,
            int packedLight,
            int packedOverlay
    ) {
        String boneName = bone.getName();

        // ✅ MAIN HAND – sword/tool alignment
        if (boneName.startsWith("itemMainHand")) {
            poseStack.pushPose();
            // Position sword in front of hand
            poseStack.translate(0.0, 0.05, 0.01);
            // Rotate sword downward slightly
            poseStack.mulPose(Axis.XP.rotationDegrees(-90f));
            poseStack.mulPose(Axis.YP.rotationDegrees(0f));
            poseStack.mulPose(Axis.ZP.rotationDegrees(0f));
            poseStack.scale(1.0f, 1.0f, 1.0f);

            // Special handling for Kanroji/Love swords - use custom renderer for animations
            if (stack.getItem() instanceof NichirinSwordKanrojiAnimated ||
                stack.getItem() instanceof NichirinSwordLoveAnimated) {
                renderKanrojiSwordWithAnimation(
                    poseStack, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay,
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                );
            } else {
                super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
            }
            poseStack.popPose();
            return;
        }

        // ✅ OFF HAND – shield or second weapon
        if (boneName.startsWith("itemOffHand")) {
            poseStack.pushPose();
            boolean isNichirinSword = isTransformationNichirinSword(stack);
            boolean isBiokineses = stack.getItem() == ModItems.BIOKINESES.get();

            if (isNichirinSword || isBiokineses) {
                poseStack.translate(0.0, 0.2, -0.03);
                poseStack.mulPose(Axis.XP.rotationDegrees(-90f));
                poseStack.mulPose(Axis.YP.rotationDegrees(180f));
                poseStack.mulPose(Axis.XP.rotationDegrees(180f));
                poseStack.mulPose(Axis.ZP.rotationDegrees(0f));
                if (isBiokineses) {
                    BiokinesesRenderHandler.applyThirdPersonLeftHandOffset(poseStack);
                }
            } else {
                poseStack.translate(0.0, 0.41, -0.2);
                poseStack.mulPose(Axis.XP.rotationDegrees(180f));
                poseStack.mulPose(Axis.YP.rotationDegrees(180f));
                poseStack.mulPose(Axis.ZP.rotationDegrees(0f));
            }

            // Slight adjustment if it's a shield
            if (stack.getItem() instanceof ShieldItem) {
                poseStack.translate(0.0f, -0.2f, -0.05f);
                poseStack.mulPose(Axis.YP.rotationDegrees(180f));
            }
            // Use the same left-hand alignment handler as the GeckoLib
            // renderer used by /transform. This is needed for every biped
            // entity, not only PlayerTransformationAnimatable instances.
            applyTransformationLeftHandItemTransform(poseStack, stack);

            if (stack.getItem() instanceof NichirinSwordKanrojiAnimated ||
                stack.getItem() instanceof NichirinSwordLoveAnimated) {
                renderKanrojiSwordWithAnimation(
                    poseStack, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay,
                    ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                );
            } else {
                super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
            }
            poseStack.popPose();
            return;
        }

        // ✅ HEAD – non-armor (pumpkins, skulls)
        if (boneName.equals("Head") || boneName.equals("armorHead")) {
            poseStack.pushPose();
            poseStack.translate(0.0, 0.25, 0.0);
            poseStack.scale(0.625f, 0.625f, 0.625f);
            super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
            poseStack.popPose();
            return;
        }

        // Default
        super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
    }

    private static void applyTransformationLeftHandItemTransform(PoseStack poseStack, ItemStack stack) {
        boolean biokineses = stack.getItem() == ModItems.BIOKINESES.get();
        boolean nichirin = !biokineses && isTransformationNichirinSword(stack);

        double translateX;
        double translateY;
        double translateZ;
        double rotateX;
        double rotateY;
        double rotateZ;
        double scale;

        if (nichirin) {
            translateX = Config.transformationNichirinLeftHandTranslateX;
            translateY = Config.transformationNichirinLeftHandTranslateY;
            translateZ = Config.transformationNichirinLeftHandTranslateZ;
            rotateX = Config.transformationNichirinLeftHandRotateX;
            rotateY = Config.transformationNichirinLeftHandRotateY;
            rotateZ = Config.transformationNichirinLeftHandRotateZ;
            scale = Config.transformationNichirinLeftHandScale;
        } else if (biokineses) {
            translateX = Config.transformationBiokinesesLeftHandTranslateX;
            translateY = Config.transformationBiokinesesLeftHandTranslateY;
            translateZ = Config.transformationBiokinesesLeftHandTranslateZ;
            rotateX = Config.transformationBiokinesesLeftHandRotateX;
            rotateY = Config.transformationBiokinesesLeftHandRotateY;
            rotateZ = Config.transformationBiokinesesLeftHandRotateZ;
            scale = Config.transformationBiokinesesLeftHandScale;
        } else {
            translateX = Config.transformationOtherLeftHandTranslateX;
            translateY = Config.transformationOtherLeftHandTranslateY;
            translateZ = Config.transformationOtherLeftHandTranslateZ;
            rotateX = Config.transformationOtherLeftHandRotateX;
            rotateY = Config.transformationOtherLeftHandRotateY;
            rotateZ = Config.transformationOtherLeftHandRotateZ;
            scale = Config.transformationOtherLeftHandScale;
        }

        poseStack.translate(
            translateX, translateY, translateZ);
        poseStack.mulPose(Axis.XP.rotationDegrees((float) rotateX));
        poseStack.mulPose(Axis.YP.rotationDegrees((float) rotateY));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) rotateZ));
        float scaleValue = (float) scale;
        poseStack.scale(scaleValue, scaleValue, scaleValue);
    }

    private static boolean isTransformationNichirinSword(ItemStack stack) {
        SwordRegistry.RegisteredSword registeredSword =
            SwordRegistry.getSword(stack.getItem());
        if (registeredSword != null) {
            return registeredSword.getCategory() == SwordRegistry.SwordCategory.NICHIRIN;
        }
        return SwordParticleMapping.isKimetsunoyaibaSword(stack);
    }

    /**
     * Manually render Kanroji sword using its custom GeckoLib renderer with entity context.
     * This ensures the sword animates properly when held by entities.
     */
    private void renderKanrojiSwordWithAnimation(
            PoseStack poseStack,
            ItemStack stack,
            T animatable,
            MultiBufferSource bufferSource,
            float partialTick,
            int packedLight,
            int packedOverlay,
            ItemDisplayContext displayContext
    ) {
        LivingEntity entity = livingEntity(animatable);
        if (entity == null) {
            return;
        }
        //Log.debug("[GeoEquipmentLayer] Rendering Kanroji sword for entity: {}", animatable.getName().getString());
        // Get the custom renderer via IClientItemExtensions
        IClientItemExtensions extensions = IClientItemExtensions.of(stack);
        var customRenderer = extensions.getCustomRenderer();

        if (customRenderer != null) {
            //Log.debug("[GeoEquipmentLayer] Using custom renderer for Kanroji sword");
            // Render using the custom GeckoLib renderer
            LivingEntity previousEntity = EntityRenderContext.getCurrentEntity();
            boolean shouldRestore = previousEntity != entity;
            if (shouldRestore) {
                EntityRenderContext.setCurrentEntity(entity);
            }
            try {
                customRenderer.renderByItem(
                    stack,
                    displayContext,
                    poseStack,
                    bufferSource,
                    packedLight,
                    packedOverlay
                );
            } finally {
                if (shouldRestore) {
                    if (previousEntity != null) {
                        EntityRenderContext.setCurrentEntity(previousEntity);
                    } else {
                        EntityRenderContext.clearCurrentEntity();
                    }
                }
            }
        } else {
            Log.debug("[GeoEquipmentLayer] No custom renderer found, using vanilla rendering");
            // Fallback to vanilla rendering
            Minecraft.getInstance().getItemRenderer().renderStatic(
                stack,
                displayContext,
                packedLight,
                packedOverlay,
                poseStack,
                bufferSource,
                 entity.level(),
                 entity.getId()
             );
         }
     }

    private static <T extends GeoAnimatable> LivingEntity livingEntity(T animatable) {
        if (animatable instanceof LivingEntity entity) {
            return entity;
        }
        if (animatable instanceof com.lerdorf.kimetsunoyaibamultiplayer.client.PlayerTransformationAnimatable player) {
            return player.getCurrentPlayer();
        }
        return null;
    }

    private static boolean isInosukeEntity(LivingEntity entity) {
        return entity instanceof InosukeEntity
            || entity instanceof net.mcreator.kimetsunoyaiba.entity.InosukeEntity;
    }
}
