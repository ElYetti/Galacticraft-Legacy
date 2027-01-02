package net.elyetti.galacticraft.menu;

import net.elyetti.galacticraft.blockentity.EnergyStorageBlockEntity;
import net.elyetti.galacticraft.blockentity.OxygenGeneratorBlockEntity;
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
    private final BlockPos pos;
    private final ContainerData data;

    public MachineStatusMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, readClientInit(inventory, buffer));
    }

    private MachineStatusMenu(int containerId, Inventory inventory, ClientInit init) {
        this(containerId, inventory, init.pos(), init.machine(), new SimpleContainerData(3));
    }

    public MachineStatusMenu(int containerId, Inventory inventory, BlockEntity machine) {
        this(containerId, inventory, machine.getBlockPos(), machine, createData(machine));
    }

    private MachineStatusMenu(int containerId, Inventory inventory, BlockPos pos,
                              BlockEntity machine, ContainerData data) {
        super(ModMenus.MACHINE_STATUS.get(), containerId);
        this.pos = pos;
        this.data = data;
        this.addDataSlots(data);
    }

    private static ClientInit readClientInit(Inventory inventory, FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        return new ClientInit(pos, inventory.player.level().getBlockEntity(pos));
    }

    private static ContainerData createData(BlockEntity machine) {
        return new ContainerData() {
            @Override public int get(int index) {
                if (index == 0 && machine instanceof EnergyStorageBlockEntity battery) {
                    return percent(battery.getEnergyStored(), battery.getMaxEnergyStored());
                }
                if (index == 0 && machine instanceof OxygenGeneratorBlockEntity generator) {
                    return percent(generator.getEnergyStored(), generator.getMaxEnergyStored());
                }
                if (index == 1 && machine instanceof OxygenGeneratorBlockEntity generator) {
                    return percent(generator.getStoredOxygen(), generator.getOxygenCapacity());
                }
                if (index == 2) return machine instanceof OxygenGeneratorBlockEntity ? 1 : 0;
                return 0;
            }
            @Override public void set(int index, int value) {}
            @Override public int getCount() { return 3; }
        };
    }

    private static int percent(int value, int capacity) {
        return capacity <= 0 ? 0 : Math.max(0, Math.min(100, (int) ((long) value * 100L / capacity)));
    }

    public int getEnergyPercent() { return data.get(0); }
    public int getOxygenPercent() { return data.get(1); }
    public boolean isOxygenGenerator() { return data.get(2) == 1; }

    @Override
    public boolean stillValid(Player player) {
        return player.level().getBlockEntity(pos) != null
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(Player player, int index) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    private record ClientInit(BlockPos pos, BlockEntity machine) {}
}