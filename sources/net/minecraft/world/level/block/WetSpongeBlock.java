package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/WetSpongeBlock.class */
public class WetSpongeBlock extends Block {
    /* JADX INFO: Access modifiers changed from: protected */
    public WetSpongeBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)).booleanValue()) {
            level.setBlockAndUpdate(pos, Blocks.SPONGE.defaultBlockState());
            level.levelEvent(LevelEvent.PARTICLES_WATER_EVAPORATING, pos, 0);
            level.playSound((Entity) null, pos, SoundEvents.WET_SPONGE_DRIES, SoundSource.BLOCKS, 1.0f, (1.0f + (level.getRandom().nextFloat() * 0.2f)) * 0.7f);
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        double yy;
        double xx;
        double zz;
        Direction direction = Direction.getRandom(random);
        if (direction == Direction.UP) {
            return;
        }
        BlockPos relativePos = pos.relative(direction);
        BlockState blockState = level.getBlockState(relativePos);
        if (state.canOcclude() && blockState.isFaceSturdy(level, relativePos, direction.getOpposite())) {
            return;
        }
        double xx2 = pos.getX();
        double yy2 = pos.getY();
        double zz2 = pos.getZ();
        if (direction == Direction.DOWN) {
            yy = yy2 - 0.05d;
            xx = xx2 + random.nextDouble();
            zz = zz2 + random.nextDouble();
        } else {
            yy = yy2 + (random.nextDouble() * 0.8d);
            if (direction.getAxis() == Direction.Axis.X) {
                zz = zz2 + random.nextDouble();
                xx = direction == Direction.EAST ? xx2 + 1.1d : xx2 + 0.05d;
            } else {
                xx = xx2 + random.nextDouble();
                zz = direction == Direction.SOUTH ? zz2 + 1.1d : zz2 + 0.05d;
            }
        }
        level.addParticle(ParticleTypes.DRIPPING_WATER, xx, yy, zz, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }
}
