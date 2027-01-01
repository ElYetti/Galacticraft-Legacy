package net.elyetti.galacticraft.block;

import net.elyetti.galacticraft.blockentity.OxygenGeneratorBlockEntity;
import net.elyetti.galacticraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class OxygenGeneratorBlock extends Block implements EntityBlock {
    private static final VoxelShape MACHINE_SHAPE = Shapes.box(0.0D, 0.0D, 0.0D,
            1.0D, 15.0D / 16.0D, 1.0D);

    public OxygenGeneratorBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return MACHINE_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return MACHINE_SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OxygenGeneratorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.OXYGEN_GENERATOR.get()) return null;
        return (tickLevel, tickPos, tickState, blockEntity) ->
                OxygenGeneratorBlockEntity.serverTick(tickLevel, tickPos, tickState,
                        (OxygenGeneratorBlockEntity) blockEntity);
    }
}
