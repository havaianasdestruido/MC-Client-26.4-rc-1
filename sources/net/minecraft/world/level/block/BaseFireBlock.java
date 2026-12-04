package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BaseFireBlock.class */
public abstract class BaseFireBlock extends Block {
    private static final int SECONDS_ON_FIRE = 8;
    private static final int MIN_FIRE_TICKS_TO_ADD = 1;
    private static final int MAX_FIRE_TICKS_TO_ADD = 3;
    private final float fireDamage;
    protected static final VoxelShape SHAPE = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);

    protected abstract boolean canBurn(final BlockState state);

    public BaseFireBlock(final BlockBehaviour.Properties properties, final float fireDamage) {
        super(properties);
        this.fireDamage = fireDamage;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return getState(context.getLevel(), context.getClickedPos());
    }

    public static BlockState getState(final BlockGetter level, final BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (SoulFireBlock.canSurviveOnBlock(belowState)) {
            return Blocks.SOUL_FIRE.defaultBlockState();
        }
        return ((FireBlock) Blocks.FIRE).getStateForPlacement(level, pos);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(24) == 0) {
            level.playLocalSound(pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0f + random.nextFloat(), (random.nextFloat() * 0.7f) + 0.3f, false);
        }
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (canBurn(belowState) || belowState.isFaceSturdy(level, below, Direction.UP)) {
            for (int i = 0; i < 3; i++) {
                double xx = pos.getX() + random.nextDouble();
                double yy = pos.getY() + (random.nextDouble() * 0.5d) + 0.5d;
                double zz = pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.LARGE_SMOKE, xx, yy, zz, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            return;
        }
        if (canBurn(level.getBlockState(pos.west()))) {
            for (int i2 = 0; i2 < 2; i2++) {
                double xx2 = pos.getX() + (random.nextDouble() * 0.10000000149011612d);
                double yy2 = pos.getY() + random.nextDouble();
                double zz2 = pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.LARGE_SMOKE, xx2, yy2, zz2, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        if (canBurn(level.getBlockState(pos.east()))) {
            for (int i3 = 0; i3 < 2; i3++) {
                double xx3 = (pos.getX() + 1) - (random.nextDouble() * 0.10000000149011612d);
                double yy3 = pos.getY() + random.nextDouble();
                double zz3 = pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.LARGE_SMOKE, xx3, yy3, zz3, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        if (canBurn(level.getBlockState(pos.north()))) {
            for (int i4 = 0; i4 < 2; i4++) {
                double xx4 = pos.getX() + random.nextDouble();
                double yy4 = pos.getY() + random.nextDouble();
                double zz4 = pos.getZ() + (random.nextDouble() * 0.10000000149011612d);
                level.addParticle(ParticleTypes.LARGE_SMOKE, xx4, yy4, zz4, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        if (canBurn(level.getBlockState(pos.south()))) {
            for (int i5 = 0; i5 < 2; i5++) {
                double xx5 = pos.getX() + random.nextDouble();
                double yy5 = pos.getY() + random.nextDouble();
                double zz5 = (pos.getZ() + 1) - (random.nextDouble() * 0.10000000149011612d);
                level.addParticle(ParticleTypes.LARGE_SMOKE, xx5, yy5, zz5, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        if (canBurn(level.getBlockState(pos.above()))) {
            for (int i6 = 0; i6 < 2; i6++) {
                double xx6 = pos.getX() + random.nextDouble();
                double yy6 = (pos.getY() + 1) - (random.nextDouble() * 0.10000000149011612d);
                double zz6 = pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.LARGE_SMOKE, xx6, yy6, zz6, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        effectApplier.apply(InsideBlockEffectType.CLEAR_FREEZE);
        effectApplier.apply(InsideBlockEffectType.FIRE_IGNITE);
        effectApplier.runAfter(InsideBlockEffectType.FIRE_IGNITE, e -> {
            e.hurt(e.level().damageSources().inFire(), this.fireDamage);
        });
    }

    public static void fireIgnite(final Entity entity) {
        if (!entity.fireImmune()) {
            if (entity.getRemainingFireTicks() < 0) {
                entity.setRemainingFireTicks(entity.getRemainingFireTicks() + 1);
            } else if (entity instanceof ServerPlayer) {
                int addedFireTicks = entity.level().getRandom().nextInt(1, 3);
                entity.setRemainingFireTicks(entity.getRemainingFireTicks() + addedFireTicks);
            }
            if (entity.getRemainingFireTicks() >= 0) {
                entity.igniteForSeconds(8.0f);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (oldState.is((BlockState) state.getBlock())) {
            return;
        }
        if (inPortalDimension(level)) {
            Optional<PortalShape> optionalShape = PortalShape.findEmptyPortalShape(level, pos, Direction.Axis.X);
            if (optionalShape.isPresent()) {
                optionalShape.get().createPortalBlocks(level);
                return;
            }
        }
        if (!state.canSurvive(level, pos)) {
            level.removeBlock(pos, false);
        }
    }

    private static boolean inPortalDimension(final Level level) {
        return level.dimension() == Level.OVERWORLD || level.dimension() == Level.NETHER;
    }

    public static boolean canBePlacedAt(final Level level, final BlockPos pos, final Direction forwardDirection) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return (level.isInValidBounds(pos) && getState(level, pos).canSurvive(level, pos)) || isPortal(level, pos, forwardDirection);
        }
        return false;
    }

    private static boolean isPortal(final Level level, final BlockPos pos, final Direction forwardDirection) {
        Direction[] values;
        if (!inPortalDimension(level)) {
            return false;
        }
        BlockPos.MutableBlockPos testPos = pos.mutable();
        for (Direction face : Direction.values()) {
            BlockState state = level.getBlockState(testPos.set(pos).move(face));
            if (PortalShape.FRAME.test(state)) {
                Direction.Axis preferredAxis = forwardDirection.getAxis().isHorizontal() ? forwardDirection.getCounterClockWise().getAxis() : Direction.Plane.HORIZONTAL.getRandomAxis(level.getRandom());
                return PortalShape.findEmptyPortalShape(level, pos, preferredAxis).isPresent();
            }
        }
        return false;
    }
}
