package com.lerdorf.kimetsunoyaibamultiplayer.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;

/**
 * A compact creative-inventory button that displays a category icon.
 */
public class CreativeSubTabButton extends Button {
    private final CreativeSubTab category;
    private boolean selected;

    public CreativeSubTabButton(int x, int y, CreativeSubTab category, OnPress onPress) {
        super(x, y, 30, 26, category.getTitle(), onPress, DEFAULT_NARRATION);
        this.category = category;
        this.setTooltip(Tooltip.create(category.getTitle()));
    }

    public CreativeSubTab getCategory() {
        return category;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isSelected() {
        return selected;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x = getX() + (selected ? 0 : 4);
        int y = getY();
        int right = getX() + getWidth();
        int bottom = y + getHeight();

        int background = selected
            ? 0xFFC6C6C6
            : isHoveredOrFocused() ? 0xFFB0B0B0 : 0xFF8B8B8B;

        graphics.fill(x, y, right, bottom, 0xFF373737);
        graphics.fill(x + 1, y + 1, right, bottom - 1, background);
        graphics.fill(x + 1, y + 1, right, y + 3, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 2, x + 3, bottom - 2, 0xFFE0E0E0);
        graphics.fill(x + 2, bottom - 3, right, bottom - 1, 0xFF555555);
        graphics.renderItem(category.getIcon(), getX() + 8, y + 5);
    }
}
