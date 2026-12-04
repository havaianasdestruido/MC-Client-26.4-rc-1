package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import java.util.stream.LongStream;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.RandomSupport;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Xoroshiro128PlusPlus.class */
public class Xoroshiro128PlusPlus {
    private long seedLo;
    private long seedHi;
    public static final Codec<Xoroshiro128PlusPlus> CODEC = Codec.LONG_STREAM.comapFlatMap(seed -> {
        return Util.fixedSize(seed, 2).map(longs -> {
            return new Xoroshiro128PlusPlus(longs[0], longs[1]);
        });
    }, r -> {
        return LongStream.of(r.seedLo, r.seedHi);
    });

    public Xoroshiro128PlusPlus(final RandomSupport.Seed128bit seed) {
        this(seed.seedLo(), seed.seedHi());
    }

    public Xoroshiro128PlusPlus(final long seedLo, final long seedHi) {
        this.seedLo = seedLo;
        this.seedHi = seedHi;
        if ((this.seedLo | this.seedHi) == 0) {
            this.seedLo = RandomSupport.GOLDEN_RATIO_64;
            this.seedHi = RandomSupport.SILVER_RATIO_64;
        }
    }

    public long nextLong() {
        long s0 = this.seedLo;
        long s1 = this.seedHi;
        long result = Long.rotateLeft(s0 + s1, 17) + s0;
        long s12 = s1 ^ s0;
        this.seedLo = (Long.rotateLeft(s0, 49) ^ s12) ^ (s12 << 21);
        this.seedHi = Long.rotateLeft(s12, 28);
        return result;
    }
}
