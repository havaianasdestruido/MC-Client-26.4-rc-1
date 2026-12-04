package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityTippedArrowFix.class */
public class EntityTippedArrowFix extends SimplestEntityRenameFix {
    public EntityTippedArrowFix(final Schema outputSchema, final boolean changesType) {
        super("EntityTippedArrowFix", outputSchema, changesType);
    }

    @Override // net.minecraft.util.datafix.fixes.SimplestEntityRenameFix
    protected String rename(final String name) {
        return Objects.equals(name, "TippedArrow") ? "Arrow" : name;
    }
}
