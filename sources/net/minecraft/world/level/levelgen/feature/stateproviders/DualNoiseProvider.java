package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/stateproviders/DualNoiseProvider.class */
public class DualNoiseProvider extends NoiseProvider {
    public static final MapCodec<DualNoiseProvider> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(InclusiveRange.codec(Codec.INT, 1, 64).fieldOf("variety").forGetter(p -> {
            return p.variety;
        }), NormalNoise.DIRECT_CODEC.fieldOf("slow_noise").forGetter(p2 -> {
            return p2.slowNoiseParameters;
        }), ExtraCodecs.POSITIVE_FLOAT.fieldOf("slow_scale").forGetter(p3 -> {
            return Float.valueOf(p3.slowScale);
        })).and(noiseProviderCodec(i)).apply(i, (v1, v2, v3, v4, v5, v6, v7) -> {
            return new DualNoiseProvider(v1, v2, v3, v4, v5, v6, v7);
        });
    });
    private final InclusiveRange<Integer> variety;
    private final NormalNoise slowNoiseParameters;
    private final float slowScale;
    private final Noise slowNoise;

    public DualNoiseProvider(final InclusiveRange<Integer> variety, final NormalNoise slowNoiseParameters, final float slowScale, final long seed, final NormalNoise parameters, final float scale, final List<BlockState> states) {
        super(seed, parameters, scale, states);
        this.variety = variety;
        this.slowNoiseParameters = slowNoiseParameters;
        this.slowScale = slowScale;
        this.slowNoise = slowNoiseParameters.create(new WorldgenRandom(new LegacyRandomSource(seed)));
    }

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider, net.minecraft.world.level.levelgen.feature.stateproviders.NoiseBasedStateProvider, net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public MapCodec<DualNoiseProvider> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider, net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        double varietyNoise = getSlowNoiseValue(pos);
        int localVariety = (int) Mth.clampedMap(varietyNoise, -1.0d, 1.0d, this.variety.minInclusive().intValue(), this.variety.maxInclusive().intValue() + 1);
        List<BlockState> possibleStates = new ArrayList<>(localVariety);
        for (int i = 0; i < localVariety; i++) {
            possibleStates.add(getRandomState(this.states, getSlowNoiseValue(pos.offset(i * 54545, 0, i * 34234))));
        }
        return getRandomState(possibleStates, pos, this.scale);
    }

    protected float getSlowNoiseValue(final BlockPos pos) {
        return this.slowNoise.get(pos.getX() * this.slowScale, pos.getY() * this.slowScale, pos.getZ() * this.slowScale);
    }
}
