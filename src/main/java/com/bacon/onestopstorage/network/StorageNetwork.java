package com.bacon.onestopstorage.network;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import com.bacon.onestopstorage.block.ControllerBlock;
import com.bacon.onestopstorage.block.TerminalBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * A view over everything connected to a single controller. Built on demand by
 * walking the connected network blocks; nothing here is persisted - inventories
 * are the only source of truth.
 */
public final class StorageNetwork {
    public static final int MAX_MEMBERS = 128;

    private final BlockPos controllerPos;
    private final List<StorageProvider> providers;
    private final List<BlockPos> terminals;

    private StorageNetwork(BlockPos controllerPos, List<StorageProvider> providers, List<BlockPos> terminals) {
        this.controllerPos = controllerPos;
        this.providers = providers;
        this.terminals = terminals;
    }

    /**
     * Walks the network from {@code origin} and returns the network it belongs to,
     * or {@code null} if no controller is connected.
     */
    @Nullable
    public static StorageNetwork resolve(Level level, BlockPos origin) {
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);
        visited.add(origin);

        BlockPos controllerPos = null;
        List<StorageProvider> providers = new ArrayList<>();
        List<BlockPos> terminals = new ArrayList<>();

        while (!queue.isEmpty() && visited.size() <= MAX_MEMBERS) {
            BlockPos pos = queue.poll();
            if (!level.hasChunkAt(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof NetworkPart)) {
                continue;
            }
            if (state.getBlock() instanceof ControllerBlock) {
                if (controllerPos == null) {
                    controllerPos = pos.immutable();
                }
            } else if (state.getBlock() instanceof TerminalBlock) {
                terminals.add(pos.immutable());
            }
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
            if (handler != null) {
                providers.add(new StorageProvider(pos.immutable(), handler));
            }
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = pos.relative(direction);
                if (visited.add(neighbor)) {
                    queue.add(neighbor);
                }
            }
        }

        if (controllerPos == null) {
            return null;
        }
        return new StorageNetwork(controllerPos, List.copyOf(providers), List.copyOf(terminals));
    }

    /**
     * Aggregated contents of the network, one entry per item type (data components
     * included), with the total count on each stack.
     */
    public List<ItemStack> snapshot() {
        Map<ItemStack, ItemStack> byItem = new LinkedHashMap<>();
        for (StorageProvider provider : this.providers) {
            IItemHandler handler = provider.handler();
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                ItemStack key = stack.copyWithCount(1);
                ItemStack total = byItem.get(key);
                if (total == null) {
                    byItem.put(key, stack.copy());
                } else {
                    total.grow(stack.getCount());
                }
            }
        }
        return new ArrayList<>(byItem.values());
    }

    public boolean contains(ItemStack target) {
        if (target.isEmpty()) {
            return false;
        }
        for (StorageProvider provider : this.providers) {
            IItemHandler handler = provider.handler();
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, target)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Extracts up to {@code amount} matching items from the network.
     *
     * @return the extracted stack, possibly empty or smaller than requested
     */
    public ItemStack withdraw(ItemStack target, int amount) {
        int remaining = amount;
        for (StorageProvider provider : this.providers) {
            IItemHandler handler = provider.handler();
            for (int slot = 0; slot < handler.getSlots() && remaining > 0; slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (stack.isEmpty() || !ItemStack.isSameItemSameComponents(stack, target)) {
                    continue;
                }
                ItemStack extracted = handler.extractItem(slot, remaining, false);
                remaining -= extracted.getCount();
            }
            if (remaining <= 0) {
                break;
            }
        }
        return target.copyWithCount(amount - remaining);
    }

    /**
     * Inserts into the network following the drawer priority ladder: existing
     * matching stacks everywhere first, then empty slots.
     *
     * @return the remainder that did not fit
     */
    public ItemStack insert(ItemStack stack) {
        ItemStack remainder = stack.copy();
        for (StorageProvider provider : this.providers) {
            remainder = insertIntoExisting(provider.handler(), remainder);
            if (remainder.isEmpty()) {
                return remainder;
            }
        }
        for (StorageProvider provider : this.providers) {
            remainder = insertIntoEmpty(provider.handler(), remainder);
            if (remainder.isEmpty()) {
                return remainder;
            }
        }
        return remainder;
    }

    private static ItemStack insertIntoExisting(IItemHandler handler, ItemStack stack) {
        ItemStack remainder = stack;
        for (int slot = 0; slot < handler.getSlots() && !remainder.isEmpty(); slot++) {
            ItemStack inSlot = handler.getStackInSlot(slot);
            if (inSlot.isEmpty() || !ItemStack.isSameItemSameComponents(inSlot, remainder)) {
                continue;
            }
            remainder = handler.insertItem(slot, remainder, false);
        }
        return remainder;
    }

    private static ItemStack insertIntoEmpty(IItemHandler handler, ItemStack stack) {
        ItemStack remainder = stack;
        for (int slot = 0; slot < handler.getSlots() && !remainder.isEmpty(); slot++) {
            if (!handler.getStackInSlot(slot).isEmpty()) {
                continue;
            }
            remainder = handler.insertItem(slot, remainder, false);
        }
        return remainder;
    }

    public BlockPos controllerPos() {
        return this.controllerPos;
    }

    public List<StorageProvider> providers() {
        return this.providers;
    }

    public List<BlockPos> terminals() {
        return this.terminals;
    }
}
