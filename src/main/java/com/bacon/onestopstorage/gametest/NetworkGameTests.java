package com.bacon.onestopstorage.gametest;

import com.bacon.onestopstorage.blockentity.BarrelBlockEntity;
import com.bacon.onestopstorage.blockentity.DrawerBlockEntity;
import com.bacon.onestopstorage.blockentity.DriveBlockEntity;
import com.bacon.onestopstorage.blockentity.StorageUnitBlockEntity;
import com.bacon.onestopstorage.item.BackpackContainer;
import com.bacon.onestopstorage.item.StorageCellItem;
import com.bacon.onestopstorage.menu.BackpackMenu;
import com.bacon.onestopstorage.menu.StorageUnitMenu;
import com.bacon.onestopstorage.menu.TerminalMenu;
import com.bacon.onestopstorage.network.StorageNetwork;
import com.bacon.onestopstorage.registry.ModBlocks;
import com.bacon.onestopstorage.registry.ModDataComponents;
import com.bacon.onestopstorage.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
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

    @GameTest(template = "empty")
    public static void storageUnitMenuPagesAndQuickMoves(GameTestHelper helper) {
        BlockPos unitPos = new BlockPos(0, 0, 0);
        helper.setBlock(unitPos, ModBlocks.STORAGE_UNIT.get());
        StorageUnitBlockEntity unit = helper.getBlockEntity(unitPos);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        StorageUnitMenu menu = new StorageUnitMenu(0, player.getInventory(), unit);

        // Paging: slot 0 of page 1 must map to handler slot 54.
        unit.getItemHandler().setStackInSlot(54, new ItemStack(Items.DIRT, 2));
        menu.setPage(1);
        if (!menu.slots.get(0).getItem().is(Items.DIRT)) {
            helper.fail("page 1 slot 0 should map to handler slot 54");
            return;
        }

        // Quick move: first player slot (menu index VISIBLE) goes into the unit.
        player.getInventory().setItem(9, new ItemStack(Items.STONE, 7));
        menu.quickMoveStack(player, StorageUnitMenu.VISIBLE);
        int stored = 0;
        for (int slot = 0; slot < unit.getItemHandler().getSlots(); slot++) {
            stored += unit.getItemHandler().getStackInSlot(slot).getCount();
        }
        // 2 dirt on slot 54 + 7 stone
        if (stored != 9) {
            helper.fail("expected 9 items in unit after quick move, got " + stored);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void drawerPriorityInsert(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 0), ModBlocks.CONTROLLER.get());
        BlockPos cablePos = new BlockPos(1, 0, 0);
        helper.setBlock(cablePos, ModBlocks.CABLE.get());
        BlockPos unitPos = new BlockPos(2, 0, 0);
        helper.setBlock(unitPos, ModBlocks.STORAGE_UNIT.get());
        BlockPos drawerPos = new BlockPos(1, 0, 1);
        helper.setBlock(drawerPos, ModBlocks.DRAWER.get());

        DrawerBlockEntity drawer = helper.getBlockEntity(drawerPos);
        drawer.getItemHandler().setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 10));

        StorageNetwork network = StorageNetwork.resolve(helper.getLevel(), helper.absolutePos(cablePos));
        if (network == null) {
            helper.fail("no network found");
            return;
        }

        // Existing stacks win over empty slots: iron must land in the drawer.
        if (!network.insert(new ItemStack(Items.IRON_INGOT, 5)).isEmpty()) {
            helper.fail("iron was not accepted");
            return;
        }
        if (drawer.getItemHandler().getStackInSlot(0).getCount() != 15) {
            helper.fail("drawer should hold 15 iron, has " + drawer.getItemHandler().getStackInSlot(0).getCount());
            return;
        }
        StorageUnitBlockEntity unit = helper.getBlockEntity(unitPos);
        if (!unit.getItemHandler().getStackInSlot(0).isEmpty()) {
            helper.fail("iron spilled into the storage unit");
            return;
        }

        // A different item has no matching stack and goes to the unit's empty slot.
        if (!network.insert(new ItemStack(Items.DIAMOND, 3)).isEmpty()) {
            helper.fail("diamonds were not accepted");
            return;
        }
        if (drawer.getItemHandler().getStackInSlot(0).getCount() != 15) {
            helper.fail("drawer must keep holding only iron");
            return;
        }
        if (unit.getItemHandler().getStackInSlot(0).getCount() != 3) {
            helper.fail("unit should hold 3 diamonds");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void chestThroughInterfaceIsIndexedAndWithdrawable(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 0), ModBlocks.CONTROLLER.get());
        BlockPos cablePos = new BlockPos(1, 0, 0);
        helper.setBlock(cablePos, ModBlocks.CABLE.get());
        BlockPos terminalPos = new BlockPos(2, 0, 0);
        helper.setBlock(terminalPos, ModBlocks.TERMINAL.get());

        // Interface sits above the cable, facing south into a vanilla chest.
        BlockPos interfacePos = new BlockPos(1, 1, 0);
        helper.setBlock(interfacePos, ModBlocks.INTERFACE.get().defaultBlockState()
                .setValue(com.bacon.onestopstorage.block.InterfaceBlock.FACING, net.minecraft.core.Direction.SOUTH));
        BlockPos chestPos = new BlockPos(1, 1, 1);
        helper.setBlock(chestPos, net.minecraft.world.level.block.Blocks.CHEST);

        ChestBlockEntity chest = helper.getBlockEntity(chestPos);
        chest.setItem(0, new ItemStack(Items.GOLD_INGOT, 12));

        StorageNetwork network = StorageNetwork.resolve(helper.getLevel(), helper.absolutePos(terminalPos));
        if (network == null) {
            helper.fail("no network found through the interface");
            return;
        }
        if (!network.contains(new ItemStack(Items.GOLD_INGOT))) {
            var iface = (com.bacon.onestopstorage.blockentity.InterfaceBlockEntity) helper.getBlockEntity(interfacePos);
            var target = iface.getTargetHandler();
            var facing = iface.getBlockState().getValue(com.bacon.onestopstorage.block.InterfaceBlock.FACING);
            var targetPos = helper.absolutePos(interfacePos.relative(facing));
            helper.fail("chest contents are not indexed; providers=" + network.providers().size()
                    + " facing=" + facing
                    + " targetBlock=" + helper.getLevel().getBlockState(targetPos)
                    + " targetBE=" + helper.getLevel().getBlockEntity(targetPos)
                    + " target=" + target);
            return;
        }
        ItemStack taken = network.withdraw(new ItemStack(Items.GOLD_INGOT), 5);
        if (taken.getCount() != 5) {
            helper.fail("withdrew " + taken.getCount() + " gold instead of 5");
            return;
        }
        if (chest.getItem(0).getCount() != 7) {
            helper.fail("chest should have 7 gold left, has " + chest.getItem(0).getCount());
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void barrelIsAProvider(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 0), ModBlocks.CONTROLLER.get());
        BlockPos cablePos = new BlockPos(1, 0, 0);
        helper.setBlock(cablePos, ModBlocks.CABLE.get());
        BlockPos barrelPos = new BlockPos(1, 0, 1);
        helper.setBlock(barrelPos, ModBlocks.BARREL.get());

        BarrelBlockEntity barrel = helper.getBlockEntity(barrelPos);
        barrel.getItemHandler().setStackInSlot(0, new ItemStack(Items.APPLE, 9));

        StorageNetwork network = StorageNetwork.resolve(helper.getLevel(), helper.absolutePos(cablePos));
        if (network == null) {
            helper.fail("no network found");
            return;
        }
        if (!network.contains(new ItemStack(Items.APPLE))) {
            helper.fail("barrel contents are not indexed");
            return;
        }
        ItemStack taken = network.withdraw(new ItemStack(Items.APPLE), 4);
        if (taken.getCount() != 4 || barrel.getItemHandler().getStackInSlot(0).getCount() != 5) {
            helper.fail("barrel withdraw failed");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void backpackStoresItemsInDataComponent(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(0, new ItemStack(ModItems.BACKPACK.get()));

        BackpackMenu menu = new BackpackMenu(0, player.getInventory(), InteractionHand.MAIN_HAND);
        player.getInventory().setItem(9, new ItemStack(Items.STONE, 5));

        // Player inventory slot 9 is menu slot SLOTS.
        menu.quickMoveStack(player, BackpackMenu.SLOTS);

        ItemStack backpack = player.getInventory().getItem(0);
        ItemContainerContents contents = backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        NonNullList<ItemStack> stored = NonNullList.withSize(BackpackMenu.SLOTS, ItemStack.EMPTY);
        contents.copyInto(stored);
        int stone = 0;
        for (ItemStack stack : stored) {
            if (stack.is(Items.STONE)) {
                stone += stack.getCount();
            }
        }
        if (stone != 5) {
            helper.fail("backpack should hold 5 stone, holds " + stone);
            return;
        }
        if (!player.getInventory().getItem(9).isEmpty()) {
            helper.fail("player slot should be empty after quick move");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void boundNetworkCardAccessesNetworkRemotely(GameTestHelper helper) {
        BlockPos controllerPos = new BlockPos(0, 0, 0);
        helper.setBlock(controllerPos, ModBlocks.CONTROLLER.get());
        helper.setBlock(new BlockPos(1, 0, 0), ModBlocks.CABLE.get());
        BlockPos unitPos = new BlockPos(2, 0, 0);
        helper.setBlock(unitPos, ModBlocks.STORAGE_UNIT.get());
        StorageUnitBlockEntity unit = helper.getBlockEntity(unitPos);
        unit.getItemHandler().setStackInSlot(0, new ItemStack(Items.EMERALD, 6));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack card = new ItemStack(ModItems.NETWORK_CARD.get());
        card.set(ModDataComponents.BOUND_CONTROLLER,
                GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(controllerPos)));
        player.getInventory().setItem(0, card);

        GlobalPos binding = card.get(ModDataComponents.BOUND_CONTROLLER);
        if (binding == null) {
            helper.fail("card has no binding");
            return;
        }

        StorageNetwork network = StorageNetwork.resolve(helper.getLevel(), binding.pos());
        if (network == null || !network.contains(new ItemStack(Items.EMERALD))) {
            helper.fail("bound card cannot see the network");
            return;
        }

        // The remote terminal menu works from the controller with no terminal block nearby.
        TerminalMenu menu = new TerminalMenu(0, player.getInventory(), binding.pos(), true);
        player.getInventory().setItem(9, new ItemStack(Items.REDSTONE, 4));
        menu.quickMoveStack(player, 0);
        if (unit.getItemHandler().getStackInSlot(1).getCount() != 4) {
            helper.fail("remote terminal did not deposit redstone");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void driveExposesCellContents(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 0), ModBlocks.CONTROLLER.get());
        BlockPos cablePos = new BlockPos(1, 0, 0);
        helper.setBlock(cablePos, ModBlocks.CABLE.get());
        BlockPos drivePos = new BlockPos(1, 0, 1);
        helper.setBlock(drivePos, ModBlocks.DRIVE.get());

        ItemStack cell = new ItemStack(ModItems.STORAGE_CELL.get());
        BackpackContainer container = new BackpackContainer(cell, StorageCellItem.SLOTS);
        container.setItem(0, new ItemStack(Items.LAPIS_LAZULI, 16));
        container.setChanged();

        DriveBlockEntity drive = helper.getBlockEntity(drivePos);
        drive.getCellHandler().setStackInSlot(0, cell);

        StorageNetwork network = StorageNetwork.resolve(helper.getLevel(), helper.absolutePos(cablePos));
        if (network == null || !network.contains(new ItemStack(Items.LAPIS_LAZULI))) {
            helper.fail("cell contents are not indexed by the network");
            return;
        }
        ItemStack taken = network.withdraw(new ItemStack(Items.LAPIS_LAZULI), 6);
        if (taken.getCount() != 6) {
            helper.fail("withdrew " + taken.getCount() + " lapis instead of 6");
            return;
        }
        if (!network.insert(new ItemStack(Items.LAPIS_LAZULI, 4)).isEmpty()) {
            helper.fail("insert of lapis was refused");
            return;
        }

        ItemStack cellAfter = drive.getCellHandler().getStackInSlot(0);
        ItemContainerContents contents = cellAfter.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        NonNullList<ItemStack> stored = NonNullList.withSize(StorageCellItem.SLOTS, ItemStack.EMPTY);
        contents.copyInto(stored);
        int lapis = 0;
        for (ItemStack stack : stored) {
            if (stack.is(Items.LAPIS_LAZULI)) {
                lapis += stack.getCount();
            }
        }
        if (lapis != 14) {
            helper.fail("cell should hold 14 lapis (16 - 6 + 4), holds " + lapis);
            return;
        }
        helper.succeed();
    }
}
