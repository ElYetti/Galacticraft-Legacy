package net.elyetti.galacticraft.block;

import net.elyetti.galacticraft.blockentity.RocketLaunchPadBlockEntity;
import net.elyetti.galacticraft.registry.ModEntities;
import net.elyetti.galacticraft.registry.ModItems;
import net.elyetti.galacticraft.entity.Tier1RocketEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class RocketLaunchPadBlock extends Block implements EntityBlock {
    private static final ResourceKey<Level> MOON_DIMENSION = ResourceKey.create(
            Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("galacticraft", "moon"));
    public RocketLaunchPadBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && state.getBlock() != newState.getBlock()
                && level.getBlockEntity(pos) instanceof RocketLaunchPadBlockEntity launchPad) {
            if (launchPad.hasRocketLoaded()) {
                Block.popResource(level, pos, new ItemStack(ModItems.TIER1_ROCKET.get()));
            }
            int fuelCanisters = launchPad.getStoredFuel() / RocketLaunchPadBlockEntity.FUEL_PER_CANISTER;
            if (fuelCanisters > 0) {
                Block.popResource(level, pos, new ItemStack(ModItems.ROCKET_FUEL.get(), fuelCanisters));
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RocketLaunchPadBlockEntity(pos, state);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof RocketLaunchPadBlockEntity launchPad)) {
            return InteractionResult.PASS;
        }

        launchPad.showFuelStatus(player);
        if (!level.dimension().equals(Level.OVERWORLD) && !level.dimension().equals(MOON_DIMENSION)) {
            player.displayClientMessage(Component.translatable("message.galacticraft.unsupported_dimension"), true);
            return InteractionResult.CONSUME;
        }

        if (!launchPad.isReadyForLaunch()) {
            player.displayClientMessage(Component.translatable("message.galacticraft.launch_not_ready"), true);
            return InteractionResult.CONSUME;
        }

        if (!launchPad.consumeLaunchFuel()) {
            player.displayClientMessage(Component.translatable("message.galacticraft.launch_not_ready"), true);
            return InteractionResult.CONSUME;
        }

        Tier1RocketEntity rocket = new Tier1RocketEntity(ModEntities.TIER1_ROCKET.get(), level);
        rocket.setPos(pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D);
        rocket.setNoGravity(true);
        rocket.setFlightFuel(RocketLaunchPadBlockEntity.FUEL_PER_CANISTER);

        boolean spawned = level.addFreshEntity(rocket);
        boolean mounted = spawned && player.startRiding(rocket);
        if (mounted) {
            launchPad.unloadRocket();
            player.displayClientMessage(Component.translatable("message.galacticraft.rocket_launched"), true);
        } else {
            if (spawned) {
                rocket.discard();
            }
            // The pad and its installed rocket remain unchanged when launch setup fails.
            launchPad.addFuel(RocketLaunchPadBlockEntity.FUEL_PER_CANISTER);
            player.displayClientMessage(Component.translatable("message.galacticraft.launch_failed"), true);
        }
        return InteractionResult.CONSUME;
    }
}
