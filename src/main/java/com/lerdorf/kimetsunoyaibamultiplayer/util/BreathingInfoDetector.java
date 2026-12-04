package com.lerdorf.kimetsunoyaibamultiplayer.util;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for detecting current breathing technique and form information.
 * Works with both single-style and multi-style nichirin swords.
 */
public class BreathingInfoDetector {
    private static final Pattern FORM_LABEL = Pattern.compile(
        "^(.*?)(?:(\\d+)(?:st|nd|rd|th)|(first|second|third|fourth|fifth|sixth|seventh|eighth|ninth|tenth|"
            + "eleventh|twelfth|thirteenth|fourteenth|fifteenth|sixteenth|seventeenth|eighteenth|nineteenth|twentieth))"
            + "\\s+(form|fang)\\b(.*)$",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern COLOR_CODE = Pattern.compile("§[0-9a-f]", Pattern.CASE_INSENSITIVE);
    private static final java.util.Set<net.minecraft.resources.ResourceLocation> BAMBOO_SWORD_IDS = java.util.Set.of(
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "bamboo_sword"),
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "nichirinsword_bamboo"),
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "nichirinsword_bamboo_2"),
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "sword_hairo"),
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "saber")
    );

    /**
     * Detects breathing information for the player's currently held sword.
     *
     * @param player The player holding the sword
     * @param heldSword The sword item in the player's main hand
     * @return BreathingInfo object containing style and form details, or null if no breathing form is active
     */
    public static BreathingInfo getBreathingInfo(Player player, ItemStack heldSword) {
        if (player == null) {
            return null;
        }

        if (heldSword.getItem() instanceof com.lerdorf.kimetsunoyaibamultiplayer.items.BloodDemonArtItem artItem) {
            return getBloodDemonArtInfo(heldSword, artItem);
        }
        if (heldSword.getItem() instanceof com.lerdorf.kimetsunoyaibamultiplayer.items.BloodDemonArtAxeItem artItem) {
            return getBloodDemonArtInfo(heldSword, artItem);
        }

        // Check if this is our mod's breathing sword
        if (heldSword.getItem() instanceof com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem breathingSword) {
            return getOurModBreathingInfo(player, heldSword, breathingSword);
        }

        // The enhanced selector owns the registry-backed base-sword display path.
        // When it is disabled, preserve the base mod/chat-backed path so the base
        // mod remains the sole source of form names and colors.
        if (Config.isEnhancedFormCycleEnabled() && BaseModSwordFormRegistry.isSupported(heldSword)) {
            return getBaseModSwordInfo(player, heldSword);
        }

        // For kimetsunoyaiba mod swords: Try to get display text from cache first
        if (player.level().isClientSide()) {
            String cachedText = com.lerdorf.kimetsunoyaibamultiplayer.client.BreathingFormTracker.getCachedDisplayText(
                player.getUUID(), heldSword);
            // If no sword-specific cache, try form-specific cache using current breathes
            if (cachedText == null) {
                double currentBreathes = player.getPersistentData().getDouble("breathes");
                int formIdForCache = com.lerdorf.kimetsunoyaibamultiplayer.util.VariationEncoder.getFormId(currentBreathes);
                cachedText = com.lerdorf.kimetsunoyaibamultiplayer.client.BreathingFormTracker
                    .getDisplayTextForForm(player.getUUID(), formIdForCache);

                if (com.lerdorf.kimetsunoyaibamultiplayer.Config.logDebug) {
                    com.lerdorf.kimetsunoyaibamultiplayer.Log.debugEvery("breathing-cache-miss:" + player.getUUID(), 2000,
                        "[BreathingInfoDetector] No sword-specific cache, using form-specific cache. currentBreathes: {}, formIdForCache: {}, cachedText: {}",
                        currentBreathes, formIdForCache, cachedText);
                }
            } else if (com.lerdorf.kimetsunoyaibamultiplayer.Config.logDebug) {
                com.lerdorf.kimetsunoyaibamultiplayer.Log.debugEvery("breathing-cache-hit:" + player.getUUID(), 2000,
                    "[BreathingInfoDetector] Using sword-specific cached text: {}", cachedText);
            }

            if (cachedText != null) {
                // Parse the cached display text to create BreathingInfo
                // Keep the original text WITH color codes for display
                BreathingInfo info = parseDisplayText(cachedText);
                if (info == null) {
                    return getBreathingInfoFromNBT(player, heldSword);
                }

                // Use the best-known breathes value (synced from server) for variation decoding
                double cachedBreathes = com.lerdorf.kimetsunoyaibamultiplayer.client.BreathingFormTracker
                    .getCachedForm(player.getUUID(), heldSword);
                double breathesValue = !Config.isEnhancedFormCycleEnabled()
                    ? info.fullBreathesValue
                    : cachedBreathes > 0.0
                        ? cachedBreathes
                        : player.getPersistentData().getDouble("breathes");

                if (com.lerdorf.kimetsunoyaibamultiplayer.Config.logDebug) {
                    com.lerdorf.kimetsunoyaibamultiplayer.Log.debugEvery("breathing-cache-values:" + player.getUUID(), 2000,
                        "[BreathingInfoDetector] cachedBreathes: {}, player NBT breathes: {}, using breathesValue: {}",
                        cachedBreathes, player.getPersistentData().getDouble("breathes"), breathesValue);
                }

                int formIdFromBreathes = com.lerdorf.kimetsunoyaibamultiplayer.util.VariationEncoder.getFormId(breathesValue);
                String baseFormText = Config.isEnhancedFormCycleEnabled()
                    ? com.lerdorf.kimetsunoyaibamultiplayer.client.BreathingFormTracker
                        .getDisplayTextForForm(player.getUUID(), formIdFromBreathes)
                    : info.originalColoredText;

                if (breathesValue > 0) {
                    int formId = formIdFromBreathes;
                    com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.PlayerData pdata =
                        com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.getOrCreate(player);
                    int variationIndex = pdata.getCurrentVariationIndex();

                    if (formId > 0) {
                        // Get sword ID for filtering variations
                        String swordId = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(heldSword.getItem()).toString();
                        int totalVariations = com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
                            .getVariationCount(formId, swordId);
                        String variationName = null;
                        if (variationIndex > 0) {
                            var variation = com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
                                .getVariation(formId, variationIndex, swordId);
                            if (variation != null) {
                                variationName = variation.getName();
                            }
                        }

                        // Base form: reuse cached colored text so we don't show "Form 102"
                        if (variationIndex == 0) {
                            String colored = baseFormText != null ? baseFormText : info.originalColoredText;
                            // Ensure we show the real base form name (not "Form 102")
                            String displayFormName = info.formName;
                            return new BreathingInfo(
                                info.styleName,
                                displayFormName,
                                info.formNumber,
                                info.styleRange,
                                breathesValue,
                                colored,
                                variationIndex,
                                totalVariations,
                                null
                            );
                        }

                        // Variations: rebuild colored display using base form's color
                        String sourceText = baseFormText != null ? baseFormText : info.originalColoredText;
                        String stylePart = extractStylePart(sourceText);
                        String formColor = extractLeadingColor(sourceText);
                        String displayFormName = variationName != null ? variationName : info.formName;
                        String rebuiltColored = null;
                        if (stylePart != null && formColor != null) {
                            rebuiltColored = stylePart + " " + formColor + displayFormName;
                        }

                        return new BreathingInfo(
                            info.styleName,
                            displayFormName,
                            info.formNumber,
                            info.styleRange,
                            breathesValue,
                            rebuiltColored != null ? rebuiltColored : info.originalColoredText,
                            variationIndex,
                            totalVariations,
                            variationName
                        );
                    }
                }

                return info;
            }
        }

        // Fallback: Use NBT-based detection (for when cache doesn't have it yet)
        return getBreathingInfoFromNBT(player, heldSword);
    }

    private static BreathingInfo getBaseModSwordInfo(Player player, ItemStack heldSword) {
        double cachedBreathes = com.lerdorf.kimetsunoyaibamultiplayer.client.BreathingFormTracker
            .getCachedForm(player.getUUID(), heldSword);
        double breathes = cachedBreathes > 0.0
            ? cachedBreathes : player.getPersistentData().getDouble("breathes");
        int formId = com.lerdorf.kimetsunoyaibamultiplayer.util.VariationEncoder.getFormId(breathes);
        boolean tanjiroSword = BaseModSwordFormRegistry.isTanjiroSword(heldSword);
        boolean hinokamiMode = tanjiroSword && heldSword.hasTag() && heldSword.getTag().getBoolean("switch");
        if (tanjiroSword && hinokamiMode && !BaseModSwordFormRegistry.isHinokamiForm(formId)) {
            formId = 201;
        } else if (tanjiroSword && !hinokamiMode &&
            (BaseModSwordFormRegistry.isHinokamiForm(formId)
                || BaseModSwordFormRegistry.isHinokamiSwitchForm(formId))) {
            formId = 601;
        }
        BaseModSwordFormRegistry.FormDefinition form = BaseModSwordFormRegistry.getForm(heldSword, formId);
        if (form == null) {
            return null;
        }

        String swordId = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(heldSword.getItem()).toString();
        com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.PlayerData data =
            com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.getOrCreate(player.getUUID());
        int variationIndex = data.getCurrentVariationIndex();
        int totalVariations = getBaseModVariationCount(formId, form.name(), swordId);
        String styleName = BaseModSwordFormRegistry.getStyleName(heldSword);
        if (styleName.isBlank()) {
            styleName = LocalizationHelper.breathingStyleFromFormId(formId, "").getString();
        }
        if (hinokamiMode) {
            String display = "Hinokami Kagura: " + form.name();
            return new BreathingInfo("Hinokami Kagura", form.name(), 0, 200, formId,
                BaseModSwordFormRegistry.getColor(heldSword, formId) + display,
                variationIndex, totalVariations, null);
        }
        boolean formIncludesStyle = !styleName.isBlank() && form.name().startsWith(styleName + " ");
        String baseDisplayName = styleName.isBlank() || formIncludesStyle
            ? form.name() : styleName + " " + form.name();
        String displayName = baseDisplayName;
        if (variationIndex > 0) {
            var variation = getBaseModVariation(formId, form.name(), variationIndex, swordId);
            if (variation != null) {
                displayName = variation.getName();
            }
        }

        String formColor = BaseModSwordFormRegistry.getColor(heldSword, formId);
        return new BreathingInfo(styleName, displayName, formId % 100, (formId / 100) * 100,
            formId, formColor + displayName, variationIndex, totalVariations,
            displayName.equals(baseDisplayName) ? null : displayName);
    }

    private static int getBaseModVariationCount(int formId, String formName, String swordId) {
        int count = com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
            .getVariationCount(formId, swordId);
        return count > 0
            ? count
            : com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
                .getVariationCountBySubstring(formName, swordId);
    }

    private static com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingFormVariation
        getBaseModVariation(int formId, String formName, int variationIndex, String swordId) {
        var variation = com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
            .getVariation(formId, variationIndex, swordId);
        return variation != null
            ? variation
            : com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
                .getVariationBySubstring(formName, variationIndex, swordId);
    }

    private static BreathingInfo getBloodDemonArtInfo(ItemStack stack,
                                                      com.lerdorf.kimetsunoyaibamultiplayer.items.BloodDemonArtItem artItem) {
        String display = artItem.getDisplayText(stack);
        if (display == null || display.isEmpty()) {
            return null;
        }

        String[] parts = display.split(": ", 2);
        String styleName = parts.length > 0 ? parts[0] : display;
        String formName = parts.length > 1 ? parts[1] : display;
        return new BreathingInfo(
            styleName,
            formName,
            artItem.getSelectedFormIndex(stack) + 1,
            0,
            0.0,
            "§2" + display,
            0,
            0,
            null
        );
    }

    private static BreathingInfo getBloodDemonArtInfo(ItemStack stack,
                                                      com.lerdorf.kimetsunoyaibamultiplayer.items.BloodDemonArtAxeItem artItem) {
        String display = artItem.getDisplayText(stack);
        if (display == null || display.isEmpty()) {
            return null;
        }

        String[] parts = display.split(": ", 2);
        String styleName = parts.length > 0 ? parts[0] : display;
        String formName = parts.length > 1 ? parts[1] : display;
        return new BreathingInfo(
            styleName,
            formName,
            artItem.getSelectedFormIndex(stack) + 1,
            0,
            0.0,
            "§2" + display,
            0,
            0,
            null
        );
    }

    /**
     * Parses breathing form information from kimetsunoyaiba mod's chat message format.
     * Expected formats:
     * - "Water Breathing 2nd Form: Water Wheel" (common format)
     * - "Water Breathing - First Form: Water Surface Slash" (alternate format)
     * Preserves the original colored text for display.
     */
    public static BreathingInfo parseDisplayText(String displayText) {
        if (displayText == null || displayText.isEmpty()) {
            return null;
        }

        // Remove color codes for easier parsing
        String cleanText = displayText.replaceAll("§.", "");

        // Split by " - " to separate technique name and form name
        String[] parts = cleanText.split(" - ");
        if (parts.length != 2) {
            // Try alternate separators
            parts = cleanText.split(":", 2);
            if (parts.length < 2) {
                return null;
            }
        }

        String styleName = parts[0].trim();
        String formName = parts.length > 1 ? parts[1].trim() : "";

        // Extract form number - check BOTH styleName and formName since the format varies
        // e.g., "Water Breathing 2nd Form" or "First Form: Water Surface Slash"
        int formNumber = extractFormNumber(styleName);
        if (formNumber == 1 && !styleName.contains("First") && !styleName.contains("1st")) {
            // Didn't find form number in styleName, try formName
            formNumber = extractFormNumber(formName);
        }

        // Estimate style range from style name
        int styleRange = getStyleRangeFromName(styleName);

        // Create pseudo breathes value
        double pseudoBreathes = styleRange + formNumber;

        // IMPORTANT: Look up variation data for base mod swords
        // Extract form ID and check for registered variations
        int formId = com.lerdorf.kimetsunoyaibamultiplayer.util.BaseModStyleMapping.getFormId(pseudoBreathes);
        int variationIndex = 0;
        int totalVariations = 0;
        String variationName = null;

        if (formId > 0) {
            // Get total variations for this form
            totalVariations = com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
                .getVariationCount(formId, null);

            // Try to get player's current variation index
            // Note: This requires player context, which we don't have here
            // The variation index will be retrieved separately by the overlay
            // For now, we just include the total count so the UI can show "(1/N)"
        }

        // Pass the original colored text to preserve exact formatting from chat
        return new BreathingInfo(styleName, formName, formNumber, styleRange, pseudoBreathes,
                                displayText, variationIndex, totalVariations, variationName);
    }

    /**
     * Extracts form number from form name string.
     * Handles formats like "First", "Second", "2nd", "3rd", etc.
     */
    private static int extractFormNumber(String formName) {
        // Handle written-out numbers
        if (formName.contains("First")) return 1;
        if (formName.contains("Second")) return 2;
        if (formName.contains("Third")) return 3;
        if (formName.contains("Fourth")) return 4;
        if (formName.contains("Fifth")) return 5;
        if (formName.contains("Sixth")) return 6;
        if (formName.contains("Seventh")) return 7;
        if (formName.contains("Eighth")) return 8;
        if (formName.contains("Ninth")) return 9;
        if (formName.contains("Tenth")) return 10;
        if (formName.contains("Eleventh")) return 11;
        if (formName.contains("Twelfth")) return 12;
        if (formName.contains("Thirteenth")) return 13;

        // Handle numeric formats: "2nd", "3rd", "4th", etc.
        // Split by spaces and look for numbers or ordinal suffixes
        String[] words = formName.split(" ");
        for (String word : words) {
            // Remove common suffixes (st, nd, rd, th)
            String numStr = word.replaceAll("(?i)(st|nd|rd|th)", "");
            try {
                int num = Integer.parseInt(numStr);
                if (num > 0 && num <= 20) { // Sanity check
                    return num;
                }
            } catch (NumberFormatException e) {
                // Continue checking other words
            }
        }

        return 1; // Default to first form
    }

    /**
     * Gets style range number from style name.
     * First checks the BreathingStyleRegistry for dynamically registered styles,
     * then falls back to hardcoded mappings for kimetsunoyaiba mod styles.
     */
    private static int getStyleRangeFromName(String styleName) {
        // First, check the registry for dynamically registered styles
        int registeredRange = com.lerdorf.kimetsunoyaibamultiplayer.api.BreathingStyleRegistry
            .getStyleRangeByName(styleName);
        if (registeredRange != 0) {
            return registeredRange;
        }

        // Fallback to hardcoded mappings for base mod breathing styles (0-2000 range only)
        // NOTE: Ice (4300) and Frost (4200) are from ADDONS, not the base mod
        if (styleName.contains("Water")) return 100;
        if (styleName.contains("Beast")) return 200;
        if (styleName.contains("Thunder")) return 300;
        if (styleName.contains("Flame")) return 400;
        if (styleName.contains("Wind")) return 500;
        if (styleName.contains("Stone")) return 600;
        if (styleName.contains("Mist")) return 700;
        if (styleName.contains("Serpent")) return 800;
        if (styleName.contains("Sound")) return 900;
        if (styleName.contains("Moon")) return 1100;
        if (styleName.contains("Sun") || styleName.contains("Hinokami")) return 1200;
        if (styleName.contains("Flower")) return 1300;
        if (styleName.contains("Insect")) return 1400;
        if (styleName.contains("Love")) return 1500;
        if (styleName.contains("Cherry")) return 1700;  // Cherry Blossom or Bamboo
        if (styleName.contains("Sakura")) return 1800;
        // Ice and Frost breathing are from addons (4200+, 4300+) - not handled here
        return 0;
    }

    /**
     * Fallback method: Gets breathing info from NBT data.
     * This is only used when cache is empty (e.g., first time holding a sword before cycling).
     * Returns a simple generic message until player cycles forms and chat message populates the cache.
     */
    private static BreathingInfo getBreathingInfoFromNBT(Player player, ItemStack heldSword) {
        // Use authoritative NBT breathes (server-synced) to avoid stale cached values
        double playerBreathes = player.getPersistentData().getDouble("breathes");

        if (com.lerdorf.kimetsunoyaibamultiplayer.Config.logDebug) {
            com.lerdorf.kimetsunoyaibamultiplayer.Log.debugEvery("breathing-nbt:" + player.getUUID(), 2000,
                "[BreathingInfoDetector] getBreathingInfoFromNBT - playerBreathes from NBT: {}", playerBreathes);
        }

        // Check if sword modifies the breathing style (multi-style swords)
        double selectOffset = 0.0;

        if (heldSword != null && !heldSword.isEmpty()) {
            CompoundTag tag = heldSword.getTag();
            if (tag != null && tag.contains("select")) {
                selectOffset = tag.getDouble("select");
                if (com.lerdorf.kimetsunoyaibamultiplayer.Config.logDebug) {
                    com.lerdorf.kimetsunoyaibamultiplayer.Log.debugEvery("breathing-select:" + player.getUUID(), 2000,
                        "[BreathingInfoDetector] Sword has selectOffset: {}", selectOffset);
                }
            }
        }

        // Calculate actual breathes value (with selectOffset for multi-style swords)
        // This is only used for determining style/form, NOT for display
        double actualBreathes = playerBreathes + selectOffset;

        // If no breathes value, return null (no form selected yet)
        if (actualBreathes == 0.0) {
            return null;
        }

        // Simple extraction: style and form number (using actualBreathes with selectOffset)
        int breathingStyle = (int)(actualBreathes / 100) * 100;
        int formNumber = (int)actualBreathes % 100;

        // CRITICAL FIX: Use playerBreathes (not actualBreathes) for form ID extraction
        // The breathes NBT value should already be the base form ID (without selectOffset)
        // SelectOffset is only used by the base mod for multi-style sword display, not for our system
        int formId = com.lerdorf.kimetsunoyaibamultiplayer.util.VariationEncoder.getFormId(playerBreathes);

        if (com.lerdorf.kimetsunoyaibamultiplayer.Config.logDebug) {
            com.lerdorf.kimetsunoyaibamultiplayer.Log.debugEvery("breathing-derived:" + player.getUUID(), 2000,
                "[BreathingInfoDetector] actualBreathes: {}, formId: {}, breathingStyle: {}, formNumber: {}",
                actualBreathes, formId, breathingStyle, formNumber);
        }

        com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.PlayerData pdata =
            com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.getOrCreate(player.getUUID());
        int variationIndex = pdata.getCurrentVariationIndex();

        String variationName = null;
        int totalVariations = 0;

        if (formId > 0) {
            // Get sword ID for filtering variations
            String swordId = heldSword != null && !heldSword.isEmpty()
                ? net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(heldSword.getItem()).toString()
                : null;
            totalVariations = com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
                .getVariationCount(formId, swordId);

            if (variationIndex > 0) {
                com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingFormVariation variation =
                    com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry
                        .getVariation(formId, variationIndex, swordId);
                if (variation != null) {
                    variationName = variation.getName();
                }
            }
        }

        // Use simple generic names - chat messages will provide the real names
        String styleName = "";
        String formName = variationName != null ? variationName : "";

        // CRITICAL FIX: Return playerBreathes (base form ID) as fullBreathesValue, NOT actualBreathes
        // actualBreathes (with selectOffset) should only be used for internal base mod compatibility
        return new BreathingInfo(styleName, formName, formNumber, breathingStyle, playerBreathes,
                                null, variationIndex, totalVariations, variationName);
    }

    /**
     * Gets breathing information for our mod's breathing swords.
     */
    private static BreathingInfo getOurModBreathingInfo(Player player, ItemStack heldSword,
                                                        com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem breathingSword) {
        // Get the breathing technique from the sword
        com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingTechnique technique;
        if (breathingSword instanceof com.lerdorf.kimetsunoyaibamultiplayer.items.NichirinSwordBlack blackSword) {
            technique = blackSword.getEffectiveTechnique(heldSword, player);
        } else {
            technique = breathingSword.getBreathingTechnique();
        }
        if (technique == null) {
            return null;
        }

        // Get player's breathing data (this will load from NBT if on server)
        com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.PlayerData data =
            com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.getOrCreate(player);

        int baseFormIndex = data.getCurrentFormIndex(
            com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData.getTechniqueKey(
                technique.getName()
            )
        );
        int variationIndex = data.getCurrentVariationIndex();

        // Get form object (use base form index)
        com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingForm form = technique.getForm(baseFormIndex);

        if (form == null) {
            return null;
        }

        // Custom swords store the selected variation in PlayerBreathingData, not in the
        // breathes value (breathes stays a plain base form ID). Only decode a variation
        // from breathes when it is actually encoded; otherwise decoding a plain form ID
        // would always yield variation 0 and clobber the synced variation index, which
        // is why the HUD stayed on "1/N" for enhanced love breathing.
        double cachedBreathes = com.lerdorf.kimetsunoyaibamultiplayer.client.BreathingFormTracker
            .getCachedForm(player.getUUID(), player.getMainHandItem());
        double breathesValue = cachedBreathes > 0.0 ? cachedBreathes : player.getPersistentData().getDouble("breathes");
        if (com.lerdorf.kimetsunoyaibamultiplayer.util.VariationEncoder.isEncoded(breathesValue)
            && com.lerdorf.kimetsunoyaibamultiplayer.util.VariationEncoder.getFormId(breathesValue) == form.getFormId()) {
            variationIndex = com.lerdorf.kimetsunoyaibamultiplayer.util.VariationEncoder.getVariationIndex(breathesValue);
        }

        // Get registered sword info for variation lookup
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.RegisteredSword registeredSword =
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.getSword(breathingSword);
        String swordId = registeredSword != null ? registeredSword.getSwordId() : breathingSword.toString();

        // Get form ID for variation lookup
        int formId = form.getFormId();

        // Check for active variation
        com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingFormVariation variation = null;
        String variationName = null;
        String displayFormName = form.getName(); // Default to base form name

        if (variationIndex > 0) {
            variation = com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry.getVariation(
                formId, variationIndex, swordId);
            if (variation != null) {
                variationName = variation.getName();
                displayFormName = variationName; // Replace form name with variation name
            }
        }

        // Get total variation count for this form using form ID
        int totalVariations = com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry.getVariationCount(
            formId, swordId);

        // Extract names
        String techniqueName = technique.getName();

        // Create a pseudo breathes value for consistency (technique type * 100 + form number)
        // Our forms are 0-indexed, so add 1 to make them 1-indexed like kimetsunoyaiba mod
        int formNumber = baseFormIndex + 1;
        int styleRange = getTechniqueTypeNumber(techniqueName) * 100;
        double displayBreathes = breathesValue > 0.0 ? breathesValue : (styleRange + formNumber);

        // Construct colored display text using technique's colors
        String techniqueColor = technique.getTechniqueColor();
        String formColor = technique.getFormColor();
        String coloredDisplayText;
        if (startsWithTechniqueName(displayFormName, techniqueName)) {
            // Form already includes style name (e.g., "Thunder Breathing 1st Form..."), avoid duplicating it.
            coloredDisplayText = formColor + displayFormName;
        } else {
            coloredDisplayText = techniqueColor + techniqueName + " - " + formColor + displayFormName;
        }

        return new BreathingInfo(techniqueName, displayFormName, formNumber, styleRange, displayBreathes,
                                coloredDisplayText, variationIndex, totalVariations, variationName);
    }

    /**
     * Maps our mod's technique names to number ranges (matching kimetsunoyaiba mod's numbering system).
     * First checks the BreathingStyleRegistry, then falls back to hardcoded values.
     */
    private static int getTechniqueTypeNumber(String techniqueName) {
        // First, check the registry
        int registeredRange = com.lerdorf.kimetsunoyaibamultiplayer.api.BreathingStyleRegistry
            .getStyleRangeByName(techniqueName);
        if (registeredRange != 0) {
            return registeredRange / 100; // Convert range to type number
        }

        // Fallback to hardcoded mappings
        if (techniqueName.contains("Ice")) return 10;
        if (techniqueName.contains("Frost")) return 16;
        if (techniqueName.contains("Cherry Blossom")) return 17;
        if (techniqueName.contains("Sakura")) return 18;
        // Add more as techniques are added
        return 0;
    }

    private static boolean startsWithTechniqueName(String formName, String techniqueName) {
        if (formName == null || techniqueName == null) {
            return false;
        }
        String normalizedForm = formName.toLowerCase().trim();
        String normalizedTechnique = techniqueName.toLowerCase().trim();
        return !normalizedTechnique.isEmpty() && normalizedForm.startsWith(normalizedTechnique);
    }

    /**
     * Gets the breathing style name from the style number.
     * Used only as fallback when cache is empty.
     * First checks the BreathingStyleRegistry, then falls back to hardcoded mappings.
     */
    private static String getBreathingStyleName(int breathingStyle) {
        // First, check the registry
        var registeredStyle = com.lerdorf.kimetsunoyaibamultiplayer.api.BreathingStyleRegistry
            .getStyleByRange(breathingStyle);
        if (registeredStyle != null) {
            return registeredStyle.getStyleName();
        }

        // Fallback to hardcoded mappings for base mod breathing styles only (0-2000 range)
        // NOTE: Ice and Frost are from addons, not the base mod
        return switch (breathingStyle) {
            case 100 -> "Water Breathing";
            case 200 -> "Beast Breathing";
            case 300 -> "Thunder Breathing";
            case 400 -> "Flame Breathing";
            case 500 -> "Wind Breathing";
            case 600 -> "Stone Breathing";
            case 700 -> "Mist Breathing";
            case 800 -> "Serpent Breathing";
            case 900 -> "Sound Breathing";
            case 1100 -> "Moon Breathing";
            case 1200 -> "Sun Breathing";
            case 1300 -> "Flower Breathing";
            case 1400 -> "Insect Breathing";
            case 1500 -> "Love Breathing";
            case 1700 -> "Cherry Blossom Breathing";  // Or Bamboo
            case 1800 -> "Sakura Breathing";
            // Ice (4300) and Frost (4200) are addon breathing styles, not base mod
            default -> "";
        };
    }

    /**
     * Checks if an item is a nichirin sword (from this mod, base mod, or any addon).
     */
    public static boolean isNichirinSword(ItemStack item) {
        if (item == null || item.isEmpty()) {
            return false;
        }

        // Check if it's our mod's breathing sword
        if (item.getItem() instanceof com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) {
            return true;
        }

        // Check if it's registered in SwordRegistry (addon support)
        if (com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.getSword(item.getItem()) != null) {
            return true;
        }

        net.minecraft.resources.ResourceLocation registryId = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item.getItem());
        if (registryId != null && BAMBOO_SWORD_IDS.contains(registryId)) {
            return true;
        }

        String itemId = item.getItem().toString().toLowerCase();

        // Check for kimetsunoyaiba mod swords
        if (itemId.contains("nichirin") || itemId.contains("nitirintou") || itemId.contains("sword_kokushibo") || itemId.contains("sword_hairo")) {
            return true;
        }

        // Check for our mod's breathing swords (fallback string check)
        if (itemId.contains("breathingsword") || itemId.contains("nichirinsword")) {
            return true;
        }

        return false;
    }

    /**
     * Extract the style part (prefix before " - ") from a colored chat string.
     */
    private static String extractStylePart(String coloredText) {
        if (coloredText == null) return null;
        int idx = coloredText.indexOf(" - ");
        if (idx <= 0) return null;
        return coloredText.substring(0, idx);
    }

    /**
     * Extract the first color code (two chars) from the text (e.g., §b).
     */
    private static String extractLeadingColor(String coloredText) {
        if (coloredText == null) return null;
        int idx = coloredText.indexOf('§');
        if (idx >= 0 && idx + 1 < coloredText.length()) {
            return coloredText.substring(idx, idx + 2);
        }
        return null;
    }

    /**
     * Data class containing breathing technique information.
     */
    public static class BreathingInfo {
        public final String styleName;
        public final String formName;
        public final int formNumber;
        public final int styleRange;
        public final double fullBreathesValue;
        public final String originalColoredText; // Original text from chat with color codes preserved

        // Variation data (for our mod's breathing swords)
        public final int currentVariationIndex; // 0 = base form, 1+ = variations
        public final int totalVariations;       // Total number of variations available for this form
        public final String variationName;      // Name of active variation (null if base form)

        public BreathingInfo(String styleName, String formName, int formNumber, int styleRange, double fullBreathesValue) {
            this(styleName, formName, formNumber, styleRange, fullBreathesValue, null, 0, 0, null);
        }

        public BreathingInfo(String styleName, String formName, int formNumber, int styleRange, double fullBreathesValue, String originalColoredText) {
            this(styleName, formName, formNumber, styleRange, fullBreathesValue, originalColoredText, 0, 0, null);
        }

        public BreathingInfo(String styleName, String formName, int formNumber, int styleRange, double fullBreathesValue,
                           String originalColoredText, int currentVariationIndex, int totalVariations, String variationName) {
            this.styleName = styleName;
            this.formName = formName;
            this.formNumber = formNumber;
            this.styleRange = styleRange;
            this.fullBreathesValue = fullBreathesValue;
            this.originalColoredText = originalColoredText;
            this.currentVariationIndex = currentVariationIndex;
            this.totalVariations = totalVariations;
            this.variationName = variationName;
        }

        /**
         * Returns formatted string matching the chat display.
         * If we have the original text from chat, use that directly.
         * Otherwise, construct it with plain text to match kimetsunoyaiba mod's format.
         */
        public String getColoredDisplay() {
            if (originalColoredText != null && !originalColoredText.isEmpty()) {
                return canonicalizeDisplay(originalColoredText);
            }
            return styleName + " " + formName;
        }

        @Override
        public String toString() {
            return styleName + " " + formName;
        }

        private String canonicalizeDisplay(String displayText) {
            String clean = displayText.replaceAll("§.", "").trim();
            String style = styleName == null ? "" : styleName.trim();
            String form = formName == null ? "" : formName.trim();
            int number = formNumber;

            Matcher styleMatch = FORM_LABEL.matcher(style);
            if (styleMatch.matches() && !styleMatch.group(1).trim().isEmpty()) {
                String prefix = styleMatch.group(1) != null ? styleMatch.group(1) : styleMatch.group(3);
                style = prefix == null ? "" : prefix.trim();
            }

            Matcher formMatch = FORM_LABEL.matcher(form);
            String formType = "Form";
            String suffix = form;
            if (formMatch.matches()) {
                String writtenNumber = formMatch.group(3);
                if (formMatch.group(2) != null) {
                    number = Integer.parseInt(formMatch.group(2));
                } else if (writtenNumber != null) {
                    number = ordinalNumber(writtenNumber);
                }
                formType = formMatch.group(4);
                suffix = formMatch.group(5).trim();
                if (suffix.startsWith(":")) {
                    suffix = suffix.substring(1).trim();
                }
            } else {
                int colon = form.indexOf(':');
                if (colon >= 0) {
                    suffix = form.substring(colon + 1).trim();
                }
            }

            if (number <= 0 || style.isEmpty()) {
                return displayText.replace(" - ", " ");
            }

            Matcher sourceLabel = FORM_LABEL.matcher(clean);
            int sourceFormStart = sourceLabel.matches()
                ? sourceLabel.start(sourceLabel.group(2) != null ? 2 : 3) : -1;
            int sourceSuffixStart = sourceFormStart >= 0 ? clean.indexOf(':', sourceFormStart) + 1 : -1;
            if (sourceSuffixStart > 0) {
                while (sourceSuffixStart < clean.length() && Character.isWhitespace(clean.charAt(sourceSuffixStart))) {
                    sourceSuffixStart++;
                }
            }

            StringBuilder result = new StringBuilder(style)
                .insert(0, colorAt(displayText, 0))
                .append(' ');
            String activeColor = colorAt(displayText, 0);
            activeColor = appendColorTransition(result, activeColor,
                sourceFormStart >= 0 ? colorAt(displayText, sourceFormStart) : activeColor);
            result.append(ordinal(number))
                .append(' ')
                .append(Character.toUpperCase(formType.charAt(0)))
                .append(formType.substring(1).toLowerCase(Locale.ROOT));
            if (!suffix.isEmpty()) {
                result.append(": ");
                activeColor = appendColorTransition(result, activeColor,
                    sourceSuffixStart >= 0 ? colorAt(displayText, sourceSuffixStart) : activeColor);
                result.append(suffix);
            }

            return result.toString();
        }

        private static int ordinalNumber(String value) {
            return switch (value.toLowerCase(Locale.ROOT)) {
                case "first" -> 1;
                case "second" -> 2;
                case "third" -> 3;
                case "fourth" -> 4;
                case "fifth" -> 5;
                case "sixth" -> 6;
                case "seventh" -> 7;
                case "eighth" -> 8;
                case "ninth" -> 9;
                case "tenth" -> 10;
                case "eleventh" -> 11;
                case "twelfth" -> 12;
                case "thirteenth" -> 13;
                case "fourteenth" -> 14;
                case "fifteenth" -> 15;
                case "sixteenth" -> 16;
                case "seventeenth" -> 17;
                case "eighteenth" -> 18;
                case "nineteenth" -> 19;
                case "twentieth" -> 20;
                default -> 0;
            };
        }

        private static String ordinal(int number) {
            int mod100 = number % 100;
            if (mod100 >= 11 && mod100 <= 13) {
                return number + "th";
            }
            return number + switch (number % 10) {
                case 1 -> "st";
                case 2 -> "nd";
                case 3 -> "rd";
                default -> "th";
            };
        }

        private static String colorAt(String text, int visibleIndex) {
            String activeColor = "";
            int visibleCharacters = 0;
            for (int i = 0; i < text.length(); i++) {
                if (text.charAt(i) == '§' && i + 1 < text.length()) {
                    String code = text.substring(i, i + 2);
                    if (COLOR_CODE.matcher(code).matches()) {
                        activeColor = code;
                    } else if (code.equalsIgnoreCase("§r")) {
                        activeColor = "";
                    }
                    i++;
                } else {
                    if (visibleCharacters++ >= visibleIndex) {
                        return activeColor;
                    }
                }
            }
            return activeColor;
        }

        private static String appendColorTransition(StringBuilder result, String activeColor, String targetColor) {
            if (activeColor.equalsIgnoreCase(targetColor)) {
                return activeColor;
            }
            result.append(targetColor.isEmpty() ? "§r" : targetColor);
            return targetColor;
        }
    }
}
