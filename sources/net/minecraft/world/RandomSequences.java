package net.minecraft.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/* loaded from: client (1).jar:net/minecraft/world/RandomSequences.class */
public class RandomSequences extends SavedData {
    public static final Codec<RandomSequences> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(Codec.INT.fieldOf("salt").forGetter((v0) -> {
            return v0.salt();
        }), Codec.BOOL.optionalFieldOf("include_world_seed", true).forGetter((v0) -> {
            return v0.includeWorldSeed();
        }), Codec.BOOL.optionalFieldOf("include_sequence_id", true).forGetter((v0) -> {
            return v0.includeSequenceId();
        }), Codec.unboundedMap(Identifier.CODEC, RandomSequence.CODEC).fieldOf("sequences").forGetter(rs -> {
            return rs.sequences;
        })).apply(i, (v1, v2, v3, v4) -> {
            return new RandomSequences(v1, v2, v3, v4);
        });
    });
    public static final SavedDataType<RandomSequences> TYPE = new SavedDataType<>(Identifier.withDefaultNamespace("random_sequences"), RandomSequences::new, CODEC, DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES);
    private int salt;
    private boolean includeWorldSeed;
    private boolean includeSequenceId;
    private final Map<Identifier, RandomSequence> sequences;

    public RandomSequences() {
        this.includeWorldSeed = true;
        this.includeSequenceId = true;
        this.sequences = new Object2ObjectOpenHashMap();
    }

    private RandomSequences(final int salt, final boolean includeWorldSeed, final boolean includeSequenceId, final Map<Identifier, RandomSequence> sequences) {
        this.includeWorldSeed = true;
        this.includeSequenceId = true;
        this.sequences = new Object2ObjectOpenHashMap();
        this.salt = salt;
        this.includeWorldSeed = includeWorldSeed;
        this.includeSequenceId = includeSequenceId;
        this.sequences.putAll(sequences);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/RandomSequences$DirtyMarkingRandomSource.class */
    public class DirtyMarkingRandomSource implements RandomSource {
        private final RandomSource random;
        final /* synthetic */ RandomSequences this$0;

        private DirtyMarkingRandomSource(final RandomSequences this$0, final RandomSource random) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.random = random;
        }

        @Override // net.minecraft.util.RandomSource
        public RandomSource fork() {
            this.this$0.setDirty();
            return this.random.fork();
        }

        @Override // net.minecraft.util.RandomSource
        public PositionalRandomFactory forkPositional() {
            this.this$0.setDirty();
            return this.random.forkPositional();
        }

        @Override // net.minecraft.util.RandomSource
        public void setSeed(final long seed) {
            this.this$0.setDirty();
            this.random.setSeed(seed);
        }

        @Override // net.minecraft.util.RandomSource
        public int nextInt() {
            this.this$0.setDirty();
            return this.random.nextInt();
        }

        @Override // net.minecraft.util.RandomSource
        public int nextInt(final int bound) {
            this.this$0.setDirty();
            return this.random.nextInt(bound);
        }

        @Override // net.minecraft.util.RandomSource
        public long nextLong() {
            this.this$0.setDirty();
            return this.random.nextLong();
        }

        @Override // net.minecraft.util.RandomSource
        public boolean nextBoolean() {
            this.this$0.setDirty();
            return this.random.nextBoolean();
        }

        @Override // net.minecraft.util.RandomSource
        public float nextFloat() {
            this.this$0.setDirty();
            return this.random.nextFloat();
        }

        @Override // net.minecraft.util.RandomSource
        public double nextDouble() {
            this.this$0.setDirty();
            return this.random.nextDouble();
        }

        @Override // net.minecraft.util.RandomSource
        public double nextGaussian() {
            this.this$0.setDirty();
            return this.random.nextGaussian();
        }

        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj instanceof DirtyMarkingRandomSource) {
                DirtyMarkingRandomSource other = (DirtyMarkingRandomSource) obj;
                return this.random.equals(other.random);
            }
            return false;
        }

        public int hashCode() {
            return Objects.hashCode(this.random);
        }
    }

    public RandomSource get(final Identifier key, final long worldSeed) {
        RandomSource random = this.sequences.computeIfAbsent(key, rl -> {
            return createSequence(rl, worldSeed);
        }).random();
        return new DirtyMarkingRandomSource(this, random);
    }

    private RandomSequence createSequence(final Identifier key, final long worldSeed) {
        return createSequence(key, worldSeed, this.salt, this.includeWorldSeed, this.includeSequenceId);
    }

    private RandomSequence createSequence(final Identifier key, final long worldSeed, final int salt, final boolean includeWorldSeed, final boolean includeSequenceId) {
        long seed = (includeWorldSeed ? worldSeed : 0L) ^ salt;
        return new RandomSequence(seed, includeSequenceId ? Optional.of(key) : Optional.empty());
    }

    public void forAllSequences(final BiConsumer<Identifier, RandomSequence> consumer) {
        this.sequences.forEach(consumer);
    }

    public void setSeedDefaults(final int salt, final boolean includeWorldSeed, final boolean includeSequenceId) {
        this.salt = salt;
        this.includeWorldSeed = includeWorldSeed;
        this.includeSequenceId = includeSequenceId;
    }

    public int clear() {
        int count = this.sequences.size();
        this.sequences.clear();
        return count;
    }

    public void reset(final Identifier id, final long worldSeed) {
        this.sequences.put(id, createSequence(id, worldSeed));
    }

    public void reset(final Identifier id, final long worldSeed, final int salt, final boolean includeWorldSeed, final boolean includeSequenceId) {
        this.sequences.put(id, createSequence(id, worldSeed, salt, includeWorldSeed, includeSequenceId));
    }

    private int salt() {
        return this.salt;
    }

    private boolean includeWorldSeed() {
        return this.includeWorldSeed;
    }

    private boolean includeSequenceId() {
        return this.includeSequenceId;
    }
}
