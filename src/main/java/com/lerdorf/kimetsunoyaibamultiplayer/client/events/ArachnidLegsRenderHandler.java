package com.lerdorf.kimetsunoyaibamultiplayer.client.events;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Hides the wearer's normal biped legs while retaining the torso-mounted
 * arachnid model. Visibility is restored after each entity render because
 * renderer model instances are shared between entities.
 */
@Mod.EventBusSubscriber(
    modid = KimetsunoyaibaMultiplayer.MODID,
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArachnidLegsRenderHandler {
    private static final ThreadLocal<VisibilityState> ACTIVE_STATE = new ThreadLocal<>();

    private ArachnidLegsRenderHandler() {
    }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (!ArachnidLegsItem.isEquipped(entity)
            || !(event.getRenderer().getModel() instanceof HumanoidModel<?> model)) {
            return;
        }

        VisibilityState previousState = ACTIVE_STATE.get();
        if (previousState != null) {
            previousState.restore();
        }

        VisibilityState state = new VisibilityState(model);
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

    private static final class VisibilityState {
        private final HumanoidModel<?> model;
        private final boolean leftLegVisible;
        private final boolean rightLegVisible;
        private final boolean leftPantsVisible;
        private final boolean rightPantsVisible;

        private VisibilityState(HumanoidModel<?> model) {
            this.model = model;
            this.leftLegVisible = model.leftLeg.visible;
            this.rightLegVisible = model.rightLeg.visible;
            this.leftPantsVisible = model instanceof PlayerModel<?> playerModel
                && playerModel.leftPants.visible;
            this.rightPantsVisible = model instanceof PlayerModel<?> playerModel
                && playerModel.rightPants.visible;
        }

        private void hide() {
            model.leftLeg.visible = false;
            model.rightLeg.visible = false;

            if (model instanceof PlayerModel<?> playerModel) {
                playerModel.leftPants.visible = false;
                playerModel.rightPants.visible = false;
            }
        }

        private void restore() {
            model.leftLeg.visible = leftLegVisible;
            model.rightLeg.visible = rightLegVisible;

            if (model instanceof PlayerModel<?> playerModel) {
                playerModel.leftPants.visible = leftPantsVisible;
                playerModel.rightPants.visible = rightPantsVisible;
            }
        }
    }
}
