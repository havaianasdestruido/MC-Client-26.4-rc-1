package net.minecraft.world.level.biome;

import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;

/* loaded from: client (1).jar:net/minecraft/world/level/biome/CachedChunkBiomeResolver.class */
public class CachedChunkBiomeResolver implements BiomeResolver {
    private static final int QUART_PER_SECTION = 4;
    private static final int MARGIN = 1;
    private static final int SIZE = 6;
    private static final int X_OFFSET = 0;
    private static final int Y_OFFSET = 1;
    private static final int Z_OFFSET = 2;
    private static final int AXIS_COUNT = 3;
    private final Holder<Biome>[] noiseBiomes;
    private final double[] fiddle;
    private final int ySize;
    private final int minQuartX;
    private final int minQuartY;
    private final int minQuartZ;

    public CachedChunkBiomeResolver(final ChunkAccess chunk, final NoiseBiomeResolver noiseBiomeResolver, final long biomeZoomSeed) {
        this.minQuartX = QuartPos.fromSection(chunk.getPos().x()) - 1;
        this.minQuartY = QuartPos.fromSection(chunk.getMinSectionY()) - 1;
        this.minQuartZ = QuartPos.fromSection(chunk.getPos().z()) - 1;
        this.ySize = (chunk.getSectionsCount() * 4) + 2;
        this.noiseBiomes = new Holder[6 * this.ySize * 6];
        this.fiddle = new double[6 * this.ySize * 6 * 3];
        fill(noiseBiomeResolver, biomeZoomSeed);
    }

    public void fill(final NoiseBiomeResolver noiseBiomeResolver, final long seed) {
        for (int x = 0; x < 6; x++) {
            for (int z = 0; z < 6; z++) {
                for (int y = 0; y < this.ySize; y++) {
                    int index = getIndex(x, y, z);
                    int quartX = this.minQuartX + x;
                    int quartY = this.minQuartY + y;
                    int quartZ = this.minQuartZ + z;
                    this.noiseBiomes[index] = noiseBiomeResolver.getNoiseBiome(quartX, quartY, quartZ);
                    int fiddleIndex = getFiddleIndex(index);
                    long fiddleSeed = BiomeManager.prepareFiddleSeed(seed, quartX, quartY, quartZ);
                    this.fiddle[fiddleIndex + 0] = BiomeManager.getFiddle(fiddleSeed);
                    long fiddleSeed2 = BiomeManager.nextFiddleSeed(seed, fiddleSeed);
                    this.fiddle[fiddleIndex + 1] = BiomeManager.getFiddle(fiddleSeed2);
                    this.fiddle[fiddleIndex + 2] = BiomeManager.getFiddle(BiomeManager.nextFiddleSeed(seed, fiddleSeed2));
                }
            }
        }
    }

    private static int getFiddleIndex(final int index) {
        return 3 * index;
    }

    private int getIndex(final int quartX, final int quartY, final int quartZ) {
        return (((quartX * 6) + quartZ) * this.ySize) + quartY;
    }

