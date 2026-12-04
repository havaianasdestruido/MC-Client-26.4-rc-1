package net.minecraft.world.level.levelgen.synth;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.NoiseStack;

@Deprecated
/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/synth/LegacyFbmInitializer.class */
public class LegacyFbmInitializer {
    public static NoiseStack createForLegacyNetherBiome(final RandomSource random, final int firstOctave, final DoubleList amplitudes) {
        int octaves = amplitudes.size();
        int zeroOctaveIndex = -firstOctave;
        PerlinNoise[] noiseLevels = new PerlinNoise[octaves];
        PerlinNoise zeroOctave = new PerlinNoise(random);
        if (zeroOctaveIndex >= 0 && zeroOctaveIndex < octaves) {
            double zeroOctaveAmplitude = amplitudes.getDouble(zeroOctaveIndex);
            if (zeroOctaveAmplitude != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                noiseLevels[zeroOctaveIndex] = zeroOctave;
            }
        }
        for (int i = zeroOctaveIndex - 1; i >= 0; i--) {
            if (i < octaves) {
                double amplitude = amplitudes.getDouble(i);
                if (amplitude != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    noiseLevels[i] = new PerlinNoise(random);
                } else {
                    skipOctave(random);
                }
            } else {
                skipOctave(random);
            }
        }
        if (Arrays.stream(noiseLevels).filter((v0) -> {
            return Objects.nonNull(v0);
        }).count() != amplitudes.stream().filter(a -> {
            return a.doubleValue() != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }).count()) {
            throw new IllegalStateException("Failed to create correct number of noise levels for given non-zero amplitudes");
        }
        if (zeroOctaveIndex < octaves - 1) {
            throw new IllegalArgumentException("Positive octaves are temporarily disabled");
        }
        double factor = Math.pow(2.0d, -zeroOctaveIndex);
        double valueFactor = Math.pow(2.0d, octaves - 1) / (Math.pow(2.0d, octaves) - 1.0d);
        NoiseStack.Builder stack = NoiseStack.builder();
        for (int i2 = 0; i2 < noiseLevels.length; i2++) {
            PerlinNoise noise = noiseLevels[i2];
            if (noise != null) {
                stack.add(noise, factor, (float) (valueFactor * amplitudes.getDouble(i2)));
            }
            factor *= 2.0d;
            valueFactor /= 2.0d;
        }
        return stack.build();
    }

    private static void skipOctave(final RandomSource random) {
        random.consumeCount(262);
    }
}
