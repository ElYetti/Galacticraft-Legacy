package net.elyetti.galacticraft.client;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.client.model.Tier1RocketModel;
import net.elyetti.galacticraft.client.renderer.Tier1RocketRenderer;
import net.elyetti.galacticraft.registry.ModEntities;
import net.elyetti.galacticraft.registry.ModMenus;
import net.elyetti.galacticraft.client.screen.MachineStatusScreen;
import net.minecraftforge.client.event.RegisterMenuScreensEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Galacticraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MACHINE_STATUS.get(), MachineStatusScreen::new);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TIER1_ROCKET.get(), Tier1RocketRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(Tier1RocketModel.LAYER_LOCATION, Tier1RocketModel::createBodyLayer);
    }
}
