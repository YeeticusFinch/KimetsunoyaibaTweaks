package com.lerdorf.kimetsunoyaibamultiplayer.events;

import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.api.SwordMetadataRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.items.NichirinOreItem;
import com.lerdorf.kimetsunoyaibamultiplayer.items.NichirinSwordBlack;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import com.lerdorf.kimetsunoyaibamultiplayer.util.EntityTagHelper;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = "kimetsunoyaibamultiplayer")
public final class SwordSmithOreHandler {
    private static final double DROP_INTERACTION_RADIUS = 1.5D;
    private static final int DROP_SCAN_INTERVAL_TICKS = 20;
    private static final ResourceLocation SUN_BLADE_ADVANCEMENT =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "sun_blade");

    private SwordSmithOreHandler() {
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) {
            return;
        }

        Entity target = event.getTarget();
        if (!EntityTagHelper.isSwordSmith(target)) {
            return;
        }

        Player player = event.getEntity();
        ItemStack heldStack = event.getItemStack();
        if (!canUseOreStack(heldStack)) {
            return;
        }

        if (craftSwordFromOre(target, heldStack, player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getGameTime() % DROP_SCAN_INTERVAL_TICKS != 0) {
            return;
        }

        long start = System.currentTimeMillis();
        int matchingOreItems = 0;

        for (Entity entity : serverLevel.getAllEntities()) {
            if (!(entity instanceof ItemEntity itemEntity)) {
                continue;
            }

            ItemStack stack = itemEntity.getItem();
            if (!canUseOreStack(stack)) {
                continue;
            }
            matchingOreItems++;

            AABB smithRange = itemEntity.getBoundingBox().inflate(DROP_INTERACTION_RADIUS);
            List<Entity> swordSmiths = serverLevel.getEntities(itemEntity, smithRange, EntityTagHelper::isSwordSmith);
            if (swordSmiths.isEmpty()) {
                continue;
            }

            Player nearestPlayer = serverLevel.getNearestPlayer(itemEntity, 8.0D);
            if (craftSwordFromOre(swordSmiths.get(0), stack, nearestPlayer)) {
                // Consumed by craftSwordFromOre.
            }
        }

        long elapsedMs = System.currentTimeMillis() - start;
        if (elapsedMs >= 50L) {
            Log.debugVisibleEvery(
                "swordsmith-ore-scan:" + serverLevel.dimension().location(),
                5000L,
                "Swordsmith ore scan took {} ms in {} (matching ore items={})",
                elapsedMs,
                serverLevel.dimension().location(),
                matchingOreItems
            );
        }
    }

    private static boolean canUseOreStack(ItemStack stack) {
        return !stack.isEmpty()
            && stack.getItem() instanceof NichirinOreItem
            && NichirinOreItem.getStyleId(stack) != null;
    }

    private static boolean craftSwordFromOre(Entity swordSmith, ItemStack oreStack, Player player) {
        String styleId = NichirinOreItem.getStyleId(oreStack);
        if (styleId == null || styleId.isEmpty()) {
            return false;
        }

        boolean blackVariant = NichirinOreItem.isBlackVariant(oreStack);
        boolean rareVariant = NichirinOreItem.isRareVariant(oreStack);
        ItemStack craftedSword = createSwordFromOre(styleId, blackVariant, rareVariant);
        if (craftedSword.isEmpty()) {
            return false;
        }

        boolean consumed = player != null
            ? consumePlayerOre(player, styleId, blackVariant, rareVariant, 2)
            : consumeDroppedOre(swordSmith, styleId, blackVariant, rareVariant, 2);
        if (!consumed) {
            return false;
        }

        swordSmith.spawnAtLocation(craftedSword);
        awardSunBladeAdvancement(player);
        return true;
    }

    private static boolean consumePlayerOre(Player player, String styleId, boolean blackVariant, boolean rareVariant, int amount) {
        int available = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (isMatchingOre(stack, styleId, blackVariant, rareVariant)) {
                available += stack.getCount();
            }
        }
        if (available < amount) {
            return false;
        }

        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!isMatchingOre(stack, styleId, blackVariant, rareVariant)) {
                continue;
            }
            int toShrink = Math.min(remaining, stack.getCount());
            stack.shrink(toShrink);
            remaining -= toShrink;
        }
        return remaining == 0;
    }

    private static boolean consumeDroppedOre(Entity swordSmith, String styleId, boolean blackVariant, boolean rareVariant, int amount) {
        if (!(swordSmith.level() instanceof ServerLevel serverLevel)) {
            return false;
        }

        AABB search = swordSmith.getBoundingBox().inflate(DROP_INTERACTION_RADIUS);
        List<ItemEntity> matchingItems = serverLevel.getEntitiesOfClass(
            ItemEntity.class,
            search,
            itemEntity -> isMatchingOre(itemEntity.getItem(), styleId, blackVariant, rareVariant)
        );

        int available = matchingItems.stream().mapToInt(item -> item.getItem().getCount()).sum();
        if (available < amount) {
            return false;
        }

        int remaining = amount;
        for (ItemEntity itemEntity : matchingItems) {
            ItemStack stack = itemEntity.getItem();
            int toShrink = Math.min(remaining, stack.getCount());
            stack.shrink(toShrink);
            remaining -= toShrink;

            if (stack.isEmpty()) {
                itemEntity.discard();
            } else {
                itemEntity.setItem(stack);
            }

            if (remaining == 0) {
                break;
            }
        }

        return remaining == 0;
    }

    private static boolean isMatchingOre(ItemStack stack, String styleId, boolean blackVariant, boolean rareVariant) {
        return canUseOreStack(stack)
            && styleId.equals(NichirinOreItem.getStyleId(stack))
            && blackVariant == NichirinOreItem.isBlackVariant(stack)
            && rareVariant == NichirinOreItem.isRareVariant(stack);
    }

    private static ItemStack createSwordFromOre(String styleId, boolean blackVariant, boolean rareVariant) {
        if (blackVariant) {
            ItemStack blackSword = new ItemStack(ModItems.NICHIRINSWORD_BLACK.get());
            if (!NichirinSwordBlack.assignStyle(blackSword, styleId)) {
                return ItemStack.EMPTY;
            }
            return blackSword;
        }

        if (rareVariant) {
            Item higherTierSword = resolveHigherTierSword(styleId);
            if (higherTierSword != null) {
                return new ItemStack(higherTierSword);
            }
        }

        Item swordItem = resolveLevelZeroSword(styleId);
        if (swordItem == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(swordItem);
    }

    private static void awardSunBladeAdvancement(Player player) {
        if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) {
            return;
        }

        Advancement advancement = serverPlayer.server.getAdvancements().getAdvancement(SUN_BLADE_ADVANCEMENT);
        if (advancement == null) {
            return;
        }

        var progress = serverPlayer.getAdvancements().getOrStartProgress(advancement);
        if (progress.isDone()) {
            return;
        }

        List<String> remainingCriteria = new ArrayList<>();
        for (String criterion : progress.getRemainingCriteria()) {
            remainingCriteria.add(criterion);
        }

        for (String criterion : remainingCriteria) {
            serverPlayer.getAdvancements().award(advancement, criterion);
        }
    }

    private static Item resolveLevelZeroSword(String styleId) {
        if ("thunder_breathing".equals(styleId)
                && com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig.enhancedThunderBreathing) {
            return java.util.concurrent.ThreadLocalRandom.current().nextInt(100) < 40
                ? ModItems.NICHIRINSWORD_THUNDER_BLUE.get()
                : ModItems.NICHIRINSWORD_THUNDER.get();
        }
        List<Item> swords = new ArrayList<>();

        boolean preferEnhanced = shouldPreferEnhancedSwords(styleId);
        for (SwordRegistry.RegisteredSword registered : SwordRegistry.getSwordsByStyleAndLevel(styleId, 0)) {
            swords.add(registered.getSwordItem());
        }

        if (!swords.isEmpty() && preferEnhanced) {
            return chooseDeterministicSword(swords);
        }

        for (SwordMetadataRegistry.SwordMetadata meta : SwordMetadataRegistry.getSwordsByStyleAndLevel(styleId, 0)) {
            Item item = meta.getSwordItem();
            if (item != null) {
                swords.add(item);
            }
        }

        return chooseDeterministicSword(swords);
    }

    private static Item resolveHigherTierSword(String styleId) {
        Item levelTwo = resolveSwordForLevel(styleId, 2);
        if (levelTwo != null) {
            return levelTwo;
        }
        return resolveSwordForLevel(styleId, 1);
    }

    private static Item resolveSwordForLevel(String styleId, int level) {
        List<Item> swords = new ArrayList<>();
        for (SwordRegistry.RegisteredSword registered : SwordRegistry.getSwordsByStyleAndLevel(styleId, level)) {
            swords.add(registered.getSwordItem());
        }
        for (SwordMetadataRegistry.SwordMetadata meta : SwordMetadataRegistry.getSwordsByStyleAndLevel(styleId, level)) {
            Item item = meta.getSwordItem();
            if (item != null) {
                swords.add(item);
            }
        }
        return chooseDeterministicSword(swords);
    }

    private static Item chooseDeterministicSword(List<Item> swords) {
        return swords.stream()
            .filter(item -> item != null)
            .sorted(Comparator.comparing(item -> {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                return id != null ? id.toString() : "";
            }))
            .findFirst()
            .orElse(null);
    }

    private static boolean shouldPreferEnhancedSwords(String styleId) {
        return switch (styleId) {
            case "mist_breathing" -> com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig.enhancedMistBreathing;
            case "beast_breathing" -> com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig.enhancedBeastBreathing;
            case "love_breathing" -> com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig.enhancedLoveBreathing;
            case "thunder_breathing" -> com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig.enhancedThunderBreathing;
            default -> false;
        };
    }
}
