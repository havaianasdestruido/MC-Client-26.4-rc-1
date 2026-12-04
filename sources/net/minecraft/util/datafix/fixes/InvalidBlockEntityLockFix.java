package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.world.LockCode;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/InvalidBlockEntityLockFix.class */
public class InvalidBlockEntityLockFix extends DataFix {
    public InvalidBlockEntityLockFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("BlockEntityLockToComponentFix", getInputSchema().getType(References.BLOCK_ENTITY), blockEntity -> {
            return blockEntity.update(DSL.remainderFinder(), remainder -> {
                Optional<? extends Dynamic<?>> lock = remainder.get(LockCode.TAG_LOCK).result();
                if (lock.isEmpty()) {
                    return remainder;
                }
                Dynamic<?> newLock = InvalidLockComponentFix.fixLock((Dynamic) lock.get());
                if (newLock != null) {
                    return remainder.set(LockCode.TAG_LOCK, newLock);
                }
                return remainder.remove(LockCode.TAG_LOCK);
            });
        });
    }
}
