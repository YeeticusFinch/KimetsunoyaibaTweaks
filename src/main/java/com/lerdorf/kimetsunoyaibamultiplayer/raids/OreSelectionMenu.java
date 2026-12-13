package com.lerdorf.kimetsunoyaibamultiplayer.raids;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/**
 * Menu for ore selection. Every interaction with an ore slot is selection
 * logic, rather than a normal inventory transfer.
 */
public class OreSelectionMenu extends ChestMenu {
    private static final int ORE_SLOT_COUNT = 27;

    private final OreSelectionContainer oreContainer;

    public OreSelectionMenu(int containerId, Inventory inventory, OreSelectionContainer oreContainer) {
        super(MenuType.GENERIC_9x3, containerId, inventory, oreContainer, 3);
        this.oreContainer = oreContainer;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= 0 && index < ORE_SLOT_COUNT) {
            oreContainer.selectItem(index);
            return ItemStack.EMPTY;
        }
        return super.quickMoveStack(player, index);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < ORE_SLOT_COUNT
            && clickType != ClickType.QUICK_CRAFT) {
            oreContainer.selectItem(slotId);
            return;
        }

        super.clicked(slotId, button, clickType, player);
    }
}
