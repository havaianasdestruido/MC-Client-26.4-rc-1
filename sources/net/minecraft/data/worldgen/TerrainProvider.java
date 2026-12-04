package net.minecraft.data.worldgen;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.util.BoundedFloatFunction;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/data/worldgen/TerrainProvider.class */
public class TerrainProvider {
    private static final float DEEP_OCEAN_CONTINENTALNESS = -0.51f;
    private static final float OCEAN_CONTINENTALNESS = -0.4f;
    private static final float PLAINS_CONTINENTALNESS = 0.1f;
    private static final float BEACH_CONTINENTALNESS = -0.15f;
    private static final Float2FloatFunction NO_TRANSFORM = Float2FloatFunction.identity();
    private static final Float2FloatFunction AMPLIFIED_OFFSET = offset -> {
        return offset < 0.0f ? offset : offset * 2.0f;
    };
    private static final Float2FloatFunction AMPLIFIED_FACTOR = factor -> {
        return 1.25f - (6.25f / (factor + 5.0f));
    };
    private static final Float2FloatFunction AMPLIFIED_JAGGEDNESS = jaggedness -> {
        return jaggedness * 2.0f;
    };

    public static <I extends BoundedFloatFunction<?>> CubicSpline<I> overworldOffset(final I continents, final I erosion, final I ridges, final boolean amplified) {
        Float2FloatFunction offsetTransformer = amplified ? AMPLIFIED_OFFSET : NO_TRANSFORM;
        CubicSpline<I> beachSpline = buildErosionOffsetSpline(erosion, ridges, BEACH_CONTINENTALNESS, 0.0f, 0.0f, 0.1f, 0.0f, -0.03f, false, false, offsetTransformer);
        CubicSpline<I> lowSpline = buildErosionOffsetSpline(erosion, ridges, -0.1f, 0.03f, 0.1f, 0.1f, 0.01f, -0.03f, false, false, offsetTransformer);
        CubicSpline<I> midSpline = buildErosionOffsetSpline(erosion, ridges, -0.1f, 0.03f, 0.1f, 0.7f, 0.01f, -0.03f, true, true, offsetTransformer);
        CubicSpline<I> highSpline = buildErosionOffsetSpline(erosion, ridges, -0.05f, 0.03f, 0.1f, 1.0f, 0.01f, 0.01f, true, true, offsetTransformer);
        return CubicSpline.builder(continents, offsetTransformer).addPoint(-1.1f, 0.044f).addPoint(-1.02f, -0.2222f).addPoint((float) DEEP_OCEAN_CONTINENTALNESS, -0.2222f).addPoint(-0.44f, -0.12f).addPoint(-0.18f, -0.12f).addPoint(-0.16f, beachSpline).addPoint((float) BEACH_CONTINENTALNESS, beachSpline).addPoint(-0.1f, lowSpline).addPoint(0.25f, midSpline).addPoint(1.0f, highSpline).build();
    }

    public static <I extends BoundedFloatFunction<?>> CubicSpline<I> overworldFactor(final I continents, final I erosion, final I weirdness, final I ridges, final boolean amplified) {
        Float2FloatFunction factorTransformer = amplified ? AMPLIFIED_FACTOR : NO_TRANSFORM;
        return CubicSpline.builder(continents, NO_TRANSFORM).addPoint(-0.19f, 3.95f).addPoint((float) BEACH_CONTINENTALNESS, getErosionFactor(erosion, weirdness, ridges, 6.25f, true, NO_TRANSFORM)).addPoint(-0.1f, getErosionFactor(erosion, weirdness, ridges, 5.47f, true, factorTransformer)).addPoint(0.03f, getErosionFactor(erosion, weirdness, ridges, 5.08f, true, factorTransformer)).addPoint(0.06f, getErosionFactor(erosion, weirdness, ridges, 4.69f, false, factorTransformer)).build();
    }

    public static <I extends BoundedFloatFunction<?>> CubicSpline<I> overworldJaggedness(final I continents, final I erosion, final I weirdness, final I ridges, final boolean amplified) {
        Float2FloatFunction jaggednessTransformer = amplified ? AMPLIFIED_JAGGEDNESS : NO_TRANSFORM;
        return CubicSpline.builder(continents, jaggednessTransformer).addPoint(-0.11f, 0.0f).addPoint(0.03f, buildErosionJaggednessSpline(erosion, weirdness, ridges, 1.0f, 0.5f, 0.0f, 0.0f, jaggednessTransformer)).addPoint(0.65f, buildErosionJaggednessSpline(erosion, weirdness, ridges, 1.0f, 1.0f, 1.0f, 0.0f, jaggednessTransformer)).build();
    }

