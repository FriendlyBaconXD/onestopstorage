package com.bacon.onestopstorage.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;

/** A storage cell: 54 slots of items kept in the minecraft:container component. */
public class StorageCellItem extends Item {
    public static final int SLOTS = 54;

    public StorageCellItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemContainerContents contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        NonNullList<ItemStack> stored = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        contents.copyInto(stored);
        int types = 0;
        long total = 0;
        for (ItemStack entry : stored) {
            if (!entry.isEmpty()) {
                types++;
                total += entry.getCount();
            }
        }
        tooltip.add(Component.translatable("tooltip.onestopstorage.storage_cell", total, types, SLOTS)
                .withStyle(ChatFormatting.GRAY));
    }
}
