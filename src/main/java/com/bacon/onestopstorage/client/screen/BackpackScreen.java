package com.bacon.onestopstorage.client.screen;

import com.bacon.onestopstorage.menu.BackpackMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {
    private static final int ACCENT = 0xFFB23A3A;
    private static final int PANEL = 0xFF1B1C21;
    private static final int WELL = 0xFF101114;
    private static final int WELL_INNER = 0xFF26282E;

    public BackpackScreen(BackpackMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = BackpackMenu.IMAGE_WIDTH;
        this.imageHeight = BackpackMenu.IMAGE_HEIGHT;
        this.inventoryLabelY = BackpackMenu.PLAYER_INV_Y - 11;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, PANEL);
        graphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + 2, ACCENT);

        for (Slot slot : this.menu.slots) {
            int x = this.leftPos + slot.x - 1;
            int y = this.topPos + slot.y - 1;
            graphics.fill(x, y, x + 18, y + 18, WELL);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, WELL_INNER);
        }
    }
}
