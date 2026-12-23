package com.bacon.onestopstorage;

import com.bacon.onestopstorage.net.ModPayloads;
import com.bacon.onestopstorage.registry.ModBlockEntities;
import com.bacon.onestopstorage.registry.ModBlocks;
import com.bacon.onestopstorage.registry.ModCapabilities;
import com.bacon.onestopstorage.registry.ModCreativeTabs;
import com.bacon.onestopstorage.registry.ModDataComponents;
import com.bacon.onestopstorage.registry.ModItems;
import com.bacon.onestopstorage.registry.ModMenus;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(OneStopStorage.MODID)
public final class OneStopStorage {
    public static final String MODID = "onestopstorage";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OneStopStorage(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);

        modEventBus.addListener(ModCapabilities::register);
        modEventBus.addListener(ModPayloads::register);
    }
}
