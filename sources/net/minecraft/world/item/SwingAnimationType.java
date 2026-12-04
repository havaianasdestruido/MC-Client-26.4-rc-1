package net.minecraft.world.item;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Contract;

/* loaded from: client (1).jar:net/minecraft/world/item/SwingAnimationType.class */
public enum SwingAnimationType implements StringRepresentable {
    NONE(0, "none"),
    WHACK(1, "whack"),
    STAB(2, "stab");
    
    public static final StringRepresentable.EnumCodec<SwingAnimationType> CODEC = StringRepresentable.fromEnum(SwingAnimationType::values);
    public static final StreamCodec<ByteBuf, SwingAnimationType> STREAM_CODEC = ByteBufCodecs.enumCodec(SwingAnimationType.class, (v0) -> {
        return v0.getId();
    });
    private final int id;
    private final String name;

    SwingAnimationType(final int id, final String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return this.id;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }

    @Contract("_,!null->!null;_,null->_")
    public static SwingAnimationType byName(final String name, final SwingAnimationType defaultAnimation) {
        SwingAnimationType result = (SwingAnimationType) CODEC.byName(name);
        return result != null ? result : defaultAnimation;
    }
}
