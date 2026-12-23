package com.bacon.onestopstorage.gametest;

import com.bacon.onestopstorage.blockentity.StorageUnitBlockEntity;
import com.bacon.onestopstorage.network.StorageNetwork;
import com.bacon.onestopstorage.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;

@GameTestHolder("onestopstorage")
public final class NetworkGameTests {
    private NetworkGameTests() {
    }

    @GameTest(template = "empty")
    public static void networkIndexesAndTransfersItems(GameTestHelper helper) {
        BlockPos controller = new BlockPos(0, 0, 0);
        BlockPos cable = new BlockPos(1, 0, 0);
        BlockPos unitPos = new BlockPos(2, 0, 0);
        BlockPos terminal = new BlockPos(3, 0, 0);

        helper.setBlock(controller, ModBlocks.CONTROLLER.get());
        helper.setBlock(cable, ModBlocks.CABLE.get());
        helper.setBlock(unitPos, ModBlocks.STORAGE_UNIT.get());
        helper.setBlock(terminal, ModBlocks.TERMINAL.get());

        StorageUnitBlockEntity unit = helper.getBlockEntity(unitPos);
        unit.getItemHandler().setStackInSlot(0, new ItemStack(Items.DIAMOND, 5));

        StorageNetwork network = StorageNetwork.resolve(helper.getLevel(), helper.absolutePos(terminal));
        if (network == null) {
            helper.fail("no network found through the cable chain");
            return;
        }
        if (!network.contains(new ItemStack(Items.DIAMOND))) {
            helper.fail("network does not contain diamonds");
            return;
        }

        ItemStack withdrawn = network.withdraw(new ItemStack(Items.DIAMOND), 3);
        if (withdrawn.getCount() != 3) {
            helper.fail("withdrew " + withdrawn.getCount() + " diamonds instead of 3");
            return;
        }
        if (unit.getItemHandler().getStackInSlot(0).getCount() != 2) {
            helper.fail("storage unit should have 2 diamonds left");
            return;
        }

        ItemStack remainder = network.insert(new ItemStack(Items.DIAMOND, 10));
        if (!remainder.isEmpty()) {
            helper.fail("network refused part of the insert: " + remainder);
            return;
        }
        if (unit.getItemHandler().getStackInSlot(0).getCount() != 12) {
            helper.fail("storage unit should have 12 diamonds after insert");
            return;
        }

        helper.succeed();
    }
}
