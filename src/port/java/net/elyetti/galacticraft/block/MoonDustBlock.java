package net.elyetti.galacticraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Loose lunar regolith; falls like sand and forms the upper layer of lunar terrain. */
public final class MoonDustBlock extends FallingBlock {
    public static final MapCodec<MoonDustBlock> CODEC = simpleCodec(MoonDustBlock::new);

    public MoonDustBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends FallingBlock> codec() {
        return CODEC;
    }
}
