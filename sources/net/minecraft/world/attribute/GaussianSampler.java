package net.minecraft.world.attribute;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/attribute/GaussianSampler.class */
public class GaussianSampler {
    private static final int GAUSSIAN_SAMPLE_RADIUS = 2;
    private static final int GAUSSIAN_SAMPLE_BREADTH = 6;
    private static final double[] GAUSSIAN_SAMPLE_KERNEL = {RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, 4.0d, 6.0d, 4.0d, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE};

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/attribute/GaussianSampler$Accumulator.class */
    public interface Accumulator {
        void accumulate(int sampleX, int sampleY, int sampleZ, double weight);
    }

    public static void sample(Vec3 position, final Accumulator accumulator) {
        Vec3 position2 = position.subtract(0.5d, 0.5d, 0.5d);
        int integralX = Mth.floor(position2.x());
        int integralY = Mth.floor(position2.y());
        int integralZ = Mth.floor(position2.z());
        double relativeX = position2.x() - integralX;
        double relativeY = position2.y() - integralY;
        double relativeZ = position2.z() - integralZ;
        for (int z = 0; z < 6; z++) {
            double weightZ = Mth.lerp(relativeZ, GAUSSIAN_SAMPLE_KERNEL[z + 1], GAUSSIAN_SAMPLE_KERNEL[z]);
            int sampleZ = (integralZ - 2) + z;
            for (int x = 0; x < 6; x++) {
                double weightX = Mth.lerp(relativeX, GAUSSIAN_SAMPLE_KERNEL[x + 1], GAUSSIAN_SAMPLE_KERNEL[x]);
                int sampleX = (integralX - 2) + x;
                for (int y = 0; y < 6; y++) {
                    double weightY = Mth.lerp(relativeY, GAUSSIAN_SAMPLE_KERNEL[y + 1], GAUSSIAN_SAMPLE_KERNEL[y]);
                    int sampleY = (integralY - 2) + y;
                    double sampleWeight = weightX * weightY * weightZ;
                    accumulator.accumulate(sampleX, sampleY, sampleZ, sampleWeight);
                }
            }
        }
    }
}
