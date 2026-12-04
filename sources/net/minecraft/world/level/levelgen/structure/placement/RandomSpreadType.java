package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.Codec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/placement/RandomSpreadType.class */
public enum RandomSpreadType implements StringRepresentable {
    LINEAR("linear"),
    TRIANGULAR("triangular");
    
    public static final Codec<RandomSpreadType> CODEC = StringRepresentable.fromEnum(RandomSpreadType::values);
    private final String id;

    RandomSpreadType(final String id) {
        this.id = id;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.id;
    }

    public int evaluate(final RandomSource random, final int limit) {
        switch (ordinal()) {
            case 0:
                return random.nextInt(limit);
            case 1:
                return (random.nextInt(limit) + random.nextInt(limit)) / 2;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
