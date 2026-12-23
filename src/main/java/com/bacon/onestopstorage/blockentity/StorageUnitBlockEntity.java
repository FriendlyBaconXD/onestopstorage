package com.bacon.onestopstorage.blockentity;

import com.bacon.onestopstorage.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class StorageUnitBlockEntity extends BlockEntity {
    public static final int SLOTS = 108;

    private final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            StorageUnitBlockEntity.this.setChanged();
        }
    };

    public StorageUnitBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STORAGE_UNIT.get(), pos, state);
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
