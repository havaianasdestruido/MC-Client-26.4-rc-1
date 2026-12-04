package net.minecraft.world.level.chunk;

import net.minecraft.core.IdMap;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.Configuration;
import net.minecraft.world.level.chunk.Palette;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/Strategy.class */
public abstract class Strategy<T> {
    private static final Palette.Factory SINGLE_VALUE_PALETTE_FACTORY = SingleValuePalette::create;
    private static final Palette.Factory LINEAR_PALETTE_FACTORY = LinearPalette::create;
    private static final Palette.Factory HASHMAP_PALETTE_FACTORY = HashMapPalette::create;
    private static final Configuration ZERO_BITS = new Configuration.Simple(SINGLE_VALUE_PALETTE_FACTORY, 0);
    private static final Configuration ONE_BIT_LINEAR = new Configuration.Simple(LINEAR_PALETTE_FACTORY, 1);
    private static final Configuration TWO_BITS_LINEAR = new Configuration.Simple(LINEAR_PALETTE_FACTORY, 2);
    private static final Configuration THREE_BITS_LINEAR = new Configuration.Simple(LINEAR_PALETTE_FACTORY, 3);
    private static final Configuration FOUR_BITS_LINEAR = new Configuration.Simple(LINEAR_PALETTE_FACTORY, 4);
    private static final Configuration FIVE_BITS_HASHMAP = new Configuration.Simple(HASHMAP_PALETTE_FACTORY, 5);
    private static final Configuration SIX_BITS_HASHMAP = new Configuration.Simple(HASHMAP_PALETTE_FACTORY, 6);
    private static final Configuration SEVEN_BITS_HASHMAP = new Configuration.Simple(HASHMAP_PALETTE_FACTORY, 7);
    private static final Configuration EIGHT_BITS_HASHMAP = new Configuration.Simple(HASHMAP_PALETTE_FACTORY, 8);
    private final IdMap<T> globalMap;
    private final GlobalPalette<T> globalPalette;
    protected final int globalPaletteBitsInMemory;
    private final int bitsPerAxis;
    private final int entryCount;

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract Configuration getConfigurationForBitCount(int entryBits);

    private Strategy(final IdMap<T> globalMap, final int bitsPerAxis) {
        this.globalMap = globalMap;
        this.globalPalette = new GlobalPalette<>(globalMap);
        this.globalPaletteBitsInMemory = minimumBitsRequiredForDistinctValues(globalMap.size());
        this.bitsPerAxis = bitsPerAxis;
        this.entryCount = 1 << (bitsPerAxis * 3);
    }

    public static <T> Strategy<T> createForBlockStates(final IdMap<T> registry) {
        return new Strategy<T>(registry, 4) { // from class: net.minecraft.world.level.chunk.Strategy.1
            @Override // net.minecraft.world.level.chunk.Strategy
            public Configuration getConfigurationForBitCount(final int entryBits) {
                switch (entryBits) {
                    case 0:
                        return Strategy.ZERO_BITS;
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                        return Strategy.FOUR_BITS_LINEAR;
                    case 5:
                        return Strategy.FIVE_BITS_HASHMAP;
                    case 6:
                        return Strategy.SIX_BITS_HASHMAP;
                    case 7:
                        return Strategy.SEVEN_BITS_HASHMAP;
                    case 8:
                        return Strategy.EIGHT_BITS_HASHMAP;
                    default:
                        return new Configuration.Global(this.globalPaletteBitsInMemory, entryBits);
                }
            }
        };
    }

    public static <T> Strategy<T> createForNoiseBiomes(final IdMap<T> registry) {
        return new Strategy<T>(registry, 2) { // from class: net.minecraft.world.level.chunk.Strategy.2
            @Override // net.minecraft.world.level.chunk.Strategy
            public Configuration getConfigurationForBitCount(final int entryBits) {
                switch (entryBits) {
                    case 0:
                        return Strategy.ZERO_BITS;
                    case 1:
                        return Strategy.ONE_BIT_LINEAR;
                    case 2:
                        return Strategy.TWO_BITS_LINEAR;
                    case 3:
                        return Strategy.THREE_BITS_LINEAR;
                    default:
                        return new Configuration.Global(this.globalPaletteBitsInMemory, entryBits);
                }
            }
        };
    }

    public static <T> Strategy<T> createForBiomes(final IdMap<T> registry) {
        return new Strategy<T>(registry, 4) { // from class: net.minecraft.world.level.chunk.Strategy.3
            @Override // net.minecraft.world.level.chunk.Strategy
            public Configuration getConfigurationForBitCount(final int entryBits) {
                switch (entryBits) {
                    case 0:
                        return Strategy.ZERO_BITS;
                    case 1:
                        return Strategy.ONE_BIT_LINEAR;
                    case 2:
                        return Strategy.TWO_BITS_LINEAR;
                    case 3:
                        return Strategy.THREE_BITS_LINEAR;
                    case 4:
                        return Strategy.FOUR_BITS_LINEAR;
                    case 5:
                        return Strategy.FIVE_BITS_HASHMAP;
                    case 6:
                        return Strategy.SIX_BITS_HASHMAP;
                    case 7:
                        return Strategy.SEVEN_BITS_HASHMAP;
                    case 8:
                        return Strategy.EIGHT_BITS_HASHMAP;
                    default:
                        return new Configuration.Global(this.globalPaletteBitsInMemory, entryBits);
                }
            }
        };
    }

    public int entryCount() {
        return this.entryCount;
    }

    public int countPerAxis() {
        return 1 << this.bitsPerAxis;
    }

    public int getIndex(final int x, final int y, final int z) {
        return (((y << this.bitsPerAxis) | z) << this.bitsPerAxis) | x;
    }

    public IdMap<T> globalMap() {
        return this.globalMap;
    }

    public GlobalPalette<T> globalPalette() {
        return this.globalPalette;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Configuration getConfigurationForPaletteSize(final int paletteSize) {
        int bits = minimumBitsRequiredForDistinctValues(paletteSize);
        return getConfigurationForBitCount(bits);
    }

    private static int minimumBitsRequiredForDistinctValues(final int count) {
        return Mth.ceillog2(count);
    }
}
