package com.bacon.onestopstorage.menu;

import com.bacon.onestopstorage.blockentity.BarrelBlockEntity;
import com.bacon.onestopstorage.registry.ModBlocks;
import com.bacon.onestopstorage.registry.ModMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class BarrelMenu extends AbstractContainerMenu {
    public static final int ROWS = 3;
    public static final int COLS = 9;
    public static final int SLOTS = ROWS * COLS;

    public static final int IMAGE_WIDTH = 176;
    public static final int IMAGE_HEIGHT = 168;
    public static final int BARREL_Y = 18;
    public static final int PLAYER_INV_Y = 84;
    public static final int HOTBAR_Y = 142;

    private final ContainerLevelAccess access;

    /** Client constructor, invoked through the menu type. */
    public BarrelMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, data.readBlockPos(),
                new ItemStackHandler(BarrelBlockEntity.SLOTS), ContainerLevelAccess.NULL);
    }

    /** Server constructor. */
    public BarrelMenu(int containerId, Inventory playerInventory, BarrelBlockEntity barrel) {
        this(containerId, playerInventory, barrel.getBlockPos(), barrel.getItemHandler(),
                ContainerLevelAccess.create(barrel.getLevel(), barrel.getBlockPos()));
    }

    private BarrelMenu(int containerId, Inventory playerInventory, BlockPos pos,
                       IItemHandler handler, ContainerLevelAccess access) {
        super(ModMenus.BARREL.get(), containerId);
        this.access = access;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                this.addSlot(new SlotItemHandler(handler, col + row * COLS, 8 + col * 18, BARREL_Y + row * 18));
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
        return stillValid(this.access, player, ModBlocks.BARREL.get());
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
}
