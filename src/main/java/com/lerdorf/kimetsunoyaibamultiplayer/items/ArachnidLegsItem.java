package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.client.renderer.ArachnidLegsRenderer;
import net.minecraft.client.model.HumanoidModel;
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

            registerAnimationValues(entity);
            String animation = ArachnidLegsAnimationData.isMoving(entity) ? "walk" : "idle";
            AnimationController<?> controller = state.getController();
            if (controller.getCurrentAnimation() != null
                && animation.equals(controller.getCurrentAnimation().animation().name())) {
                return PlayState.CONTINUE;
            }

            return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
        }));
    }

    /**
     * The model uses these names without the query. prefix because they are authored
     * as ordinary Blockbench Molang variables.
     */
    private static void registerAnimationValues(LivingEntity entity) {
        MolangParser.INSTANCE.setValue("bounce", () -> ArachnidLegsAnimationData.getBounce(entity));
        MolangParser.INSTANCE.setValue("speed", () -> ArachnidLegsAnimationData.getSpeed(entity));
        MolangParser.INSTANCE.setValue("extend", () -> ArachnidLegsAnimationData.getExtend(entity));
        MolangParser.INSTANCE.setValue("forward_speed", () -> ArachnidLegsAnimationData.getForwardSpeed(entity));
        MolangParser.INSTANCE.setValue("up_speed", () -> ArachnidLegsAnimationData.getUpSpeed(entity));
        MolangParser.INSTANCE.setValue("side_speed", () -> ArachnidLegsAnimationData.getSideSpeed(entity));
        MolangParser.INSTANCE.setValue("xmag", () -> 20.0D);
        MolangParser.INSTANCE.setValue("ymag", () -> 20.0D);
        MolangParser.INSTANCE.setValue("zmag", () -> 25.0D);
        MolangParser.INSTANCE.setValue("smag", () -> 3.0D);
        MolangParser.INSTANCE.setValue("o1", () -> 0.1D);
        MolangParser.INSTANCE.setValue("o2", () -> 0.2D);
        MolangParser.INSTANCE.setValue("o3", () -> 0.3D);
        MolangParser.INSTANCE.setValue("o4", () -> 0.4D);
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
