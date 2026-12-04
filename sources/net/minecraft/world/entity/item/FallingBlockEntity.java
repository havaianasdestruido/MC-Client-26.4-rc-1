package net.minecraft.world.entity.item;

import com.mojang.logging.LogUtils;
import java.util.function.Predicate;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAddTransientBlockPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/item/FallingBlockEntity.class */
public class FallingBlockEntity extends Entity {
    private static final int DEFAULT_TIME = 0;
    private static final float DEFAULT_FALL_DAMAGE_PER_DISTANCE = 0.0f;
    private static final int DEFAULT_MAX_FALL_DAMAGE = 40;
    private static final boolean DEFAULT_DROP_ITEM = true;
    private static final boolean DEFAULT_CANCEL_DROP = false;
    private BlockState blockState;
    public int time;
    public boolean dropItem;
    private boolean cancelDrop;
    private boolean hurtEntities;
    private int fallDamageMax;
    private float fallDamagePerDistance;
    public CompoundTag blockData;
    public boolean forceTickAfterTeleportToDuplicate;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final BlockState DEFAULT_BLOCK_STATE = Blocks.SAND.defaultBlockState();
    protected static final EntityDataAccessor<BlockPos> DATA_START_POS = SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.BLOCK_POS);

    public FallingBlockEntity(final EntityType<? extends FallingBlockEntity> type, final Level level) {
        super(type, level);
        this.blockState = DEFAULT_BLOCK_STATE;
        this.time = 0;
        this.dropItem = true;
        this.cancelDrop = false;
        this.fallDamageMax = 40;
        this.fallDamagePerDistance = 0.0f;
    }

    private FallingBlockEntity(final Level level, final double x, final double y, final double z, final BlockState blockState) {
        this(EntityTypes.FALLING_BLOCK, level);
        this.blockState = blockState;
        this.blocksBuilding = true;
        setPos(x, y, z);
        setDeltaMovement(Vec3.ZERO);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        setStartPos(blockPosition());
    }

    public static FallingBlockEntity fall(final Level level, final BlockPos pos, final BlockState state) {
        FallingBlockEntity entity = new FallingBlockEntity(level, pos.getX() + 0.5d, pos.getY(), pos.getZ() + 0.5d, state.trySetValue(BlockStateProperties.WATERLOGGED, false));
        level.setBlockAndUpdate(pos, state.getFluidState().createLegacyBlock());
        level.addFreshEntity(entity);
        return entity;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isAttackable() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (!isInvulnerableToBase(source)) {
            markHurt();
            return false;
        }
        return false;
    }

    public void setStartPos(final BlockPos pos) {
        this.entityData.set(DATA_START_POS, pos);
    }

    public BlockPos getStartPos() {
        return (BlockPos) this.entityData.get(DATA_START_POS);
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_START_POS, BlockPos.ZERO);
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
        BlockEntity blockEntity;
        if (this.blockState.isAir()) {
            discard();
            return;
        }
        Block block = this.blockState.getBlock();
        this.time++;
        applyGravity();
        move(MoverType.SELF, getDeltaMovement());
        applyEffectsFromBlocks();
        handlePortal();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (isAlive() || this.forceTickAfterTeleportToDuplicate) {
                BlockPos pos = blockPosition();
                boolean isConcrete = this.blockState.getBlock() instanceof ConcretePowderBlock;
                boolean isStuckInWater = isConcrete && level().getFluidState(pos).is((TagKey) FluidTags.WATER);
                double moveVec = getDeltaMovement().lengthSqr();
                if (isConcrete && moveVec > 1.0d) {
                    BlockHitResult clip = level().clip(new ClipContext(new Vec3(this.xo, this.yo, this.zo), position(), ClipContext.Block.COLLIDER, ClipContext.Fluid.SOURCE_ONLY, this));
                    if (clip.getType() != HitResult.Type.MISS && level().getFluidState(clip.getBlockPos()).is((TagKey) FluidTags.WATER)) {
                        pos = clip.getBlockPos();
                        isStuckInWater = true;
                    }
                }
                if (onGround() || isStuckInWater) {
                    BlockState currentState = level().getBlockState(pos);
                    setDeltaMovement(getDeltaMovement().multiply(0.7d, -0.5d, 0.7d));
                    if (!currentState.is((BlockState) Blocks.MOVING_PISTON)) {
                        if (!this.cancelDrop) {
                            boolean mayReplace = currentState.canBeReplaced(new DirectionalPlaceContext(level(), pos, Direction.DOWN, ItemStack.EMPTY, Direction.UP));
                            boolean wouldContinueFalling = FallingBlock.isFree(level().getBlockState(pos.below())) && !(isConcrete && isStuckInWater);
                            boolean wouldSurvive = this.blockState.canSurvive(level(), pos) && !wouldContinueFalling;
                            if (mayReplace && wouldSurvive) {
                                if (this.blockState.hasProperty(BlockStateProperties.WATERLOGGED) && level().getFluidState(pos).isSourceOfType(Fluids.WATER)) {
                                    this.blockState = this.blockState.setValue(BlockStateProperties.WATERLOGGED, true);
                                }
                                if (level().setBlockAndUpdate(pos, this.blockState)) {
                                    serverLevel.getChunkSource().chunkMap.sendToTrackingPlayers(this, new ClientboundBlockUpdatePacket(pos, level().getBlockState(pos)));
                                    serverLevel.getChunkSource().chunkMap.sendToTrackingPlayers(this, new ClientboundAddTransientBlockPacket(pos, level().getBlockState(pos)));
                                    discard();
                                    if (block instanceof Fallable) {
                                        Fallable fallable = (Fallable) block;
                                        fallable.onLand(level(), pos, this.blockState, currentState, this);
                                    }
                                    if (this.blockData != null && this.blockState.hasBlockEntity() && (blockEntity = level().getBlockEntity(pos)) != null) {
                                        try {
                                            ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(blockEntity.problemPath(), LOGGER);
                                            HolderGetter.Provider registryAccess = level().registryAccess();
                                            TagValueOutput output = TagValueOutput.createWithContext(reporter, registryAccess);
                                            blockEntity.saveWithoutMetadata(output);
                                            CompoundTag merged = output.buildResult();
                                            this.blockData.forEach(name, tag -> {
                                                merged.put(name, tag.copy());
                                            });
                                            blockEntity.loadWithComponents(TagValueInput.create(reporter, registryAccess, merged));
                                            reporter.close();
                                        } catch (Exception e) {
                                            LOGGER.error("Failed to load block entity from falling block", e);
                                        }
                                        blockEntity.setChanged();
                                    }
                                } else if (this.dropItem && ((Boolean) serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
                                    discard();
                                    callOnBrokenAfterFall(block, pos);
                                    spawnAtLocation(serverLevel, block);
                                }
                            } else {
                                discard();
                                if (this.dropItem && ((Boolean) serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
                                    callOnBrokenAfterFall(block, pos);
                                    spawnAtLocation(serverLevel, block);
                                }
                            }
                        } else {
                            discard();
                            callOnBrokenAfterFall(block, pos);
                        }
                    }
                } else if ((this.time > 100 && (pos.getY() <= level().getMinY() || pos.getY() > level().getMaxY())) || this.time > 600) {
                    if (this.dropItem && ((Boolean) serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
                        spawnAtLocation(serverLevel, block);
                    }
                    discard();
                }
            }
        }
        setDeltaMovement(getDeltaMovement().scale(getAirDrag()));
        setRequiresPrecisePosition(this.horizontalCollision || this.verticalCollision);
    }

    public void callOnBrokenAfterFall(final Block block, final BlockPos pos) {
        if (block instanceof Fallable) {
            Fallable fallable = (Fallable) block;
            fallable.onBrokenAfterFall(level(), pos, this);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        int fallDistanceInt;
        DamageSource fallingBlock;
        if (!this.hurtEntities || (fallDistanceInt = Mth.ceil(fallDistance - 1.0d)) < 0) {
            return false;
        }
        Predicate<Entity> entitySelector = EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(EntitySelector.LIVING_ENTITY_STILL_ALIVE);
        Block block = this.blockState.getBlock();
        if (block instanceof Fallable) {
            Fallable fallable = (Fallable) block;
            fallingBlock = fallable.getFallDamageSource(this);
        } else {
            fallingBlock = damageSources().fallingBlock(this);
        }
        DamageSource actualDamageSource = fallingBlock;
        float damage = Math.min(Mth.floor(fallDistanceInt * this.fallDamagePerDistance), this.fallDamageMax);
        level().getEntities(this, getBoundingBox(), entitySelector).forEach(entity -> {
            entity.hurt(actualDamageSource, damage);
        });
        boolean isAnvil = this.blockState.is((TagKey) BlockTags.ANVIL);
        if (isAnvil && damage > 0.0f && this.random.nextFloat() < 0.05f + (fallDistanceInt * 0.05f)) {
            BlockState newBlockState = AnvilBlock.damage(this.blockState);
            if (newBlockState == null) {
                this.cancelDrop = true;
                return false;
            }
            this.blockState = newBlockState;
            return false;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.store("BlockState", BlockState.CODEC, this.blockState);
        output.putInt("Time", this.time);
        output.putBoolean("DropItem", this.dropItem);
        output.putBoolean("HurtEntities", this.hurtEntities);
        output.putFloat("FallHurtAmount", this.fallDamagePerDistance);
        output.putInt("FallHurtMax", this.fallDamageMax);
        if (this.blockData != null) {
            output.store("TileEntityData", CompoundTag.CODEC, this.blockData);
        }
        output.putBoolean("CancelDrop", this.cancelDrop);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        this.blockState = (BlockState) input.read("BlockState", BlockState.CODEC).orElse(DEFAULT_BLOCK_STATE);
        this.time = input.getIntOr("Time", 0);
        boolean defaultHurtEntities = this.blockState.is((TagKey) BlockTags.ANVIL);
        this.hurtEntities = input.getBooleanOr("HurtEntities", defaultHurtEntities);
        this.fallDamagePerDistance = input.getFloatOr("FallHurtAmount", 0.0f);
        this.fallDamageMax = input.getIntOr("FallHurtMax", 40);
        this.dropItem = input.getBooleanOr("DropItem", true);
        this.blockData = (CompoundTag) input.read("TileEntityData", CompoundTag.CODEC).orElse(null);
        this.cancelDrop = input.getBooleanOr("CancelDrop", false);
    }

    public void setHurtsEntities(final float damagePerDistance, final int damageMax) {
        this.hurtEntities = true;
        this.fallDamagePerDistance = damagePerDistance;
        this.fallDamageMax = damageMax;
    }

    public void disableDrop() {
        this.cancelDrop = true;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean displayFireAnimation() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public void fillCrashReportCategory(final CrashReportCategory category) {
        super.fillCrashReportCategory(category);
        category.setDetail("Immitating BlockState", this.blockState.toString());
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    @Override // net.minecraft.world.entity.Entity
    protected Component getTypeName() {
        return Component.translatable("entity.minecraft.falling_block_type", this.blockState.getBlock().getName());
    }

    @Override // net.minecraft.world.entity.Entity
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        return new ClientboundAddEntityPacket(this, serverEntity, Block.getId(getBlockState()));
    }

    @Override // net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.blockState = Block.stateById(packet.getData());
        this.blocksBuilding = true;
        double x = packet.getX();
        double y = packet.getY();
        double z = packet.getZ();
        setPos(x, y, z);
        setStartPos(blockPosition());
    }

    @Override // net.minecraft.world.entity.Entity
    public Entity teleport(final TeleportTransition transition) {
        ResourceKey<Level> newDimension = transition.newLevel().dimension();
        ResourceKey<Level> oldDimension = level().dimension();
        boolean fromOrToEnd = (oldDimension == Level.END || newDimension == Level.END) && oldDimension != newDimension;
        Entity newEntity = super.teleport(transition);
        this.forceTickAfterTeleportToDuplicate = newEntity != null && fromOrToEnd;
        return newEntity;
    }

    @Override // net.minecraft.world.entity.Entity
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }
}
