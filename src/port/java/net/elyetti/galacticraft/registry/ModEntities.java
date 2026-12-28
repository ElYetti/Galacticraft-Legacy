package net.elyetti.galacticraft.registry;

import net.elyetti.galacticraft.Galacticraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Temporary in-flight representation for the tier-one rocket.
 * Uses vanilla's item entity renderer so no client-side rendering dependency is required.
 */
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Galacticraft.MOD_ID);

    public static final RegistryObject<EntityType<ItemEntity>> TIER1_ROCKET =
            ENTITY_TYPES.register("tier1_rocket", () -> EntityType.Builder
                    .<ItemEntity>of(ItemEntity::new, MobCategory.MISC)
                    .sized(0.98F, 0.98F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Galacticraft.MOD_ID, "tier1_rocket"))));

    private ModEntities() {}
}