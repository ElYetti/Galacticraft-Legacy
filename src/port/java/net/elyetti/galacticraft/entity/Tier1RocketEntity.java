package net.elyetti.galacticraft.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;

/**
 * First rideable tier-one rocket implementation.
 *
 * It deliberately reuses vanilla item rendering for this milestone, but is now
 * a dedicated entity that can carry a player instead of a loose dropped item.
 */
public final class Tier1RocketEntity extends ItemEntity {
    private static final double ASCENT_SPEED = 0.12D;
    private static final double PROTOTYPE_CEILING = 320.0D;

    public Tier1RocketEntity(EntityType<? extends ItemEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
        setPickUpDelay(32767);
    }

    @Override
    public void tick() {
        setNoGravity(true);
        if (!level().isClientSide) {
            if (getY() < PROTOTYPE_CEILING) {
                setDeltaMovement(0.0D, ASCENT_SPEED, 0.0D);
            } else {
                setDeltaMovement(0.0D, 0.0D, 0.0D);
            }
        }
        super.tick();
        setNoGravity(true);
    }

    @Override
    protected double getPassengersRidingOffset() {
        return 1.65D;
    }
}
