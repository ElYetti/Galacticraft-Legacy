package net.elyetti.galacticraft.client;

import net.elyetti.galacticraft.Galacticraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Galacticraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientOxygenHud {
    private static int oxygen;
    private static int capacity = 300;
    private static boolean active;

    private ClientOxygenHud() {}

    public static void update(int currentOxygen, int maxOxygen, boolean isActive) {
        capacity = Math.max(1, maxOxygen);
        oxygen = Math.max(0, Math.min(capacity, currentOxygen));
        active = isActive;
    }

    @SubscribeEvent
    public static void addLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(
                ResourceLocation.fromNamespaceAndPath(Galacticraft.MOD_ID, "oxygen_hud"),
                ClientOxygenHud::renderOxygenBar);
    }

    private static void renderOxygenBar(GuiGraphics graphics,
                                        net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!active || minecraft.player == null || minecraft.options.hideGui) return;

        int x = minecraft.getWindow().getGuiScaledWidth() / 2 + 10;
        int y = minecraft.getWindow().getGuiScaledHeight() - 48;
        int width = 92;
        int barWidth = (width - 4) * oxygen / capacity;
        int color = oxygen <= capacity / 4 ? 0xFFE34B4B : 0xFF55D6E8;

        graphics.fill(x, y, x + width, y + 18, 0xA9000000);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 17, 0xFF252B32);
        graphics.fill(x + 2, y + 10, x + width - 2, y + 15, 0xFF101418);
        if (barWidth > 0) {
            graphics.fill(x + 2, y + 10, x + 2 + barWidth, y + 15, color);
        }
        graphics.drawString(minecraft.font,
                Component.translatable("hud.galacticraft.oxygen", oxygen, capacity),
                x + 4, y + 2, 0xFFFFFFFF, false);
    }
}