    private static <I extends BoundedFloatFunction<?>> CubicSpline<I> buildErosionJaggednessSpline(final I erosion, final I weirdness, final I ridges, final float jaggednessFactorAtPeakRidgeAndErosionIndex0, final float jaggednessFactorAtPeakRidgeAndErosionIndex1, final float jaggednessFactorAtHighRidgeAndErosionIndex0, final float jaggednessFactorAtHighRidgeAndErosionIndex1, final Float2FloatFunction jaggednessTransformer) {
        CubicSpline<I> ridgeJaggednessSplineAtErosion0 = buildRidgeJaggednessSpline(weirdness, ridges, jaggednessFactorAtPeakRidgeAndErosionIndex0, jaggednessFactorAtHighRidgeAndErosionIndex0, jaggednessTransformer);
        CubicSpline<I> ridgeJaggednessSplineAtErosion1 = buildRidgeJaggednessSpline(weirdness, ridges, jaggednessFactorAtPeakRidgeAndErosionIndex1, jaggednessFactorAtHighRidgeAndErosionIndex1, jaggednessTransformer);
        return CubicSpline.builder(erosion, jaggednessTransformer).addPoint(-1.0f, ridgeJaggednessSplineAtErosion0).addPoint(-0.78f, ridgeJaggednessSplineAtErosion1).addPoint(-0.5775f, ridgeJaggednessSplineAtErosion1).addPoint(-0.375f, 0.0f).build();
    }

    public static float peaksAndValleys(final float weirdness) {
        return (-(Math.abs(Math.abs(weirdness) - 0.6666667f) - 0.33333334f)) * 3.0f;
    }

    private static <I extends BoundedFloatFunction<?>> CubicSpline<I> buildRidgeJaggednessSpline(final I weirdness, final I ridges, final float jaggednessFactorAtPeakRidge, final float jaggednessFactorAtHighRidge, final Float2FloatFunction jaggednessTransformer) {
        float highSliceStart = peaksAndValleys(0.4f);
        float highSliceEnd = peaksAndValleys(0.56666666f);
        float highSliceMiddle = (highSliceStart + highSliceEnd) / 2.0f;
        CubicSpline.Builder<I> ridgeSpline = CubicSpline.builder(ridges, jaggednessTransformer);
        ridgeSpline.addPoint(highSliceStart, 0.0f);
        if (jaggednessFactorAtHighRidge > 0.0f) {
            ridgeSpline.addPoint(highSliceMiddle, buildWeirdnessJaggednessSpline(weirdness, jaggednessFactorAtHighRidge, jaggednessTransformer));
        } else {
            ridgeSpline.addPoint(highSliceMiddle, 0.0f);
        }
        if (jaggednessFactorAtPeakRidge > 0.0f) {
            ridgeSpline.addPoint(1.0f, buildWeirdnessJaggednessSpline(weirdness, jaggednessFactorAtPeakRidge, jaggednessTransformer));
        } else {
            ridgeSpline.addPoint(1.0f, 0.0f);
        }
        return ridgeSpline.build();
    }

    private static <I extends BoundedFloatFunction<?>> CubicSpline<I> buildWeirdnessJaggednessSpline(final I weirdness, final float jaggednessFactor, final Float2FloatFunction jaggednessTransformer) {
        float maxJaggednessAtNegativeWeirdness = 0.63f * jaggednessFactor;
        float maxJaggednessAtPositiveWeirdness = 0.3f * jaggednessFactor;
        return CubicSpline.builder(weirdness, jaggednessTransformer).addPoint(-0.01f, maxJaggednessAtNegativeWeirdness).addPoint(0.01f, maxJaggednessAtPositiveWeirdness).build();
    }

