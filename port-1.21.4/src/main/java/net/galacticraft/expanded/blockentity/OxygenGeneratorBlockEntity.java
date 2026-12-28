package net.galacticraft.expanded.blockentity;

import net.galacticraft.expanded.block.OxygenGeneratorBlock;
import net.galacticraft.expanded.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.energy.IEnergyStorage;

public final class OxygenGeneratorBlockEntity extends BlockEntity implements IEnergyStorage {
    public static final int ENERGY_CAPACITY = 100_000;
    public static final int ENERGY_PER_CYCLE = 20;
    public static final int OXYGEN_PER_CYCLE = 10;
    public static final int MAX_OXYGEN = 10_000;
    private static final int CYCLE_TICKS = 20;

    private int energy;
    private int oxygenUnits;
    private int cycleProgress;

    public OxygenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OXYGEN_GENERATOR.get(), pos, state);
    }

    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos,
                                  BlockState state, OxygenGeneratorBlockEntity entity) {
        if (level.isClientSide) return;

        boolean canRun = entity.energy >= ENERGY_PER_CYCLE && entity.oxygenUnits < MAX_OXYGEN;
        if (canRun) {
            entity.cycleProgress++;
            if (entity.cycleProgress >= CYCLE_TICKS) {
                entity.energy -= ENERGY_PER_CYCLE;
                entity.oxygenUnits = Math.min(MAX_OXYGEN, entity.oxygenUnits + OXYGEN_PER_CYCLE);
                entity.cycleProgress = 0;
                entity.setChanged();
            }
        } else {
            entity.cycleProgress = 0;
        }

        boolean active = canRun;
        if (state.getValue(OxygenGeneratorBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(OxygenGeneratorBlock.ACTIVE, active), 3);
        }
    }

    public int getStoredEnergy() {
        return energy;
    }

    public int getOxygenUnits() {
        return oxygenUnits;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy);
        tag.putInt("OxygenUnits", oxygenUnits);
        tag.putInt("CycleProgress", cycleProgress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy = Math.max(0, Math.min(ENERGY_CAPACITY, tag.getInt("Energy")));
        oxygenUnits = Math.max(0, Math.min(MAX_OXYGEN, tag.getInt("OxygenUnits")));
        cycleProgress = Math.max(0, Math.min(CYCLE_TICKS - 1, tag.getInt("CycleProgress")));
    }

    @Override public int receiveEnergy(int maxReceive, boolean simulate) {
        if (maxReceive <= 0) return 0;
        int accepted = Math.min(maxReceive, ENERGY_CAPACITY - energy);
        if (!simulate && accepted > 0) {
            energy += accepted;
            setChanged();
        }
        return accepted;
    }

    @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
    @Override public int getEnergyStored() { return energy; }
    @Override public int getMaxEnergyStored() { return ENERGY_CAPACITY; }
    @Override public boolean canExtract() { return false; }
    @Override public boolean canReceive() { return energy < ENERGY_CAPACITY; }
}
