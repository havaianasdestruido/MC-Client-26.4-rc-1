package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/stateproviders/NoiseBasedStateProvider.class */
public abstract class NoiseBasedStateProvider implements BlockStateProvider {
    protected final long seed;
    protected final NormalNoise parameters;
    protected final float scale;
    protected final Noise noise;

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public abstract MapCodec<? extends NoiseBasedStateProvider> codec();

    /* JADX INFO: Access modifiers changed from: protected */
    public static <P extends NoiseBasedStateProvider> Products.P3<RecordCodecBuilder.Mu<P>, Long, NormalNoise, Float> noiseCodec(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group(Codec.LONG.fieldOf("seed").forGetter(p -> {
            return Long.valueOf(p.seed);
        }), NormalNoise.DIRECT_CODEC.fieldOf("noise").forGetter(p2 -> {
            return p2.parameters;
        }), ExtraCodecs.POSITIVE_FLOAT.fieldOf("scale").forGetter(p3 -> {
            return Float.valueOf(p3.scale);
        }));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public NoiseBasedStateProvider(final long seed, final NormalNoise parameters, final float scale) {
        this.seed = seed;
        this.parameters = parameters;
        this.scale = scale;
        this.noise = parameters.create(new WorldgenRandom(new LegacyRandomSource(seed)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getNoiseValue(final BlockPos pos, final double scale) {
        return this.noise.get(pos.getX() * scale, pos.getY() * scale, pos.getZ() * scale);
    }
}
