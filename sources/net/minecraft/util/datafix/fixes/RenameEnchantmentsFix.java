package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RenameEnchantmentsFix.class */
public class RenameEnchantmentsFix extends DataFix {
    private final String name;
    private final Map<String, String> renames;

    public RenameEnchantmentsFix(final Schema outputSchema, final String name, final Map<String, String> renames) {
        super(outputSchema, false);
        this.name = name;
        this.renames = renames;
    }

    protected TypeRewriteRule makeRule() {
        Type<?> item = getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<?> tagFinder = item.findField("tag");
        return fixTypeEverywhereTyped(this.name, item, input -> {
            return input.updateTyped(tagFinder, tag -> {
                return tag.update(DSL.remainderFinder(), this::fixTag);
            });
        });
    }

    private Dynamic<?> fixTag(Dynamic<?> tag) {
        return fixEnchantmentList(fixEnchantmentList(tag, "Enchantments"), "StoredEnchantments");
    }

    private Dynamic<?> fixEnchantmentList(final Dynamic<?> itemStack, final String field) {
        return itemStack.update(field, tag -> {
            DataResult map = tag.asStreamOpt().map(s -> {
                return s.map(element -> {
                    return element.update("id", id -> {
                        return (Dynamic) id.asString().map(stringId -> {
                            return element.createString(this.renames.getOrDefault(NamespacedSchema.ensureNamespaced(stringId), stringId));
                        }).mapOrElse(Function.identity(), fail -> {
                            return id;
                        });
                    });
                });
            });
            Objects.requireNonNull(tag);
            return (Dynamic) map.map(this::createList).mapOrElse(Function.identity(), fail -> {
                return tag;
            });
        });
    }
}
