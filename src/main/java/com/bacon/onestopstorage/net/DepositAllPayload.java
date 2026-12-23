package com.bacon.onestopstorage.net;

import com.bacon.onestopstorage.OneStopStorage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: sweep the player inventory into the terminal's network. */
public record DepositAllPayload() implements CustomPacketPayload {
    public static final Type<DepositAllPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OneStopStorage.MODID, "deposit_all"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DepositAllPayload> STREAM_CODEC =
            StreamCodec.unit(new DepositAllPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
