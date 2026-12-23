package com.bacon.onestopstorage.client;

import com.bacon.onestopstorage.block.DrawerBlock;
import com.bacon.onestopstorage.blockentity.DrawerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Renders the stored item and its count on the drawer's front face. */
public class DrawerRenderer implements BlockEntityRenderer<DrawerBlockEntity> {
    public DrawerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(DrawerBlockEntity drawer, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack stored = drawer.getItemHandler().getStackInSlot(0);
        if (stored.isEmpty()) {
            return;
        }
        Direction facing = drawer.getBlockState().getValue(DrawerBlock.FACING);

        poseStack.pushPose();
        orient(poseStack, facing);
        poseStack.translate(0.0, 0.18, 0.02);
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.translate(-0.5, -0.5, 0.0);
        Minecraft.getInstance().getItemRenderer().renderStatic(stored, ItemDisplayContext.FIXED,
                packedLight, packedOverlay, poseStack, buffer, drawer.getLevel(), 0);
        poseStack.popPose();

        Component count = Component.literal(formatCount(stored.getCount()));
        Font font = Minecraft.getInstance().font;

        poseStack.pushPose();
        orient(poseStack, facing);
        poseStack.translate(0.0, -0.24, 0.03);
        poseStack.scale(0.02F, -0.02F, 0.02F);
        font.drawInBatch(count, -font.width(count) / 2.0F, 0, 0xFFFFFFFF, false,
                poseStack.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, packedLight);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(DrawerBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(0.5);
    }

    /** Puts the origin at the centre of the front face, looking outward. */
    private static void orient(PoseStack poseStack, Direction facing) {        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case SOUTH -> 0.0F;
            case EAST -> 90.0F;
            case WEST -> 270.0F;
            default -> 180.0F;
        }));
        poseStack.translate(0.0, 0.0, 0.51);
    }

    private static String formatCount(int count) {
        if (count < 1000) {
            return String.valueOf(count);
        }
        if (count < 1_000_000) {
            return String.format(java.util.Locale.ROOT, "%.1fk", count / 1000.0F);
        }
        return String.format(java.util.Locale.ROOT, "%.1fM", count / 1_000_000.0F);
    }
}
