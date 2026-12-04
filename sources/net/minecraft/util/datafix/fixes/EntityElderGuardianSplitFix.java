package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityElderGuardianSplitFix.class */
public class EntityElderGuardianSplitFix extends SimpleEntityRenameFix {
    public EntityElderGuardianSplitFix(final Schema outputSchema, final boolean changesType) {
        super("EntityElderGuardianSplitFix", outputSchema, changesType);
    }

    @Override // net.minecraft.util.datafix.fixes.SimpleEntityRenameFix
    protected Pair<String, Dynamic<?>> getNewNameAndTag(final String name, final Dynamic<?> tag) {
        return Pair.of((Objects.equals(name, "Guardian") && tag.get("Elder").asBoolean(false)) ? "ElderGuardian" : name, tag);
    }
}
