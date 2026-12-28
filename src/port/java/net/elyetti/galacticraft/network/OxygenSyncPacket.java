package net.elyetti.galacticraft.network;

import net.elyetti.galacticraft.client.ClientOxygenHud;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OxygenSyncPacket(int oxygen, int capacity, boolean active) {
    public static void encode(OxygenSyncPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.oxygen);
        buffer.writeVarInt(packet.capacity);
        buffer.writeBoolean(packet.active);
    }

    public static OxygenSyncPacket decode(FriendlyByteBuf buffer) {
        return new OxygenSyncPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
    }

    public static void handle(OxygenSyncPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientOxygenHud.update(packet.oxygen, packet.capacity, packet.active)));
        context.setPacketHandled(true);
    }
}
