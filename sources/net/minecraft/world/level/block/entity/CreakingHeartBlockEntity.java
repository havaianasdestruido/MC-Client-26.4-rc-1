package net.minecraft.world.level.block.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SpawnUtil;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/CreakingHeartBlockEntity.class */
public class CreakingHeartBlockEntity extends BlockEntity {
    private static final int PLAYER_DETECTION_RANGE = 32;
    public static final int CREAKING_ROAMING_RADIUS = 32;
    private static final int DISTANCE_CREAKING_TOO_FAR = 34;
    private static final int SPAWN_RANGE_XZ = 16;
    private static final int SPAWN_RANGE_Y = 8;
    private static final int ATTEMPTS_PER_SPAWN = 5;
    private static final int UPDATE_TICKS = 20;
    private static final int UPDATE_TICKS_VARIANCE = 5;
    private static final int HURT_CALL_TOTAL_TICKS = 100;
    private static final int NUMBER_OF_HURT_CALLS = 10;
    private static final int HURT_CALL_INTERVAL = 10;
    private static final int HURT_CALL_PARTICLE_TICKS = 50;
    private static final int MAX_DEPTH = 2;
    private static final int MAX_COUNT = 64;
    private static final int TICKS_GRACE_PERIOD = 30;
    private static final Optional<Creaking> NO_CREAKING = Optional.empty();
    private Either<Creaking, UUID> creakingInfo;
    private long ticksExisted;
    private int ticker;
    private int emitter;
    private Vec3 emitterTarget;
    private int outputSignal;

