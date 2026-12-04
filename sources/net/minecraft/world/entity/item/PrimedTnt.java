package net.minecraft.world.entity.item;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/item/PrimedTnt.class */
public class PrimedTnt extends Entity implements TraceableEntity {
    public static final short DEFAULT_FUSE_TIME = 80;
    public static final int NO_FUSE = -1;
    private static final float DEFAULT_EXPLOSION_POWER = 4.0f;
    private static final String TAG_BLOCK_STATE = "block_state";
    public static final String TAG_FUSE = "fuse";
    private static final String TAG_EXPLOSION_POWER = "explosion_power";
    private EntityReference<LivingEntity> owner;
    private boolean usedPortal;
    private float explosionPower;
    private static final EntityDataAccessor<Integer> DATA_FUSE_ID = SynchedEntityData.defineId(PrimedTnt.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE_ID = SynchedEntityData.defineId(PrimedTnt.class, EntityDataSerializers.BLOCK_STATE);
    private static final BlockState DEFAULT_BLOCK_STATE = Blocks.TNT.defaultBlockState();
    public static final ExplosionDamageCalculator USED_PORTAL_DAMAGE_CALCULATOR = new ExplosionDamageCalculator() { // from class: net.minecraft.world.entity.item.PrimedTnt.1
        @Override // net.minecraft.world.level.ExplosionDamageCalculator
        public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float power) {
            if (state.is((BlockState) Blocks.NETHER_PORTAL)) {
                return false;
            }
            return super.shouldBlockExplode(explosion, level, pos, state, power);
        }

        @Override // net.minecraft.world.level.ExplosionDamageCalculator
        public Optional<Float> getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState block, final FluidState fluid) {
            if (block.is((BlockState) Blocks.NETHER_PORTAL)) {
                return Optional.empty();
            }
            return super.getBlockExplosionResistance(explosion, level, pos, block, fluid);
        }
    };

    public PrimedTnt(final EntityType<? extends PrimedTnt> type, final Level level) {
        super(type, level);
        this.explosionPower = 4.0f;
        this.blocksBuilding = true;
    }

    public PrimedTnt(final Level level, final double x, final double y, final double z, final LivingEntity owner) {
        this(EntityTypes.TNT, level);
        setPos(x, y, z);
        double rot = level.getRandom().nextDouble() * 6.2831854820251465d;
        setDeltaMovement((-Math.sin(rot)) * 0.02d, 0.20000000298023224d, (-Math.cos(rot)) * 0.02d);
        setFuse(80);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.owner = EntityReference.of(owner);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_FUSE_ID, 80);
        entityData.define(DATA_BLOCK_STATE_ID, DEFAULT_BLOCK_STATE);
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.04d;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        handlePortal();
        applyGravity();
        move(MoverType.SELF, getDeltaMovement());
        applyEffectsFromBlocks();
        setDeltaMovement(getDeltaMovement().scale(getAirDrag()));
        if (onGround()) {
            setDeltaMovement(getDeltaMovement().multiply(0.7d, -0.5d, 0.7d));
        }
        int fuse = getFuse() - 1;
        setFuse(fuse);
        if (fuse <= 0) {
            discard();
            if (!level().isClientSide()) {
                explode();
            }
        } else {
            updateFluidInteraction();
            if (level().isClientSide()) {
                level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.5d, getZ(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        setRequiresPrecisePosition(this.horizontalCollision || this.verticalCollision);
    }

    private void explode() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (((Boolean) level2.getGameRules().get(GameRules.TNT_EXPLODES)).booleanValue()) {
                level().explode(this, Explosion.getDefaultDamageSource(level(), this), this.usedPortal ? USED_PORTAL_DAMAGE_CALCULATOR : null, getX(), getY(0.0625d), getZ(), this.explosionPower, false, Level.ExplosionInteraction.TNT);
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putShort(TAG_FUSE, (short) getFuse());
        output.store("block_state", BlockState.CODEC, getBlockState());
        if (this.explosionPower != 4.0f) {
            output.putFloat(TAG_EXPLOSION_POWER, this.explosionPower);
        }
        EntityReference.store(this.owner, output, "owner");
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        setFuse(input.getShortOr(TAG_FUSE, (short) 80));
        setBlockState((BlockState) input.read("block_state", BlockState.CODEC).orElse(DEFAULT_BLOCK_STATE));
        this.explosionPower = Math.clamp(input.getFloatOr(TAG_EXPLOSION_POWER, 4.0f), 0.0f, 128.0f);
        this.owner = EntityReference.read(input, "owner");
    }

    @Override // net.minecraft.world.entity.TraceableEntity
    public LivingEntity getOwner() {
        return EntityReference.getLivingEntity(this.owner, level());
    }

    @Override // net.minecraft.world.entity.Entity
    public void restoreFrom(final Entity oldEntity) {
        super.restoreFrom(oldEntity);
        if (oldEntity instanceof PrimedTnt) {
            PrimedTnt primedTnt = (PrimedTnt) oldEntity;
            this.owner = primedTnt.owner;
        }
    }

    public void setFuse(final int time) {
        this.entityData.set(DATA_FUSE_ID, Integer.valueOf(time));
    }

    public int getFuse() {
        return ((Integer) this.entityData.get(DATA_FUSE_ID)).intValue();
    }

    public static int getRandomShortFuse(final int fuse, final RandomSource random) {
        return random.nextInt(Math.max(1, fuse / 4)) + (fuse / 8);
    }

    public void setBlockState(final BlockState blockState) {
        this.entityData.set(DATA_BLOCK_STATE_ID, blockState);
    }

    public BlockState getBlockState() {
        return (BlockState) this.entityData.get(DATA_BLOCK_STATE_ID);
    }

    private void setUsedPortal(final boolean usedPortal) {
        this.usedPortal = usedPortal;
    }

    @Override // net.minecraft.world.entity.Entity
    public Entity teleport(final TeleportTransition transition) {
        Entity newEntity = super.teleport(transition);
        if (newEntity instanceof PrimedTnt) {
            PrimedTnt tnt = (PrimedTnt) newEntity;
            tnt.setUsedPortal(true);
        }
        return newEntity;
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }
}
