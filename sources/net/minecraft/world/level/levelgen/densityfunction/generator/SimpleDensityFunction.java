package net.minecraft.world.level.levelgen.densityfunction.generator;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.ContextBoundSampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.generator.ConstantFunction;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/generator/SimpleDensityFunction.class */
public enum SimpleDensityFunction implements DensityFunction {
    BLEND_ALPHA("blend_alpha"),
    BLEND_OFFSET("blend_offset"),
    BEARDIFIER("beardifier");
    
    private final String id;
    private final MapCodec<SimpleDensityFunction> codec = MapCodec.unit(this);

    SimpleDensityFunction(final String id) {
        this.id = id;
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
    public DensitySampler compileSampler(final DensityFunction.CompileContext context) {
        switch (ordinal()) {
            case 0:
                return new ContextBoundSampler(Blender.ALPHA_KEY, new ConstantFunction.Sampler(1.0f));
            case 1:
                return new ContextBoundSampler(Blender.OFFSET_KEY, new ConstantFunction.Sampler(0.0f));
            case 2:
                return new ContextBoundSampler(Beardifier.CONTEXT_KEY, new ConstantFunction.Sampler(0.0f));
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
    public DensityFunction rewriteChildren(final DfRewriteRule rule) {
        return this;
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
    public Interval range() {
        switch (ordinal()) {
            case 0:
                return Interval.of(0.0f, 1.0f);
            case 1:
                return Interval.INFINITE;
            case 2:
                return Beardifier.RANGE;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
    public int domainAxes() {
        switch (ordinal()) {
            case 0:
            case 1:
                return 5;
            case 2:
                return 7;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public String id() {
        return this.id;
    }

    @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
    public MapCodec<SimpleDensityFunction> codec() {
        return this.codec;
    }
}
