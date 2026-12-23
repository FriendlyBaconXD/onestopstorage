package com.bacon.onestopstorage.item;

import java.util.List;

import com.bacon.onestopstorage.block.ControllerBlock;
import com.bacon.onestopstorage.menu.TerminalMenu;
import com.bacon.onestopstorage.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Binds to a Storage Controller and then opens the terminal grid remotely.
 * Sneak-use clears the binding.
 */
public class NetworkCardItem extends Item {
    public NetworkCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockState(pos).getBlock() instanceof ControllerBlock) || context.getPlayer() == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack stack = context.getItemInHand();
            stack.set(ModDataComponents.BOUND_CONTROLLER, GlobalPos.of(level.dimension(), pos.immutable()));
            context.getPlayer().displayClientMessage(
                    Component.translatable("message.onestopstorage.network_card.bound", pos.toShortString()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        GlobalPos binding = stack.get(ModDataComponents.BOUND_CONTROLLER);
        if (binding == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                stack.remove(ModDataComponents.BOUND_CONTROLLER);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (player instanceof ServerPlayer serverPlayer && binding.dimension() == level.dimension()) {
            TerminalMenu.open(serverPlayer, binding.pos(), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos binding = stack.get(ModDataComponents.BOUND_CONTROLLER);
        if (binding == null) {
            tooltip.add(Component.translatable("tooltip.onestopstorage.network_card.unbound")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.onestopstorage.network_card.bound",
                    binding.pos().toShortString()).withStyle(ChatFormatting.GRAY));
        }
    }
}
