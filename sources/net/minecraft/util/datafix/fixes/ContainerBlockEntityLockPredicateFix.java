package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.world.LockCode;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ContainerBlockEntityLockPredicateFix.class */
public class ContainerBlockEntityLockPredicateFix extends DataFix {
    public ContainerBlockEntityLockPredicateFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("ContainerBlockEntityLockPredicateFix", getInputSchema().findChoiceType(References.BLOCK_ENTITY), ContainerBlockEntityLockPredicateFix::fixBlockEntity);
    }

    private static Typed<?> fixBlockEntity(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), tag -> {
            return tag.renameAndFixField("Lock", LockCode.TAG_LOCK, LockComponentPredicateFix::fixLock);
        });
    }
}
