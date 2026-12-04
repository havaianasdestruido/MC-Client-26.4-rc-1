package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/CornersToCheck.class */
public enum CornersToCheck implements StringRepresentable {
    TOP("top"),
    BOTTOM(PartNames.BOTTOM),
    ALL("all");
    
    private final String name;
    public static final Codec<CornersToCheck> CODEC = StringRepresentable.fromEnum(CornersToCheck::values);

    CornersToCheck(final String name) {
        this.name = name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
