package net.elyetti.galacticraft.registry;

import net.elyetti.galacticraft.Galacticraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Galacticraft.MOD_ID);

    public static final RegistryObject<CreativeModeTab> GALACTICRAFT = TABS.register("galacticraft",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.galacticraft"))
                    .icon(() -> new ItemStack(ModItems.TITANIUM_INGOT.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.TITANIUM_INGOT.get());
                        output.accept(ModItems.RAW_TITANIUM.get());
                        output.accept(ModItems.DESH_INGOT.get());
                        output.accept(ModItems.OXYGEN_TANK.get());
                        output.accept(ModItems.ROCKET_ENGINE.get());
                        output.accept(ModItems.ROCKET_FINS.get());
                        output.accept(ModItems.ROCKET_NOSE_CONE.get());
                        output.accept(ModItems.TIER1_ROCKET.get());
                        output.accept(ModItems.ROCKET_FUEL.get());
                        output.accept(ModItems.RAW_SILICON.get());
                        output.accept(ModItems.SILICON_INGOT.get());
                        output.accept(ModItems.MOON_STONE.get());
                        output.accept(ModItems.MOON_DUST.get());
                        output.accept(ModItems.ROCKET_LAUNCH_PAD.get());
                        output.accept(ModItems.MOON_BASALT.get());
                        output.accept(ModItems.MOON_SILICON_ORE.get());
                        output.accept(ModItems.TITANIUM_ORE.get());
                        output.accept(ModItems.MARS_ROCK.get());
                        output.accept(ModItems.OXYGEN_GENERATOR.get());
                        output.accept(ModItems.SOLAR_PANEL.get());
                        output.accept(ModItems.ENERGY_STORAGE.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
