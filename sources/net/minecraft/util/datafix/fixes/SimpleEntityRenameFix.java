package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/SimpleEntityRenameFix.class */
public abstract class SimpleEntityRenameFix extends EntityRenameFix {
    protected abstract Pair<String, Dynamic<?>> getNewNameAndTag(final String name, final Dynamic<?> tag);

    public SimpleEntityRenameFix(final String name, final Schema outputSchema, final boolean changesType) {
        super(name, outputSchema, changesType);
    }

    @Override // net.minecraft.util.datafix.fixes.EntityRenameFix
    protected Pair<String, Typed<?>> fix(final String name, final Typed<?> entity) {
        Pair<String, Dynamic<?>> pair = getNewNameAndTag(name, (Dynamic) entity.getOrCreate(DSL.remainderFinder()));
        return Pair.of((String) pair.getFirst(), entity.set(DSL.remainderFinder(), (Dynamic) pair.getSecond()));
    }
}
