package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.items.AndonBakamaItem;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeableArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtils;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

/**
 * Armor layer for the non-entity player animatable wrapper.
 *
 * <p>GeckoLib's built-in ItemArmorGeoLayer intentionally requires its
 * animatable to also be a LivingEntity. The transformed player must instead
 * use a wrapper, so this is the same per-bone armor procedure with the real
 * player obtained from that wrapper.</p>
 */
public final class PlayerTransformationArmorLayer
    extends GeoRenderLayer<PlayerTransformationAnimatable> {
    private static final Map<String, ResourceLocation> ARMOR_PATH_CACHE = new HashMap<>();
    private static final HumanoidModel<net.minecraft.world.entity.LivingEntity> INNER_ARMOR_MODEL =
        new HumanoidModel<>(Minecraft.getInstance().getEntityModels()
            .bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
    private static final HumanoidModel<net.minecraft.world.entity.LivingEntity> OUTER_ARMOR_MODEL =
        new HumanoidModel<>(Minecraft.getInstance().getEntityModels()
            .bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));

    private ItemStack helmetStack = ItemStack.EMPTY;
    private ItemStack chestplateStack = ItemStack.EMPTY;
    private ItemStack leggingsStack = ItemStack.EMPTY;
    private ItemStack bootsStack = ItemStack.EMPTY;

    public PlayerTransformationArmorLayer(
        GeoRenderer<PlayerTransformationAnimatable> renderer) {
        super(renderer);
    }

    @Override
    public void preRender(PoseStack poseStack, PlayerTransformationAnimatable animatable,
                          BakedGeoModel bakedModel, RenderType renderType,
                          MultiBufferSource bufferSource,
                          com.mojang.blaze3d.vertex.VertexConsumer buffer,
                          float partialTick, int packedLight, int packedOverlay) {
        if (animatable.getCurrentPlayer() == null) {
            helmetStack = chestplateStack = leggingsStack = bootsStack = ItemStack.EMPTY;
            return;
        }

        net.minecraft.world.entity.player.Player player =
            animatable.getCurrentPlayer();
        helmetStack = player.getItemBySlot(EquipmentSlot.HEAD);
        chestplateStack = player.getItemBySlot(EquipmentSlot.CHEST);
        leggingsStack = player.getItemBySlot(EquipmentSlot.LEGS);
        bootsStack = player.getItemBySlot(EquipmentSlot.FEET);
    }

    @Override
    public void renderForBone(PoseStack poseStack,
                              PlayerTransformationAnimatable animatable,
                              GeoBone bone, RenderType renderType,
                              MultiBufferSource bufferSource,
                              com.mojang.blaze3d.vertex.VertexConsumer buffer,
                              float partialTick, int packedLight, int packedOverlay) {
        net.minecraft.client.player.AbstractClientPlayer player =
            animatable.getCurrentPlayer();
        if (player == null) {
            return;
        }

        ItemStack armor = getArmorItemForBone(bone);
        if (armor == null || armor.isEmpty()) {
            return;
        }

        if (armor.getItem() instanceof BlockItem blockItem
            && blockItem.getBlock() instanceof AbstractSkullBlock skull) {
            renderSkull(poseStack, bone, armor, skull, bufferSource, packedLight);
            return;
        }

        EquipmentSlot slot = getEquipmentSlotForBone(bone, armor);
        if (slot == null) {
            return;
        }

        HumanoidModel<?> model = getModelForItem(player, armor, slot);
        ModelPart modelPart = getModelPartForBone(bone, model);
        if (modelPart == null) {
            return;
        }
        if (modelPart.cubes.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        if (model instanceof GeoArmorRenderer<?> geoArmorRenderer) {
            prepModelPartForRender(poseStack, bone, modelPart);
            // getHumanoidArmorModel also prepares most GeckoLib armor
            // renderers, but the normal ItemArmorGeoLayer explicitly does
            // this here as well. This supplies the real player and the
            // current base model to GeoArmorRenderer before renderToBuffer.
            // Without it, the renderer has no current stack/slot and either
            // renders nothing or leaves stale bone visibility behind.
            geoArmorRenderer.prepForRender(player, armor, slot, model);
            geoArmorRenderer.applyBoneVisibilityByPart(slot, modelPart, model);
            geoArmorRenderer.renderToBuffer(
                poseStack, null, packedLight, packedOverlay, 1, 1, 1, 1);
        } else if (armor.getItem() instanceof ArmorItem) {
            prepModelPartForRender(poseStack, bone, modelPart);
            renderVanillaArmorPiece(poseStack, player, armor, slot, modelPart,
                bufferSource, partialTick, packedLight, packedOverlay);
        }

        poseStack.popPose();
    }

    @Nullable
    private ItemStack getArmorItemForBone(GeoBone bone) {
        return switch (bone.getName()) {
            case "armorLeftBoot", "armorRightBoot" ->
                leggingsStack.getItem() instanceof ArachnidLegsItem
                    ? null : bootsStack;
            case "armorLeftLeg", "armorRightLeg" ->
                leggingsStack.getItem() instanceof ArachnidLegsItem
                    ? null : leggingsStack;
            case "armorBody" ->
                leggingsStack.getItem() instanceof ArachnidLegsItem
                    || leggingsStack.getItem() instanceof AndonBakamaItem
                    ? leggingsStack : chestplateStack;
            case "armorLeftArm", "armorRightArm" -> chestplateStack;
            case "armorHead" -> helmetStack;
            default -> null;
        };
    }

    @Nullable
    private EquipmentSlot getEquipmentSlotForBone(GeoBone bone, ItemStack stack) {
        return switch (bone.getName()) {
            case "armorLeftBoot", "armorRightBoot" -> EquipmentSlot.FEET;
            case "armorLeftLeg", "armorRightLeg" -> EquipmentSlot.LEGS;
            case "armorBody", "armorLeftArm", "armorRightArm" ->
                stack.getItem() instanceof ArachnidLegsItem
                    || stack.getItem() instanceof AndonBakamaItem
                    ? EquipmentSlot.LEGS : EquipmentSlot.CHEST;
            case "armorHead" -> EquipmentSlot.HEAD;
            default -> null;
        };
    }

    private HumanoidModel<?> getModelForItem(
        net.minecraft.world.entity.player.Player player, ItemStack stack,
        EquipmentSlot slot) {
        HumanoidModel<?> defaultModel =
            slot == EquipmentSlot.LEGS ? INNER_ARMOR_MODEL : OUTER_ARMOR_MODEL;
        return IClientItemExtensions.of(stack).getHumanoidArmorModel(
            player, stack, slot, defaultModel);
    }

    private ModelPart getModelPartForBone(GeoBone bone, HumanoidModel<?> model) {
        return switch (bone.getName()) {
            case "armorLeftLeg", "armorLeftBoot" -> model.leftLeg;
            case "armorRightLeg", "armorRightBoot" -> model.rightLeg;
            case "armorLeftArm" -> model.leftArm;
            case "armorRightArm" -> model.rightArm;
            case "armorBody" -> model.body;
            case "armorHead" -> model.head;
            default -> null;
        };
    }

    private void renderVanillaArmorPiece(
        PoseStack poseStack, net.minecraft.world.entity.LivingEntity entity,
        ItemStack stack, EquipmentSlot slot, ModelPart modelPart,
        MultiBufferSource bufferSource, float partialTick, int packedLight,
        int packedOverlay) {
        ResourceLocation texture = getVanillaArmorResource(entity, stack, slot, "");
        var buffer = ItemRenderer.getArmorFoilBuffer(
            bufferSource, RenderType.armorCutoutNoCull(texture), false, stack.hasFoil());

        if (stack.getItem() instanceof DyeableArmorItem dyeable) {
            int color = dyeable.getColor(stack);
            modelPart.render(poseStack, buffer, packedLight, packedOverlay,
                (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F,
                (color & 255) / 255.0F, 1.0F);
            texture = getVanillaArmorResource(entity, stack, slot, "overlay");
            buffer = ItemRenderer.getArmorFoilBuffer(
                bufferSource, RenderType.armorCutoutNoCull(texture), false, false);
        }

        modelPart.render(poseStack, buffer, packedLight, packedOverlay,
            1, 1, 1, 1);
    }

    private ResourceLocation getVanillaArmorResource(
        net.minecraft.world.entity.Entity entity, ItemStack stack,
        EquipmentSlot slot, String type) {
        ArmorItem armor = (ArmorItem) stack.getItem();
        String material = armor.getMaterial().getName();
        String domain = "minecraft";
        String path = material;
        String[] split = material.split(":", 2);
        if (split.length > 1) {
            domain = split[0];
            path = split[1];
        }
        if (!type.isBlank()) {
            type = "_" + type;
        }
        String texture = String.format(
            "%s:textures/models/armor/%s_layer_%d%s.png",
            domain, path, slot == EquipmentSlot.LEGS ? 2 : 1, type);
        return ARMOR_PATH_CACHE.computeIfAbsent(
            ForgeHooksClient.getArmorTexture(entity, stack, texture, slot, type),
            ResourceLocation::new);
    }

    private void renderSkull(PoseStack poseStack, GeoBone bone, ItemStack stack,
                             AbstractSkullBlock skull,
                             MultiBufferSource bufferSource, int packedLight) {
        SkullBlock.Type type = skull.getType();
        SkullModelBase model = SkullBlockRenderer.createSkullRenderers(
            Minecraft.getInstance().getEntityModels()).get(type);
        RenderType renderType = SkullBlockRenderer.getRenderType(type, null);

        poseStack.pushPose();
        RenderUtils.translateAndRotateMatrixForBone(poseStack, bone);
        poseStack.scale(1.1875F, 1.1875F, 1.1875F);
        poseStack.translate(-0.5F, 0, -0.5F);
        SkullBlockRenderer.renderSkull(null, 0, 0, poseStack, bufferSource,
            packedLight, model, renderType);
        poseStack.popPose();
    }

    private void prepModelPartForRender(PoseStack poseStack, GeoBone bone,
                                        ModelPart sourcePart) {
        GeoCube geoCube = bone.getCubes().isEmpty()
            ? null : bone.getCubes().get(0);
        Cube armorCube = sourcePart.cubes.isEmpty()
            ? null : sourcePart.cubes.get(0);
        double geoX = geoCube == null ? 1 : geoCube.size().x();
        double geoY = geoCube == null ? 1 : geoCube.size().y();
        double geoZ = geoCube == null ? 1 : geoCube.size().z();
        double armorX = armorCube == null
            ? geoX : Math.abs(armorCube.maxX - armorCube.minX);
        double armorY = armorCube == null
            ? geoY : Math.abs(armorCube.maxY - armorCube.minY);
        double armorZ = armorCube == null
            ? geoZ : Math.abs(armorCube.maxZ - armorCube.minZ);
        float scaleX = geoCube == null || armorX == 0 ? 1.0F
            : (float) (geoX / armorX);
        float scaleY = geoCube == null || armorY == 0 ? 1.0F
            : (float) (geoY / armorY);
        float scaleZ = geoCube == null || armorZ == 0 ? 1.0F
            : (float) (geoZ / armorZ);

        sourcePart.setPos(
            -(bone.getPivotX() - ((bone.getPivotX() * scaleX) - bone.getPivotX()) / scaleX),
            -(bone.getPivotY() - ((bone.getPivotY() * scaleY) - bone.getPivotY()) / scaleY),
            bone.getPivotZ() - ((bone.getPivotZ() * scaleZ) - bone.getPivotZ()) / scaleZ);
        sourcePart.xRot = -bone.getRotX();
        sourcePart.yRot = -bone.getRotY();
        sourcePart.zRot = bone.getRotZ();
        poseStack.scale(scaleX, scaleY, scaleZ);
    }
}
