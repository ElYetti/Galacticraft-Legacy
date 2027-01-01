package net.elyetti.galacticraft.block;

import net.elyetti.galacticraft.blockentity.EnergyStorageBlockEntity;
import net.elyetti.galacticraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class EnergyStorageBlock extends Block implements EntityBlock {
    public EnergyStorageBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyStorageBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.ENERGY_STORAGE.get()) return null;
        return (tickLevel, tickPos, tickState, blockEntity) ->
                EnergyStorageBlockEntity.serverTick(
                        tickLevel, tickPos, (EnergyStorageBlockEntity) blockEntity);
    }
}
