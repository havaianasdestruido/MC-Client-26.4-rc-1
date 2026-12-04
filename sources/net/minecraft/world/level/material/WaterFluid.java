package net.minecraft.world.level.material;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.Fluid;

/* loaded from: client (1).jar:net/minecraft/world/level/material/WaterFluid.class */
public class WaterFluid extends FlowingFluid {
    public static final double FLOW_SCALE = 0.014d;

    public WaterFluid(final Fluid.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.material.Fluid
    public void animateTick(final Level level, final BlockPos pos, final FluidState fluidState, final RandomSource random) {
        if (!fluidState.isSource() && !fluidState.isFalling()) {
            if (random.nextInt(64) == 0) {
                level.playLocalSound(pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, SoundEvents.WATER_AMBIENT, SoundSource.AMBIENT, (random.nextFloat() * 0.25f) + 0.75f, random.nextFloat() + 0.5f, false);
            }
        } else if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.UNDERWATER, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    @Override // net.minecraft.world.level.material.FlowingFluid
    protected boolean canConvertToSource(final ServerLevel level) {
        return ((Boolean) level.getGameRules().get(GameRules.WATER_SOURCE_CONVERSION)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.material.Fluid
    public void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier) {
        effectApplier.apply(InsideBlockEffectType.EXTINGUISH);
    }

    @Override // net.minecraft.world.level.material.Fluid
    public double getFlowScale(final Level level) {
        return 0.014d;
    }

    @Override // net.minecraft.world.level.material.FlowingFluid
    public int getSlopeFindDistance(final LevelReader level) {
        return 4;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public BlockState createLegacyBlock(final FluidState fluidState) {
        return Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, Integer.valueOf(getLegacyLevel(fluidState)));
    }

    @Override // net.minecraft.world.level.material.FlowingFluid
    public int getDropOff(final LevelReader level) {
        return 1;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public int getTickDelay(final LevelReader level) {
        return 5;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
        return direction == Direction.DOWN && !other.is((TagKey) FluidTags.WATER);
    }
}
