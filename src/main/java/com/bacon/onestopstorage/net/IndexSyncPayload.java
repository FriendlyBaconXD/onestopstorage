package com.bacon.onestopstorage.net;

import java.util.List;

import com.bacon.onestopstorage.OneStopStorage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Server -> client: the aggregated contents of the terminal's network. */
public record IndexSyncPayload(List<ItemStack> entries) implements CustomPacketPayload {
    public static final Type<IndexSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OneStopStorage.MODID, "index_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, IndexSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), IndexSyncPayload::entries,
            IndexSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