    private Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ) {
        return this.noiseBiomes[getIndex(quartX, quartY, quartZ)];
    }

    @Override // net.minecraft.world.level.biome.BiomeResolver
    public PalettedContainer<Holder<Biome>> fillSection(final PalettedContainerRO<Holder<Biome>> biomes, final int minX, final int minY, final int minZ) {
        int minQuartYInSection = QuartPos.fromBlock(minY) - this.minQuartY;
        int biomeCount = countPossibleBiomesInSection(minQuartYInSection);
        Holder<Biome> noiseBiome = getNoiseBiome(1, minQuartYInSection, 1);
        PalettedContainer<Holder<Biome>> newBiomes = biomes.recreate(noiseBiome, Mth.ceillog2(biomeCount));
        if (biomeCount > 1) {
            fillUpscaledBiomes(newBiomes, minX, minY, minZ);
        }
        return newBiomes;
    }

    private int countPossibleBiomesInSection(final int minQuartYInSection) {
        ObjectArraySet objectArraySet = new ObjectArraySet(1);
        for (int x = 0; x < 6; x++) {
            for (int z = 0; z < 6; z++) {
                for (int y = 0; y < 6; y++) {
                    objectArraySet.add(getNoiseBiome(x, (minQuartYInSection + y) - 1, z));
                }
            }
        }
        return objectArraySet.size();
    }

    private void fillUpscaledBiomes(final PalettedContainer<Holder<Biome>> newBiomes, final int minX, final int minY, final int minZ) {
        int minQuartYBelowSection = (QuartPos.fromBlock(minY) - this.minQuartY) - 1;
        for (int quartX = 0; quartX < 5; quartX++) {
            int fromX = getInterpolationCellStart(quartX);
            int toX = getInterpolationCellEnd(quartX);
            for (int quartZ = 0; quartZ < 5; quartZ++) {
                int fromZ = getInterpolationCellStart(quartZ);
                int toZ = getInterpolationCellEnd(quartZ);
                for (int quartY = 0; quartY < 5; quartY++) {
                    int fromY = getInterpolationCellStart(quartY);
                    int toY = getInterpolationCellEnd(quartY);
                    if (isUniformCell(quartX, minQuartYBelowSection + quartY, quartZ)) {
                        newBiomes.fillUnchecked(fromX, fromY, fromZ, toX, toY, toZ, getNoiseBiome(quartX, minQuartYBelowSection + quartY, quartZ));
                    } else {
                        fillWithQuery(newBiomes, minX, minY, minZ, fromX, fromY, fromZ, toX, toZ, toY);
                    }
                }
            }
        }
    }

    private static int getInterpolationCellEnd(final int quart) {
        return Math.min(QuartPos.toBlock(quart) + 2, 16) - 1;
    }

    private static int getInterpolationCellStart(final int quart) {
        return Math.max(QuartPos.toBlock(quart) - 2, 0);
    }

    private boolean isUniformCell(final int quartX, final int quartY, final int quartZ) {
        Holder<Biome> firstBiome = getNoiseBiome(quartX, quartY, quartZ);
        return firstBiome.equals(getNoiseBiome(quartX, quartY, quartZ + 1)) && firstBiome.equals(getNoiseBiome(quartX, quartY + 1, quartZ)) && firstBiome.equals(getNoiseBiome(quartX, quartY + 1, quartZ + 1)) && firstBiome.equals(getNoiseBiome(quartX + 1, quartY, quartZ)) && firstBiome.equals(getNoiseBiome(quartX + 1, quartY, quartZ + 1)) && firstBiome.equals(getNoiseBiome(quartX + 1, quartY + 1, quartZ)) && firstBiome.equals(getNoiseBiome(quartX + 1, quartY + 1, quartZ + 1));
    }

    private void fillWithQuery(final PalettedContainer<Holder<Biome>> newBiomes, final int offsetX, final int offsetY, final int offsetZ, final int fromX, final int fromY, final int fromZ, final int toX, final int toZ, final int toY) {
        for (int x = fromX; x <= toX; x++) {
            for (int z = fromZ; z <= toZ; z++) {
                for (int y = fromY; y <= toY; y++) {
                    newBiomes.setUnchecked(x, y, z, getBiome(offsetX + x, offsetY + y, offsetZ + z));
                }
            }
        }
    }

    @Override // net.minecraft.world.level.biome.BiomeResolver
    public Holder<Biome> getBiome(final int x, final int y, final int z) {
        int absX = x - 2;
        int absY = y - 2;
        int absZ = z - 2;
        int parentX = (absX >> 2) - this.minQuartX;
        int parentY = (absY >> 2) - this.minQuartY;
        int parentZ = (absZ >> 2) - this.minQuartZ;
        double fractX = (absX & 3) / 4.0d;
        double fractY = (absY & 3) / 4.0d;
        double fractZ = (absZ & 3) / 4.0d;
        int minI = 0;
        double minFiddledDistance = Double.POSITIVE_INFINITY;
        for (int i = 0; i < 8; i++) {
            boolean xEven = (i & 4) == 0;
            boolean yEven = (i & 2) == 0;
            boolean zEven = (i & 1) == 0;
            int cornerX = xEven ? parentX : parentX + 1;
            int cornerY = yEven ? parentY : parentY + 1;
            int cornerZ = zEven ? parentZ : parentZ + 1;
            double distanceX = xEven ? fractX : fractX - 1.0d;
            double distanceY = yEven ? fractY : fractY - 1.0d;
            double distanceZ = zEven ? fractZ : fractZ - 1.0d;
            double next = getFiddledDistance(getIndex(cornerX, cornerY, cornerZ), distanceX, distanceY, distanceZ);
            if (minFiddledDistance > next) {
                minI = i;
                minFiddledDistance = next;
            }
        }
        int biomeX = (minI & 4) == 0 ? parentX : parentX + 1;
        int biomeY = (minI & 2) == 0 ? parentY : parentY + 1;
        int biomeZ = (minI & 1) == 0 ? parentZ : parentZ + 1;
        return getNoiseBiome(biomeX, biomeY, biomeZ);
    }

    private double getFiddledDistance(final int index, final double distanceX, final double distanceY, final double distanceZ) {
        int fiddleIndex = getFiddleIndex(index);
        return Mth.square(distanceX + this.fiddle[fiddleIndex + 0]) + Mth.square(distanceY + this.fiddle[fiddleIndex + 1]) + Mth.square(distanceZ + this.fiddle[fiddleIndex + 2]);
    }
}
