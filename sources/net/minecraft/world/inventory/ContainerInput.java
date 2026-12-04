package net.minecraft.world.inventory;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ContainerInput.class */
public enum ContainerInput {
    PICKUP(0),
    QUICK_MOVE(1),
    SWAP(2),
    CLONE(3),
    THROW(4),
    QUICK_CRAFT(5),
    PICKUP_ALL(6);
    
    public static final StreamCodec<ByteBuf, ContainerInput> STREAM_CODEC = ByteBufCodecs.enumCodec(ContainerInput.class, (v0) -> {
        return v0.id();
    });
    private final int id;

    ContainerInput(final int id) {
        this.id = id;
    }

    public int id() {
        return this.id;
    }
}
