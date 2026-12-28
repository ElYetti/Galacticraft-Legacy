package net.elyetti.galacticraft.item;

import net.elyetti.galacticraft.blockentity.OxygenGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.entity.player.Player;

public final class OxygenTankItem extends Item {
    public static final int OXYGEN_CAPACITY = 1_000;
    private static final String OXYGEN_KEY = "Oxygen";

    public OxygenTankItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static int getStoredOxygen(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return Math.max(0, Math.min(OXYGEN_CAPACITY, tag.getInt(OXYGEN_KEY)));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockEntity blockEntity = level.getBlockEntity(context.getClickedPos());
        if (!(blockEntity instanceof OxygenGeneratorBlockEntity generator)) {
            return InteractionResult.PASS;
        }

        ItemStack tank = context.getItemInHand();
        int current = getStoredOxygen(tank);
        int room = OXYGEN_CAPACITY - current;
        if (room <= 0) {
            notifyPlayer(context.getPlayer(), "message.galacticraft.tank_full");
            return InteractionResult.CONSUME;
        }

        int transferred = generator.removeOxygen(room);
        if (transferred <= 0) {
            notifyPlayer(context.getPlayer(), "message.galacticraft.generator_empty");
            return InteractionResult.CONSUME;
        }

        CustomData.update(DataComponents.CUSTOM_DATA, tank,
                tag -> tag.putInt(OXYGEN_KEY, current + transferred));
        notifyPlayer(context.getPlayer(), "message.galacticraft.tank_filled",
                current + transferred, OXYGEN_CAPACITY);
        return InteractionResult.CONSUME;
    }

    private static void notifyPlayer(Player player, String key, Object... args) {
        if (player != null) {
            player.displayClientMessage(Component.translatable(key, args), true);
        }
    }
}
