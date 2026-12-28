package net.elyetti.galacticraft.client;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only renderer bindings for Galacticraft entities. */
@Mod.EventBusSubscriber(modid = Galacticraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // The rocket extends ItemEntity, so vanilla's item renderer can render its carried rocket stack.
        event.registerEntityRenderer(ModEntities.TIER1_ROCKET.get(),
                (EntityRendererProvider) ItemEntityRenderer::new);
    }
}
