package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.Products;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/stateproviders/NoiseProvider.class */
public class NoiseProvider extends NoiseBasedStateProvider {
    public static final MapCodec<NoiseProvider> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return noiseProviderCodec(i).apply(i, (v1, v2, v3, v4) -> {
            return new NoiseProvider(v1, v2, v3, v4);
        });
    });
    protected final List<BlockState> states;

    /* JADX INFO: Access modifiers changed from: protected */
    public static <P extends NoiseProvider> Products.P4<RecordCodecBuilder.Mu<P>, Long, NormalNoise, Float, List<BlockState>> noiseProviderCodec(final RecordCodecBuilder.Instance<P> instance) {
        return noiseCodec(instance).and(ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("states").forGetter(p -> {
            return p.states;
        }));
    }

    public NoiseProvider(final long seed, final NormalNoise parameters, final float scale, final List<BlockState> states) {
        super(seed, parameters, scale);
        this.states = states;
    }

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.NoiseBasedStateProvider, net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public MapCodec<? extends NoiseProvider> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        return getRandomState(this.states, pos, this.scale);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState getRandomState(final List<BlockState> states, final BlockPos pos, final double scale) {
        float noiseValue = getNoiseValue(pos, scale);
        return getRandomState(states, noiseValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState getRandomState(final List<BlockState> states, final float noiseValue) {
        float placementValue = Math.clamp((1.0f + noiseValue) / 2.0f, 0.0f, 0.9999f);
        return states.get((int) (placementValue * states.size()));
    }
}
