package net.galacticraft.expanded;

import net.galacticraft.expanded.registry.ModBlockEntities;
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
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        modBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY,
                ModBlockEntities.OXYGEN_GENERATOR.get(),
                (blockEntity, side) -> blockEntity);
    }
}
