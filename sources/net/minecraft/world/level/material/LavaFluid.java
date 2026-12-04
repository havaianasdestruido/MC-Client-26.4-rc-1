package net.minecraft.world.level.material;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.Fluid;

/* loaded from: client (1).jar:net/minecraft/world/level/material/LavaFluid.class */
public class LavaFluid extends FlowingFluid {
    public static final int LIGHT_EMISSION = 15;
    public static final float MIN_LEVEL_CUTOFF = 0.44444445f;
    private static final double FAST_FLOW_SCALE = 0.007d;
    private static final double SLOW_FLOW_SCALE = 0.0023333333333333335d;

    public LavaFluid(final Fluid.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.material.Fluid
    public void animateTick(final Level level, final BlockPos pos, final FluidState fluidState, final RandomSource random) {
        BlockPos above = pos.above();
        if (level.getBlockState(above).isAir() && !level.getBlockState(above).isSolidRender()) {
            if (random.nextInt(100) == 0) {
                double xx = pos.getX() + random.nextDouble();
                double yy = pos.getY() + 1.0d;
                double zz = pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.LAVA, xx, yy, zz, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                level.playLocalSound(xx, yy, zz, SoundEvents.LAVA_POP, SoundSource.AMBIENT, 0.2f + (random.nextFloat() * 0.2f), 0.9f + (random.nextFloat() * 0.15f), false);
            }
            if (random.nextInt(200) == 0) {
                level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.LAVA_AMBIENT, SoundSource.AMBIENT, 0.2f + (random.nextFloat() * 0.2f), 0.9f + (random.nextFloat() * 0.15f), false);
            }
        }
    }

    @Override // net.minecraft.world.level.material.Fluid
    public void randomTick(final ServerLevel level, final BlockPos pos, final FluidState fluidState, final RandomSource random) {
        if (!level.canSpreadFireAround(pos)) {
            return;
        }
        int passes = random.nextInt(3);
        if (passes > 0) {
            BlockPos testPos = pos;
            for (int pass = 0; pass < passes; pass++) {
                testPos = testPos.offset(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
                if (!level.isLoaded(testPos)) {
                    return;
                }
                BlockState blockState = level.getBlockState(testPos);
                if (blockState.isAir()) {
                    if (hasFlammableNeighbours(level, testPos)) {
                        level.setBlockAndUpdate(testPos, BaseFireBlock.getState(level, testPos));
                        return;
                    }
                } else if (blockState.is((TagKey) BlockTags.BLOCKS_LAVA_FIRE_SPREAD)) {
                    return;
                }
            }
            return;
        }
        for (int i = 0; i < 3; i++) {
            BlockPos testPos2 = pos.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
            if (!level.isLoaded(testPos2)) {
                return;
            }
            if (level.isEmptyBlock(testPos2.above()) && isFlammable(level, testPos2)) {
                level.setBlockAndUpdate(testPos2.above(), BaseFireBlock.getState(level, testPos2));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.material.Fluid
    public void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier) {
        effectApplier.apply(InsideBlockEffectType.CLEAR_FREEZE);
        effectApplier.apply(InsideBlockEffectType.LAVA_IGNITE);
        effectApplier.runAfter(InsideBlockEffectType.LAVA_IGNITE, (v0) -> {
            v0.lavaHurt();
        });
    }

    @Override // net.minecraft.world.level.material.Fluid
    public double getFlowScale(final Level level) {
        return ((Boolean) level.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA)).booleanValue() ? FAST_FLOW_SCALE : SLOW_FLOW_SCALE;
    }

    private boolean hasFlammableNeighbours(final LevelReader level, final BlockPos pos) {
        Direction[] values;
        for (Direction direction : Direction.values()) {
            if (isFlammable(level, pos.relative(direction))) {
                return true;
            }
        }
        return false;
    }

    private boolean isFlammable(final LevelReader level, final BlockPos pos) {
        if (level.isInsideBuildHeight(pos.getY()) && !level.hasChunkAt(pos)) {
            return false;
        }
        return level.getBlockState(pos).ignitedByLava();
    }

    @Override // net.minecraft.world.level.material.FlowingFluid
    protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        fizz(level, pos);
    }

    @Override // net.minecraft.world.level.material.FlowingFluid
    public int getSlopeFindDistance(final LevelReader level) {
        return isFastLava(level) ? 4 : 2;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public BlockState createLegacyBlock(final FluidState fluidState) {
        return Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, Integer.valueOf(getLegacyLevel(fluidState)));
    }

    @Override // net.minecraft.world.level.material.FlowingFluid
    public int getDropOff(final LevelReader level) {
        return isFastLava(level) ? 1 : 2;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
        return state.getHeight(level, pos) >= 0.44444445f && other.is((TagKey) FluidTags.WATER);
    }

    @Override // net.minecraft.world.level.material.Fluid
    public int getTickDelay(final LevelReader level) {
        return isFastLava(level) ? 10 : 30;
    }

    @Override // net.minecraft.world.level.material.FlowingFluid
    public int getSpreadDelay(final Level level, final BlockPos pos, final FluidState oldFluidState, final FluidState newFluidState) {
        int result = getTickDelay(level);
        if (!oldFluidState.isEmpty() && !newFluidState.isEmpty() && !oldFluidState.isFalling() && !newFluidState.isFalling() && newFluidState.getHeight(level, pos) > oldFluidState.getHeight(level, pos) && level.getRandom().nextInt(4) != 0) {
            result *= 4;
        }
        return result;
    }

    private void fizz(final LevelAccessor level, final BlockPos pos) {
        level.levelEvent(LevelEvent.LAVA_FIZZ, pos, 0);
    }

    @Override // net.minecraft.world.level.material.FlowingFluid
    protected boolean canConvertToSource(final ServerLevel level) {
        return ((Boolean) level.getGameRules().get(GameRules.LAVA_SOURCE_CONVERSION)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.material.FlowingFluid
    public void spreadTo(final LevelAccessor level, final BlockPos pos, final BlockState state, final Direction direction, final FluidState target) {
        if (direction == Direction.DOWN) {
            FluidState fluidState = level.getFluidState(pos);
            if (fluidState.is((TagKey) FluidTags.WATER)) {
                if (state.getBlock() instanceof LiquidBlock) {
                    level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
                }
                fizz(level, pos);
                return;
            }
        }
        super.spreadTo(level, pos, state, direction, target);
    }

    private static boolean isFastLava(final LevelReader level) {
        return ((Boolean) level.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA)).booleanValue();
    }
}
