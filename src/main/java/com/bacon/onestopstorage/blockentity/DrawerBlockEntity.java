package com.bacon.onestopstorage.blockentity;

import com.bacon.onestopstorage.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class DrawerBlockEntity extends BlockEntity {
    public static final int CAPACITY = 4096;

    private final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            DrawerBlockEntity.this.setChanged();
        }

        @Override
        public int getSlotLimit(int slot) {
            return CAPACITY;
        }

        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return CAPACITY;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            ItemStack current = this.getStackInSlot(slot);
            return current.isEmpty() || ItemStack.isSameItemSameComponents(current, stack);
        }
    };

    public DrawerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRAWER.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() {
        return this.items;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", this.items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("inventory")) {
            this.items.deserializeNBT(registries, tag.getCompound("inventory"));
        }
    }
}
