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

public final class SolarPanelBlockEntity extends BlockEntity {
    public static final int ENERGY_CAPACITY = 20_000;
    private static final int GENERATION_PER_TICK = 8;
    private static final int MAX_TRANSFER_PER_TICK = 2_000;

    private final SolarEnergyStorage energyStorage = new SolarEnergyStorage();
    private final LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> energyStorage);

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL.get(), pos, state);
    }

    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }

    public static void serverTick(Level level, BlockPos pos, SolarPanelBlockEntity panel) {
        if (level.isClientSide) return;

        if (level.isDay() && level.canSeeSky(pos) && !level.isRainingAt(pos)) {
            panel.energyStorage.generate(GENERATION_PER_TICK);
        }

        // Feed adjacent machines directly; no cable mod is required for a basic setup.
        for (Direction direction : Direction.values()) {
            if (panel.energyStorage.getEnergyStored() <= 0) break;
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null || neighbor.isRemoved()) continue;

            LazyOptional<IEnergyStorage> targetCapability =
                    neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite());
            targetCapability.ifPresent(target -> {
                int available = panel.energyStorage.extractEnergy(MAX_TRANSFER_PER_TICK, true);
                if (available <= 0) return;
                int accepted = target.receiveEnergy(available, true);
                if (accepted <= 0) return;

                int extracted = panel.energyStorage.extractEnergy(accepted, false);
                if (extracted <= 0) return;

                int inserted = target.receiveEnergy(extracted, false);
                if (inserted < extracted) {
                    panel.energyStorage.restoreEnergy(extracted - inserted);
                }
            });
        }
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

    private final class SolarEnergyStorage implements IEnergyStorage {
        private int energy;

        private void generate(int amount) {
            int generated = Math.min(amount, ENERGY_CAPACITY - energy);
            if (generated > 0) {
                energy += generated;
                setChanged();
            }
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

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return 0;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int extracted = Math.min(Math.max(0, maxExtract), energy);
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
            return false;
        }
    }
}
