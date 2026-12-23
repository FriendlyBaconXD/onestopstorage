package com.bacon.onestopstorage.net;

import com.bacon.onestopstorage.OneStopStorage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Client -> server: pull items out of the terminal's network into the player inventory. */
public record WithdrawPayload(ItemStack stack, int amount) implements CustomPacketPayload {
    public static final Type<WithdrawPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OneStopStorage.MODID, "withdraw"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WithdrawPayload> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, WithdrawPayload::stack,
            ByteBufCodecs.VAR_INT, WithdrawPayload::amount,
            WithdrawPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
