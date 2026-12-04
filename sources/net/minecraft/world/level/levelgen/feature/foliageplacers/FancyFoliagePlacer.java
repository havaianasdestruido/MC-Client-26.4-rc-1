package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/foliageplacers/FancyFoliagePlacer.class */
public class FancyFoliagePlacer extends BlobFoliagePlacer {
    public static final MapCodec<FancyFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return blobParts(i).apply(i, (v1, v2, v3) -> {
            return new FancyFoliagePlacer(v1, v2, v3);
        });
    });

    public FancyFoliagePlacer(final IntProvider radius, final IntProvider offset, final int height) {
        super(radius, offset, height);
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer, net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.FANCY_FOLIAGE_PLACER;
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer, net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected void createFoliage(final WorldGenLevel level, final FoliagePlacer.FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final int treeHeight, final FoliagePlacer.FoliageAttachment foliageAttachment, final int foliageHeight, final int leafRadius, final int offset) {
        int yo = offset;
        while (yo >= offset - foliageHeight) {
            int currentRadius = leafRadius + ((yo == offset || yo == offset - foliageHeight) ? 0 : 1);
            placeLeavesRow(level, foliageSetter, random, tree, foliageAttachment.pos(), currentRadius, yo, foliageAttachment.doubleTrunk());
            yo--;
        }
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer, net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected boolean shouldSkipLocation(final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk) {
        return Mth.square(((float) dx) + 0.5f) + Mth.square(((float) dz) + 0.5f) > ((float) (currentRadius * currentRadius));
    }
}
