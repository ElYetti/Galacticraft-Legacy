package net.elyetti.galacticraft.network;

import net.minecraft.network.FriendlyByteBuf;

public record OxygenSyncPacket(int oxygen, int capacity, boolean active) {
    public static void encode(OxygenSyncPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.oxygen());
        buffer.writeVarInt(packet.capacity());
        buffer.writeBoolean(packet.active());
    }

    public static OxygenSyncPacket decode(FriendlyByteBuf buffer) {
        return new OxygenSyncPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
    }
}
