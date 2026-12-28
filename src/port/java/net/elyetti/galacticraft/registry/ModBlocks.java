package net.elyetti.galacticraft.registry;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.block.EnergyStorageBlock;
import net.elyetti.galacticraft.block.MoonDustBlock;
import net.elyetti.galacticraft.block.OxygenGeneratorBlock;
import net.elyetti.galacticraft.block.RocketLaunchPadBlock;
import net.elyetti.galacticraft.block.SolarPanelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Galacticraft.MOD_ID);

    public static final RegistryObject<Block> MOON_STONE = BLOCKS.register("moon_stone",
            () -> new Block(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> MARS_ROCK = BLOCKS.register("mars_rock",
            () -> new Block(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> TITANIUM_ORE = BLOCKS.register("titanium_ore",
            () -> new Block(BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> OXYGEN_GENERATOR = BLOCKS.register("oxygen_generator",
            () -> new OxygenGeneratorBlock(BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> SOLAR_PANEL = BLOCKS.register("solar_panel",
            () -> new SolarPanelBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> ENERGY_STORAGE = BLOCKS.register("energy_storage",
            () -> new EnergyStorageBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> MOON_SILICON_ORE = BLOCKS.register("moon_silicon_ore",
            () -> new Block(BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MOON_BASALT = BLOCKS.register("moon_basalt",
            () -> new Block(BlockBehaviour.Properties.of().strength(2.2F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> MOON_DUST = BLOCKS.register("moon_dust",
            () -> new MoonDustBlock(BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.SAND)));
    public static final RegistryObject<Block> ROCKET_LAUNCH_PAD = BLOCKS.register("rocket_launch_pad",
            () -> new RocketLaunchPadBlock(BlockBehaviour.Properties.of().strength(3.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL)));

    private ModBlocks() {}
}