package net.elyetti.galacticraft.registry;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.menu.MachineStatusMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Galacticraft.MOD_ID);
    public static final RegistryObject<MenuType<MachineStatusMenu>> MACHINE_STATUS =
            MENUS.register("machine_status", () -> IForgeMenuType.create(MachineStatusMenu::new));

    private ModMenus() {}
}