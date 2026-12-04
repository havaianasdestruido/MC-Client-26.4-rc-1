package net.minecraft.world.entity.animal.golem;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/golem/CopperGolemState.class */
public enum CopperGolemState implements StringRepresentable {
    IDLE("idle", 0),
    GETTING_ITEM("getting_item", 1),
    GETTING_NO_ITEM("getting_no_item", 2),
    DROPPING_ITEM("dropping_item", 3),
    DROPPING_NO_ITEM("dropping_no_item", 4);
    
    public static final Codec<CopperGolemState> CODEC = StringRepresentable.fromEnum(CopperGolemState::values);
    public static final StreamCodec<ByteBuf, CopperGolemState> STREAM_CODEC = ByteBufCodecs.enumCodec(CopperGolemState.class, (v0) -> {
        return v0.id();
    });
    private final String name;
    private final int id;

    CopperGolemState(final String name, final int id) {
        this.name = name;
        this.id = id;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }

    private int id() {
        return this.id;
    }
}
