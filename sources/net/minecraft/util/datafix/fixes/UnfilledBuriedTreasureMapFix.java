package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/UnfilledBuriedTreasureMapFix.class */
public class UnfilledBuriedTreasureMapFix extends DataFix {
    private static final String NEW_TRANSLATION = "item.minecraft.buried_treasure_map";
    private static final String OLD_TRANSLATION = "filled_map.buried_treasure";

    public UnfilledBuriedTreasureMapFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<Pair<String, String>> idFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        OpticFinder<?> componentsFinder = itemStackType.findField(ItemInstance.FIELD_COMPONENTS);
        return fixTypeEverywhereTyped("UnfilledBuriedTreasureMapFix", itemStackType, itemStack -> {
            Optional<String> id = itemStack.getOptional(idFinder).map((v0) -> {
                return v0.getSecond();
            });
            if (id.filter(itemId -> {
                return itemId.equals("minecraft:map");
            }).isPresent()) {
                return itemStack.updateTyped(componentsFinder, UnfilledBuriedTreasureMapFix::fix);
            }
            return itemStack;
        });
    }

    private static <T> Typed<T> fix(final Typed<T> typed) {
        return ExtraDataFixUtils.writeAndReadTypedOrThrow(typed, typed.getType(), value -> {
            boolean holdsLegacyName = value.get("minecraft:item_name").result().flatMap(ExtraDataFixUtils::getPlainTranslationKey).filter(nameKey -> {
                return nameKey.equals(OLD_TRANSLATION);
            }).isPresent();
            if (holdsLegacyName) {
                return value.update("minecraft:item_name", itemName -> {
                    return itemName.set("translate", itemName.createString(NEW_TRANSLATION));
                });
            }
            return value;
        });
    }
}
