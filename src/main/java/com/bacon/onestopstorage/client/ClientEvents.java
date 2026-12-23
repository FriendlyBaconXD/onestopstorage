package com.bacon.onestopstorage.client;

import com.bacon.onestopstorage.OneStopStorage;
import com.bacon.onestopstorage.client.screen.BackpackScreen;
import com.bacon.onestopstorage.client.screen.BarrelScreen;
import com.bacon.onestopstorage.client.screen.DriveScreen;
import com.bacon.onestopstorage.client.screen.StorageUnitScreen;
import com.bacon.onestopstorage.client.screen.TerminalScreen;
import com.bacon.onestopstorage.menu.TerminalMenu;
import com.bacon.onestopstorage.net.IndexSyncPayload;
import com.bacon.onestopstorage.registry.ModBlockEntities;
import com.bacon.onestopstorage.registry.ModMenus;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client-only setup: screens and clientbound payloads. */
@EventBusSubscriber(modid = OneStopStorage.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TERMINAL.get(), TerminalScreen::new);
        event.register(ModMenus.STORAGE_UNIT.get(), StorageUnitScreen::new);
        event.register(ModMenus.BARREL.get(), BarrelScreen::new);
        event.register(ModMenus.BACKPACK.get(), BackpackScreen::new);
        event.register(ModMenus.DRIVE.get(), DriveScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.DRAWER.get(), DrawerRenderer::new);
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(IndexSyncPayload.TYPE, IndexSyncPayload.STREAM_CODEC, ClientEvents::handleIndexSync);
    }

    private static void handleIndexSync(IndexSyncPayload payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null
                && Minecraft.getInstance().player.containerMenu instanceof TerminalMenu menu) {
            menu.setEntries(payload.entries());
        }
    }
}
