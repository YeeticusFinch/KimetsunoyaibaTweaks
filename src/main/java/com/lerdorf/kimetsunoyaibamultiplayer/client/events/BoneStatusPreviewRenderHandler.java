package com.lerdorf.kimetsunoyaibamultiplayer.client.events;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.api.Bone;
import com.lerdorf.kimetsunoyaibamultiplayer.client.BoneStatusPreviewState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Hides severed body parts during the Health-tab player preview.
 */
@Mod.EventBusSubscriber(
    modid = KimetsunoyaibaMultiplayer.MODID,
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BoneStatusPreviewRenderHandler {
    private static final ThreadLocal<VisibilityState> ACTIVE_STATE = new ThreadLocal<>();

    private BoneStatusPreviewRenderHandler() {
    }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (!BoneStatusPreviewState.isActiveFor(entity)
            || !(event.getRenderer().getModel() instanceof HumanoidModel<?> model)) {
            return;
        }
        VisibilityState state = new VisibilityState(entity, model);
        state.hideSeveredParts();
        ACTIVE_STATE.set(state);
    }

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        VisibilityState state = ACTIVE_STATE.get();
        if (state != null) {
            state.restore();
            ACTIVE_STATE.remove();
        }
    }

    private static final class VisibilityState {
        private final LivingEntity entity;
        private final HumanoidModel<?> model;
        private final boolean headVisible;
        private final boolean hatVisible;
        private final boolean bodyVisible;
        private final boolean leftArmVisible;
        private final boolean rightArmVisible;
        private final boolean leftLegVisible;
        private final boolean rightLegVisible;
        private final boolean jacketVisible;
        private final boolean leftPantsVisible;
        private final boolean rightPantsVisible;
        private final boolean leftSleeveVisible;
        private final boolean rightSleeveVisible;
        private final ItemStack mainHand;
        private final ItemStack offHand;
        private final ItemStack headArmor;
        private final ItemStack chestArmor;
        private final ItemStack legsArmor;
        private final ItemStack feetArmor;

        private VisibilityState(LivingEntity entity, HumanoidModel<?> model) {
            this.entity = entity;
            this.model = model;
            headVisible = model.head.visible;
            hatVisible = model.hat.visible;
            bodyVisible = model.body.visible;
            leftArmVisible = model.leftArm.visible;
            rightArmVisible = model.rightArm.visible;
            leftLegVisible = model.leftLeg.visible;
            rightLegVisible = model.rightLeg.visible;
            jacketVisible = model instanceof PlayerModel<?> playerModel && playerModel.jacket.visible;
            leftPantsVisible = model instanceof PlayerModel<?> playerModel && playerModel.leftPants.visible;
            rightPantsVisible = model instanceof PlayerModel<?> playerModel && playerModel.rightPants.visible;
            leftSleeveVisible = model instanceof PlayerModel<?> playerModel && playerModel.leftSleeve.visible;
            rightSleeveVisible = model instanceof PlayerModel<?> playerModel && playerModel.rightSleeve.visible;
            mainHand = entity.getMainHandItem().copy();
            offHand = entity.getOffhandItem().copy();
            headArmor = entity.getItemBySlot(EquipmentSlot.HEAD).copy();
            chestArmor = entity.getItemBySlot(EquipmentSlot.CHEST).copy();
            legsArmor = entity.getItemBySlot(EquipmentSlot.LEGS).copy();
            feetArmor = entity.getItemBySlot(EquipmentSlot.FEET).copy();
        }

        private void hideSeveredParts() {
            if (BoneStatusPreviewState.isSevered(Bone.HEAD)) {
                model.head.visible = false;
                model.hat.visible = false;
            }
            if (BoneStatusPreviewState.isSevered(Bone.BODY)) {
                model.body.visible = false;
                if (model instanceof PlayerModel<?> playerModel) {
                    playerModel.jacket.visible = false;
                }
            }
            if (BoneStatusPreviewState.isSevered(Bone.LEFT_ARM)) {
                model.leftArm.visible = false;
                if (model instanceof PlayerModel<?> playerModel) {
                    playerModel.leftSleeve.visible = false;
                }
                entity.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            }
            if (BoneStatusPreviewState.isSevered(Bone.RIGHT_ARM)) {
                model.rightArm.visible = false;
                if (model instanceof PlayerModel<?> playerModel) {
                    playerModel.rightSleeve.visible = false;
                }
                entity.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
            if (BoneStatusPreviewState.isSevered(Bone.LEFT_LEG)) {
                model.leftLeg.visible = false;
                if (model instanceof PlayerModel<?> playerModel) {
                    playerModel.leftPants.visible = false;
                }
            }
            if (BoneStatusPreviewState.isSevered(Bone.RIGHT_LEG)) {
                model.rightLeg.visible = false;
                if (model instanceof PlayerModel<?> playerModel) {
                    playerModel.rightPants.visible = false;
                }
            }
            if (BoneStatusPreviewState.isSevered(Bone.HEAD)) {
                entity.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            }
            if (BoneStatusPreviewState.isSevered(Bone.BODY)
                || BoneStatusPreviewState.isSevered(Bone.LEFT_ARM)
                || BoneStatusPreviewState.isSevered(Bone.RIGHT_ARM)) {
                entity.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            }
            if (BoneStatusPreviewState.isSevered(Bone.LEFT_LEG)
                || BoneStatusPreviewState.isSevered(Bone.RIGHT_LEG)) {
                entity.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
                entity.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            }
        }

        private void restore() {
            model.head.visible = headVisible;
            model.hat.visible = hatVisible;
            model.body.visible = bodyVisible;
            model.leftArm.visible = leftArmVisible;
            model.rightArm.visible = rightArmVisible;
            model.leftLeg.visible = leftLegVisible;
            model.rightLeg.visible = rightLegVisible;
            if (model instanceof PlayerModel<?> playerModel) {
                playerModel.jacket.visible = jacketVisible;
                playerModel.leftPants.visible = leftPantsVisible;
                playerModel.rightPants.visible = rightPantsVisible;
                playerModel.leftSleeve.visible = leftSleeveVisible;
                playerModel.rightSleeve.visible = rightSleeveVisible;
            }
            entity.setItemInHand(InteractionHand.MAIN_HAND, mainHand);
            entity.setItemInHand(InteractionHand.OFF_HAND, offHand);
            entity.setItemSlot(EquipmentSlot.HEAD, headArmor);
            entity.setItemSlot(EquipmentSlot.CHEST, chestArmor);
            entity.setItemSlot(EquipmentSlot.LEGS, legsArmor);
            entity.setItemSlot(EquipmentSlot.FEET, feetArmor);
        }
    }
}
