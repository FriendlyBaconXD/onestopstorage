package com.bacon.onestopstorage.menu;

import java.util.function.IntSupplier;

import com.bacon.onestopstorage.blockentity.StorageUnitBlockEntity;
import com.bacon.onestopstorage.registry.ModMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Paged view over a Storage Unit's item handler. */
public class StorageUnitMenu extends AbstractContainerMenu {
    public static final int COLS = 9;
    public static final int ROWS = 6;
    public static final int VISIBLE = COLS * ROWS;

    public static final int IMAGE_WIDTH = 176;
    public static final int IMAGE_HEIGHT = 224;
    public static final int UNIT_X = 8;
    public static final int UNIT_Y = 18;
    public static final int PLAYER_INV_Y = 140;
    public static final int HOTBAR_Y = 198;

    private final BlockPos unitPos;
    private final ContainerLevelAccess access;
    private final IItemHandler handler;
    private final DataSlot page = DataSlot.standalone();

    /** Client constructor, invoked through the menu type. */
    public StorageUnitMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, data.readBlockPos(),
                new ItemStackHandler(StorageUnitBlockEntity.SLOTS), ContainerLevelAccess.NULL);
    }

    /** Server constructor. */
    public StorageUnitMenu(int containerId, Inventory playerInventory, StorageUnitBlockEntity unit) {
        this(containerId, playerInventory, unit.getBlockPos(), unit.getItemHandler(),
                ContainerLevelAccess.create(unit.getLevel(), unit.getBlockPos()));
    }

    private StorageUnitMenu(int containerId, Inventory playerInventory, BlockPos unitPos,
                            IItemHandler handler, ContainerLevelAccess access) {
        super(ModMenus.STORAGE_UNIT.get(), containerId);
        this.unitPos = unitPos;
        this.handler = handler;
        this.access = access;

        this.page.set(0);
        this.addDataSlot(this.page);

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                this.addSlot(new PagedSlot(handler, col + row * COLS,
                        UNIT_X + col * 18, UNIT_Y + row * 18, this.page::get, VISIBLE));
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
        return stillValid(this.access, player, com.bacon.onestopstorage.registry.ModBlocks.STORAGE_UNIT.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < VISIBLE) {
            if (!this.moveItemStackTo(stack, VISIBLE, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(this.handler, stack.copy(), false);
            if (remainder.getCount() == stack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.set(remainder);
        }
        slot.setChanged();
        return original;
    }

    public void setPage(int page) {
        this.page.set(Mth.clamp(page, 0, maxPage()));
    }

    public int getPage() {
        return this.page.get();
    }

    public static int maxPage() {
        return (StorageUnitBlockEntity.SLOTS - 1) / VISIBLE;
    }

    public BlockPos getUnitPos() {
        return this.unitPos;
    }

    /** A slot that reads through a fixed window into a larger handler. */
    public static class PagedSlot extends Slot {
        private final IItemHandler handler;
        private final int baseIndex;
        private final IntSupplier page;
        private final int perPage;

        public PagedSlot(IItemHandler handler, int baseIndex, int x, int y, IntSupplier page, int perPage) {
            super(new SimpleContainer(0), baseIndex, x, y);
            this.handler = handler;
            this.baseIndex = baseIndex;
            this.page = page;
            this.perPage = perPage;
        }

        private int realIndex() {
            return Math.min(this.baseIndex + this.page.getAsInt() * this.perPage, this.handler.getSlots() - 1);
        }

        @Override
        public ItemStack getItem() {
            return this.handler.getStackInSlot(realIndex());
        }

        @Override
        public boolean hasItem() {
            return !this.getItem().isEmpty();
        }

        @Override
        public void set(ItemStack stack) {
            int index = realIndex();
            this.handler.extractItem(index, this.handler.getSlotLimit(index), false);
            if (!stack.isEmpty()) {
                this.handler.insertItem(index, stack, false);
            }
        }

        @Override
        public ItemStack remove(int amount) {
            return this.handler.extractItem(realIndex(), amount, false);
        }

        @Override
        public void setChanged() {
            // The backing handler notifies the block entity itself.
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.handler.isItemValid(realIndex(), stack);
        }

        @Override
        public boolean mayPickup(Player player) {
            return true;
        }

        @Override
        public int getMaxStackSize() {
            return this.handler.getSlotLimit(realIndex());
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
        }

        @Override
        public boolean isSameInventory(Slot other) {
            return other instanceof PagedSlot paged && paged.handler == this.handler;
        }
    }
}
