package net.elyetti.galacticraft.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.elyetti.galacticraft.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

/** First standalone vehicle implementation for the Tier 1 rocket. */
public final class Tier1RocketEntity extends Entity {
    private static final double ASCENT_SPEED = 0.12D;
    private static final double STEERING_SPEED = 0.075D;
    private static final double DESCENT_SPEED = -0.08D;
    private static final double PROTOTYPE_CEILING = 320.0D;
    private static final double OVERWORLD_TRANSFER_ALTITUDE = 280.0D;
    private static final double MOON_TRANSFER_ALTITUDE = 220.0D;
    private static final int FUEL_TICKS_PER_UNIT = 20;
    private static final ResourceKey<Level> MOON_DIMENSION = ResourceKey.create(
            Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("galacticraft", "moon"));

    private static final EntityDataAccessor<Integer> DATA_REMAINING_FUEL =
            SynchedEntityData.defineId(Tier1RocketEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DESCENDING =
            SynchedEntityData.defineId(Tier1RocketEntity.class, EntityDataSerializers.BOOLEAN);

    private int fuelTickCounter;
    private boolean flightTransitioned;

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
        flightTransitioned = tag.getBoolean("FlightTransitioned");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("RemainingFuel", getRemainingFuel());
        tag.putBoolean("Descending", isRocketDescending());
        tag.putInt("FuelTickCounter", fuelTickCounter);
        tag.putBoolean("FlightTransitioned", flightTransitioned);
    }

    public void setFlightFuel(int amount) {
        entityData.set(DATA_REMAINING_FUEL, Math.max(0, amount));
        fuelTickCounter = 0;
        flightTransitioned = false;
        entityData.set(DATA_DESCENDING, false);
    }

    public int getRemainingFuel() { return entityData.get(DATA_REMAINING_FUEL); }
    public boolean isRocketDescending() { return entityData.get(DATA_DESCENDING); }

    private void setRemainingFuel(int amount) {
        entityData.set(DATA_REMAINING_FUEL, Math.max(0, amount));
    }

    private void setDescending(boolean value) {
        entityData.set(DATA_DESCENDING, value);
    }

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

        if (!isRocketDescending() && getRemainingFuel() > 0 && tickCount % 20 == 0)
            level().playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                    SoundSource.PLAYERS, 0.45F, 0.8F);

        if (!isRocketDescending()) {
            if (getRemainingFuel() <= 0) setDescending(true);
            else if (++fuelTickCounter >= FUEL_TICKS_PER_UNIT) {
                fuelTickCounter = 0;
                setRemainingFuel(getRemainingFuel() - 1);
            }
        }

        if (!isRocketDescending() && tryDimensionTransfer()) return;

        if (isRocketDescending()) {
            setDeltaMovement(horizontalX, hasLandingSurface() ? 0.0D : DESCENT_SPEED, horizontalZ);
            if (hasLandingSurface()) {
                setDeltaMovement(Vec3.ZERO);
                ItemStack rocketItem = new ItemStack(ModItems.TIER1_ROCKET.get());
                if (pilot != null) {
                    pilot.stopRiding();
                    if (!pilot.getInventory().add(rocketItem)) {
                        pilot.drop(rocketItem, false);
                    }
                } else {
                    // A dismounted or absent pilot must not make the vehicle unrecoverable.
                    level().addFreshEntity(new ItemEntity(level(), getX(), getY(), getZ(), rocketItem));
                }
                discard();
                return;
            }
        } else if (getY() < PROTOTYPE_CEILING) setDeltaMovement(horizontalX, ASCENT_SPEED, horizontalZ);
        else setDeltaMovement(horizontalX, 0.0D, horizontalZ);

        move(MoverType.SELF, getDeltaMovement());
    }

    /**
     * Transfers the complete vehicle/passenger tree at the edge of the atmosphere.
     * The destination is selected from the current dimension, so a launch from
     * the Moon returns to the Overworld and a launch from the Overworld reaches the Moon.
     */
    private boolean tryDimensionTransfer() {
        if (flightTransitioned || !(level() instanceof ServerLevel source)) return false;

        ResourceKey<Level> destinationKey;
        if (source.dimension().equals(Level.OVERWORLD) && getY() >= OVERWORLD_TRANSFER_ALTITUDE) {
            destinationKey = MOON_DIMENSION;
        } else if (source.dimension().equals(MOON_DIMENSION) && getY() >= MOON_TRANSFER_ALTITUDE) {
            destinationKey = Level.OVERWORLD;
        } else {
            return false;
        }

        ServerLevel destination = source.getServer().getLevel(destinationKey);
        if (destination == null) {
            // Never leave a fueled rocket hovering forever when the target dimension is unavailable.
            setDescending(true);
            return false;
        }

        int x = BlockPos.containing(getX(), getY(), getZ()).getX();
        int z = BlockPos.containing(getX(), getY(), getZ()).getZ();
        double landingAltitude = destination.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + 80.0D;
        TeleportTransition transition = new TeleportTransition(
                destination,
                new Vec3(getX(), landingAltitude, getZ()),
                Vec3.ZERO,
                getYRot(),
                getXRot(),
                TeleportTransition.DO_NOTHING
        );

        setDescending(true);
        Entity transferred = teleport(transition);
        if (transferred instanceof Tier1RocketEntity rocket) {
            rocket.flightTransitioned = true;
            rocket.setDescending(true);
            rocket.setDeltaMovement(0.0D, DESCENT_SPEED, 0.0D);
        }
        return transferred != null;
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
