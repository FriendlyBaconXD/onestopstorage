package com.bacon.onestopstorage.blockentity;

import javax.annotation.Nullable;

import com.bacon.onestopstorage.block.InterfaceBlock;
import com.bacon.onestopstorage.network.NetworkPart;
import com.bacon.onestopstorage.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** Exposes the inventory in front of the interface as an item handler for the network. */
public class InterfaceBlockEntity extends BlockEntity {
    private static final IItemHandler EMPTY = new ItemStackHandler(0);

    private final IItemHandler proxy = new IItemHandler() {
        private IItemHandler target() {
            IItemHandler handler = getTargetHandler();
            return handler == null ? EMPTY : handler;
        }

        @Override
        public int getSlots() {
            return target().getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return target().getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return target().insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return target().extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return target().getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return target().isItemValid(slot, stack);
        }
    };

    public InterfaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INTERFACE.get(), pos, state);
    }

    public IItemHandler getItemHandler() {
        return this.proxy;
    }

    /** The inventory this interface bridges, or null when there is none. */
    @Nullable
    public IItemHandler getTargetHandler() {
        if (this.level == null) {
            return null;
        }
        Direction facing = this.getBlockState().getValue(InterfaceBlock.FACING);
        BlockPos targetPos = this.worldPosition.relative(facing);
        if (this.level.getBlockState(targetPos).getBlock() instanceof NetworkPart) {
            return null;
        }
        IItemHandler handler = this.level.getCapability(Capabilities.ItemHandler.BLOCK, targetPos, facing.getOpposite());
        if (handler != null) {
            return handler;
        }
        if (this.level.getBlockEntity(targetPos) instanceof Container container) {
            return new InvWrapper(container);
        }
        return null;
    }
}
