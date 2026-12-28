package net.elyetti.galacticraft.network;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.client.ClientOxygenHud;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class NetworkHandler {
    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(Galacticraft.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    private NetworkHandler() {}

    public static void register() {
        CHANNEL.messageBuilder(OxygenSyncPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OxygenSyncPacket::encode)
                .decoder(OxygenSyncPacket::decode)
                .consumerMainThread((packet, context) -> DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT,
                        () -> () -> ClientOxygenHud.update(packet.oxygen(), packet.capacity(),
                                packet.active(), packet.pressurized())))
                .add();
    }

    public static void sendOxygen(ServerPlayer player, int oxygen, int capacity,
                                  boolean active, boolean pressurized) {
        CHANNEL.send(new OxygenSyncPacket(oxygen, capacity, active, pressurized),
                PacketDistributor.PLAYER.with(player));
    }
}
