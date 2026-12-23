package com.bacon.onestopstorage.net;

import com.bacon.onestopstorage.menu.StorageUnitMenu;
import com.bacon.onestopstorage.menu.TerminalMenu;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Registration and handling for serverbound payloads. Clientbound ones live in the client package. */
public final class ModPayloads {
    private ModPayloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(WithdrawPayload.TYPE, WithdrawPayload.STREAM_CODEC, ModPayloads::handleWithdraw);
        registrar.playToServer(DepositAllPayload.TYPE, DepositAllPayload.STREAM_CODEC, ModPayloads::handleDepositAll);
        registrar.playToServer(UnitPagePayload.TYPE, UnitPagePayload.STREAM_CODEC, ModPayloads::handleUnitPage);
    }

    private static void handleWithdraw(WithdrawPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof TerminalMenu menu) {
            menu.handleWithdraw(player, payload.stack(), payload.amount());
        }
    }

    private static void handleDepositAll(DepositAllPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof TerminalMenu menu) {
            menu.handleDepositAll(player);
        }
    }

    private static void handleUnitPage(UnitPagePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof StorageUnitMenu menu) {
            menu.setPage(payload.page());
        }
    }
}
