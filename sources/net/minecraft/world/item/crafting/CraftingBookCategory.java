package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/CraftingBookCategory.class */
public enum CraftingBookCategory implements StringRepresentable {
    BUILDING("building", 0),
    REDSTONE("redstone", 1),
    EQUIPMENT(LivingEntity.TAG_EQUIPMENT, 2),
    MISC("misc", 3);
    
    public static final Codec<CraftingBookCategory> CODEC = StringRepresentable.fromEnum(CraftingBookCategory::values);
    public static final StreamCodec<ByteBuf, CraftingBookCategory> STREAM_CODEC = ByteBufCodecs.enumCodec(CraftingBookCategory.class, (v0) -> {
        return v0.id();
    });
    private final String name;
    private final int id;

    CraftingBookCategory(final String name, final int id) {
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
