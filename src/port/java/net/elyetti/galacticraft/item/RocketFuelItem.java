package net.elyetti.galacticraft.item;

import net.elyetti.galacticraft.blockentity.RocketLaunchPadBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class RocketFuelItem extends Item {
    public RocketFuelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockEntity blockEntity = level.getBlockEntity(context.getClickedPos());
        if (!(blockEntity instanceof RocketLaunchPadBlockEntity launchPad)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        // Fuel canisters are indivisible: never consume a full item for a partial fill.
        if (launchPad.getFuelCapacity() - launchPad.getStoredFuel()
                < RocketLaunchPadBlockEntity.FUEL_PER_CANISTER) {
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(
                        Component.translatable("message.galacticraft.launch_pad_full"), true);
            }
            return InteractionResult.CONSUME;
        }

        int accepted = launchPad.addFuel(RocketLaunchPadBlockEntity.FUEL_PER_CANISTER);
        if (accepted != RocketLaunchPadBlockEntity.FUEL_PER_CANISTER) {
            return InteractionResult.CONSUME;
        }

        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        launchPad.showFuelStatus(context.getPlayer());
        return InteractionResult.CONSUME;
    }
}
