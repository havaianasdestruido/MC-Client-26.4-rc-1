package net.minecraft.world.level.block.state.properties;

import net.minecraft.client.model.geom.PartNames;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/properties/SlabType.class */
public enum SlabType implements StringRepresentable {
    TOP("top"),
    BOTTOM(PartNames.BOTTOM),
    DOUBLE("double");
    
    private final String name;

    SlabType(final String name) {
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
