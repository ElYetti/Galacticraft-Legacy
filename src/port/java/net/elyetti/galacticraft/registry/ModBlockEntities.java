package net.elyetti.galacticraft.registry;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.blockentity.EnergyStorageBlockEntity;
import net.elyetti.galacticraft.blockentity.OxygenGeneratorBlockEntity;
import net.elyetti.galacticraft.blockentity.RocketLaunchPadBlockEntity;
import net.elyetti.galacticraft.blockentity.SolarPanelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Galacticraft.MOD_ID);

    public static final RegistryObject<BlockEntityType<OxygenGeneratorBlockEntity>> OXYGEN_GENERATOR =
            BLOCK_ENTITIES.register("oxygen_generator",
                    () -> new BlockEntityType<>(OxygenGeneratorBlockEntity::new,
                            Set.of(ModBlocks.OXYGEN_GENERATOR.get())));
    public static final RegistryObject<BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL =
            BLOCK_ENTITIES.register("solar_panel",
                    () -> new BlockEntityType<>(SolarPanelBlockEntity::new,
                            Set.of(ModBlocks.SOLAR_PANEL.get())));
    public static final RegistryObject<BlockEntityType<EnergyStorageBlockEntity>> ENERGY_STORAGE =
            BLOCK_ENTITIES.register("energy_storage",
                    () -> new BlockEntityType<>(EnergyStorageBlockEntity::new,
                            Set.of(ModBlocks.ENERGY_STORAGE.get())));
    public static final RegistryObject<BlockEntityType<RocketLaunchPadBlockEntity>> ROCKET_LAUNCH_PAD =
            BLOCK_ENTITIES.register("rocket_launch_pad",
                    () -> new BlockEntityType<>(RocketLaunchPadBlockEntity::new,
                            Set.of(ModBlocks.ROCKET_LAUNCH_PAD.get())));

    private ModBlockEntities() {}
}