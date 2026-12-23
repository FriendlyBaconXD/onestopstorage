package com.bacon.onestopstorage.menu;

import java.util.List;

import javax.annotation.Nullable;

import com.bacon.onestopstorage.block.ControllerBlock;
import com.bacon.onestopstorage.net.IndexSyncPayload;
import com.bacon.onestopstorage.network.StorageNetwork;
import com.bacon.onestopstorage.registry.ModBlocks;
import com.bacon.onestopstorage.registry.ModMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class TerminalMenu extends AbstractContainerMenu {
    public static final int IMAGE_WIDTH = 176;
    public static final int IMAGE_HEIGHT = 238;

    public static final int GRID_X = 8;
    public static final int GRID_Y = 44;
    public static final int GRID_COLS = 9;
    public static final int GRID_ROWS = 5;
    public static final int CELL = 18;

    public static final int PLAYER_INV_Y = 154;
    public static final int HOTBAR_Y = 212;

    private final BlockPos anchorPos;
    private final boolean remote;
    private final ContainerLevelAccess access;
    private List<ItemStack> entries = List.of();

    /** Client constructor, invoked through the menu type. */
    public TerminalMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, data.readBlockPos(), data.readBoolean(), ContainerLevelAccess.NULL);
    }

    /** Server constructor for a terminal block. */
    public TerminalMenu(int containerId, Inventory playerInventory, BlockPos anchorPos) {
        this(containerId, playerInventory, anchorPos, false,
                ContainerLevelAccess.create(playerInventory.player.level(), anchorPos));
    }

    /** Server constructor for a wireless terminal anchored on a controller. */
    public TerminalMenu(int containerId, Inventory playerInventory, BlockPos anchorPos, boolean remote) {
        this(containerId, playerInventory, anchorPos, remote, ContainerLevelAccess.NULL);
    }

    private TerminalMenu(int containerId, Inventory playerInventory, BlockPos anchorPos, boolean remote,
                         ContainerLevelAccess access) {
        super(ModMenus.TERMINAL.get(), containerId);
        this.anchorPos = anchorPos;
        this.remote = remote;
        this.access = access;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, PLAYER_INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, HOTBAR_Y));
        }
    }

    /** Opens the grid and pushes an initial index snapshot. */
    public static void open(ServerPlayer player, BlockPos anchor, boolean remote) {
        player.openMenu(new SimpleMenuProvider(
                        (containerId, inventory, p) -> new TerminalMenu(containerId, inventory, anchor, remote),
                        Component.translatable("container.onestopstorage.terminal")),
                buffer -> {
                    buffer.writeBlockPos(anchor);
                    buffer.writeBoolean(remote);
                });
        StorageNetwork network = StorageNetwork.resolve(player.level(), anchor);
        PacketDistributor.sendToPlayer(player,
                new IndexSyncPayload(network == null ? List.of() : network.snapshot()));
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.remote) {
            return player.level().getBlockState(this.anchorPos).getBlock() instanceof ControllerBlock;
        }
        return stillValid(this.access, player, ModBlocks.TERMINAL.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        StorageNetwork network = resolveNetwork(player);
        if (network == null) {
            return ItemStack.EMPTY;
        }
        ItemStack remainder = network.insert(stack.copy());
        if (remainder.getCount() == stack.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.set(remainder.isEmpty() ? ItemStack.EMPTY : remainder);
        slot.setChanged();
        if (player instanceof ServerPlayer serverPlayer) {
            syncEntries(serverPlayer);
        }
        return original;
    }

    public void handleWithdraw(ServerPlayer player, ItemStack target, int amount) {
        if (target.isEmpty() || amount <= 0 || !this.stillValid(player)) {
            return;
        }
        StorageNetwork network = StorageNetwork.resolve(player.level(), this.anchorPos);
        if (network == null || !network.contains(target)) {
            return;
        }
        ItemStack taken = network.withdraw(target, Math.min(amount, 4096));
        if (taken.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(taken)) {
            player.drop(taken, false);
        }
        syncEntries(player);
    }

    public void handleDepositAll(ServerPlayer player) {
        if (!this.stillValid(player)) {
            return;
        }
        StorageNetwork network = StorageNetwork.resolve(player.level(), this.anchorPos);
        if (network == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack remainder = network.insert(stack.copy());
            if (remainder.isEmpty()) {
                inventory.setItem(i, ItemStack.EMPTY);
            } else {
                inventory.setItem(i, remainder);
            }
        }
        syncEntries(player);
    }

    public void syncEntries(ServerPlayer player) {
        StorageNetwork network = StorageNetwork.resolve(player.level(), this.anchorPos);
        PacketDistributor.sendToPlayer(player,
                new IndexSyncPayload(network == null ? List.of() : network.snapshot()));
    }

    @Nullable
    private StorageNetwork resolveNetwork(Player player) {
        if (player.level().isClientSide) {
            return null;
        }
        return StorageNetwork.resolve(player.level(), this.anchorPos);
    }

    public List<ItemStack> getEntries() {
        return this.entries;
    }

    public void setEntries(List<ItemStack> entries) {
        this.entries = entries;
    }
}
