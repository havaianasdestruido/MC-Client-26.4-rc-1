package net.minecraft.world.entity.player;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/entity/player/PlayerModelType.class */
public enum PlayerModelType implements StringRepresentable {
    SLIM("slim", "slim"),
    WIDE("wide", "default");
    
    public static final Codec<PlayerModelType> CODEC = StringRepresentable.fromEnum(PlayerModelType::values);
    private static final Function<String, PlayerModelType> NAME_LOOKUP = StringRepresentable.createNameLookup(values(), e -> {
        return e.legacyServicesId;
    });
    public static final StreamCodec<ByteBuf, PlayerModelType> STREAM_CODEC = ByteBufCodecs.BOOL.map(slim -> {
        return slim.booleanValue() ? SLIM : WIDE;
    }, type -> {
        return Boolean.valueOf(type == SLIM);
    });
    private final String id;
    private final String legacyServicesId;

    PlayerModelType(final String id, final String legacyServicesId) {
        this.id = id;
        this.legacyServicesId = legacyServicesId;
    }

    public static PlayerModelType byLegacyServicesName(final String name) {
        return (PlayerModelType) Objects.requireNonNullElse(NAME_LOOKUP.apply(name), WIDE);
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.id;
    }
}
