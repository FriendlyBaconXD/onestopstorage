package com.bacon.onestopstorage.registry;

import com.bacon.onestopstorage.OneStopStorage;
import com.bacon.onestopstorage.blockentity.ControllerBlockEntity;
import com.bacon.onestopstorage.blockentity.DrawerBlockEntity;
import com.bacon.onestopstorage.blockentity.StorageUnitBlockEntity;
import com.bacon.onestopstorage.blockentity.TerminalBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, OneStopStorage.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ControllerBlockEntity>> CONTROLLER =
            BLOCK_ENTITIES.register("controller", () -> BlockEntityType.Builder
                    .of(ControllerBlockEntity::new, ModBlocks.CONTROLLER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageUnitBlockEntity>> STORAGE_UNIT =
            BLOCK_ENTITIES.register("storage_unit", () -> BlockEntityType.Builder
                    .of(StorageUnitBlockEntity::new, ModBlocks.STORAGE_UNIT.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TerminalBlockEntity>> TERMINAL =
            BLOCK_ENTITIES.register("terminal", () -> BlockEntityType.Builder
                    .of(TerminalBlockEntity::new, ModBlocks.TERMINAL.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DrawerBlockEntity>> DRAWER =
            BLOCK_ENTITIES.register("drawer", () -> BlockEntityType.Builder
                    .of(DrawerBlockEntity::new, ModBlocks.DRAWER.get())
                    .build(null));

    private ModBlockEntities() {
    }
}
