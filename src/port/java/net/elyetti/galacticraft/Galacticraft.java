package net.elyetti.galacticraft;

import net.elyetti.galacticraft.network.NetworkHandler;
import net.elyetti.galacticraft.registry.ModBlocks;
import net.elyetti.galacticraft.registry.ModBlockEntities;
import net.elyetti.galacticraft.registry.ModCreativeTabs;
import net.elyetti.galacticraft.registry.ModItems;
import net.elyetti.galacticraft.registry.ModMenus;
import net.elyetti.galacticraft.registry.ModEntities;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Galacticraft.MOD_ID)
public final class Galacticraft {
    public static final String MOD_ID = "galacticraft";

    public Galacticraft(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModMenus.MENUS.register(modBus);
        NetworkHandler.register();
    }
}
