package net.minecraft.world.entity;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/entity/HumanoidArm.class */
public enum HumanoidArm implements StringRepresentable {
    LEFT(0, "left", "options.mainHand.left"),
    RIGHT(1, "right", "options.mainHand.right");
    
    public static final Codec<HumanoidArm> CODEC = StringRepresentable.fromEnum(HumanoidArm::values);
    public static final StreamCodec<ByteBuf, HumanoidArm> STREAM_CODEC = ByteBufCodecs.enumCodec(HumanoidArm.class, a -> {
        return a.id;
    });
    private final int id;
    private final String name;
    private final Component caption;

    HumanoidArm(final int id, final String name, final String translationKey) {
        this.id = id;
        this.name = name;
        this.caption = Component.translatable(translationKey);
    }

    public HumanoidArm getOpposite() {
        switch (ordinal()) {
            case 0:
                return RIGHT;
            case 1:
                return LEFT;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public Component caption() {
        return this.caption;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
