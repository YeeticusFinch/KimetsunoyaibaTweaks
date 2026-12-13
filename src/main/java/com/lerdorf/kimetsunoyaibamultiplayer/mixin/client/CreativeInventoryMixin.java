package com.lerdorf.kimetsunoyaibamultiplayer.mixin.client;

import com.lerdorf.kimetsunoyaibamultiplayer.client.gui.CreativeSubTab;
import com.lerdorf.kimetsunoyaibamultiplayer.client.gui.CreativeSubTabButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Adds data-driven subcategories to the KnY Additions creative inventory.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeInventoryMixin
    extends EffectRenderingInventoryScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    private float scrollOffs;

    @Shadow
    private boolean scrolling;

    @Unique
    private static final ResourceLocation KNY$MAIN_TAB =
        new ResourceLocation("kimetsunoyaibamultiplayer", "kny_additions");

    @Unique
    private static final int KNY$TABS_PER_PAGE = 4;

    @Unique
    private static CreativeSubTab KNY$selectedCategory = CreativeSubTab.ALL;

    @Unique
    private static int KNY$categoryPage;

    @Unique
    private final List<CreativeSubTabButton> KNY$buttons = new ArrayList<>();

    @Unique
    private Button KNY$previousPage;

    @Unique
    private Button KNY$nextPage;

    protected CreativeInventoryMixin(
        CreativeModeInventoryScreen.ItemPickerMenu menu,
        Inventory inventory,
        Component title
    ) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void KNY$init(CallbackInfo ci) {
        KNY$buttons.clear();

        KNY$previousPage = addRenderableWidget(Button.builder(
            Component.literal("▲"),
            button -> KNY$changePage(-1)
        ).bounds(leftPos - 24, topPos - 20, 20, 18).build());

        KNY$nextPage = addRenderableWidget(Button.builder(
            Component.literal("▼"),
            button -> KNY$changePage(1)
        ).bounds(leftPos - 24, topPos + 116, 20, 18).build());

        KNY$rebuildButtons();
        if (KNY$isOurTab()) {
            KNY$applyCategory();
        }
    }

    @Inject(method = "selectTab", at = @At("TAIL"))
    private void KNY$onSelectTab(CreativeModeTab tab, CallbackInfo ci) {
        KNY$updateButtonVisibility();
        if (KNY$isOurTab()) {
            KNY$applyCategory();
        }
    }

    @Inject(method = "refreshCurrentTabContents", at = @At("TAIL"))
    private void KNY$onRefreshContents(Collection<ItemStack> items, CallbackInfo ci) {
        if (KNY$isOurTab()) {
            KNY$applyCategory();
        }
    }

    @Unique
    private boolean KNY$isOurTab() {
        return selectedTab != null
            && KNY$MAIN_TAB.equals(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab));
    }

    @Unique
    private void KNY$applyCategory() {
        if (!KNY$isOurTab()) {
            return;
        }

        CreativeModeInventoryScreen.ItemPickerMenu picker = getMenu();
        picker.items.clear();
        for (ItemStack stack : selectedTab.getDisplayItems()) {
            if (KNY$selectedCategory.matches(stack)) {
                picker.items.add(stack.copy());
            }
        }

        scrollOffs = 0.0F;
        scrolling = false;
        picker.scrollTo(0.0F);

        for (CreativeSubTabButton button : KNY$buttons) {
            button.setSelected(button.getCategory() == KNY$selectedCategory);
        }
    }

    @Unique
    private int KNY$getMaxPage() {
        return (CreativeSubTab.values().length - 1) / KNY$TABS_PER_PAGE;
    }

    @Unique
    private void KNY$changePage(int direction) {
        int newPage = Math.max(0, Math.min(KNY$getMaxPage(), KNY$categoryPage + direction));
        if (newPage != KNY$categoryPage) {
            KNY$categoryPage = newPage;
            KNY$rebuildButtons();
        }
    }

    @Unique
    private void KNY$rebuildButtons() {
        for (CreativeSubTabButton button : KNY$buttons) {
            removeWidget(button);
        }
        KNY$buttons.clear();

        CreativeSubTab[] categories = CreativeSubTab.values();
        int start = KNY$categoryPage * KNY$TABS_PER_PAGE;
        int end = Math.min(start + KNY$TABS_PER_PAGE, categories.length);

        for (int i = start; i < end; i++) {
            CreativeSubTab category = categories[i];
            int row = i - start;
            CreativeSubTabButton button = new CreativeSubTabButton(
                leftPos - 30,
                topPos + row * 29,
                category,
                pressed -> {
                    KNY$selectedCategory = category;
                    KNY$applyCategory();
                }
            );
            button.setSelected(category == KNY$selectedCategory);
            KNY$buttons.add(button);
            addRenderableWidget(button);
        }

        KNY$updateButtonVisibility();
    }

    @Unique
    private void KNY$updateButtonVisibility() {
        boolean visible = KNY$isOurTab();
        for (CreativeSubTabButton button : KNY$buttons) {
            button.visible = visible;
            button.active = visible;
        }

        if (KNY$previousPage != null) {
            KNY$previousPage.visible = visible && KNY$categoryPage > 0;
            KNY$previousPage.active = KNY$previousPage.visible;
        }
        if (KNY$nextPage != null) {
            KNY$nextPage.visible = visible && KNY$categoryPage < KNY$getMaxPage();
            KNY$nextPage.active = KNY$nextPage.visible;
        }
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void KNY$checkOutsideClick(
        double mouseX,
        double mouseY,
        int guiLeft,
        int guiTop,
        int mouseButton,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!KNY$isOurTab()) {
            return;
        }

        for (CreativeSubTabButton button : KNY$buttons) {
            if (button.visible && button.isMouseOver(mouseX, mouseY)) {
                cir.setReturnValue(false);
                return;
            }
        }

        if (KNY$previousPage != null
            && KNY$previousPage.visible
            && KNY$previousPage.isMouseOver(mouseX, mouseY)) {
            cir.setReturnValue(false);
            return;
        }

        if (KNY$nextPage != null
            && KNY$nextPage.visible
            && KNY$nextPage.isMouseOver(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }
}
