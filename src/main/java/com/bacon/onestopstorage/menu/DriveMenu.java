package com.bacon.onestopstorage.menu;

import com.bacon.onestopstorage.blockentity.DriveBlockEntity;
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

public class DriveMenu extends AbstractContainerMenu {
    public static final int CELL_SLOTS = DriveBlockEntity.CELL_SLOTS;

    public static final int IMAGE_WIDTH = 176;
    public static final int IMAGE_HEIGHT = 168;
    public static final int CELL_Y = 18;
    public static final int PLAYER_INV_Y = 84;
    public static final int HOTBAR_Y = 142;

    private final ContainerLevelAccess access;

    /** Client constructor, invoked through the menu type. */
    public DriveMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, data.readBlockPos(),
                new ItemStackHandler(CELL_SLOTS), ContainerLevelAccess.NULL);
    }

    /** Server constructor. */
    public DriveMenu(int containerId, Inventory playerInventory, DriveBlockEntity drive) {
        this(containerId, playerInventory, drive.getBlockPos(), drive.getCellHandler(),
                ContainerLevelAccess.create(drive.getLevel(), drive.getBlockPos()));
    }

    private DriveMenu(int containerId, Inventory playerInventory, BlockPos pos,
                      IItemHandler cellHandler, ContainerLevelAccess access) {
        super(ModMenus.DRIVE.get(), containerId);
        this.access = access;

        for (int i = 0; i < CELL_SLOTS; i++) {
            this.addSlot(new SlotItemHandler(cellHandler, i, 8 + i * 18, CELL_Y));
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
        return stillValid(this.access, player, ModBlocks.DRIVE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < CELL_SLOTS) {
            if (!this.moveItemStackTo(stack, CELL_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, CELL_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        slot.setChanged();
        return original;
    }
}
