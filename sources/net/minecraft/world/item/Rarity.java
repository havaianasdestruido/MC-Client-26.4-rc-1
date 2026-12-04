package net.minecraft.world.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/item/Rarity.class */
public enum Rarity implements StringRepresentable {
    COMMON(0, "common", ChatFormatting.WHITE),
    UNCOMMON(1, "uncommon", ChatFormatting.YELLOW),
    RARE(2, "rare", ChatFormatting.AQUA),
    EPIC(3, "epic", ChatFormatting.LIGHT_PURPLE);
    
    public static final Codec<Rarity> CODEC = StringRepresentable.fromValues(Rarity::values);
    public static final StreamCodec<ByteBuf, Rarity> STREAM_CODEC = ByteBufCodecs.enumCodec(Rarity.class, r -> {
        return r.id;
    });
    private final int id;
    private final String name;
    private final ChatFormatting color;

    Rarity(final int id, final String name, final ChatFormatting color) {
        this.id = id;
        this.name = name;
        this.color = color;
    }

    public ChatFormatting color() {
        return this.color;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
