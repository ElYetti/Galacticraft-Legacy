package net.elyetti.galacticraft.block;

import net.elyetti.galacticraft.blockentity.RocketLaunchPadBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class RocketLaunchPadBlock extends Block implements EntityBlock {
    public RocketLaunchPadBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RocketLaunchPadBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof RocketLaunchPadBlockEntity launchPad) {
            launchPad.showFuelStatus(player);
            if (!launchPad.isReadyForLaunch()) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("message.galacticraft.launch_not_ready"), true);
            } else {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("message.galacticraft.launch_ready"), true);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}