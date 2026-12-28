package net.galacticraft.expanded;

import net.galacticraft.expanded.registry.ModBlocks;
import net.galacticraft.expanded.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Galacticraft.MOD_ID)
public final class Galacticraft {
    public static final String MOD_ID = "galacticraft";

    public Galacticraft() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
    }
}
