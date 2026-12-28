package net.elyetti.galacticraft.registry;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.item.OxygenTankItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Galacticraft.MOD_ID);

    public static final RegistryObject<Item> TITANIUM_INGOT =
            ITEMS.register("titanium_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RAW_TITANIUM =
            ITEMS.register("raw_titanium", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DESH_INGOT =
            ITEMS.register("desh_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RAW_SILICON =
            ITEMS.register("raw_silicon", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SILICON_INGOT =
            ITEMS.register("silicon_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ROCKET_ENGINE =
            ITEMS.register("rocket_engine", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ROCKET_FINS =
            ITEMS.register("rocket_fins", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ROCKET_NOSE_CONE =
            ITEMS.register("rocket_nose_cone", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TIER1_ROCKET =
            ITEMS.register("tier1_rocket", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ROCKET_FUEL =
            ITEMS.register("rocket_fuel", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> OXYGEN_TANK =
            ITEMS.register("oxygen_tank", () -> new OxygenTankItem(new Item.Properties()));

    public static final RegistryObject<Item> MOON_STONE = ITEMS.register("moon_stone",
            () -> new BlockItem(ModBlocks.MOON_STONE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MARS_ROCK = ITEMS.register("mars_rock",
            () -> new BlockItem(ModBlocks.MARS_ROCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> TITANIUM_ORE = ITEMS.register("titanium_ore",
            () -> new BlockItem(ModBlocks.TITANIUM_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> OXYGEN_GENERATOR = ITEMS.register("oxygen_generator",
            () -> new BlockItem(ModBlocks.OXYGEN_GENERATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> SOLAR_PANEL = ITEMS.register("solar_panel",
            () -> new BlockItem(ModBlocks.SOLAR_PANEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> ENERGY_STORAGE = ITEMS.register("energy_storage",
            () -> new BlockItem(ModBlocks.ENERGY_STORAGE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MOON_SILICON_ORE = ITEMS.register("moon_silicon_ore",
            () -> new BlockItem(ModBlocks.MOON_SILICON_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MOON_BASALT = ITEMS.register("moon_basalt",
            () -> new BlockItem(ModBlocks.MOON_BASALT.get(), new Item.Properties()));
    public static final RegistryObject<Item> MOON_DUST = ITEMS.register("moon_dust",
            () -> new BlockItem(ModBlocks.MOON_DUST.get(), new Item.Properties()));
    public static final RegistryObject<Item> ROCKET_LAUNCH_PAD = ITEMS.register("rocket_launch_pad",
            () -> new BlockItem(ModBlocks.ROCKET_LAUNCH_PAD.get(), new Item.Properties()));

    private ModItems() {}
}
