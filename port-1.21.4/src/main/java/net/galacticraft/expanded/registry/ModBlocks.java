package net.galacticraft.expanded.registry;

import net.galacticraft.expanded.Galacticraft;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Galacticraft.MOD_ID);

    public static final RegistryObject<Block> OXYGEN_GENERATOR = BLOCKS.register(
            "oxygen_generator",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(3.5F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> LAUNCH_PAD = BLOCKS.register(
            "launch_pad",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .sound(SoundType.METAL)));

    private ModBlocks() {}
}
