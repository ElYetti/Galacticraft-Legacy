package net.elyetti.galacticraft.block;

import net.elyetti.galacticraft.blockentity.SolarPanelBlockEntity;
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

public final class SolarPanelBlock extends Block implements EntityBlock {
    private static final VoxelShape PANEL_SHAPE = Shapes.or(
            Shapes.box(6.0D / 16.0D, 0.0D, 6.0D / 16.0D,
                    10.0D / 16.0D, 8.0D / 16.0D, 10.0D / 16.0D),
            Shapes.box(2.0D / 16.0D, 8.0D / 16.0D, 2.0D / 16.0D,
                    14.0D / 16.0D, 10.5D / 16.0D, 14.0D / 16.0D),
            Shapes.box(1.0D / 16.0D, 8.0D / 16.0D, 1.0D / 16.0D,
                    15.0D / 16.0D, 10.0D / 16.0D, 2.0D / 16.0D),
            Shapes.box(1.0D / 16.0D, 8.0D / 16.0D, 14.0D / 16.0D,
                    15.0D / 16.0D, 10.0D / 16.0D, 15.0D / 16.0D));

    public SolarPanelBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return PANEL_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return PANEL_SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SolarPanelBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.SOLAR_PANEL.get()) return null;
        return (tickLevel, tickPos, tickState, blockEntity) ->
                SolarPanelBlockEntity.serverTick(tickLevel, tickPos,
                        (SolarPanelBlockEntity) blockEntity);
    }
}
