package net.minecraft.world.level.block.state.properties;

import com.mojang.serialization.Codec;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/properties/BedPart.class */
public enum BedPart implements StringRepresentable {
    HEAD(PartNames.HEAD),
    FOOT("foot");
    
    public static final Codec<BedPart> CODEC = StringRepresentable.fromEnum(BedPart::values);
    private final String name;

    BedPart(final String name) {
        this.name = name;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
