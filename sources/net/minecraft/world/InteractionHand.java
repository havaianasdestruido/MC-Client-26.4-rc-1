package net.minecraft.world;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;

/* loaded from: client (1).jar:net/minecraft/world/InteractionHand.class */
public enum InteractionHand {
    MAIN_HAND(0),
    OFF_HAND(1);
    
    public static final StreamCodec<ByteBuf, InteractionHand> STREAM_CODEC = ByteBufCodecs.enumCodec(InteractionHand.class, h -> {
        return h.id;
    });
    private final int id;

    InteractionHand(final int id) {
        this.id = id;
    }

    public HumanoidArm asArm(final HumanoidArm mainArm) {
        switch (ordinal()) {
            case 0:
                return mainArm;
            case 1:
                return mainArm.getOpposite();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public EquipmentSlot asEquipmentSlot() {
        return this == MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
    }
}
