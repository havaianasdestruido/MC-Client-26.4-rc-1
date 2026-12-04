package net.minecraft.server.permissions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/server/permissions/PermissionLevel.class */
public enum PermissionLevel implements StringRepresentable {
    ALL("all", 0),
    MODERATORS("moderators", 1),
    GAMEMASTERS("gamemasters", 2),
    ADMINS("admins", 3),
    OWNERS("owners", 4);
    
    public static final Codec<PermissionLevel> CODEC = StringRepresentable.fromEnum(PermissionLevel::values);
    private static final IntFunction<PermissionLevel> BY_ID = ByIdMap.continuous(level -> {
        return level.id;
    }, values(), ByIdMap.OutOfBoundsStrategy.CLAMP);
    public static final Codec<PermissionLevel> INT_CODEC;
    private final String name;
    private final int id;

    static {
        PrimitiveCodec primitiveCodec = Codec.INT;
        IntFunction<PermissionLevel> intFunction = BY_ID;
        Objects.requireNonNull(intFunction);
        INT_CODEC = primitiveCodec.xmap((v1) -> {
            return r1.apply(v1);
        }, level -> {
            return Integer.valueOf(level.id);
        });
    }

    PermissionLevel(final String name, final int id) {
        this.name = name;
        this.id = id;
    }

    public boolean isEqualOrHigherThan(final PermissionLevel other) {
        return this.id >= other.id;
    }

    public static PermissionLevel byId(final int level) {
        return BY_ID.apply(level);
    }

    public int id() {
        return this.id;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
