package net.elyetti.galacticraft.registry;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.entity.Tier1RocketEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Galacticraft.MOD_ID);

    public static final RegistryObject<EntityType<Tier1RocketEntity>> TIER1_ROCKET =
            ENTITY_TYPES.register("tier1_rocket", () -> EntityType.Builder
                    .<Tier1RocketEntity>of(Tier1RocketEntity::new, MobCategory.MISC)
                    .sized(0.98F, 2.4F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Galacticraft.MOD_ID, "tier1_rocket"))));

    private ModEntities() {}
}
