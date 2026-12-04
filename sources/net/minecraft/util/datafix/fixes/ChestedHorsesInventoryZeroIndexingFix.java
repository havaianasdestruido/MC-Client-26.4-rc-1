package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.ContainerHelper;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChestedHorsesInventoryZeroIndexingFix.class */
public class ChestedHorsesInventoryZeroIndexingFix extends DataFix {
    public ChestedHorsesInventoryZeroIndexingFix(final Schema v3807) {
        super(v3807, false);
    }

    protected TypeRewriteRule makeRule() {
        OpticFinder<Pair<String, Pair<Either<Pair<String, String>, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>> itemStackFinder = DSL.typeFinder(getInputSchema().getType(References.ITEM_STACK));
        Type<?> entityType = getInputSchema().getType(References.ENTITY);
        return TypeRewriteRule.seq(horseLikeInventoryIndexingFixer(itemStackFinder, entityType, "minecraft:llama"), new TypeRewriteRule[]{horseLikeInventoryIndexingFixer(itemStackFinder, entityType, "minecraft:trader_llama"), horseLikeInventoryIndexingFixer(itemStackFinder, entityType, "minecraft:mule"), horseLikeInventoryIndexingFixer(itemStackFinder, entityType, "minecraft:donkey")});
    }

    private TypeRewriteRule horseLikeInventoryIndexingFixer(final OpticFinder<Pair<String, Pair<Either<Pair<String, String>, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>> itemStackFinder, final Type<?> schema, final String horseId) {
        Type<?> choiceType = getInputSchema().getChoiceType(References.ENTITY, horseId);
        OpticFinder<?> entityFinder = DSL.namedChoice(horseId, choiceType);
        OpticFinder<?> itemsFieldFinder = choiceType.findField(ContainerHelper.TAG_ITEMS);
        return fixTypeEverywhereTyped("Fix non-zero indexing in chest horse type " + horseId, schema, input -> {
            return input.updateTyped(entityFinder, horseLike -> {
                return horseLike.updateTyped(itemsFieldFinder, items -> {
                    return items.update(itemStackFinder, namedStack -> {
                        return namedStack.mapSecond(itemStack -> {
                            return itemStack.mapSecond(pair -> {
                                return pair.mapSecond(remainder -> {
                                    return remainder.update("Slot", slot -> {
                                        return slot.createByte((byte) (slot.asInt(2) - 2));
                                    });
                                });
                            });
                        });
                    });
                });
            });
        });
    }
}
