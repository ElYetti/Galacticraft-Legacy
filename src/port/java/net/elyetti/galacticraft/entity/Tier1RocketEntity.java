package net.elyetti.galacticraft.entity;

import net.elyetti.galacticraft.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Dedicated tier-one rocket entity. The item renderer remains a temporary visual.
 * While occupied, the rider's view direction provides prototype steering.
 */
public final class Tier1RocketEntity extends ItemEntity {
    private static final double ASCENT_SPEED = 0.12D;
    private static final double STEERING_SPEED = 0.075D;
    private static final double PROTOTYPE_CEILING = 320.0D;

    public Tier1RocketEntity(EntityType<? extends ItemEntity> entityType, Level level) {
        super(entityType, level);
        setItem(ModItems.TIER1_ROCKET.get().getDefaultInstance());
        setNoGravity(true);
        setPickUpDelay(32767);
    }

    @Override
    public void tick() {
        setNoGravity(true);
        if (!level().isClientSide) {
            Player pilot = getPassengers().isEmpty() ? null
                    : getPassengers().get(0) instanceof Player player ? player : null;

            double horizontalX = 0.0D;
            double horizontalZ = 0.0D;
            if (pilot != null) {
                Vec3 look = pilot.getLookAngle();
                Vec3 horizontal = new Vec3(look.x, 0.0D, look.z);
                if (horizontal.lengthSqr() > 1.0E-5D) {
                    horizontal = horizontal.normalize().scale(STEERING_SPEED);
                    horizontalX = horizontal.x;
                    horizontalZ = horizontal.z;
                }
                setYRot(pilot.getYRot());
                setYHeadRot(pilot.getYRot());
            }

            if (getY() < PROTOTYPE_CEILING) {
                setDeltaMovement(horizontalX, ASCENT_SPEED, horizontalZ);
            } else {
                setDeltaMovement(horizontalX, 0.0D, horizontalZ);
            }
        }
        super.tick();
        setNoGravity(true);
    }

    @Override
    public double getPassengersRidingOffset() {
        return 1.65D;
    }
}
