package com.lerdorf.kimetsunoyaibamultiplayer.client.events;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.NinthFangArmEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hides the owner's normal right arm while Ninth Fang is swinging/recovering. */
@Mod.EventBusSubscriber(
    modid = KimetsunoyaibaMultiplayer.MODID,
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NinthFangArmRenderHandler {
    private static final ThreadLocal<VisibilityState> ACTIVE_STATE = new ThreadLocal<>();

    private NinthFangArmRenderHandler() {
    }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity owner = event.getEntity();
        if (!(event.getRenderer().getModel() instanceof HumanoidModel<?> model)
            || !isArmHidden(owner)) {
            return;
        }

        VisibilityState previous = ACTIVE_STATE.get();
        if (previous != null) {
            previous.restore();
        }
        VisibilityState state = new VisibilityState(owner, model);
        state.hide();
        ACTIVE_STATE.set(state);
    }

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        VisibilityState state = ACTIVE_STATE.get();
        if (state == null) {
            return;
        }
        state.restore();
        ACTIVE_STATE.remove();
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && isArmHidden(player)) {
            event.setCanceled(true);
        }
    }

    private static boolean isArmHidden(LivingEntity owner) {
        if (owner.level() == null) {
            return false;
        }
        return owner.level().getEntitiesOfClass(NinthFangArmEntity.class,
                owner.getBoundingBox().inflate(32.0D),
                arm -> arm.getOwnerId() == owner.getId()
                    && arm.getPhase() >= NinthFangArmEntity.SWING
                    && !arm.isRemoved())
            .stream().findFirst().isPresent();
    }

    private static final class VisibilityState {
        private final HumanoidModel<?> model;
        private final LivingEntity owner;
        private final boolean rightArmVisible;
        private final boolean rightSleeveVisible;
        private final ItemStack heldItem;

        private VisibilityState(LivingEntity owner, HumanoidModel<?> model) {
            this.owner = owner;
            this.model = model;
            rightArmVisible = model.rightArm.visible;
            rightSleeveVisible = model instanceof PlayerModel<?> playerModel
                && playerModel.rightSleeve.visible;
            heldItem = owner.getMainHandItem().copy();
        }

        private void hide() {
            model.rightArm.visible = false;
            if (model instanceof PlayerModel<?> playerModel) {
                playerModel.rightSleeve.visible = false;
            }
            // ItemInHandLayer renders independently of the arm model.
            owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }

        private void restore() {
            model.rightArm.visible = rightArmVisible;
            if (model instanceof PlayerModel<?> playerModel) {
                playerModel.rightSleeve.visible = rightSleeveVisible;
            }
            owner.setItemInHand(InteractionHand.MAIN_HAND, heldItem);
        }
    }
}