    private static <I extends BoundedFloatFunction<?>> CubicSpline<I> getErosionFactor(final I erosion, final I weirdness, final I ridges, final float baseValue, final boolean shatteredTerrain, final Float2FloatFunction factorTransformer) {
        CubicSpline<I> baseSpline = CubicSpline.builder(weirdness, factorTransformer).addPoint(-0.2f, 6.3f).addPoint(0.2f, baseValue).build();
        CubicSpline.Builder<I> erosionPoints = CubicSpline.builder(erosion, factorTransformer).addPoint(-0.6f, baseSpline).addPoint(-0.5f, CubicSpline.builder(weirdness, factorTransformer).addPoint(-0.05f, 6.3f).addPoint(0.05f, 2.67f).build()).addPoint(-0.35f, baseSpline).addPoint(-0.25f, baseSpline).addPoint(-0.1f, CubicSpline.builder(weirdness, factorTransformer).addPoint(-0.05f, 2.67f).addPoint(0.05f, 6.3f).build()).addPoint(0.03f, baseSpline);
        if (shatteredTerrain) {
            CubicSpline<I> weirdnessShattered = CubicSpline.builder(weirdness, factorTransformer).addPoint(0.0f, baseValue).addPoint(0.1f, 0.625f).build();
            CubicSpline<I> ridgesShattered = CubicSpline.builder(ridges, factorTransformer).addPoint(-0.9f, baseValue).addPoint(-0.69f, weirdnessShattered).build();
            erosionPoints.addPoint(0.35f, baseValue).addPoint(0.45f, ridgesShattered).addPoint(0.55f, ridgesShattered).addPoint(0.62f, baseValue);
        } else {
            CubicSpline<I> extremeHillsTerrainFromMidSliceAndUp = CubicSpline.builder(ridges, factorTransformer).addPoint(-0.7f, baseSpline).addPoint((float) BEACH_CONTINENTALNESS, 1.37f).build();
            CubicSpline<I> extra3dNoiseOnPeaksOnly = CubicSpline.builder(ridges, factorTransformer).addPoint(0.45f, baseSpline).addPoint(0.7f, 1.56f).build();
            erosionPoints.addPoint(0.05f, extra3dNoiseOnPeaksOnly).addPoint(0.4f, extra3dNoiseOnPeaksOnly).addPoint(0.45f, extremeHillsTerrainFromMidSliceAndUp).addPoint(0.55f, extremeHillsTerrainFromMidSliceAndUp).addPoint(0.58f, baseValue);
        }
        return erosionPoints.build();
    }

    private static float calculateSlope(final float y1, final float y2, final float x1, final float x2) {
        return (y2 - y1) / (x2 - x1);
    }

    private static <I extends BoundedFloatFunction<?>> CubicSpline<I> buildMountainRidgeSplineWithPoints(final I ridges, final float modulation, final boolean saddle, final Float2FloatFunction offsetTransformer) {
        CubicSpline.Builder<I> build = CubicSpline.builder(ridges, offsetTransformer);
        float minPointContinentalness = mountainContinentalness(-1.0f, modulation, -0.7f);
        float maxPointContinentalness = mountainContinentalness(1.0f, modulation, -0.7f);
        float ridgeZeroPoint = calculateMountainRidgeZeroContinentalnessPoint(modulation);
        if (-0.65f < ridgeZeroPoint && ridgeZeroPoint < 1.0f) {
            float afterRiverThresholdContinentalness = mountainContinentalness(-0.65f, modulation, -0.7f);
            float beforeRiverThresholdContinentalness = mountainContinentalness(-0.75f, modulation, -0.7f);
            float minPointDerivative = calculateSlope(minPointContinentalness, beforeRiverThresholdContinentalness, -1.0f, -0.75f);
            build.addPoint(-1.0f, minPointContinentalness, minPointDerivative);
            build.addPoint(-0.75f, beforeRiverThresholdContinentalness);
            build.addPoint(-0.65f, afterRiverThresholdContinentalness);
            float ridgeZeroPointContinentalness = mountainContinentalness(ridgeZeroPoint, modulation, -0.7f);
            float maxPointDerivative = calculateSlope(ridgeZeroPointContinentalness, maxPointContinentalness, ridgeZeroPoint, 1.0f);
            build.addPoint(ridgeZeroPoint - 0.01f, ridgeZeroPointContinentalness);
            build.addPoint(ridgeZeroPoint, ridgeZeroPointContinentalness, maxPointDerivative);
            build.addPoint(1.0f, maxPointContinentalness, maxPointDerivative);
        } else {
            float simpleDerivative = calculateSlope(minPointContinentalness, maxPointContinentalness, -1.0f, 1.0f);
            if (saddle) {
                build.addPoint(-1.0f, Math.max(0.2f, minPointContinentalness));
                build.addPoint(0.0f, Mth.lerp(0.5f, minPointContinentalness, maxPointContinentalness), simpleDerivative);
            } else {
                build.addPoint(-1.0f, minPointContinentalness, simpleDerivative);
            }
            build.addPoint(1.0f, maxPointContinentalness, simpleDerivative);
        }
        return build.build();
    }

