package net.elyetti.galacticraft.network;

import net.elyetti.galacticraft.Galacticraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(Galacticraft.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static boolean registered;

    private NetworkHandler() {}

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(0, OxygenSyncPacket.class,
                OxygenSyncPacket::encode,
                OxygenSyncPacket::decode,
                OxygenSyncPacket::handle);
        registered = true;
    }

    public static void sendOxygen(ServerPlayer player, int oxygen, int capacity, boolean active) {
        CHANNEL.send(PacketDistributor.PLAYER.with(player),
                new OxygenSyncPacket(oxygen, capacity, active));
    }
}
