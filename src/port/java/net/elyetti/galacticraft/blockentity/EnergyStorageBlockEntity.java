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

public final class EnergyStorageBlockEntity extends BlockEntity {
    public static final int ENERGY_CAPACITY = 1_000_000;
    private static final int MAX_TRANSFER = 2_000;

    private final BatteryEnergyStorage energyStorage = new BatteryEnergyStorage();
    private final LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> energyStorage);

    public EnergyStorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_STORAGE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, EnergyStorageBlockEntity battery) {
        if (level.isClientSide || battery.energyStorage.getEnergyStored() <= 0) return;

        int remaining = MAX_TRANSFER;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) break;

            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null || neighbor.isRemoved()
                    || neighbor instanceof EnergyStorageBlockEntity) continue;

            LazyOptional<IEnergyStorage> targetCapability =
                    neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite());
            int budget = remaining;
            int[] transferred = {0};

            targetCapability.ifPresent(target -> {
                int available = battery.energyStorage.extractEnergy(budget, true);
                if (available <= 0) return;

                int accepted = target.receiveEnergy(available, true);
                if (accepted <= 0) return;

                int extracted = battery.energyStorage.extractEnergy(accepted, false);
                if (extracted <= 0) return;

                int inserted = target.receiveEnergy(extracted, false);
                if (inserted < extracted) {
                    battery.energyStorage.restoreEnergy(extracted - inserted);
                }
                transferred[0] = Math.max(0, Math.min(extracted, inserted));
            });

            remaining -= transferred[0];
        }
    }

    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }

    public int getMaxEnergyStored() {
        return ENERGY_CAPACITY;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (capability == ForgeCapabilities.ENERGY) return energyCapability.cast();
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("StoredEnergy", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergy(Math.max(0, Math.min(ENERGY_CAPACITY, tag.getInt("StoredEnergy"))));
    }

    private final class BatteryEnergyStorage implements IEnergyStorage {
        private int energy;

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int accepted = Math.min(Math.max(0, maxReceive),
                    Math.min(MAX_TRANSFER, ENERGY_CAPACITY - energy));
            if (!simulate && accepted > 0) {
                energy += accepted;
                setChanged();
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int extracted = Math.min(Math.max(0, maxExtract), Math.min(MAX_TRANSFER, energy));
            if (!simulate && extracted > 0) {
                energy -= extracted;
                setChanged();
            }
            return extracted;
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
            return energy > 0;
        }

        @Override
        public boolean canReceive() {
            return energy < ENERGY_CAPACITY;
        }

        private void restoreEnergy(int amount) {
            if (amount > 0) {
                energy = Math.min(ENERGY_CAPACITY, energy + amount);
                setChanged();
            }
        }

        private void setEnergy(int value) {
            energy = value;
        }
    }
}
