package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EmptyItemInHotbarFix.class */
public class EmptyItemInHotbarFix extends DataFix {
    public EmptyItemInHotbarFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        OpticFinder<Pair<String, Pair<Either<Pair<String, String>, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>> itemStackF = DSL.typeFinder(getInputSchema().getType(References.ITEM_STACK));
        return fixTypeEverywhereTyped("EmptyItemInHotbarFix", getInputSchema().getType(References.HOTBAR), input -> {
            return input.update(itemStackF, namedStack -> {
                return namedStack.mapSecond(itemStack -> {
                    Optional<String> id = ((Either) itemStack.getFirst()).left().map((v0) -> {
                        return v0.getSecond();
                    });
                    Dynamic<?> remainder = (Dynamic) ((Pair) itemStack.getSecond()).getSecond();
                    boolean isAir = id.isEmpty() || id.get().equals(JigsawBlockEntity.DEFAULT_FINAL_STATE);
                    boolean isEmpty = remainder.get("Count").asInt(0) <= 0;
                    if (isAir || isEmpty) {
                        return Pair.of(Either.right(Unit.INSTANCE), Pair.of(Either.right(Unit.INSTANCE), remainder.emptyMap()));
                    }
                    return itemStack;
                });
            });
        });
    }
}
