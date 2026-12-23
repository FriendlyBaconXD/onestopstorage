package com.bacon.onestopstorage.client.screen;

import com.bacon.onestopstorage.menu.StorageUnitMenu;
import com.bacon.onestopstorage.net.UnitPagePayload;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

public class StorageUnitScreen extends AbstractContainerScreen<StorageUnitMenu> {
    private static final int ACCENT = 0xFFB23A3A;
    private static final int PANEL = 0xFF1B1C21;
    private static final int WELL = 0xFF101114;
    private static final int WELL_INNER = 0xFF26282E;

    private static final int ARROW_SIZE = 12;

    public StorageUnitScreen(StorageUnitMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = StorageUnitMenu.IMAGE_WIDTH;
        this.imageHeight = StorageUnitMenu.IMAGE_HEIGHT;
        this.inventoryLabelY = StorageUnitMenu.PLAYER_INV_Y - 11;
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

        // Page arrows, bottom right of the unit grid.
        int arrowY = this.topPos + StorageUnitMenu.UNIT_Y + StorageUnitMenu.ROWS * 18 + 2;
        int nextX = this.leftPos + this.imageWidth - 8 - ARROW_SIZE;
        int prevX = nextX - ARROW_SIZE - 30;
        graphics.fill(prevX, arrowY, prevX + ARROW_SIZE, arrowY + ARROW_SIZE, WELL);
        graphics.fill(nextX, arrowY, nextX + ARROW_SIZE, arrowY + ARROW_SIZE, WELL);
        graphics.drawString(this.font, "<", prevX + 4, arrowY + 2, ACCENT, false);
        graphics.drawString(this.font, ">", nextX + 4, arrowY + 2, ACCENT, false);
        String label = (this.menu.getPage() + 1) + "/" + (StorageUnitMenu.maxPage() + 1);
        graphics.drawString(this.font, label, prevX + ARROW_SIZE + 6, arrowY + 2, 0xFF9A9DA6, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int arrowY = StorageUnitMenu.UNIT_Y + StorageUnitMenu.ROWS * 18 + 2;
        int nextX = this.imageWidth - 8 - ARROW_SIZE;
        int prevX = nextX - ARROW_SIZE - 30;
        if (this.isHovering(prevX, arrowY, ARROW_SIZE, ARROW_SIZE, mouseX, mouseY)) {
            PacketDistributor.sendToServer(new UnitPagePayload(Math.max(0, this.menu.getPage() - 1)));
            return true;
        }
        if (this.isHovering(nextX, arrowY, ARROW_SIZE, ARROW_SIZE, mouseX, mouseY)) {
            PacketDistributor.sendToServer(new UnitPagePayload(Math.min(StorageUnitMenu.maxPage(), this.menu.getPage() + 1)));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.isHovering(StorageUnitMenu.UNIT_X, StorageUnitMenu.UNIT_Y,
                StorageUnitMenu.COLS * 18, StorageUnitMenu.ROWS * 18, mouseX, mouseY)) {
            int page = Math.max(0, Math.min(StorageUnitMenu.maxPage(), this.menu.getPage() - (int) Math.signum(scrollY)));
            PacketDistributor.sendToServer(new UnitPagePayload(page));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
