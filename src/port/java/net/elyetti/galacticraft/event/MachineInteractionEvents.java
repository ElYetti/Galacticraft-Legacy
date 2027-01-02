package net.elyetti.galacticraft.event;

import net.elyetti.galacticraft.blockentity.EnergyStorageBlockEntity;
import net.elyetti.galacticraft.blockentity.OxygenGeneratorBlockEntity;
import net.elyetti.galacticraft.menu.MachineStatusMenu;
import net.elyetti.galacticraft.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.server.level.ServerPlayer;

@Mod.EventBusSubscriber(modid = "galacticraft", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MachineInteractionEvents {
    private MachineInteractionEvents() {}

    @SubscribeEvent
    public static void onMachineRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide) return;
        BlockEntity machine = event.getLevel().getBlockEntity(event.getPos());
        if (!(machine instanceof EnergyStorageBlockEntity)
                && !(machine instanceof OxygenGeneratorBlockEntity)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        Component title = Component.translatable(machine instanceof OxygenGeneratorBlockEntity
                ? "screen.galacticraft.oxygen_generator" : "screen.galacticraft.energy_storage");
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, viewer) -> new MachineStatusMenu(id, inventory, machine), title),
                buffer -> buffer.writeBlockPos(event.getPos()));
        event.setCanceled(true);
    }
}