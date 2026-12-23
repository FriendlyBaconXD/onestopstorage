package com.bacon.onestopstorage.net;

import com.bacon.onestopstorage.OneStopStorage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: flip the Storage Unit GUI to another page. */
public record UnitPagePayload(int page) implements CustomPacketPayload {
    public static final Type<UnitPagePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OneStopStorage.MODID, "unit_page"));

    public static final StreamCodec<RegistryFriendlyByteBuf, UnitPagePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, UnitPagePayload::page,
            UnitPagePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
