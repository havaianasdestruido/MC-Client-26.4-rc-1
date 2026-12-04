package net.minecraft.world;

import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/Difficulty.class */
public enum Difficulty implements StringRepresentable {
    PEACEFUL(0, "peaceful"),
    EASY(1, "easy"),
    NORMAL(2, "normal"),
    HARD(3, "hard");
    
    public static final StringRepresentable.EnumCodec<Difficulty> CODEC = StringRepresentable.fromEnum(Difficulty::values);
    public static final EnumStreamCodec<Difficulty> STREAM_CODEC = ByteBufCodecs.enumCodec(Difficulty.class, (v0) -> {
        return v0.getId();
    }, ByIdMap.OutOfBoundsStrategy.WRAP);
    private final int id;
    private final String key;

    Difficulty(final int id, final String key) {
        this.id = id;
        this.key = key;
    }

    public int getId() {
        return this.id;
    }

    public Component getDisplayName() {
        return Component.translatable("options.difficulty." + this.key);
    }

    public Component getInfo() {
        return Component.translatable("options.difficulty." + this.key + ".info");
    }

    @Deprecated
    public static Difficulty byId(final int id) {
        return STREAM_CODEC.byId(id);
    }

    public static Difficulty byName(final String name) {
        return (Difficulty) CODEC.byName(name);
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.key;
    }
}
