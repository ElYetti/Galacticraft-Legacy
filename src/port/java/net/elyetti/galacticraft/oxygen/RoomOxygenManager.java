package net.elyetti.galacticraft.oxygen;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.blockentity.OxygenGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

/** Bounded room search for the first pressurization prototype. */
@Mod.EventBusSubscriber(modid = Galacticraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RoomOxygenManager {
    private static final int MAX_ROOM_BLOCKS = 512;
    private static final long CACHE_TICKS = 20L;
    private static final Map<UUID, CachedRoom> ROOM_CACHE = new HashMap<>();

    private RoomOxygenManager() {}

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ROOM_CACHE.remove(event.getEntity().getUUID());
    }

    /**
     * A room can become exposed or sealed when a boundary block changes.
     * Drop cached scans immediately rather than allowing stale pressure data
     * to remain valid for the rest of the cache window.
     */
    @SubscribeEvent
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        ROOM_CACHE.clear();
    }

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        ROOM_CACHE.clear();
    }

    /**
     * Explosions can remove room walls without going through the normal player
     * break event. Invalidate cached pressure immediately so a breached room
     * cannot keep supplying oxygen from a stale scan.
     */
    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        ROOM_CACHE.clear();
    }

    /**
     * Returns true only when the player is inside a sealed room with at least
     * one adjacent oxygen generator that currently has oxygen available.
     * This check is read-only and does not consume oxygen.
     */
    public static boolean isPlayerInSealedRoom(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return false;
        CachedRoom room = getRoom(level, player);
        if (!room.sealed()) return false;

        for (BlockPos generatorPos : room.generators()) {
            if (!level.hasChunkAt(generatorPos)) continue;
            BlockEntity blockEntity = level.getBlockEntity(generatorPos);
            if (blockEntity instanceof OxygenGeneratorBlockEntity generator
                    && generator.getStoredOxygen() > 0) {
                return true;
            }
        }
        return false;
    }

    public static boolean tryConsumeRoomOxygen(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return false;
        CachedRoom room = getRoom(level, player);
        if (!room.sealed()) return false;

        for (BlockPos generatorPos : room.generators()) {
            if (!level.hasChunkAt(generatorPos)) continue;
            BlockEntity blockEntity = level.getBlockEntity(generatorPos);
            if (blockEntity instanceof OxygenGeneratorBlockEntity generator
                    && generator.removeOxygen(1) == 1) {
                return true;
            }
        }
        return false;
    }

    private static CachedRoom getRoom(ServerLevel level, Player player) {
        UUID playerId = player.getUUID();
        BlockPos playerPosition = player.blockPosition();
        CachedRoom room = ROOM_CACHE.get(playerId);
        if (room == null
                || !room.dimension().equals(level.dimension())
                || level.getGameTime() >= room.expiresAt()
                || !room.interior().contains(playerPosition)) {
            room = scanRoom(level, playerPosition);
            ROOM_CACHE.put(playerId, room);
        }
        return room;
    }

    private static CachedRoom scanRoom(ServerLevel level, BlockPos origin) {
        long expiresAt = level.getGameTime() + CACHE_TICKS;
        if (!level.hasChunkAt(origin) || isAirtight(level, origin)) {
            return new CachedRoom(level.dimension(), expiresAt, false, Set.of(), List.of());
        }

        Queue<BlockPos> pending = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        Set<BlockPos> generators = new HashSet<>();
        pending.add(origin.immutable());

        while (!pending.isEmpty()) {
            BlockPos current = pending.remove();
            if (!visited.add(current)) continue;
            if (visited.size() > MAX_ROOM_BLOCKS) {
                return new CachedRoom(level.dimension(), expiresAt, false, Set.of(), List.of());
            }

            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction).immutable();
                if (visited.contains(next)) continue;
                if (!level.hasChunkAt(next)) {
                    return new CachedRoom(level.dimension(), expiresAt, false, Set.of(), List.of());
                }

                BlockEntity blockEntity = level.getBlockEntity(next);
                if (blockEntity instanceof OxygenGeneratorBlockEntity) {
                    generators.add(next);
                    continue;
                }
                if (!isAirtight(level, next)) pending.add(next);
            }
        }

        return new CachedRoom(level.dimension(), expiresAt, true,
                Set.copyOf(visited), List.copyOf(generators));
    }

    private static boolean isAirtight(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return false;
        if (state.hasProperty(DoorBlock.OPEN)) return !state.getValue(DoorBlock.OPEN);
        if (state.hasProperty(TrapDoorBlock.OPEN)) return !state.getValue(TrapDoorBlock.OPEN);
        if (state.hasProperty(FenceGateBlock.OPEN)) return !state.getValue(FenceGateBlock.OPEN);
        // Use the actual collision volume rather than six sturdy-face checks.
        // This accepts full-cube glass and other solid airtight blocks while
        // continuing to reject panes, slabs, stairs, and other partial shapes.
        return state.isCollisionShapeFullBlock(level, pos);
    }

    private record CachedRoom(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
                              long expiresAt, boolean sealed, Set<BlockPos> interior,
                              List<BlockPos> generators) {}
}
