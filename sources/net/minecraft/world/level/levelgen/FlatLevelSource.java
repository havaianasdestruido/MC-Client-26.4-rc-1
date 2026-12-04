package net.minecraft.world.level.levelgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/FlatLevelSource.class */
public class FlatLevelSource extends ChunkGenerator {
    public static final MapCodec<FlatLevelSource> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(FlatLevelGeneratorSettings.CODEC.fieldOf("settings").forGetter((v0) -> {
            return v0.settings();
        })).apply(i, i.stable(FlatLevelSource::new));
    });
    private final FlatLevelGeneratorSettings settings;

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public FlatLevelSource(final net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings r6) {
        /*
            r5 = this;
            r0 = r5
            net.minecraft.world.level.biome.FixedBiomeSource r1 = new net.minecraft.world.level.biome.FixedBiomeSource
            r2 = r1
            r3 = r6
            net.minecraft.core.Holder r3 = r3.getBiome()
            r2.<init>(r3)
            r2 = r6
            r3 = r2
            java.lang.Object r3 = java.util.Objects.requireNonNull(r3)
            void r2 = this::adjustGenerationSettings
            java.util.function.Function r2 = net.minecraft.util.Util.memoize(r2)
            r0.<init>(r1, r2)
            r0 = r5
            r1 = r6
            r0.settings = r1
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.FlatLevelSource.<init>(net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings):void");
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public ChunkGeneratorStructureState createState(final HolderLookup<StructureSet> structureSets, final RandomState randomState, final long levelSeed) {
        Stream<Holder<StructureSet>> structures = (Stream) this.settings.structureOverrides().map((v0) -> {
            return v0.stream();
        }).orElseGet(() -> {
            return structureSets.listElements().map(e -> {
                return e;
            });
        });
        return ChunkGeneratorStructureState.createForFlat(randomState, levelSeed, getOrigin(randomState), this.biomeSource, structures);
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public FlatLevelGeneratorSettings settings() {
        return this.settings;
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public int getSpawnHeight(final LevelHeightAccessor heightAccessor) {
        return heightAccessor.getMinY() + Math.min(heightAccessor.getHeight(), this.settings.getLayers().size());
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public CompletableFuture<ChunkAccess> buildTerrain(final ChunkAccess chunk, final Blender blender, final RandomState randomState, final StructureManager structureManager, final WorldGenRegion carverBiomeRegion, final Set<Holder<Biome>> possibleBiomes) {
        List<BlockState> layers = this.settings.getLayers();
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        for (int layerIndex = 0; layerIndex < Math.min(chunk.getHeight(), layers.size()); layerIndex++) {
            BlockState blockState = layers.get(layerIndex);
            if (blockState != null) {
                int y = chunk.getMinY() + layerIndex;
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        chunk.setBlockState(blockPos.set(x, y, z), blockState);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public NoiseColumn getBaseColumn(final int x, final int z, final LevelHeightAccessor heightAccessor, final RandomState randomState) {
        List<BlockState> layers = this.settings.getLayers();
        int minY = heightAccessor.getMinY();
        NoiseColumn noiseColumn = new NoiseColumn(minY, layers.size());
        for (int y = 0; y < layers.size(); y++) {
            BlockState block = layers.get(y);
            if (block != null && !block.isAir()) {
                if (block.getBlock() instanceof LiquidBlock) {
                    noiseColumn.setFluid(y + minY, block);
                } else {
                    noiseColumn.setSolid(y + minY);
                }
            }
        }
        return noiseColumn;
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public void addDebugScreenInfo(final BiConsumer<String, String> addFact, final RandomState randomState, final BlockPos feetPos, final SamplerContext samplerContext) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public void spawnOriginalMobs(final WorldGenRegion worldGenRegion) {
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public int getMinY() {
        return 0;
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public int getGenDepth() {
        return 384;
    }

    @Override // net.minecraft.world.level.chunk.ChunkGenerator
    public int getSeaLevel() {
        return -63;
    }
}
