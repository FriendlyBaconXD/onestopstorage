package com.bacon.onestopstorage.gametest;

import com.bacon.onestopstorage.blockentity.StorageUnitBlockEntity;
import com.bacon.onestopstorage.menu.TerminalMenu;
import com.bacon.onestopstorage.network.StorageNetwork;
import com.bacon.onestopstorage.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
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

    @GameTest(template = "empty")
    public static void terminalMenuDepositsFromPlayerSlots(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 0), ModBlocks.CONTROLLER.get());
        helper.setBlock(new BlockPos(1, 0, 0), ModBlocks.CABLE.get());
        BlockPos unitPos = new BlockPos(2, 0, 0);
        helper.setBlock(unitPos, ModBlocks.STORAGE_UNIT.get());
        BlockPos terminalPos = new BlockPos(3, 0, 0);
        helper.setBlock(terminalPos, ModBlocks.TERMINAL.get());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        TerminalMenu menu = new TerminalMenu(0, player.getInventory(), helper.absolutePos(terminalPos));
        // Menu slot 0 maps to main inventory index 9.
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 4));

        menu.quickMoveStack(player, 0);

        StorageUnitBlockEntity unit = helper.getBlockEntity(unitPos);
        int stored = 0;
        for (int slot = 0; slot < unit.getItemHandler().getSlots(); slot++) {
            stored += unit.getItemHandler().getStackInSlot(slot).getCount();
        }
        if (stored != 4) {
            helper.fail("expected 4 diamonds in storage after quick move, got " + stored);
            return;
        }
        if (!player.getInventory().getItem(9).isEmpty()) {
            helper.fail("player slot should be empty after quick move");
            return;
        }
        helper.succeed();
    }
}
