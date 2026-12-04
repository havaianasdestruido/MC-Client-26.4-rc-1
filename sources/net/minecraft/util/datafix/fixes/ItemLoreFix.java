package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ItemLoreFix.class */
public class ItemLoreFix extends DataFix {
    public ItemLoreFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        Type<Pair<String, String>> textComponentType = getInputSchema().getType(References.TEXT_COMPONENT);
        OpticFinder<?> tagFinder = itemStackType.findField("tag");
        OpticFinder<?> displayFinder = tagFinder.type().findField("display");
        OpticFinder<?> loreFinder = displayFinder.type().findField("Lore");
        OpticFinder<Pair<String, String>> textComponentFinder = DSL.typeFinder(textComponentType);
        return fixTypeEverywhereTyped("Item Lore componentize", itemStackType, itemStack -> {
            return itemStack.updateTyped(tagFinder, tag -> {
                return tag.updateTyped(displayFinder, display -> {
                    return display.updateTyped(loreFinder, lore -> {
                        return lore.update(textComponentFinder, textComponent -> {
                            return textComponent.mapSecond(LegacyComponentDataFixUtils::createTextComponentJson);
                        });
                    });
                });
            });
        });
    }
}
