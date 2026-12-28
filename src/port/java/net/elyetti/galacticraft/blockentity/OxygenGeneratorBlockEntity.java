package net.elyetti.galacticraft.blockentity;

import net.elyetti.galacticraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class OxygenGeneratorBlockEntity extends BlockEntity {
    public static final int OXYGEN_CAPACITY = 10_000;
    private static final int PRODUCTION_INTERVAL = 20;
    private static final int OXYGEN_PER_INTERVAL = 10;

    private int storedOxygen;
    private int productionTicks;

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

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  OxygenGeneratorBlockEntity machine) {
        if (level.isClientSide || machine.storedOxygen >= OXYGEN_CAPACITY) return;

        machine.productionTicks++;
        if (machine.productionTicks >= PRODUCTION_INTERVAL) {
            machine.productionTicks = 0;
            machine.addOxygen(OXYGEN_PER_INTERVAL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("StoredOxygen", storedOxygen);
        tag.putInt("ProductionTicks", productionTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storedOxygen = Math.max(0, Math.min(OXYGEN_CAPACITY, tag.getInt("StoredOxygen")));
        productionTicks = Math.max(0, Math.min(PRODUCTION_INTERVAL - 1, tag.getInt("ProductionTicks")));
    }
}
