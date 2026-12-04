package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/stateproviders/NoiseThresholdProvider.class */
public class NoiseThresholdProvider extends NoiseBasedStateProvider {
    public static final MapCodec<NoiseThresholdProvider> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return noiseCodec(i).and(i.group(Codec.floatRange(-1.0f, 1.0f).fieldOf("threshold").forGetter(p -> {
            return Float.valueOf(p.threshold);
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("high_chance").forGetter(p2 -> {
            return Float.valueOf(p2.highChance);
        }), BlockState.CODEC.fieldOf("default_state").forGetter(p3 -> {
            return p3.defaultState;
        }), ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("low_states").forGetter(p4 -> {
            return p4.lowStates;
        }), ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("high_states").forGetter(p5 -> {
            return p5.highStates;
        }))).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8) -> {
            return new NoiseThresholdProvider(v1, v2, v3, v4, v5, v6, v7, v8);
        });
    });
    private final float threshold;
    private final float highChance;
    private final BlockState defaultState;
    private final List<BlockState> lowStates;
    private final List<BlockState> highStates;

    public NoiseThresholdProvider(final long seed, final NormalNoise parameters, final float scale, final float threshold, final float highChance, final BlockState defaultState, final List<BlockState> lowStates, final List<BlockState> highStates) {
        super(seed, parameters, scale);
        this.threshold = threshold;
        this.highChance = highChance;
        this.defaultState = defaultState;
        this.lowStates = lowStates;
        this.highStates = highStates;
    }

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.NoiseBasedStateProvider, net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public MapCodec<NoiseThresholdProvider> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        double localValue = getNoiseValue(pos, this.scale);
        if (localValue < this.threshold) {
            return (BlockState) Util.getRandom(this.lowStates, random);
        }
        if (random.nextFloat() < this.highChance) {
            return (BlockState) Util.getRandom(this.highStates, random);
        }
        return this.defaultState;
    }
}
