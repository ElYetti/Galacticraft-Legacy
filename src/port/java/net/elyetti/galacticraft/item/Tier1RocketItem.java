package net.elyetti.galacticraft.item;

import net.elyetti.galacticraft.blockentity.RocketLaunchPadBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Installs a tier-one rocket onto a launch pad; launch flight is handled by the rocket entity system. */
public final class Tier1RocketItem extends Item {
    public Tier1RocketItem(Properties properties) {
        super(properties.stacksTo(1));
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

        if (!launchPad.loadRocket()) {
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(
                        Component.translatable("message.galacticraft.launch_pad_occupied"), true);
            }
            return InteractionResult.CONSUME;
        }

        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(
                    Component.translatable("message.galacticraft.rocket_installed"), true);
        }
        return InteractionResult.CONSUME;
    }
}