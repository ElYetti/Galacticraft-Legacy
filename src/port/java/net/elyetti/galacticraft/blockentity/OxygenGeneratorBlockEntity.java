package net.elyetti.galacticraft.blockentity;

import net.elyetti.galacticraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

public final class OxygenGeneratorBlockEntity extends BlockEntity {
    public static final int OXYGEN_CAPACITY = 10_000;
    public static final int ENERGY_CAPACITY = 100_000;
    private static final int PRODUCTION_INTERVAL = 20;
    private static final int OXYGEN_PER_INTERVAL = 100;
    private static final int ENERGY_PER_INTERVAL = 40;
    private static final int MAX_ENERGY_RECEIVE = 1_000;

    private int storedOxygen;
    private int productionTicks;
    private final GeneratorEnergyStorage energyStorage = new GeneratorEnergyStorage();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> energyStorage);

    public OxygenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OXYGEN_GENERATOR.get(), pos, state);
    }

    public int getStoredOxygen() {
        return storedOxygen;
    }

    public int getOxygenCapacity() {
        return OXYGEN_CAPACITY;
    }

    public int addOxygen(int amount) {
        if (amount <= 0) return 0;
        int accepted = Math.min(amount, OXYGEN_CAPACITY - storedOxygen);
        if (accepted > 0) {
            storedOxygen += accepted;
            setChanged();
        }
        return accepted;
    }

    public int removeOxygen(int amount) {
        if (amount <= 0) return 0;
        int removed = Math.min(amount, storedOxygen);
        if (removed > 0) {
            storedOxygen -= removed;
            setChanged();
        }
        return removed;
    }

    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }

    public int getMaxEnergyStored() {
        return ENERGY_CAPACITY;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        // Forge invalidates capabilities when a block entity unloads. Recreate
        // the wrapper on reload so energy cables can connect again after chunks
        // are unloaded and loaded.
        energyCapability = LazyOptional.of(() -> energyStorage);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  OxygenGeneratorBlockEntity machine) {
        if (level.isClientSide || machine.storedOxygen >= OXYGEN_CAPACITY) return;

        machine.productionTicks++;
        if (machine.productionTicks >= PRODUCTION_INTERVAL) {
            machine.productionTicks = 0;
            int oxygenToProduce = Math.min(OXYGEN_PER_INTERVAL,
                    OXYGEN_CAPACITY - machine.storedOxygen);
            int energyRequired = (oxygenToProduce * ENERGY_PER_INTERVAL
                    + OXYGEN_PER_INTERVAL - 1) / OXYGEN_PER_INTERVAL;
            if (oxygenToProduce > 0 && machine.energyStorage.consumeEnergy(energyRequired)) {
                machine.addOxygen(oxygenToProduce);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("StoredOxygen", storedOxygen);
        tag.putInt("ProductionTicks", productionTicks);
        tag.putInt("StoredEnergy", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storedOxygen = Math.max(0, Math.min(OXYGEN_CAPACITY, tag.getInt("StoredOxygen")));
        productionTicks = Math.max(0, Math.min(PRODUCTION_INTERVAL - 1, tag.getInt("ProductionTicks")));
        energyStorage.setEnergy(Math.max(0, Math.min(ENERGY_CAPACITY, tag.getInt("StoredEnergy"))));
    }

    private final class GeneratorEnergyStorage implements IEnergyStorage {
        private int energy;

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int accepted = Math.min(Math.max(0, maxReceive),
                    Math.min(MAX_ENERGY_RECEIVE, ENERGY_CAPACITY - energy));
            if (!simulate && accepted > 0) {
                energy += accepted;
                setChanged();
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            // Energy is consumed internally by oxygen production, not extracted by pipes.
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return energy;
        }

        @Override
        public int getMaxEnergyStored() {
            return ENERGY_CAPACITY;
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return energy < ENERGY_CAPACITY;
        }

        private boolean consumeEnergy(int amount) {
            if (amount <= 0 || energy < amount) return false;
            energy -= amount;
            setChanged();
            return true;
        }

        private void setEnergy(int amount) {
            energy = amount;
        }
    }
}
