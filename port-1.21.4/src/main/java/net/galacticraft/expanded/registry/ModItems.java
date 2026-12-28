package net.galacticraft.expanded.registry;

import net.galacticraft.expanded.Galacticraft;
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
    public static final RegistryObject<Item> DESH_INGOT =
            ITEMS.register("desh_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> OXYGEN_TANK =
            ITEMS.register("oxygen_tank", () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> OXYGEN_GENERATOR_ITEM =
            ITEMS.register("oxygen_generator", () -> new BlockItem(
                    ModBlocks.OXYGEN_GENERATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAUNCH_PAD_ITEM =
            ITEMS.register("launch_pad", () -> new BlockItem(
                    ModBlocks.LAUNCH_PAD.get(), new Item.Properties()));

    private ModItems() {}
}
