package net.elyetti.galacticraft.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * First standalone vehicle implementation for the Tier 1 rocket.
 * Fuel and descent state are synchronized and persisted with the entity.
 */
public final class Tier1RocketEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_REMAINING_FUEL =
            SynchedEntityData.defineId(Tier1RocketEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DESCENDING =
            SynchedEntityData.defineId(Tier1RocketEntity.class, EntityDataSerializers.BOOLEAN);

    private static final double ASCENT_SPEED = 0.12D;
    private static final double STEERING_SPEED = 0.075D;
    private static final double DESCENT_SPEED = -0.08D;
    private static final double PROTOTYPE_CEILING = 320.0D;
    private static final int FUEL_TICKS_PER_UNIT = 20;

    private int fuelTickCounter;

    public Tier1RocketEntity(EntityType<? extends Tier1RocketEntity> entityType, Level level) {
        super(entityType, level);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_REMAINING_FUEL, 0);
        builder.define(DATA_DESCENDING, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(DATA_REMAINING_FUEL, Math.max(0, tag.getInt("RemainingFuel")));
        entityData.set(DATA_DESCENDING, tag.getBoolean("Descending"));
        fuelTickCounter = Math.max(0, tag.getInt("FuelTickCounter")) % FUEL_TICKS_PER_UNIT;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("RemainingFuel", getRemainingFuel());
        tag.putBoolean("Descending", isRocketDescending());
        tag.putInt("FuelTickCounter", fuelTickCounter);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public void setFlightFuel(int amount) {
        entityData.set(DATA_REMAINING_FUEL, Math.max(0, amount));
        fuelTickCounter = 0;
        entityData.set(DATA_DESCENDING, false);
    }

    public int getRemainingFuel() {
        return entityData.get(DATA_REMAINING_FUEL);
    }

    public boolean isRocketDescending() {
        return entityData.get(DATA_DESCENDING);
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);

        if (level().isClientSide) {
            if (getDeltaMovement().y > 0.01D) {
                double nozzleX = getX();
                double nozzleY = getY() - 0.65D;
                double nozzleZ = getZ();
                level().addParticle(ParticleTypes.FLAME,
                        nozzleX + (random.nextDouble() - 0.5D) * 0.18D,
                        nozzleY,
                        nozzleZ + (random.nextDouble() - 0.5D) * 0.18D,
                        (random.nextDouble() - 0.5D) * 0.025D, -0.08D,
                        (random.nextDouble() - 0.5D) * 0.025D);
                if (tickCount % 3 == 0) {
                    level().addParticle(ParticleTypes.SMOKE, nozzleX, nozzleY - 0.12D, nozzleZ,
                            0.0D, -0.035D, 0.0D);
                }
            }
            return;
        }

        Player pilot = getPassengers().isEmpty() ? null
                : getPassengers().get(0) instanceof Player player ? player : null;
        double horizontalX = 0.0D;
        double horizontalZ = 0.0D;

        if (pilot != null && !isRocketDescending()) {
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

        if (!isRocketDescending() && getRemainingFuel() > 0 && tickCount % 20 == 0) {
            level().playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                    SoundSource.PLAYERS, 0.45F, 0.75F + random.nextFloat() * 0.15F);
        }

        if (!isRocketDescending()) {
            if (getRemainingFuel() <= 0) {
                entityData.set(DATA_DESCENDING, true);
            } else {
                fuelTickCounter++;
                if (fuelTickCounter >= FUEL_TICKS_PER_UNIT) {
                    fuelTickCounter = 0;
                    entityData.set(DATA_REMAINING_FUEL, getRemainingFuel() - 1);
                }
            }
        }

        if (isRocketDescending()) {
            setDeltaMovement(horizontalX, hasLandingSurface() ? 0.0D : DESCENT_SPEED, horizontalZ);
            if (hasLandingSurface()) {
                setDeltaMovement(Vec3.ZERO);
                if (getPassengers().isEmpty()) {
                    discard();
                    return;
                }
            }
        } else if (getY() < PROTOTYPE_CEILING) {
            setDeltaMovement(horizontalX, ASCENT_SPEED, horizontalZ);
        } else {
            setDeltaMovement(horizontalX, 0.0D, horizontalZ);
        }

        move(MoverType.SELF, getDeltaMovement());
    }

    private boolean hasLandingSurface() {
        return level().getBlockState(blockPosition().below()).blocksMotion();
    }

    @Override
    public double getPassengersRidingOffset() {
        return 1.65D;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty() && passenger instanceof Player;
    }

    @Override
    public boolean isPickable() {
        return true;
    }
}