    public CreakingHeartBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.CREAKING_HEART, worldPosition, blockState);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final CreakingHeartBlockEntity entity) {
        Creaking creaking;
        entity.ticksExisted++;
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        int computedOutputSignal = entity.computeAnalogOutputSignal();
        if (entity.outputSignal != computedOutputSignal) {
            entity.outputSignal = computedOutputSignal;
            level.updateNeighbourForOutputSignal(pos, Blocks.CREAKING_HEART);
        }
        if (entity.emitter > 0) {
            if (entity.emitter > 50) {
                entity.emitParticles(serverLevel, 1, true);
                entity.emitParticles(serverLevel, 1, false);
            }
            if (entity.emitter % 10 == 0 && entity.emitterTarget != null) {
                entity.getCreakingProtector().ifPresent(creaking2 -> {
                    entity.emitterTarget = creaking2.getBoundingBox().getCenter();
                });
                Vec3 heartPosition = Vec3.atCenterOf(pos);
                float progress = 0.2f + ((0.8f * (100 - entity.emitter)) / 100.0f);
                Vec3 soundLocation = heartPosition.subtract(entity.emitterTarget).scale(progress).add(entity.emitterTarget);
                BlockPos soundPos = BlockPos.containing(soundLocation);
                float volume = ((entity.emitter / 2.0f) / 100.0f) + 0.5f;
                serverLevel.playSound((Entity) null, soundPos, SoundEvents.CREAKING_HEART_HURT, SoundSource.BLOCKS, volume, 1.0f);
            }
            entity.emitter--;
        }
        int i = entity.ticker;
        entity.ticker = i - 1;
        if (i >= 0) {
            return;
        }
        entity.ticker = entity.level == null ? 20 : entity.level.getRandom().nextInt(5) + 20;
        BlockState updatedState = updateCreakingState(level, state, pos, entity);
        if (updatedState != state) {
            level.setBlockAndUpdate(pos, updatedState);
            if (updatedState.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.UPROOTED) {
                return;
            }
        }
        if (entity.creakingInfo != null) {
            Optional<Creaking> optionalCreaking = entity.getCreakingProtector();
            if (optionalCreaking.isPresent()) {
                Creaking creaking3 = optionalCreaking.get();
                if ((!((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.CREAKING_ACTIVE, pos)).booleanValue() && !creaking3.isPersistenceRequired()) || entity.distanceToCreaking() > 34.0d || creaking3.playerIsStuckInYou()) {
                    entity.removeProtector(null);
                }
            }
        } else if (updatedState.getValue(CreakingHeartBlock.STATE) != CreakingHeartState.AWAKE || !serverLevel.isSpawningMonsters() || serverLevel.getLevelData().getDifficulty() == Difficulty.PEACEFUL) {
        } else {
            Player player = level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 32.0d, false);
            if (player != null && (creaking = spawnProtector(serverLevel, entity)) != null) {
                entity.setCreakingInfo(creaking);
                creaking.makeSound(SoundEvents.CREAKING_SPAWN);
                level.playSound((Entity) null, entity.getBlockPos(), SoundEvents.CREAKING_HEART_SPAWN, SoundSource.BLOCKS);
            }
        }
    }

    private static BlockState updateCreakingState(final Level level, final BlockState state, final BlockPos pos, final CreakingHeartBlockEntity entity) {
        if (!CreakingHeartBlock.hasRequiredLogs(state, level, pos) && entity.creakingInfo == null) {
            return state.setValue(CreakingHeartBlock.STATE, CreakingHeartState.UPROOTED);
        }
        CreakingHeartState heartState = ((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.CREAKING_ACTIVE, pos)).booleanValue() ? CreakingHeartState.AWAKE : CreakingHeartState.DORMANT;
        return state.setValue(CreakingHeartBlock.STATE, heartState);
    }

    private double distanceToCreaking() {
        return ((Double) getCreakingProtector().map(creaking -> {
            return Double.valueOf(Math.sqrt(creaking.distanceToSqr(Vec3.atBottomCenterOf(getBlockPos()))));
        }).orElse(Double.valueOf((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))).doubleValue();
    }

    private void clearCreakingInfo() {
        this.creakingInfo = null;
        setChanged();
    }

    public void setCreakingInfo(final Creaking creaking) {
        this.creakingInfo = Either.left(creaking);
        setChanged();
    }

    public void setCreakingInfo(final UUID uuid) {
        this.creakingInfo = Either.right(uuid);
        this.ticksExisted = 0L;
        setChanged();
    }

    private Optional<Creaking> getCreakingProtector() {
        if (this.creakingInfo == null) {
            return NO_CREAKING;
        }
        if (this.creakingInfo.left().isPresent()) {
            Creaking creaking = (Creaking) this.creakingInfo.left().get();
            if (!creaking.isRemoved()) {
                return Optional.of(creaking);
            }
            setCreakingInfo(creaking.getUUID());
        }
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (this.creakingInfo.right().isPresent()) {
                UUID uuid = (UUID) this.creakingInfo.right().get();
                Entity entity = serverLevel.getEntity(uuid);
                if (entity instanceof Creaking) {
                    Creaking resolvedCreaking = (Creaking) entity;
                    setCreakingInfo(resolvedCreaking);
                    return Optional.of(resolvedCreaking);
                }
                if (this.ticksExisted >= 30) {
                    clearCreakingInfo();
                }
                return NO_CREAKING;
            }
        }
        return NO_CREAKING;
    }

    private static Creaking spawnProtector(final ServerLevel level, final CreakingHeartBlockEntity entity) {
        BlockPos pos = entity.getBlockPos();
        Optional<Creaking> spawnedMob = SpawnUtil.trySpawnMob(EntityTypes.CREAKING, EntitySpawnReason.SPAWNER, level, pos, 5, 16, 8, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER_NO_LEAVES, true);
        if (spawnedMob.isEmpty()) {
            return null;
        }
        Creaking spawnedCreaking = spawnedMob.get();
        level.gameEvent(spawnedCreaking, GameEvent.ENTITY_PLACE, spawnedCreaking.position());
        level.broadcastEntityEvent(spawnedCreaking, (byte) 60);
        spawnedCreaking.setTransient(pos);
        return spawnedCreaking;
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    public void creakingHurt() {
        Optional<Creaking> creaking = getCreakingProtector();
        if (creaking.isEmpty()) {
            return;
        }
        Level level = this.level;
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        if (this.emitter > 0) {
            return;
        }
        emitParticles(serverLevel, 20, false);
        if (getBlockState().getValue(CreakingHeartBlock.STATE) == CreakingHeartState.AWAKE) {
            int numberOfClumps = this.level.getRandom().nextIntBetweenInclusive(2, 3);
            for (int i = 0; i < numberOfClumps; i++) {
                spreadResin(serverLevel).ifPresent(blockPos -> {
                    this.level.playSound((Entity) null, blockPos, (Holder) SoundEvents.RESIN.placeSound().orElseThrow(), SoundSource.BLOCKS);
                    this.level.gameEvent(GameEvent.BLOCK_PLACE, blockPos, GameEvent.Context.of(getBlockState()));
                });
            }
        }
        this.emitter = 100;
        this.emitterTarget = creaking.get().getBoundingBox().getCenter();
    }

    private Optional<BlockPos> spreadResin(final ServerLevel level) {
        RandomSource random = level.getRandom();
        MutableObject mutableObject = new MutableObject((Object) null);
        BlockPos.breadthFirstTraversal(this.worldPosition, 2, 64, pos, acceptor -> {
            for (Direction dir : Util.shuffledCopy(Direction.values(), random)) {
                BlockPos neighbourPos = pos.relative(dir);
                if (level.getBlockState(neighbourPos).is((TagKey) BlockTags.PALE_OAK_LOGS)) {
                    acceptor.accept(neighbourPos);
                }
            }
        }, pos2 -> {
            if (!level.getBlockState(pos2).is((TagKey) BlockTags.PALE_OAK_LOGS)) {
                return BlockPos.TraversalNodeStatus.ACCEPT;
            }
            for (Direction dir : Util.shuffledCopy(Direction.values(), random)) {
                BlockPos neightbourPos = pos2.relative(dir);
                BlockState neighbourState = level.getBlockState(neightbourPos);
                Direction opposite = dir.getOpposite();
                if (neighbourState.isAir()) {
                    neighbourState = Blocks.RESIN_CLUMP.defaultBlockState();
                } else if (neighbourState.is((BlockState) Blocks.WATER) && neighbourState.getFluidState().isSource()) {
                    neighbourState = Blocks.RESIN_CLUMP.defaultBlockState().setValue(MultifaceBlock.WATERLOGGED, true);
                }
                if (neighbourState.is((BlockState) Blocks.RESIN_CLUMP) && !MultifaceBlock.hasFace(neighbourState, opposite)) {
                    level.setBlockAndUpdate(neightbourPos, neighbourState.setValue(MultifaceBlock.getFaceProperty(opposite), true));
                    mutableObject.setValue(neightbourPos);
                    return BlockPos.TraversalNodeStatus.STOP;
                }
            }
            return BlockPos.TraversalNodeStatus.ACCEPT;
        });
        return Optional.ofNullable((BlockPos) mutableObject.get());
    }

    private void emitParticles(final ServerLevel serverLevel, final int count, final boolean towardsCreaking) {
        Optional<Creaking> creaking = getCreakingProtector();
        if (creaking.isEmpty()) {
            return;
        }
        int color = towardsCreaking ? Creaking.CREAKING_ORANGE : Creaking.CREAKING_GRAY;
        RandomSource random = serverLevel.getRandom();
        double d = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        while (true) {
            double i = d;
            if (i < count) {
                AABB box = creaking.get().getBoundingBox();
                Vec3 source = box.getMinPosition().add(random.nextDouble() * box.getXsize(), random.nextDouble() * box.getYsize(), random.nextDouble() * box.getZsize());
                Vec3 destination = Vec3.atLowerCornerOf(getBlockPos()).add(random.nextDouble(), random.nextDouble(), random.nextDouble());
                if (towardsCreaking) {
                    source = destination;
                    destination = source;
                }
                TrailParticleOption particleOption = new TrailParticleOption(destination, color, random.nextInt(40) + 10);
                serverLevel.sendParticles((ServerLevel) particleOption, true, true, source.x, source.y, source.z, 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                d = i + 1.0d;
            } else {
                return;
            }
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        removeProtector(null);
    }

    public void removeProtector(final DamageSource damageSource) {
        Optional<Creaking> creakingProtector = getCreakingProtector();
        if (creakingProtector.isPresent()) {
            Creaking creaking = creakingProtector.get();
            if (damageSource == null) {
                creaking.tearDown();
            } else {
                creaking.creakingDeathEffects(damageSource);
                creaking.setTearingDown();
                creaking.setHealth(0.0f);
            }
            clearCreakingInfo();
        }
    }

    public boolean isProtector(final Creaking creaking) {
        return ((Boolean) getCreakingProtector().map(c -> {
            return Boolean.valueOf(c == creaking);
        }).orElse(false)).booleanValue();
    }

    public int getAnalogOutputSignal() {
        return this.outputSignal;
    }

    public int computeAnalogOutputSignal() {
        if (this.creakingInfo == null || getCreakingProtector().isEmpty()) {
            return 0;
        }
        double distance = distanceToCreaking();
        double scaledDistance = Math.clamp(distance, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 32.0d) / 32.0d;
        return 15 - ((int) Math.floor(scaledDistance * 15.0d));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        input.read("creaking", UUIDUtil.CODEC).ifPresentOrElse(this::setCreakingInfo, this::clearCreakingInfo);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (this.creakingInfo != null) {
            output.store("creaking", UUIDUtil.CODEC, (UUID) this.creakingInfo.map((v0) -> {
                return v0.getUUID();
            }, uuid -> {
                return uuid;
            }));
        }
    }
}
