package com.bacon.onestopstorage.registry;

import com.bacon.onestopstorage.OneStopStorage;
import com.bacon.onestopstorage.menu.BackpackMenu;
import com.bacon.onestopstorage.menu.BarrelMenu;
import com.bacon.onestopstorage.menu.DriveMenu;
import com.bacon.onestopstorage.menu.StorageUnitMenu;
import com.bacon.onestopstorage.menu.TerminalMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, OneStopStorage.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<TerminalMenu>> TERMINAL =
            MENUS.register("terminal", () -> IMenuTypeExtension.create(TerminalMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<StorageUnitMenu>> STORAGE_UNIT =
            MENUS.register("storage_unit", () -> IMenuTypeExtension.create(StorageUnitMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BarrelMenu>> BARREL =
            MENUS.register("barrel", () -> IMenuTypeExtension.create(BarrelMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BackpackMenu>> BACKPACK =
            MENUS.register("backpack", () -> IMenuTypeExtension.create(BackpackMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<DriveMenu>> DRIVE =
            MENUS.register("drive", () -> IMenuTypeExtension.create(DriveMenu::new));

    private ModMenus() {
    }
}
