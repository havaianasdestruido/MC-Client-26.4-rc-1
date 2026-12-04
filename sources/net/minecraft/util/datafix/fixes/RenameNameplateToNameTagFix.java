package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RenameNameplateToNameTagFix.class */
public class RenameNameplateToNameTagFix extends AttributesRenameFix {
    public RenameNameplateToNameTagFix(final Schema outputSchema) {
        super(outputSchema, "RenameNameplateToNameTag", RenameNameplateToNameTagFix::rename);
    }

    private static String rename(final String oldName) {
        if (oldName.equals("minecraft:nameplate_distance")) {
            return "minecraft:name_tag_distance";
        }
        return oldName;
    }
}
