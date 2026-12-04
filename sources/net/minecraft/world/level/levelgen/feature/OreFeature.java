package net.minecraft.world.level.levelgen.feature;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/OreFeature.class */
public class OreFeature extends AbstractOreFeature {
    public static final MapCodec<OreFeature> CODEC = makeCodec((v1, v2, v3) -> {
        return new OreFeature(v1, v2, v3);
    });
    private static final int STRIDE = 4;
    private static final int X_INDEX = 0;
    private static final int Y_INDEX = 1;
    private static final int Z_INDEX = 2;
    private static final int RADIUS_INDEX = 3;

    public OreFeature(final List<BlockReplacement> targetStates, final int size, final float discardChanceOnAirExposure) {
        super(targetStates, size, discardChanceOnAirExposure);
    }

    public OreFeature(final List<BlockReplacement> targetStates, final int size) {
        this(targetStates, size, 0.0f);
    }

    public OreFeature(final RuleTest target, final BlockState state, final int size) {
        this(List.of(new BlockReplacement(target, state)), size, 0.0f);
    }

    @Override // net.minecraft.world.level.levelgen.feature.AbstractOreFeature, net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<OreFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        float dir = random.nextFloat() * 3.1415927f;
        float spreadXY = this.size / 8.0f;
        int maxRadius = Mth.ceil((((this.size / 16.0f) * 2.0f) + 1.0f) / 2.0f);
        double x0 = origin.getX() + (Math.sin(dir) * spreadXY);
        double x1 = origin.getX() - (Math.sin(dir) * spreadXY);
        double z0 = origin.getZ() + (Math.cos(dir) * spreadXY);
        double z1 = origin.getZ() - (Math.cos(dir) * spreadXY);
        double y0 = (origin.getY() + random.nextInt(3)) - 2;
        double y1 = (origin.getY() + random.nextInt(3)) - 2;
        int xStart = (origin.getX() - Mth.ceil(spreadXY)) - maxRadius;
        int yStart = (origin.getY() - 2) - maxRadius;
        int zStart = (origin.getZ() - Mth.ceil(spreadXY)) - maxRadius;
        int sizeXZ = 2 * (Mth.ceil(spreadXY) + maxRadius);
        if (level.anyHeightMatches(Heightmap.Types.OCEAN_FLOOR_WG, xStart, zStart, (xStart + sizeXZ) - 1, (zStart + sizeXZ) - 1, yStart, Integer.MAX_VALUE)) {
            return doPlace(level, random, x0, x1, z0, z1, y0, y1, xStart, zStart, sizeXZ);
        }
        return false;
    }

    protected boolean doPlace(final WorldGenLevel level, final RandomSource random, final double x0, final double x1, final double z0, final double z1, final double y0, final double y1, final int xStart, final int zStart, final int sizeXZ) {
        int placed = 0;
        BlockPos.MutableBlockPos orePos = new BlockPos.MutableBlockPos();
        double[] data = new double[this.size * 4];
        double maxRadius = 0.0d;
        for (int i = 0; i < this.size; i++) {
            float step = i / this.size;
            double xx = Mth.lerp(step, x0, x1);
            double yy = Mth.lerp(step, y0, y1);
            double zz = Mth.lerp(step, z0, z1);
            double ss = (random.nextDouble() * this.size) / 16.0d;
            double r = (((Mth.sin(3.1415927f * step) + 1.0f) * ss) + 1.0d) / 2.0d;
            data[(i * 4) + 0] = xx;
            data[(i * 4) + 1] = yy;
            data[(i * 4) + 2] = zz;
            data[(i * 4) + 3] = r;
            maxRadius = Math.max(maxRadius, r);
        }
        double stepDist = Mth.length(x1 - x0, y1 - y0, z1 - z0) / this.size;
        for (int i2 = 0; i2 < this.size - 1; i2++) {
            if (data[(i2 * 4) + 3] > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double radius = data[(i2 * 4) + 3];
                int j = i2 + 1;
                while (true) {
                    if (j < this.size) {
                        double otherRadius = data[(j * 4) + 3];
                        if (otherRadius > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                            double dist = (j - i2) * stepDist;
                            double dr = radius - otherRadius;
                            if (dr * dr > dist * dist) {
                                if (dr > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                                    data[(j * 4) + 3] = -1.0d;
                                } else {
                                    data[(i2 * 4) + 3] = -1.0d;
                                    break;
                                }
                            }
                            if (dist > maxRadius) {
                                break;
                            }
                        }
                        j++;
                    }
                }
            }
        }
        int lowestAllowedY = level.getMinY();
        int highestAllowedY = level.getMaxY();
        int gridMaxX = (xStart + sizeXZ) - 1;
        int gridMaxZ = (zStart + sizeXZ) - 1;
        int[] columnMinY = new int[sizeXZ * sizeXZ];
        int[] columnMaxY = new int[sizeXZ * sizeXZ];
        Arrays.fill(columnMinY, Integer.MAX_VALUE);
        Arrays.fill(columnMaxY, (int) ChunkSkyLightSources.NEGATIVE_INFINITY);
        int touchedMinX = sizeXZ;
        int touchedMaxX = -1;
        int touchedMinZ = sizeXZ;
        int touchedMaxZ = -1;
        for (int i3 = 0; i3 < this.size; i3++) {
            double r2 = data[(i3 * 4) + 3];
            if (r2 >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double rSq = Mth.square(r2);
                double xx2 = data[(i3 * 4) + 0];
                double yy2 = data[(i3 * 4) + 1];
                double zz2 = data[(i3 * 4) + 2];
                int xMin = Math.max(Mth.floor(xx2 - r2), xStart);
                int zMin = Math.max(Mth.floor(zz2 - r2), zStart);
                int xMax = Math.clamp(Mth.floor(xx2 + r2), xMin, gridMaxX);
                int zMax = Math.clamp(Mth.floor(zz2 + r2), zMin, gridMaxZ);
                touchedMinX = Math.min(touchedMinX, xMin - xStart);
                touchedMaxX = Math.max(touchedMaxX, xMax - xStart);
                touchedMinZ = Math.min(touchedMinZ, zMin - zStart);
                touchedMaxZ = Math.max(touchedMaxZ, zMax - zStart);
                for (int x = xMin; x <= xMax; x++) {
                    double dx = (x + 0.5d) - xx2;
                    double remainingAfterXSqr = rSq - (dx * dx);
                    if (remainingAfterXSqr > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                        int rowOffset = ((x - xStart) * sizeXZ) - zStart;
                        for (int z = zMin; z <= zMax; z++) {
                            double dz = (z + 0.5d) - zz2;
                            double remainingSqr = remainingAfterXSqr - (dz * dz);
                            if (remainingSqr > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                                double halfSpan = Math.sqrt(remainingSqr);
                                int yLow = Math.max(Mth.floor((yy2 - 0.5d) - halfSpan) + 1, lowestAllowedY);
                                int yHigh = Math.min(Mth.ceil((yy2 - 0.5d) + halfSpan) - 1, highestAllowedY);
                                if (yLow <= yHigh) {
                                    int index = rowOffset + z;
                                    columnMinY[index] = Math.min(columnMinY[index], yLow);
                                    columnMaxY[index] = Math.max(columnMaxY[index], yHigh);
                                }
                            }
                        }
                    }
                }
            }
        }
        BulkSectionAccess sectionGetter = new BulkSectionAccess(level);
        try {
            Objects.requireNonNull(sectionGetter);
            Function<BlockPos, BlockState> getBlockState = this::getBlockState;
            SectionPos activeSection = null;
            LevelChunkSection section = null;
            for (int gridX = touchedMinX; gridX <= touchedMaxX; gridX++) {
                int x2 = xStart + gridX;
                int sectionRelativeX = SectionPos.sectionRelative(x2);
                int sectionX = SectionPos.blockToSectionCoord(x2);
                int rowOffset2 = gridX * sizeXZ;
                for (int gridZ = touchedMinZ; gridZ <= touchedMaxZ; gridZ++) {
                    int index2 = rowOffset2 + gridZ;
                    int yMin = columnMinY[index2];
                    if (yMin != Integer.MAX_VALUE) {
                        int yMax = columnMaxY[index2];
                        int z2 = zStart + gridZ;
                        int sectionRelativeZ = SectionPos.sectionRelative(z2);
                        int sectionZ = SectionPos.blockToSectionCoord(z2);
                        boolean canWriteWholeColumn = level.ensureCanWrite(orePos.set(x2, yMin, z2)) && (yMax == yMin || level.ensureCanWrite(orePos.set(x2, yMax, z2)));
                        for (int y = yMin; y <= yMax; y++) {
                            orePos.setY(y);
                            if (canWriteWholeColumn || level.ensureCanWrite(orePos)) {
                                int sectionY = SectionPos.blockToSectionCoord(y);
                                if (activeSection == null || activeSection.getX() != sectionX || activeSection.getY() != sectionY || activeSection.getZ() != sectionZ) {
                                    section = sectionGetter.getSection(orePos);
                                    activeSection = SectionPos.of(sectionX, sectionY, sectionZ);
                                }
                                if (section != null) {
                                    int sectionRelativeY = SectionPos.sectionRelative(y);
                                    BlockState blockState = section.getBlockState(sectionRelativeX, sectionRelativeY, sectionRelativeZ);
                                    Iterator<BlockReplacement> it = this.targetStates.iterator();
                                    while (true) {
                                        if (it.hasNext()) {
                                            BlockReplacement targetState = it.next();
                                            if (targetState.target().test(blockState, orePos, random)) {
                                                if (checkAirExposure(getBlockState, random, orePos)) {
                                                    section.setBlockState(sectionRelativeX, sectionRelativeY, sectionRelativeZ, targetState.state(), false);
                                                    placed++;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            sectionGetter.close();
            return placed > 0;
        } catch (Throwable th) {
            try {
                sectionGetter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }
}
