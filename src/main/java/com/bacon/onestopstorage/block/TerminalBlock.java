package com.bacon.onestopstorage.block;

import java.util.List;

import com.bacon.onestopstorage.blockentity.TerminalBlockEntity;
import com.bacon.onestopstorage.net.IndexSyncPayload;
import com.bacon.onestopstorage.network.NetworkPart;
import com.bacon.onestopstorage.network.StorageNetwork;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;

public class TerminalBlock extends BaseEntityBlock implements NetworkPart {
    public static final MapCodec<TerminalBlock> CODEC = simpleCodec(TerminalBlock::new);

    public TerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TerminalBlockEntity(pos, state);
    }

    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TerminalBlockEntity terminal ? terminal : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof TerminalBlockEntity terminal) {
            serverPlayer.openMenu(terminal, buffer -> buffer.writeBlockPos(pos));
            StorageNetwork network = StorageNetwork.resolve(level, pos);
            List<ItemStack> entries = network == null ? List.of() : network.snapshot();
            PacketDistributor.sendToPlayer(serverPlayer, new IndexSyncPayload(entries));
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }
}
