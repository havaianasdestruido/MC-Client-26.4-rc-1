package net.minecraft.world.entity.player;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.ByIdMap;

/* loaded from: client (1).jar:net/minecraft/world/entity/player/ChatVisiblity.class */
public enum ChatVisiblity {
    FULL(0, "options.chat.visibility.full"),
    SYSTEM(1, "options.chat.visibility.system"),
    HIDDEN(2, "options.chat.visibility.hidden");
    
    public static final EnumStreamCodec<ChatVisiblity> STREAM_CODEC = ByteBufCodecs.enumCodec(ChatVisiblity.class, v -> {
        return v.id;
    }, ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final Codec<ChatVisiblity> LEGACY_CODEC;
    private final int id;
    private final Component caption;

    static {
        PrimitiveCodec primitiveCodec = Codec.INT;
        EnumStreamCodec<ChatVisiblity> enumStreamCodec = STREAM_CODEC;
        Objects.requireNonNull(enumStreamCodec);
        LEGACY_CODEC = primitiveCodec.xmap((v1) -> {
            return r1.byId(v1);
        }, v -> {
            return Integer.valueOf(v.id);
        });
    }

    ChatVisiblity(final int id, final String key) {
        this.id = id;
        this.caption = Component.translatable(key);
    }

    public Component caption() {
        return this.caption;
    }
}
