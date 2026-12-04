package net.minecraft.util;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.nbt.SnbtOperations;

/* loaded from: client (1).jar:net/minecraft/util/TriState.class */
public enum TriState implements StringRepresentable {
    TRUE(SnbtOperations.BUILTIN_TRUE),
    FALSE(SnbtOperations.BUILTIN_FALSE),
    DEFAULT("default");
    
    public static final Codec<TriState> CODEC = Codec.either(Codec.BOOL, StringRepresentable.fromEnum(TriState::values)).xmap(either -> {
        return (TriState) either.map((v0) -> {
            return from(v0);
        }, Function.identity());
    }, triState -> {
        switch (triState.ordinal()) {
            case 0:
                return Either.left(true);
            case 1:
                return Either.left(false);
            case 2:
                return Either.right(triState);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    });
    private final String name;

    TriState(final String name) {
        this.name = name;
    }

    public static TriState from(final boolean value) {
        return value ? TRUE : FALSE;
    }

    public boolean toBoolean(final boolean defaultValue) {
        switch (ordinal()) {
            case 0:
                return true;
            case 1:
                return false;
            default:
                return defaultValue;
        }
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
