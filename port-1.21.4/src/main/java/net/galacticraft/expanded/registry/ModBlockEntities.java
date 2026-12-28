package net.galacticraft.expanded.registry;

import net.galacticraft.expanded.Galacticraft;
import net.galacticraft.expanded.blockentity.OxygenGeneratorBlockEntity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Galacticraft.MOD_ID);

    public static final RegistryObject<BlockEntityType<OxygenGeneratorBlockEntity>> OXYGEN_GENERATOR =
            BLOCK_ENTITIES.register("oxygen_generator", () ->
                    BlockEntityType.Builder.of(OxygenGeneratorBlockEntity::new,
                            ModBlocks.OXYGEN_GENERATOR.get()).build(null));

    private ModBlockEntities() {}
}
