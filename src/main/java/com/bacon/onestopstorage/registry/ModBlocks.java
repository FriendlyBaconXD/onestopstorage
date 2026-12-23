package com.bacon.onestopstorage.registry;

import com.bacon.onestopstorage.OneStopStorage;
import com.bacon.onestopstorage.block.BarrelBlock;
import com.bacon.onestopstorage.block.CableBlock;
import com.bacon.onestopstorage.block.ControllerBlock;
import com.bacon.onestopstorage.block.DrawerBlock;
import com.bacon.onestopstorage.block.DriveBlock;
import com.bacon.onestopstorage.block.InterfaceBlock;
import com.bacon.onestopstorage.block.StorageUnitBlock;
import com.bacon.onestopstorage.block.TerminalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OneStopStorage.MODID);

    public static final DeferredBlock<ControllerBlock> CONTROLLER = BLOCKS.register("controller",
            () -> new ControllerBlock(machineProperties().strength(3.5F)));

    public static final DeferredBlock<CableBlock> CABLE = BLOCKS.register("cable",
            () -> new CableBlock(machineProperties().strength(1.5F).noOcclusion()));

    public static final DeferredBlock<StorageUnitBlock> STORAGE_UNIT = BLOCKS.register("storage_unit",
            () -> new StorageUnitBlock(machineProperties().strength(3.0F)));

    public static final DeferredBlock<TerminalBlock> TERMINAL = BLOCKS.register("terminal",
            () -> new TerminalBlock(machineProperties().strength(3.0F)));

    public static final DeferredBlock<DrawerBlock> DRAWER = BLOCKS.register("drawer",
            () -> new DrawerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)));

    public static final DeferredBlock<BarrelBlock> BARREL = BLOCKS.register("barrel",
            () -> new BarrelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)));

    public static final DeferredBlock<InterfaceBlock> INTERFACE = BLOCKS.register("interface",
            () -> new InterfaceBlock(machineProperties().strength(3.0F)));

    public static final DeferredBlock<DriveBlock> DRIVE = BLOCKS.register("drive",
            () -> new DriveBlock(machineProperties().strength(3.5F)));

    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private ModBlocks() {
    }
}
