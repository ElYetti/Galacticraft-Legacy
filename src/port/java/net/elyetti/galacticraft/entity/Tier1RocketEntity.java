package net.elyetti.galacticraft.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** First standalone vehicle implementation for the Tier 1 rocket. */
public final class Tier1RocketEntity extends Entity {
    private static final double ASCENT_SPEED = 0.12D;
    private static final double STEERING_SPEED = 0.075D;
    private static final double DESCENT_SPEED = -0.08D;
    private static final double PROTOTYPE_CEILING = 320.0D;
    private static final int FUEL_TICKS_PER_UNIT = 20;

    private int remainingFuel;
    private boolean descending;
    private int fuelTickCounter;

    public Tier1RocketEntity(EntityType<? extends Tier1RocketEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        remainingFuel = Math.max(0, tag.getInt("RemainingFuel"));
        descending = tag.getBoolean("Descending");
        fuelTickCounter = Math.max(0, tag.getInt("FuelTickCounter")) % FUEL_TICKS_PER_UNIT;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("RemainingFuel", remainingFuel);
        tag.putBoolean("Descending", descending);
        tag.putInt("FuelTickCounter", fuelTickCounter);
    }

    public void setFlightFuel(int amount) {
        remainingFuel = Math.max(0, amount);
        fuelTickCounter = 0;
        descending = false;
    }

    public int getRemainingFuel() { return remainingFuel; }
    public boolean isRocketDescending() { return descending; }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);
        if (level().isClientSide) {
            if (getDeltaMovement().y > 0.01D) {
                level().addParticle(ParticleTypes.FLAME, getX(), getY() - 0.65D, getZ(),
                        (random.nextDouble() - 0.5D) * 0.025D, -0.08D,
                        (random.nextDouble() - 0.5D) * 0.025D);
                if (tickCount % 3 == 0)
                    level().addParticle(ParticleTypes.SMOKE, getX(), getY() - 0.77D, getZ(), 0, -0.035D, 0);
            }
            return;
        }

        Player pilot = getPassengers().isEmpty() ? null
                : getPassengers().get(0) instanceof Player player ? player : null;
        double horizontalX = 0.0D, horizontalZ = 0.0D;
        if (pilot != null && !descending) {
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

        if (!descending && remainingFuel > 0 && tickCount % 20 == 0)
            level().playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                    SoundSource.PLAYERS, 0.45F, 0.8F);

        if (!descending) {
            if (remainingFuel <= 0) descending = true;
            else if (++fuelTickCounter >= FUEL_TICKS_PER_UNIT) {
                fuelTickCounter = 0;
                remainingFuel--;
            }
        }

        if (descending) {
            setDeltaMovement(horizontalX, hasLandingSurface() ? 0.0D : DESCENT_SPEED, horizontalZ);
            if (hasLandingSurface()) {
                setDeltaMovement(Vec3.ZERO);
                if (getPassengers().isEmpty()) { discard(); return; }
            }
        } else if (getY() < PROTOTYPE_CEILING) setDeltaMovement(horizontalX, ASCENT_SPEED, horizontalZ);
        else setDeltaMovement(horizontalX, 0.0D, horizontalZ);

        move(MoverType.SELF, getDeltaMovement());
    }

    private boolean hasLandingSurface() {
        return level().getBlockState(blockPosition().below()).blocksMotion();
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        // Keep the pilot centered above the rocket body while it flies.
        return position().add(0.0D, 1.65D, 0.0D);
    }
}
