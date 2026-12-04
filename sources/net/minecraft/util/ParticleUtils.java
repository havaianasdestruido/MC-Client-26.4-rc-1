package net.minecraft.util;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/util/ParticleUtils.class */
public class ParticleUtils {
    public static void spawnParticlesOnBlockFaces(final Level level, final BlockPos pos, final ParticleOptions particle, final IntProvider particlesPerFaceRange) {
        Direction[] values;
        RandomSource random = level.getRandom();
        for (Direction direction : Direction.values()) {
            spawnParticlesOnBlockFace(level, pos, particle, particlesPerFaceRange, direction, () -> {
                return getRandomSpeedRanges(random);
            }, 0.55d);
        }
    }

    public static void spawnParticlesOnBlockFace(final Level level, final BlockPos pos, final ParticleOptions particle, final IntProvider particlesPerFaceRange, final Direction face, final Supplier<Vec3> speedSupplier, final double stepFactor) {
        int particleCount = particlesPerFaceRange.sample(level.getRandom());
        for (int i = 0; i < particleCount; i++) {
            spawnParticleOnFace(level, pos, face, particle, speedSupplier.get(), stepFactor);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Vec3 getRandomSpeedRanges(final RandomSource random) {
        return new Vec3(Mth.nextDouble(random, -0.5d, 0.5d), Mth.nextDouble(random, -0.5d, 0.5d), Mth.nextDouble(random, -0.5d, 0.5d));
    }

    public static void spawnParticlesAlongAxis(final Direction.Axis attachedAxis, final Level level, final BlockPos pos, final double radius, final ParticleOptions particle, final UniformInt sparkCount) {
        Vec3 centerOfBlock = Vec3.atCenterOf(pos);
        boolean stepX = attachedAxis == Direction.Axis.X;
        boolean stepY = attachedAxis == Direction.Axis.Y;
        boolean stepZ = attachedAxis == Direction.Axis.Z;
        RandomSource random = level.getRandom();
        int particleCount = sparkCount.sample(random);
        for (int i = 0; i < particleCount; i++) {
            double x = centerOfBlock.x + (Mth.nextDouble(random, -1.0d, 1.0d) * (stepX ? 0.5d : radius));
            double y = centerOfBlock.y + (Mth.nextDouble(random, -1.0d, 1.0d) * (stepY ? 0.5d : radius));
            double z = centerOfBlock.z + (Mth.nextDouble(random, -1.0d, 1.0d) * (stepZ ? 0.5d : radius));
            double xBaseSpeed = stepX ? Mth.nextDouble(random, -1.0d, 1.0d) : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            double yBaseSpeed = stepY ? Mth.nextDouble(random, -1.0d, 1.0d) : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            double zBaseSpeed = stepZ ? Mth.nextDouble(random, -1.0d, 1.0d) : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            level.addParticle(particle, x, y, z, xBaseSpeed, yBaseSpeed, zBaseSpeed);
        }
    }

    public static void spawnParticleOnFace(final Level level, final BlockPos pos, final Direction face, final ParticleOptions particle, final Vec3 speed, final double stepFactor) {
        Vec3 centerOfBlock = Vec3.atCenterOf(pos);
        int stepX = face.getStepX();
        int stepY = face.getStepY();
        int stepZ = face.getStepZ();
        RandomSource random = level.getRandom();
        double x = centerOfBlock.x + (stepX == 0 ? Mth.nextDouble(random, -0.5d, 0.5d) : stepX * stepFactor);
        double y = centerOfBlock.y + (stepY == 0 ? Mth.nextDouble(random, -0.5d, 0.5d) : stepY * stepFactor);
        double z = centerOfBlock.z + (stepZ == 0 ? Mth.nextDouble(random, -0.5d, 0.5d) : stepZ * stepFactor);
        double xBaseSpeed = stepX == 0 ? speed.x() : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        double yBaseSpeed = stepY == 0 ? speed.y() : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        double zBaseSpeed = stepZ == 0 ? speed.z() : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        level.addParticle(particle, x, y, z, xBaseSpeed, yBaseSpeed, zBaseSpeed);
    }

    public static void spawnParticleBelow(final Level level, final BlockPos pos, final RandomSource random, final ParticleOptions particle) {
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05d;
        double z = pos.getZ() + random.nextDouble();
        level.addParticle(particle, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    public static void spawnParticleInBlock(final LevelAccessor level, final BlockPos pos, final int count, final ParticleOptions particle) {
        BlockState blockState = level.getBlockState(pos);
        double spreadHeight = blockState.isAir() ? 1.0d : blockState.getShape(level, pos).max(Direction.Axis.Y);
        spawnParticles(level, pos, count, 0.5d, spreadHeight, true, particle);
    }

    public static void spawnParticles(final LevelAccessor level, final BlockPos pos, final int count, final double spreadWidth, final double spreadHeight, final boolean allowFloatingParticles, final ParticleOptions particle) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double xVelocity = random.nextGaussian() * 0.02d;
            double yVelocity = random.nextGaussian() * 0.02d;
            double zVelocity = random.nextGaussian() * 0.02d;
            double spreadStartOffset = 0.5d - spreadWidth;
            double x = pos.getX() + spreadStartOffset + (random.nextDouble() * spreadWidth * 2.0d);
            double y = pos.getY() + (random.nextDouble() * spreadHeight);
            double z = pos.getZ() + spreadStartOffset + (random.nextDouble() * spreadWidth * 2.0d);
            if (allowFloatingParticles || !level.getBlockState(BlockPos.containing(x, y, z).below()).isAir()) {
                level.addParticle(particle, x, y, z, xVelocity, yVelocity, zVelocity);
            }
        }
    }

    public static void spawnSmashAttackParticles(final LevelAccessor level, final BlockPos pos, final int count) {
        Vec3 center = Vec3.atCenterOf(pos).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        BlockParticleOption particle = new BlockParticleOption(ParticleTypes.DUST_PILLAR, level.getBlockState(pos));
        for (int i = 0; i < count / 3.0f; i++) {
            double x = center.x + (level.getRandom().nextGaussian() / 2.0d);
            double y = center.y;
            double z = center.z + (level.getRandom().nextGaussian() / 2.0d);
            double xd = level.getRandom().nextGaussian() * 0.20000000298023224d;
            double yd = level.getRandom().nextGaussian() * 0.20000000298023224d;
            double zd = level.getRandom().nextGaussian() * 0.20000000298023224d;
            level.addParticle(particle, x, y, z, xd, yd, zd);
        }
        for (int i2 = 0; i2 < count / 1.5f; i2++) {
            double x2 = center.x + (3.5d * Math.cos(i2)) + (level.getRandom().nextGaussian() / 2.0d);
            double y2 = center.y;
            double z2 = center.z + (3.5d * Math.sin(i2)) + (level.getRandom().nextGaussian() / 2.0d);
            double xd2 = level.getRandom().nextGaussian() * 0.05000000074505806d;
            double yd2 = level.getRandom().nextGaussian() * 0.05000000074505806d;
            double zd2 = level.getRandom().nextGaussian() * 0.05000000074505806d;
            level.addParticle(particle, x2, y2, z2, xd2, yd2, zd2);
        }
    }
}
