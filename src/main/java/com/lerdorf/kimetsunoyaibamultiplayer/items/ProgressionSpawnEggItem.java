package com.lerdorf.kimetsunoyaibamultiplayer.items;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeSpawnEggItem;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/**
 * Spawn egg that passes a fixed progression level to a BreathingSlayerEntity.
 */
public class ProgressionSpawnEggItem extends ForgeSpawnEggItem {
    private final int progressionLevel;
    private final String progressionLore;

    public ProgressionSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type,
                                   int backgroundColor, int highlightColor,
                                   int progressionLevel, String progressionLore,
                                   Item.Properties properties) {
        super(type, backgroundColor, highlightColor, properties);
        this.progressionLevel = progressionLevel;
        this.progressionLore = progressionLore;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.literal(progressionLore));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        CompoundTag previousEntityTag = saveEntityTag(stack);
        applyProgressionTag(stack);
        try {
            return super.useOn(context);
        } finally {
            restoreEntityTag(stack, previousEntityTag);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag previousEntityTag = saveEntityTag(stack);
        applyProgressionTag(stack);
        try {
            return super.use(level, player, hand);
        } finally {
            restoreEntityTag(stack, previousEntityTag);
        }
    }

    private void applyProgressionTag(ItemStack stack) {
        CompoundTag entityTag = stack.getOrCreateTagElement("EntityTag");
        entityTag.putInt("ProgressionLevel", progressionLevel);
    }

    @Nullable
    private static CompoundTag saveEntityTag(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains("EntityTag")
            ? tag.getCompound("EntityTag").copy() : null;
    }

    private static void restoreEntityTag(ItemStack stack, @Nullable CompoundTag previousEntityTag) {
        CompoundTag tag = stack.getTag();
        if (previousEntityTag == null) {
            if (tag != null) {
                tag.remove("EntityTag");
                if (tag.isEmpty()) {
                    stack.setTag(null);
                }
            }
        } else {
            stack.getOrCreateTag().put("EntityTag", previousEntityTag);
        }
    }
}
