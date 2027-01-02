package net.elyetti.galacticraft.menu;

import net.elyetti.galacticraft.blockentity.EnergyStorageBlockEntity;
import net.elyetti.galacticraft.blockentity.OxygenGeneratorBlockEntity;
import net.elyetti.galacticraft.blockentity.RocketLaunchPadBlockEntity;
import net.elyetti.galacticraft.blockentity.SolarPanelBlockEntity;
import net.elyetti.galacticraft.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class MachineStatusMenu extends AbstractContainerMenu {
    private static final int DATA_PART_BITS = 15;
    private static final int DATA_PART_MASK = (1 << DATA_PART_BITS) - 1;

    private final BlockPos pos;
    private final ContainerData data;

    public MachineStatusMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, readClientInit(buffer));
    }

    private MachineStatusMenu(int containerId, Inventory inventory, ClientInit init) {
        this(containerId, inventory, init.pos(), new SimpleContainerData(9));
    }

    public MachineStatusMenu(int containerId, Inventory inventory, BlockEntity machine) {
        this(containerId, inventory, machine.getBlockPos(), createData(machine));
    }

    private MachineStatusMenu(int containerId, Inventory inventory, BlockPos pos, ContainerData data) {
        super(ModMenus.MACHINE_STATUS.get(), containerId);
        this.pos = pos;
        this.data = data;
        this.addDataSlots(data);
    }

    private static ClientInit readClientInit(FriendlyByteBuf buffer) {
        return new ClientInit(buffer.readBlockPos());
    }

    private static ContainerData createData(BlockEntity machine) {
        return new ContainerData() {
            @Override public int get(int index) {
                int energy = energyStored(machine);
                int oxygen = machine instanceof OxygenGeneratorBlockEntity generator
                        ? generator.getStoredOxygen() : 0;
                int fuel = machine instanceof RocketLaunchPadBlockEntity launchPad
                        ? launchPad.getStoredFuel() : 0;
                return switch (index) {
                    case 0 -> percent(energy, energyCapacity(machine));
                    case 1 -> percent(oxygen, OxygenGeneratorBlockEntity.OXYGEN_CAPACITY);
                    case 2 -> machine instanceof OxygenGeneratorBlockEntity ? 1
                            : machine instanceof SolarPanelBlockEntity ? 2
                            : machine instanceof RocketLaunchPadBlockEntity ? 3 : 0;
                    case 3 -> energy & DATA_PART_MASK;
                    case 4 -> energy >>> DATA_PART_BITS;
                    case 5 -> oxygen & DATA_PART_MASK;
                    case 6 -> oxygen >>> DATA_PART_BITS;
                    case 7 -> fuel;
                    case 8 -> machine instanceof RocketLaunchPadBlockEntity launchPad
                            && launchPad.hasRocketLoaded() ? 1 : 0;
                    default -> 0;
                };
            }
            @Override public void set(int index, int value) {}
            @Override public int getCount() { return 9; }
        };
    }

    private static int energyStored(BlockEntity machine) {
        if (machine instanceof EnergyStorageBlockEntity battery) return battery.getEnergyStored();
        if (machine instanceof OxygenGeneratorBlockEntity generator) return generator.getEnergyStored();
        if (machine instanceof SolarPanelBlockEntity panel) return panel.getEnergyStored();
        return 0;
    }

    private static int energyCapacity(BlockEntity machine) {
        if (machine instanceof EnergyStorageBlockEntity battery) return battery.getMaxEnergyStored();
        if (machine instanceof OxygenGeneratorBlockEntity generator) return generator.getMaxEnergyStored();
        if (machine instanceof SolarPanelBlockEntity) return SolarPanelBlockEntity.ENERGY_CAPACITY;
        return 0;
    }

    private static int percent(int value, int capacity) {
        return capacity <= 0 ? 0 : Math.max(0, Math.min(100, (int) ((long) value * 100L / capacity)));
    }

    private int unpack(int lowIndex, int highIndex) {
        return data.get(lowIndex) | (data.get(highIndex) << DATA_PART_BITS);
    }

    public int getEnergyStored() { return unpack(3, 4); }
    public int getOxygenStored() { return unpack(5, 6); }
    public int getEnergyCapacity() {
        if (isOxygenGenerator()) return OxygenGeneratorBlockEntity.ENERGY_CAPACITY;
        if (isSolarPanel()) return SolarPanelBlockEntity.ENERGY_CAPACITY;
        return EnergyStorageBlockEntity.ENERGY_CAPACITY;
    }
    public int getOxygenCapacity() { return OxygenGeneratorBlockEntity.OXYGEN_CAPACITY; }
    public int getEnergyPercent() { return data.get(0); }
    public int getOxygenPercent() { return data.get(1); }
    public int getFuelStored() { return data.get(7); }
    public int getFuelCapacity() { return RocketLaunchPadBlockEntity.FUEL_CAPACITY; }
    public int getFuelPercent() { return percent(getFuelStored(), getFuelCapacity()); }
    public boolean hasRocketLoaded() { return data.get(8) == 1; }
    public boolean isOxygenGenerator() { return data.get(2) == 1; }
    public boolean isSolarPanel() { return data.get(2) == 2; }
    public boolean isLaunchPad() { return data.get(2) == 3; }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockEntity(pos) != null
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(Player player, int index) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    private record ClientInit(BlockPos pos) {}
}
