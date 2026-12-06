package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.client.animation.ArachnidMotionCore;
import com.lerdorf.kimetsunoyaibamultiplayer.client.renderer.ArachnidLegsRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.molang.MolangParser;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

/** Animated arachnid armor worn in the leggings slot and rendered from the torso bone. */
public class ArachnidLegsItem extends ArmorItem implements GeoItem {
    private static final String CONTROLLER_NAME = "arachnid_legs_controller";
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ArachnidLegsItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    public static boolean isEquipped(LivingEntity entity) {
        return entity != null
            && entity.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof ArachnidLegsItem;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, CONTROLLER_NAME, 0, state -> {
            LivingEntity entity = state.getData(DataTickets.ENTITY) instanceof LivingEntity living ? living : null;
            if (entity == null || !isEquipped(entity)) {
                return PlayState.STOP;
            }

            ArachnidMotionCore motion = ArachnidLegsAnimationData.getMotion(entity);
            ArachnidMotionCore.Frame frame = motion.sample(state.getPartialTick());
            registerAnimationValues(motion, frame);

            AnimationController<?> controller = state.getController();
            controller.setAnimationSpeed(1.0D);
            boolean walking = frame.playbackRate() > 0.02D;
            RawAnimation animation = walking ? WALK : IDLE;
            if (controller.getCurrentAnimation() != null
                && (walking ? "walk" : "idle")
                    .equals(controller.getCurrentAnimation().animation().name())) {
                return PlayState.CONTINUE;
            }

            return state.setAndContinue(animation);
        }));
    }

    /**
     * The model uses these names without the query. prefix because they are authored
     * as ordinary Blockbench Molang variables.
     */
    private static void registerAnimationValues(
        ArachnidMotionCore motion,
        ArachnidMotionCore.Frame frame) {
        MolangParser parser = MolangParser.INSTANCE;

        parser.setValue("gait_time", frame::gaitTime);
        parser.setValue("speed", frame::playbackRate);
        parser.setValue("body_pitch", frame::bodyPitch);
        parser.setValue("body_roll", frame::bodyRoll);
        parser.setValue("bounce", frame::bounce);
        parser.setValue("extend", frame::extend);

        double referenceSpeed = motion.getReferenceSpeed();
        double forwardAmount = Mth.clamp(frame.forwardSpeed() / referenceSpeed, -1.0D, 1.0D);
        double sideAmount = Mth.clamp(frame.sideSpeed() / referenceSpeed, -1.0D, 1.0D);
        double upAmount = Mth.clamp(frame.upSpeed() / referenceSpeed, -1.0D, 1.0D);

        parser.setValue("forward_speed", () -> forwardAmount);
        parser.setValue("side_speed", () -> sideAmount);
        parser.setValue("up_speed", () -> upAmount);

        parser.setValue("xmag", () -> 20.0D);
        parser.setValue("ymag", () -> 20.0D);
        parser.setValue("zmag", () -> 25.0D);
        parser.setValue("smag", () -> 3.0D);
        parser.setValue("o1", () -> 0.1D);
        parser.setValue("o2", () -> 0.2D);
        parser.setValue("o3", () -> 0.3D);
        parser.setValue("o4", () -> 0.4D);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ArachnidLegsRenderer renderer;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                                                           EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if (renderer == null) {
                    renderer = new ArachnidLegsRenderer();
                }
                renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
                return renderer;
            }
        });
    }
}
