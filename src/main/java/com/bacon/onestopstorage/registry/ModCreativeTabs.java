package com.bacon.onestopstorage.registry;

import com.bacon.onestopstorage.OneStopStorage;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OneStopStorage.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.onestopstorage"))
                    .icon(() -> ModBlocks.CONTROLLER.asItem().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.CONTROLLER.asItem());
                        output.accept(ModBlocks.CABLE.asItem());
                        output.accept(ModBlocks.STORAGE_UNIT.asItem());
                        output.accept(ModBlocks.TERMINAL.asItem());
                        output.accept(ModBlocks.DRAWER.asItem());
                        output.accept(ModBlocks.BARREL.asItem());
                        output.accept(ModBlocks.INTERFACE.asItem());
                        output.accept(ModItems.BACKPACK.get());
                        output.accept(ModItems.NETWORK_CARD.get());
                        output.accept(ModBlocks.DRIVE.asItem());
                        output.accept(ModItems.STORAGE_CELL.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
