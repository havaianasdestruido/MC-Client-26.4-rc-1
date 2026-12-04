package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/foliageplacers/MegaPineFoliagePlacer.class */
public class MegaPineFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<MegaPineFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return foliagePlacerParts(i).and(IntProviders.codec(0, 24).fieldOf("crown_height").forGetter(p -> {
            return p.crownHeight;
        })).apply(i, MegaPineFoliagePlacer::new);
    });
    private final IntProvider crownHeight;

    public MegaPineFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider crownHeight) {
        super(radius, offset);
        this.crownHeight = crownHeight;
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.MEGA_PINE_FOLIAGE_PLACER;
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected void createFoliage(final WorldGenLevel level, final FoliagePlacer.FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final int treeHeight, final FoliagePlacer.FoliageAttachment foliageAttachment, final int foliageHeight, final int leafRadius, final int offset) {
        int i;
        BlockPos foliagePos = foliageAttachment.pos();
        int prevRadius = 0;
        int foliageHeightWithOffset = foliageHeight + foliageAttachment.foliageHeightOffset();
        for (int yy = (foliagePos.getY() - foliageHeightWithOffset) + offset; yy <= foliagePos.getY() + offset; yy++) {
            int yo = foliagePos.getY() - yy;
            int smoothRadius = leafRadius + foliageAttachment.radiusOffsetXZ() + Mth.floor((yo / foliageHeightWithOffset) * 3.5f);
            if (yo > 0 && smoothRadius == prevRadius && (yy & 1) == 0) {
                i = smoothRadius + 1;
            } else {
                i = smoothRadius;
            }
            int jaggedRadius = i;
            placeLeavesRow(level, foliageSetter, random, tree, new BlockPos(foliagePos.getX(), yy, foliagePos.getZ()), jaggedRadius, 0, foliageAttachment.doubleTrunk());
            prevRadius = smoothRadius;
        }
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    public int foliageHeight(final RandomSource random, final int treeHeight, final TreeFeature tree) {
        return this.crownHeight.sample(random);
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected boolean shouldSkipLocation(final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk) {
        return dx + dz >= 7 || (dx * dx) + (dz * dz) > currentRadius * currentRadius;
    }
}
