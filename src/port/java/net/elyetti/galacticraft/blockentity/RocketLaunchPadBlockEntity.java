package net.elyetti.galacticraft.blockentity;

import net.elyetti.galacticraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Stores launch fuel for a future rocket launch controller. */
public final class RocketLaunchPadBlockEntity extends BlockEntity {
    public static final int FUEL_CAPACITY = 10_000;
    public static final int FUEL_PER_CANISTER = 1_000;

    private int storedFuel;
    private boolean rocketLoaded;

    public RocketLaunchPadBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROCKET_LAUNCH_PAD.get(), pos, state);
    }

    public boolean hasRocketLoaded() {
        return rocketLoaded;
    }

    public boolean isReadyForLaunch() {
        return rocketLoaded && storedFuel >= FUEL_PER_CANISTER;
    }

    /** Atomically reserves one canister of fuel for a launch attempt. */
    public boolean consumeLaunchFuel() {
        if (!isReadyForLaunch()) return false;
        storedFuel -= FUEL_PER_CANISTER;
        setChanged();
        return true;
    }

    public void unloadRocket() {
        if (rocketLoaded) {
            rocketLoaded = false;
            setChanged();
        }
    }

    public boolean loadRocket() {
        if (rocketLoaded) return false;
        rocketLoaded = true;
        setChanged();
        return true;
    }

    public int getStoredFuel() {
        return storedFuel;
    }

    public int getFuelCapacity() {
        return FUEL_CAPACITY;
    }

    public int addFuel(int amount) {
        if (amount <= 0) return 0;
        int accepted = Math.min(amount, FUEL_CAPACITY - storedFuel);
        if (accepted > 0) {
            storedFuel += accepted;
            setChanged();
        }
        return accepted;
    }

    public boolean consumeFuel(int amount) {
        if (amount <= 0 || storedFuel < amount) return false;
        storedFuel -= amount;
        setChanged();
        return true;
    }

    public void showFuelStatus(Player player) {
        if (player != null) {
            player.displayClientMessage(Component.translatable(
                    "message.galacticraft.launch_pad_status", storedFuel, FUEL_CAPACITY,
                    Component.translatable(rocketLoaded
                            ? "message.galacticraft.rocket_present"
                            : "message.galacticraft.rocket_missing")), true);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("StoredRocketFuel", storedFuel);
        tag.putBoolean("RocketLoaded", rocketLoaded);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storedFuel = Math.max(0, Math.min(FUEL_CAPACITY, tag.getInt("StoredRocketFuel")));
        rocketLoaded = tag.getBoolean("RocketLoaded");
    }
}