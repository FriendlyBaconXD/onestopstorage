package com.bacon.onestopstorage.menu;

import com.bacon.onestopstorage.item.BackpackContainer;
import com.bacon.onestopstorage.registry.ModItems;
import com.bacon.onestopstorage.registry.ModMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.StackCopySlot;

/** The backpack's menu: 18 slots backed by the item's data component. */
public class BackpackMenu extends AbstractContainerMenu {
    public static final int COLS = 9;
    public static final int SLOTS = 18;
    public static final int ROWS = SLOTS / COLS;

    public static final int IMAGE_WIDTH = 176;
    public static final int IMAGE_HEIGHT = 150;
    public static final int BACKPACK_Y = 18;
    public static final int PLAYER_INV_Y = 66;
    public static final int HOTBAR_Y = 124;

    private final InteractionHand hand;

    /** Client constructor, invoked through the menu type. */
    public BackpackMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, data.readEnum(InteractionHand.class));
    }

    public BackpackMenu(int containerId, Inventory playerInventory, InteractionHand hand) {
        super(ModMenus.BACKPACK.get(), containerId);
        this.hand = hand;
        BackpackContainer container = new BackpackContainer(playerInventory.player.getItemInHand(hand), SLOTS);

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                this.addSlot(new BackpackSlot(container, col + row * COLS, 8 + col * 18, BACKPACK_Y + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, PLAYER_INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, HOTBAR_Y));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getItemInHand(this.hand).is(ModItems.BACKPACK.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < SLOTS) {
            if (!this.moveItemStackTo(stack, SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        slot.setChanged();
        return original;
    }

    /** Slot that copies stacks before writing, as data components are immutable. */
    private static class BackpackSlot extends StackCopySlot {
        private final Container container;
        private final int slot;

        BackpackSlot(Container container, int slot, int x, int y) {
            super(x, y);
            this.container = container;
            this.slot = slot;
        }

        @Override
        protected ItemStack getStackCopy() {
            return this.container.getItem(this.slot);
        }

        @Override
        protected void setStackCopy(ItemStack stack) {
            this.container.setItem(this.slot, stack);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return true;
        }

        @Override
        public int getMaxStackSize() {
            return this.container.getMaxStackSize();
        }
    }
}
