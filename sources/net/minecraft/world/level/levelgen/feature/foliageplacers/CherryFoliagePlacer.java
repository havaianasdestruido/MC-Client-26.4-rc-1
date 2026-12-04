package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/foliageplacers/CherryFoliagePlacer.class */
public class CherryFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<CherryFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return foliagePlacerParts(i).and(i.group(IntProviders.codec(4, 16).fieldOf(Display.TAG_HEIGHT).forGetter(p -> {
            return p.height;
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("wide_bottom_layer_hole_chance").forGetter(p2 -> {
            return Float.valueOf(p2.wideBottomLayerHoleChance);
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("corner_hole_chance").forGetter(p3 -> {
            return Float.valueOf(p3.wideBottomLayerHoleChance);
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("hanging_leaves_chance").forGetter(p4 -> {
            return Float.valueOf(p4.hangingLeavesChance);
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("hanging_leaves_extension_chance").forGetter(p5 -> {
            return Float.valueOf(p5.hangingLeavesExtensionChance);
        }))).apply(i, (v1, v2, v3, v4, v5, v6, v7) -> {
            return new CherryFoliagePlacer(v1, v2, v3, v4, v5, v6, v7);
        });
    });
    private final IntProvider height;
    private final float wideBottomLayerHoleChance;
    private final float cornerHoleChance;
    private final float hangingLeavesChance;
    private final float hangingLeavesExtensionChance;

    public CherryFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider height, final float wideBottomLayerHoleChance, final float cornerHoleChance, final float hangingLeavesChance, final float hangingLeavesExtensionChance) {
        super(radius, offset);
        this.height = height;
        this.wideBottomLayerHoleChance = wideBottomLayerHoleChance;
        this.cornerHoleChance = cornerHoleChance;
        this.hangingLeavesChance = hangingLeavesChance;
        this.hangingLeavesExtensionChance = hangingLeavesExtensionChance;
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.CHERRY_FOLIAGE_PLACER;
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected void createFoliage(final WorldGenLevel level, final FoliagePlacer.FoliageSetter foliageSetter, final RandomSource random, final TreeFeature tree, final int treeHeight, final FoliagePlacer.FoliageAttachment foliageAttachment, final int foliageHeight, final int leafRadius, final int offset) {
        boolean doubleTrunk = foliageAttachment.doubleTrunk();
        BlockPos foliagePos = foliageAttachment.pos().above(offset);
        int currentRadius = (leafRadius + foliageAttachment.radiusOffsetXZ()) - 1;
        int foliageHeightWithOffset = foliageHeight + foliageAttachment.foliageHeightOffset();
        placeLeavesRow(level, foliageSetter, random, tree, foliagePos, currentRadius - 2, foliageHeightWithOffset - 3, doubleTrunk);
        placeLeavesRow(level, foliageSetter, random, tree, foliagePos, currentRadius - 1, foliageHeightWithOffset - 4, doubleTrunk);
        for (int y = foliageHeightWithOffset - 5; y >= 0; y--) {
            placeLeavesRow(level, foliageSetter, random, tree, foliagePos, currentRadius, y, doubleTrunk);
        }
        placeLeavesRowWithHangingLeavesBelow(level, foliageSetter, random, tree, foliagePos, currentRadius, -1, doubleTrunk, this.hangingLeavesChance, this.hangingLeavesExtensionChance);
        placeLeavesRowWithHangingLeavesBelow(level, foliageSetter, random, tree, foliagePos, currentRadius - 1, -2, doubleTrunk, this.hangingLeavesChance, this.hangingLeavesExtensionChance);
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    public int foliageHeight(final RandomSource random, final int treeHeight, final TreeFeature tree) {
        return this.height.sample(random);
    }

    @Override // net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
    protected boolean shouldSkipLocation(final RandomSource random, final int dx, final int y, final int dz, final int currentRadius, final boolean doubleTrunk) {
        if (y == -1 && ((dx == currentRadius || dz == currentRadius) && random.nextFloat() < this.wideBottomLayerHoleChance)) {
            return true;
        }
        boolean corner = dx == currentRadius && dz == currentRadius;
        boolean wideLayer = currentRadius > 2;
        return wideLayer ? corner || (dx + dz > (currentRadius * 2) - 2 && random.nextFloat() < this.cornerHoleChance) : corner && random.nextFloat() < this.cornerHoleChance;
    }
}
