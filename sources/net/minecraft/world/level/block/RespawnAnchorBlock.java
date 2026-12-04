package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/RespawnAnchorBlock.class */
public class RespawnAnchorBlock extends Block {
    public static final int MIN_CHARGES = 0;
    public static final int MAX_CHARGES = 4;
    public static final IntegerProperty CHARGE = BlockStateProperties.RESPAWN_ANCHOR_CHARGES;
    private static final ImmutableList<Vec3i> RESPAWN_HORIZONTAL_OFFSETS = ImmutableList.of(new Vec3i(0, 0, -1), new Vec3i(-1, 0, 0), new Vec3i(0, 0, 1), new Vec3i(1, 0, 0), new Vec3i(-1, 0, -1), new Vec3i(1, 0, -1), new Vec3i(-1, 0, 1), new Vec3i(1, 0, 1));
    private static final ImmutableList<Vec3i> RESPAWN_OFFSETS = new ImmutableList.Builder().addAll(RESPAWN_HORIZONTAL_OFFSETS).addAll(RESPAWN_HORIZONTAL_OFFSETS.stream().map((v0) -> {
        return v0.below();
    }).iterator()).addAll(RESPAWN_HORIZONTAL_OFFSETS.stream().map((v0) -> {
        return v0.above();
    }).iterator()).add(new Vec3i(0, 1, 0)).build();

    public RespawnAnchorBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(CHARGE, 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (isRespawnFuel(itemStack) && canBeCharged(state)) {
            charge(player, level, pos, state);
            itemStack.consume(1, player);
            return InteractionResult.SUCCESS;
        } else if (hand == InteractionHand.MAIN_HAND && isRespawnFuel(player.getItemInHand(InteractionHand.OFF_HAND)) && canBeCharged(state)) {
            return InteractionResult.PASS;
        } else {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (((Integer) state.getValue(CHARGE)).intValue() == 0) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.CONSUME;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        if (canSetSpawn(serverLevel, pos)) {
            if (player instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer) player;
                ServerPlayer.RespawnConfig respawnConfig = serverPlayer.getRespawnConfig();
                ServerPlayer.RespawnConfig newRespawnConfig = new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(serverLevel.dimension(), pos, 0.0f, 0.0f), false);
                if (respawnConfig == null || !respawnConfig.isSamePosition(newRespawnConfig)) {
                    serverPlayer.setRespawnPosition(newRespawnConfig, true);
                    serverLevel.playSound((Entity) null, pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS);
                    return InteractionResult.SUCCESS_SERVER;
                }
            }
            return InteractionResult.CONSUME;
        }
        explode(state, serverLevel, pos);
        return InteractionResult.SUCCESS_SERVER;
    }

    private static boolean isRespawnFuel(final ItemStack itemInHand) {
        return itemInHand.is((ItemStack) Items.GLOWSTONE);
    }

    private static boolean canBeCharged(final BlockState state) {
        return ((Integer) state.getValue(CHARGE)).intValue() < 4;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isWaterThatWouldFlow(final BlockPos pos, final Level level) {
        FluidState fluid = level.getFluidState(pos);
        if (!fluid.is((TagKey) FluidTags.WATER)) {
            return false;
        }
        if (fluid.isSource()) {
            return true;
        }
        float amount = fluid.getAmount();
        if (amount < 2.0f) {
            return false;
        }
        FluidState fluidBelow = level.getFluidState(pos.below());
        return !fluidBelow.is((TagKey) FluidTags.WATER);
    }

    private void explode(final BlockState state, final ServerLevel level, final BlockPos pos) {
        level.removeBlock(pos, false);
        Stream<Direction> stream = Direction.Plane.HORIZONTAL.stream();
        Objects.requireNonNull(pos);
        boolean anyWaterNeighbors = stream.map(this::relative).anyMatch(neighborPos -> {
            return isWaterThatWouldFlow(neighborPos, level);
        });
        final boolean inWater = anyWaterNeighbors || level.getFluidState(pos.above()).is((TagKey) FluidTags.WATER);
        ExplosionDamageCalculator damageCalculator = new ExplosionDamageCalculator(this) { // from class: net.minecraft.world.level.block.RespawnAnchorBlock.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.level.ExplosionDamageCalculator
            public Optional<Float> getBlockExplosionResistance(final Explosion explosion, final BlockGetter level2, final BlockPos testPos, final BlockState block, final FluidState fluid) {
                if (testPos.equals(pos) && inWater) {
                    return Optional.of(Float.valueOf(Blocks.WATER.getExplosionResistance()));
                }
                return super.getBlockExplosionResistance(explosion, level2, testPos, block, fluid);
            }
        };
        Vec3 boomPos = Vec3.atCenterOf(pos);
        level.explode((Entity) null, level.damageSources().badRespawnPointExplosion(boomPos), damageCalculator, boomPos, 5.0f, true, Level.ExplosionInteraction.BLOCK);
    }

    public static boolean canSetSpawn(final ServerLevel level, final BlockPos pos) {
        return ((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, pos)).booleanValue();
    }

    public static void charge(final Entity sourceEntity, final Level level, final BlockPos pos, final BlockState state) {
        BlockState newState = state.setValue(CHARGE, Integer.valueOf(((Integer) state.getValue(CHARGE)).intValue() + 1));
        level.setBlockAndUpdate(pos, newState);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(sourceEntity, newState));
        level.playSound((Entity) null, pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (((Integer) state.getValue(CHARGE)).intValue() == 0) {
            return;
        }
        if (random.nextInt(100) == 0) {
            level.playLocalSound(pos, SoundEvents.RESPAWN_ANCHOR_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f, false);
        }
        double x = pos.getX() + 0.5d + (0.5d - random.nextDouble());
        double y = pos.getY() + 1.0d;
        double z = pos.getZ() + 0.5d + (0.5d - random.nextDouble());
        double ya = random.nextFloat() * 0.04d;
        level.addParticle(ParticleTypes.REVERSE_PORTAL, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ya, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }

    public static int getScaledChargeLevel(final BlockState state, final int maximum) {
        return Mth.floor(((((Integer) state.getValue(CHARGE)).intValue() - 0) / 4.0f) * maximum);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return getScaledChargeLevel(state, 15);
    }

    public static Optional<Vec3> findStandUpPosition(final EntityType<?> type, final CollisionGetter level, final BlockPos pos) {
        Optional<Vec3> safePosition = findStandUpPosition(type, level, pos, true);
        if (safePosition.isPresent()) {
            return safePosition;
        }
        return findStandUpPosition(type, level, pos, false);
    }

    private static Optional<Vec3> findStandUpPosition(final EntityType<?> type, final CollisionGetter level, final BlockPos pos, final boolean checkDangerous) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        UnmodifiableIterator it = RESPAWN_OFFSETS.iterator();
        while (it.hasNext()) {
            Vec3i offset = (Vec3i) it.next();
            blockPos.set(pos).move(offset);
            Vec3 position = DismountHelper.findSafeDismountLocation(type, level, blockPos, checkDangerous);
            if (position != null) {
                return Optional.of(position);
            }
        }
        return Optional.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }
}
