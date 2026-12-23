package com.bacon.onestopstorage.network;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * A storage inventory that is part of a network, identified by its position.
 */
public record StorageProvider(BlockPos pos, IItemHandler handler) {
}
