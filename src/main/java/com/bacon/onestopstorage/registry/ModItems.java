package com.bacon.onestopstorage.registry;

import com.bacon.onestopstorage.OneStopStorage;
import com.bacon.onestopstorage.item.BackpackItem;
import com.bacon.onestopstorage.item.NetworkCardItem;
import com.bacon.onestopstorage.item.StorageCellItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OneStopStorage.MODID);

    public static final DeferredItem<BlockItem> CONTROLLER = ITEMS.registerSimpleBlockItem("controller", ModBlocks.CONTROLLER);
    public static final DeferredItem<BlockItem> CABLE = ITEMS.registerSimpleBlockItem("cable", ModBlocks.CABLE);
    public static final DeferredItem<BlockItem> STORAGE_UNIT = ITEMS.registerSimpleBlockItem("storage_unit", ModBlocks.STORAGE_UNIT);
    public static final DeferredItem<BlockItem> TERMINAL = ITEMS.registerSimpleBlockItem("terminal", ModBlocks.TERMINAL);
    public static final DeferredItem<BlockItem> DRAWER = ITEMS.registerSimpleBlockItem("drawer", ModBlocks.DRAWER);
    public static final DeferredItem<BlockItem> BARREL = ITEMS.registerSimpleBlockItem("barrel", ModBlocks.BARREL);
    public static final DeferredItem<BlockItem> INTERFACE = ITEMS.registerSimpleBlockItem("interface", ModBlocks.INTERFACE);
    public static final DeferredItem<BlockItem> DRIVE = ITEMS.registerSimpleBlockItem("drive", ModBlocks.DRIVE);

    public static final DeferredItem<BackpackItem> BACKPACK = ITEMS.registerItem("backpack",
            BackpackItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredItem<NetworkCardItem> NETWORK_CARD = ITEMS.registerItem("network_card",
            NetworkCardItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredItem<StorageCellItem> STORAGE_CELL = ITEMS.registerItem("storage_cell",
            StorageCellItem::new, new Item.Properties().stacksTo(1));

    private ModItems() {
    }
}
