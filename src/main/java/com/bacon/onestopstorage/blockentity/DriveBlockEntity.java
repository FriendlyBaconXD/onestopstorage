package com.bacon.onestopstorage.blockentity;

import javax.annotation.Nullable;

import com.bacon.onestopstorage.item.BackpackContainer;
import com.bacon.onestopstorage.item.StorageCellItem;
import com.bacon.onestopstorage.menu.DriveMenu;
import com.bacon.onestopstorage.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public class DriveBlockEntity extends BlockEntity implements MenuProvider {
    public static final int CELL_SLOTS = 5;

    private final ItemStackHandler cells = new ItemStackHandler(CELL_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            DriveBlockEntity.this.setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof StorageCellItem;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    /** Flattened view over every cell's contents, exposed to the network. */
    private final IItemHandler aggregate = new IItemHandler() {
        @Override
        public int getSlots() {
            return CELL_SLOTS * StorageCellItem.SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            IItemHandler handler = cellHandler(slot);
            return handler == null ? ItemStack.EMPTY : handler.getStackInSlot(innerSlot(slot));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            IItemHandler handler = cellHandler(slot);
            return handler == null ? stack : handler.insertItem(innerSlot(slot), stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            IItemHandler handler = cellHandler(slot);
            return handler == null ? ItemStack.EMPTY : handler.extractItem(innerSlot(slot), amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            IItemHandler handler = cellHandler(slot);
            return handler == null ? 0 : handler.getSlotLimit(innerSlot(slot));
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            IItemHandler handler = cellHandler(slot);
            return handler != null && handler.isItemValid(innerSlot(slot), stack);
        }
    };

    public DriveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRIVE.get(), pos, state);
    }

    public ItemStackHandler getCellHandler() {
        return this.cells;
    }

    public IItemHandler getItemHandler() {
        return this.aggregate;
    }

    /** Live handler for one cell's contents, or null when there is no cell. */
    @Nullable
    private IItemHandler cellHandler(int aggregateSlot) {
        ItemStack cell = this.cells.getStackInSlot(aggregateSlot / StorageCellItem.SLOTS);
        if (!(cell.getItem() instanceof StorageCellItem)) {
            return null;
        }
        return new InvWrapper(new BackpackContainer(cell, StorageCellItem.SLOTS));
    }

    private static int innerSlot(int aggregateSlot) {
        return aggregateSlot % StorageCellItem.SLOTS;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.onestopstorage.drive");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new DriveMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("cells", this.cells.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("cells")) {
            this.cells.deserializeNBT(registries, tag.getCompound("cells"));
        }
    }
}