    private static float mountainContinentalness(final float ridge, final float modulation, final float allowRiversBelow) {
        float ridgeSlope = 1.0f - ((1.0f - modulation) * 0.5f);
        float ridgeIntersect = 0.5f * (1.0f - modulation);
        float adjustedRidgeHeight = (ridge + 1.17f) * 0.46082947f;
        float continentalness = (adjustedRidgeHeight * ridgeSlope) - ridgeIntersect;
        if (ridge < allowRiversBelow) {
            return Math.max(continentalness, -0.2222f);
        }
        return Math.max(continentalness, 0.0f);
    }

    private static float calculateMountainRidgeZeroContinentalnessPoint(final float modulation) {
        float ridgeSlope = 1.0f - ((1.0f - modulation) * 0.5f);
        float ridgeIntersect = 0.5f * (1.0f - modulation);
        return (ridgeIntersect / (0.46082947f * ridgeSlope)) - 1.17f;
    }

    public static <I extends BoundedFloatFunction<?>> CubicSpline<I> buildErosionOffsetSpline(final I erosion, final I ridges, final float lowValley, final float hill, final float tallHill, final float mountainFactor, final float plain, final float swamp, final boolean includeExtremeHills, final boolean saddle, final Float2FloatFunction offsetTransformer) {
        CubicSpline<I> veryLowErosionMountains = buildMountainRidgeSplineWithPoints(ridges, Mth.lerp(mountainFactor, 0.6f, 1.5f), saddle, offsetTransformer);
        CubicSpline<I> lowErosionMountains = buildMountainRidgeSplineWithPoints(ridges, Mth.lerp(mountainFactor, 0.6f, 1.0f), saddle, offsetTransformer);
        CubicSpline<I> mountains = buildMountainRidgeSplineWithPoints(ridges, mountainFactor, saddle, offsetTransformer);
        CubicSpline<I> widePlateau = ridgeSpline(ridges, lowValley - 0.15f, 0.5f * mountainFactor, Mth.lerp(0.5f, 0.5f, 0.5f) * mountainFactor, 0.5f * mountainFactor, 0.6f * mountainFactor, 0.5f, offsetTransformer);
        CubicSpline<I> narrowPlateau = ridgeSpline(ridges, lowValley, plain * mountainFactor, hill * mountainFactor, 0.5f * mountainFactor, 0.6f * mountainFactor, 0.5f, offsetTransformer);
        CubicSpline<I> plains = ridgeSpline(ridges, lowValley, plain, plain, hill, tallHill, 0.5f, offsetTransformer);
        CubicSpline<I> plainsFarInland = ridgeSpline(ridges, lowValley, plain, plain, hill, tallHill, 0.5f, offsetTransformer);
        CubicSpline<I> extremeHills = CubicSpline.builder(ridges, offsetTransformer).addPoint(-1.0f, lowValley).addPoint((float) OCEAN_CONTINENTALNESS, plains).addPoint(0.0f, tallHill + 0.07f).build();
        CubicSpline<I> swamps = ridgeSpline(ridges, -0.02f, swamp, swamp, hill, tallHill, 0.0f, offsetTransformer);
        CubicSpline.Builder<I> builder = CubicSpline.builder(erosion, offsetTransformer).addPoint(-0.85f, veryLowErosionMountains).addPoint(-0.7f, lowErosionMountains).addPoint((float) OCEAN_CONTINENTALNESS, mountains).addPoint(-0.35f, widePlateau).addPoint(-0.1f, narrowPlateau).addPoint(0.2f, plains);
        if (includeExtremeHills) {
            builder.addPoint(0.4f, plainsFarInland).addPoint(0.45f, extremeHills).addPoint(0.55f, extremeHills).addPoint(0.58f, plainsFarInland);
        }
        builder.addPoint(0.7f, swamps);
        return builder.build();
    }

    private static <I extends BoundedFloatFunction<?>> CubicSpline<I> ridgeSpline(final I ridges, final float valley, final float low, final float mid, final float high, final float peaks, final float minValleySteepness, final Float2FloatFunction offsetTransformer) {
        float d1 = Math.max(0.5f * (low - valley), minValleySteepness);
        float d2 = 5.0f * (mid - low);
        return CubicSpline.builder(ridges, offsetTransformer).addPoint(-1.0f, valley, d1).addPoint((float) OCEAN_CONTINENTALNESS, low, Math.min(d1, d2)).addPoint(0.0f, mid, d2).addPoint(0.4f, high, 2.0f * (high - mid)).addPoint(1.0f, peaks, 0.7f * (peaks - high)).build();
    }
}
