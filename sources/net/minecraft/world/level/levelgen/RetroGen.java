package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.BitSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.LongStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/RetroGen.class */
public final class RetroGen {
    private static final BitSet EMPTY = new BitSet(0);
    private static final Codec<BitSet> BITSET_CODEC = Codec.LONG_STREAM.xmap(longStream -> {
        return BitSet.valueOf(longStream.toArray());
    }, bitSet -> {
        return LongStream.of(bitSet.toLongArray());
    });
    private static final Codec<ChunkStatus> NON_EMPTY_CHUNK_STATUS = BuiltInRegistries.CHUNK_STATUS.byNameCodec().comapFlatMap(status -> {
        return status == ChunkStatus.EMPTY ? DataResult.error(() -> {
            return "target_status cannot be empty";
        }) : DataResult.success(status);
    }, Function.identity());
    public static final Codec<RetroGen> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(NON_EMPTY_CHUNK_STATUS.fieldOf("target_status").forGetter((v0) -> {
            return v0.targetStatus();
        }), NON_EMPTY_CHUNK_STATUS.listOf().fieldOf("statuses_to_rerun").forGetter((v0) -> {
            return v0.getStatusesToRerun();
        }), Codec.BOOL.optionalFieldOf("has_below_zero_retrogen", false).forGetter((v0) -> {
            return v0.hasBelowZeroRetroGen();
        }), BITSET_CODEC.lenientOptionalFieldOf("missing_bedrock").forGetter(b -> {
            return b.missingBedrock.isEmpty() ? Optional.empty() : Optional.of(b.missingBedrock);
        })).apply(i, (v1, v2, v3, v4) -> {
            return new RetroGen(v1, v2, v3, v4);
        });
    });
    public static final LevelHeightAccessor UPGRADE_HEIGHT_ACCESSOR = new LevelHeightAccessor() { // from class: net.minecraft.world.level.levelgen.RetroGen.1
        @Override // net.minecraft.world.level.LevelHeightAccessor
        public int getHeight() {
            return 64;
        }

        @Override // net.minecraft.world.level.LevelHeightAccessor
        public int getMinY() {
            return -64;
        }
    };
    private final ChunkStatus targetStatus;
    private final BitSet missingBedrock;
    private final List<ChunkStatus> statusesToRerun;
    private final boolean hasBelowZeroRetroGen;

    private RetroGen(final ChunkStatus targetStatus, final List<ChunkStatus> statusesToRerun, final boolean hasBelowZeroRetroGen, final Optional<BitSet> missingBedrock) {
        this.targetStatus = targetStatus;
        this.missingBedrock = missingBedrock.orElse(EMPTY);
        this.statusesToRerun = statusesToRerun;
        this.hasBelowZeroRetroGen = hasBelowZeroRetroGen;
    }

    public static void replaceOldBedrock(final ProtoChunk chunk) {
        BlockPos.betweenClosed(0, 0, 0, 15, 4, 15).forEach(pos -> {
            if (chunk.getBlockState(pos).is((BlockState) Blocks.BEDROCK)) {
                chunk.setBlockState(pos, Blocks.DEEPSLATE.defaultBlockState());
            }
        });
    }

    public void applyBedrockMask(final ProtoChunk chunk) {
        LevelHeightAccessor heightAccessor = chunk.getHeightAccessorForGeneration();
        int minY = heightAccessor.getMinY();
        int maxY = heightAccessor.getMaxY();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (hasBedrockHole(x, z)) {
                    BlockPos.betweenClosed(x, minY, z, x, maxY, z).forEach(pos -> {
                        chunk.setBlockState(pos, Blocks.AIR.defaultBlockState());
                    });
                }
            }
        }
    }

    public ChunkStatus targetStatus() {
        return this.targetStatus;
    }

    public ChunkStatus getNextStatus(ChunkStatus status) {
        while (!status.isOrAfter(this.targetStatus)) {
            ChunkStatus nextStatus = status.getNext();
            if (nextStatus == null) {
                return status;
            }
            if (!this.statusesToRerun.contains(nextStatus)) {
                status = nextStatus;
            } else {
                return status;
            }
        }
        return this.targetStatus;
    }

    private List<ChunkStatus> getStatusesToRerun() {
        return this.statusesToRerun;
    }

    public boolean hasBedrockHoles() {
        return !this.missingBedrock.isEmpty();
    }

    public boolean hasBedrockHole(final int x, final int z) {
        return this.missingBedrock.get(((z & 15) * 16) + (x & 15));
    }

    public static NoiseBiomeResolver getBiomeResolver(final NoiseBiomeResolver noiseBiomeResolver, final ProtoChunk protoChunk) {
        if (!protoChunk.isUpgrading()) {
            return noiseBiomeResolver;
        }
        NoiseBiomeResolver oldBiomeResolver = protoChunk.getNoiseBiomeChunk();
        if (oldBiomeResolver == null) {
            return noiseBiomeResolver;
        }
        return quartX, quartY, quartZ -> {
            Holder<Biome> noiseBiome = noiseBiomeResolver.getNoiseBiome(quartX, quartY, quartZ);
            if (noiseBiome.is(BiomeTags.GENERATED_IN_BELOW_ZERO_RETROGEN)) {
                return noiseBiome;
            }
            return oldBiomeResolver.getNoiseBiome(quartX, 0, quartZ);
        };
    }

    public boolean keepsLight() {
        return this.targetStatus.isOrAfter(ChunkStatus.INITIALIZE_LIGHT) && !this.statusesToRerun.contains(ChunkStatus.INITIALIZE_LIGHT);
    }

    private boolean hasBelowZeroRetroGen() {
        return this.hasBelowZeroRetroGen;
    }

    public String toString() {
        return "RetroGen{targetStatus=" + String.valueOf(this.targetStatus) + ", missingBedrock=" + String.valueOf(this.missingBedrock) + ", statusesToRerun=" + String.valueOf(this.statusesToRerun) + ", hasBelowZeroRetroGen=" + this.hasBelowZeroRetroGen + "}";
    }
}
