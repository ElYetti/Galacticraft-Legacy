package net.elyetti.galacticraft.event;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.item.OxygenTankItem;
import net.elyetti.galacticraft.network.NetworkHandler;
import net.elyetti.galacticraft.oxygen.RoomOxygenManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Galacticraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerOxygenHandler {
    private static final String OXYGEN_DATA_KEY = "GalacticraftOxygen";
    private static final int PLAYER_OXYGEN_CAPACITY = 300;
    private static final int TANK_REFILL_AMOUNT = 60;
    private static final int OXYGEN_DRAIN_INTERVAL = 4;

    private PlayerOxygenHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side != LogicalSide.SERVER || event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        if (player.tickCount % 20 != 0
                && (player.isCreative() || player.isSpectator() || !isVacuumDimension(player))) return;

        if (player.isCreative() || player.isSpectator() || !isVacuumDimension(player)) {
            if (player.tickCount % 20 == 0) {
                NetworkHandler.sendOxygen(player, 0, PLAYER_OXYGEN_CAPACITY, false, false);
            }
            return;
        }

        var data = player.getPersistentData();
        int oxygen = Math.max(0, Math.min(PLAYER_OXYGEN_CAPACITY,
                data.getInt(OXYGEN_DATA_KEY)));

        boolean roomSuppliedOxygen = false;
        if (player.tickCount % OXYGEN_DRAIN_INTERVAL == 0 && oxygen < PLAYER_OXYGEN_CAPACITY) {
            roomSuppliedOxygen = RoomOxygenManager.tryConsumeRoomOxygen(player);
            if (roomSuppliedOxygen) oxygen++;
        }

        // Tanks are sampled once per second, not every game tick. Without this
        // cadence a low tank would be drained repeatedly while oxygen is below
        // the refill threshold, wasting its contents in a fraction of a second.
        if (!roomSuppliedOxygen && player.tickCount % 20 == 0
                && oxygen <= TANK_REFILL_AMOUNT) {
            int supplied = consumeFromInventory(player, TANK_REFILL_AMOUNT);
            oxygen = Math.min(PLAYER_OXYGEN_CAPACITY, oxygen + supplied);
        }

        if (!roomSuppliedOxygen && player.tickCount % OXYGEN_DRAIN_INTERVAL == 0 && oxygen > 0) {
            oxygen--;
        }

        data.putInt(OXYGEN_DATA_KEY, oxygen);

        if (player.tickCount % 20 == 0) {
            NetworkHandler.sendOxygen(player, oxygen, PLAYER_OXYGEN_CAPACITY, true,
                    RoomOxygenManager.isPlayerInSealedRoom(player));
            if (oxygen == 0) player.hurt(player.damageSources().drown(), 1.0F);
        }
    }

    private static boolean isVacuumDimension(Player player) {
        var id = player.level().dimension().location();
        if (!Galacticraft.MOD_ID.equals(id.getNamespace())) return false;
        return id.getPath().equals("moon")
                || id.getPath().equals("mars")
                || id.getPath().equals("venus");
    }

    private static int consumeFromInventory(Player player, int requested) {
        int remaining = requested;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) break;
            if (stack.getItem() instanceof OxygenTankItem) {
                remaining -= OxygenTankItem.extractOxygen(stack, remaining);
            }
        }
        if (remaining > 0) {
            ItemStack offhand = player.getOffhandItem();
            if (offhand.getItem() instanceof OxygenTankItem) {
                remaining -= OxygenTankItem.extractOxygen(offhand, remaining);
            }
        }
        return requested - remaining;
    }
}
