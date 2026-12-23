package com.bacon.onestopstorage.client.screen;

import java.util.List;
import java.util.Locale;

import org.lwjgl.glfw.GLFW;

import com.bacon.onestopstorage.menu.TerminalMenu;
import com.bacon.onestopstorage.net.DepositAllPayload;
import com.bacon.onestopstorage.net.WithdrawPayload;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    private static final int ACCENT = 0xFFB23A3A;
    private static final int PANEL = 0xFF1B1C21;
    private static final int WELL = 0xFF101114;
    private static final int WELL_INNER = 0xFF26282E;

    private static final int DEPOSIT_BUTTON_SIZE = 18;

    private EditBox search;
    private int scroll;

    public TerminalScreen(TerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = TerminalMenu.IMAGE_WIDTH;
        this.imageHeight = TerminalMenu.IMAGE_HEIGHT;
        this.inventoryLabelY = TerminalMenu.PLAYER_INV_Y - 11;
    }

    @Override
    protected void init() {
        super.init();
        this.search = new EditBox(this.font, this.leftPos + 8, this.topPos + 18, this.imageWidth - 16, 14,
                Component.translatable("gui.onestopstorage.search"));
        this.search.setMaxLength(64);
        this.search.setBordered(false);
        this.search.setHint(Component.translatable("gui.onestopstorage.search").withStyle(ChatFormatting.DARK_GRAY));
        this.addRenderableWidget(this.search);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        List<ItemStack> entries = filteredEntries();
        int start = this.scroll * TerminalMenu.GRID_COLS;
        for (int i = 0; i < TerminalMenu.GRID_COLS * TerminalMenu.GRID_ROWS && start + i < entries.size(); i++) {
            ItemStack stack = entries.get(start + i);
            int x = this.leftPos + TerminalMenu.GRID_X + (i % TerminalMenu.GRID_COLS) * TerminalMenu.CELL + 1;
            int y = this.topPos + TerminalMenu.GRID_Y + (i / TerminalMenu.GRID_COLS) * TerminalMenu.CELL + 1;
            graphics.renderItem(stack, x, y);
            if (stack.getCount() > 1) {
                graphics.renderItemDecorations(this.font, stack, x, y, formatCount(stack.getCount()));
            }
        }

        renderScrollbar(graphics, entries);

        if (isHovering(depositButtonX(), depositButtonY(), DEPOSIT_BUTTON_SIZE, DEPOSIT_BUTTON_SIZE, mouseX, mouseY)) {
            graphics.renderTooltip(this.font, Component.translatable("gui.onestopstorage.deposit_all"), mouseX, mouseY);
        }

        int hovered = entryAt(mouseX, mouseY);
        if (hovered >= 0) {
            graphics.renderTooltip(this.font, entries.get(hovered), mouseX, mouseY);
        }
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

        for (int row = 0; row < TerminalMenu.GRID_ROWS; row++) {
            for (int col = 0; col < TerminalMenu.GRID_COLS; col++) {
                int x = this.leftPos + TerminalMenu.GRID_X + col * TerminalMenu.CELL;
                int y = this.topPos + TerminalMenu.GRID_Y + row * TerminalMenu.CELL;
                graphics.fill(x, y, x + 18, y + 18, WELL);
            }
        }

        graphics.fill(this.leftPos + 8, this.topPos + 34, this.leftPos + this.imageWidth - 8, this.topPos + 35, ACCENT);

        int buttonX = this.leftPos + depositButtonX();
        int buttonY = this.topPos + depositButtonY();
        graphics.fill(buttonX, buttonY, buttonX + DEPOSIT_BUTTON_SIZE, buttonY + DEPOSIT_BUTTON_SIZE, WELL);
        graphics.fill(buttonX + 1, buttonY + 1, buttonX + DEPOSIT_BUTTON_SIZE - 1, buttonY + DEPOSIT_BUTTON_SIZE - 1, WELL_INNER);
        graphics.drawString(this.font, "\u25BC", buttonX + 5, buttonY + 5, ACCENT, false);
    }

    private void renderScrollbar(GuiGraphics graphics, List<ItemStack> entries) {
        int maxScroll = maxScroll(entries);
        int trackX = this.leftPos + this.imageWidth - 12;
        int trackY = this.topPos + TerminalMenu.GRID_Y;
        int trackHeight = TerminalMenu.GRID_ROWS * TerminalMenu.CELL - 2;
        graphics.fill(trackX, trackY, trackX + 4, trackY + trackHeight, WELL);
        if (maxScroll > 0) {
            int thumbHeight = Math.max(12, trackHeight * TerminalMenu.GRID_ROWS / (TerminalMenu.GRID_ROWS + maxScroll));
            int thumbY = trackY + (trackHeight - thumbHeight) * this.scroll / maxScroll;
            graphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, ACCENT);
        }
    }

    private List<ItemStack> filteredEntries() {
        String query = this.search == null ? "" : this.search.getValue().trim().toLowerCase(Locale.ROOT);
        List<ItemStack> entries = this.menu.getEntries();
        if (query.isEmpty()) {
            return entries;
        }
        return entries.stream()
                .filter(stack -> stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    private int maxScroll(List<ItemStack> entries) {
        int rows = (entries.size() + TerminalMenu.GRID_COLS - 1) / TerminalMenu.GRID_COLS;
        return Math.max(0, rows - TerminalMenu.GRID_ROWS);
    }

    private int entryAt(double mouseX, double mouseY) {
        List<ItemStack> entries = filteredEntries();
        for (int row = 0; row < TerminalMenu.GRID_ROWS; row++) {
            for (int col = 0; col < TerminalMenu.GRID_COLS; col++) {
                if (isHovering(TerminalMenu.GRID_X + col * TerminalMenu.CELL,
                        TerminalMenu.GRID_Y + row * TerminalMenu.CELL,
                        TerminalMenu.CELL, TerminalMenu.CELL, mouseX, mouseY)) {
                    int index = (this.scroll + row) * TerminalMenu.GRID_COLS + col;
                    if (index < entries.size()) {
                        return index;
                    }
                }
            }
        }
        return -1;
    }

    private int depositButtonX() {
        return this.imageWidth - 8 - DEPOSIT_BUTTON_SIZE;
    }

    private int depositButtonY() {
        return TerminalMenu.GRID_Y + TerminalMenu.GRID_ROWS * TerminalMenu.CELL + 4;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.search.mouseClicked(mouseX, mouseY, button)) {
            this.search.setFocused(true);
            return true;
        }
        this.search.setFocused(false);

        if (isHovering(depositButtonX(), depositButtonY(), DEPOSIT_BUTTON_SIZE, DEPOSIT_BUTTON_SIZE, mouseX, mouseY)) {
            PacketDistributor.sendToServer(new DepositAllPayload());
            return true;
        }

        int index = entryAt(mouseX, mouseY);
        if (index >= 0) {
            ItemStack stack = filteredEntries().get(index);
            int amount = button == 0 ? Math.max(1, stack.getMaxStackSize()) : 1;
            PacketDistributor.sendToServer(new WithdrawPayload(stack.copyWithCount(1), amount));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isHovering(TerminalMenu.GRID_X, TerminalMenu.GRID_Y,
                TerminalMenu.GRID_COLS * TerminalMenu.CELL, TerminalMenu.GRID_ROWS * TerminalMenu.CELL,
                mouseX, mouseY)) {
            int max = maxScroll(filteredEntries());
            this.scroll = Math.max(0, Math.min(max, this.scroll - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.search.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                this.search.setFocused(false);
                return true;
            }
            return this.search.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.search.isFocused()) {
            return this.search.charTyped(codePoint, modifiers);
        }
        return super.charTyped(codePoint, modifiers);
    }

    private static String formatCount(int count) {
        if (count < 1000) {
            return String.valueOf(count);
        }
        if (count < 1_000_000) {
            return String.format(Locale.ROOT, "%.1fk", count / 1000.0F);
        }
        return String.format(Locale.ROOT, "%.1fM", count / 1_000_000.0F);
    }
}
