package net.minecraft.world.level.block.state.properties;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/properties/ChestType.class */
public enum ChestType implements StringRepresentable {
    SINGLE("single"),
    LEFT("left"),
    RIGHT("right");
    
    public static final Codec<ChestType> CODEC = StringRepresentable.fromEnum(ChestType::values);
    private final String name;

    ChestType(final String name) {
        this.name = name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }

    public ChestType getOpposite() {
        switch (ordinal()) {
            case 0:
                return SINGLE;
            case 1:
                return RIGHT;
            case 2:
                return LEFT;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
