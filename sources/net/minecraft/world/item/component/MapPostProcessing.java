package net.minecraft.world.item.component;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/world/item/component/MapPostProcessing.class */
public enum MapPostProcessing {
    LOCK(0),
    SCALE(1);
    
    public static final StreamCodec<ByteBuf, MapPostProcessing> STREAM_CODEC = ByteBufCodecs.enumCodec(MapPostProcessing.class, (v0) -> {
        return v0.id();
    });
    private final int id;

    MapPostProcessing(final int id) {
        this.id = id;
    }

    public int id() {
        return this.id;
    }
}
