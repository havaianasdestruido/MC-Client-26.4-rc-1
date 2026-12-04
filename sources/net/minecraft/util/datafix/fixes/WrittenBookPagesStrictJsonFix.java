package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/WrittenBookPagesStrictJsonFix.class */
public class WrittenBookPagesStrictJsonFix extends ItemStackTagFix {
    public WrittenBookPagesStrictJsonFix(final Schema outputSchema) {
        super(outputSchema, "WrittenBookPagesStrictJsonFix", id -> {
            return id.equals("minecraft:written_book");
        });
    }

    @Override // net.minecraft.util.datafix.fixes.ItemStackTagFix
    protected Typed<?> fixItemStackTag(final Typed<?> tag) {
        Type<Pair<String, String>> textComponentType = getInputSchema().getType(References.TEXT_COMPONENT);
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<?> tagF = itemStackType.findField("tag");
        OpticFinder<?> pagesF = tagF.type().findField("pages");
        OpticFinder<Pair<String, String>> pageF = DSL.typeFinder(textComponentType);
        return tag.updateTyped(pagesF, pages -> {
            return pages.update(pageF, page -> {
                return page.mapSecond(LegacyComponentDataFixUtils::rewriteFromLenient);
            });
        });
    }
}
