package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/IglooMetadataRemovalFix.class */
public class IglooMetadataRemovalFix extends DataFix {
    public IglooMetadataRemovalFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> type = getInputSchema().getType(References.STRUCTURE_FEATURE);
        return fixTypeEverywhereTyped("IglooMetadataRemovalFix", type, typed -> {
            return typed.update(DSL.remainderFinder(), IglooMetadataRemovalFix::fixTag);
        });
    }

    private static <T> Dynamic<T> fixTag(final Dynamic<T> input) {
        boolean isIglooOnly = ((Boolean) input.get("Children").asStreamOpt().map(s -> {
            return Boolean.valueOf(s.allMatch(IglooMetadataRemovalFix::isIglooPiece));
        }).result().orElse(false)).booleanValue();
        if (isIglooOnly) {
            return input.set("id", input.createString("Igloo")).remove("Children");
        }
        return input.update("Children", IglooMetadataRemovalFix::removeIglooPieces);
    }

    private static <T> Dynamic<T> removeIglooPieces(final Dynamic<T> children) {
        DataResult map = children.asStreamOpt().map(s -> {
            return s.filter(v -> {
                return !isIglooPiece(v);
            });
        });
        Objects.requireNonNull(children);
        return (Dynamic) map.map(this::createList).result().orElse(children);
    }

    private static boolean isIglooPiece(final Dynamic<?> tag) {
        return tag.get("id").asString(LocalTime.ROOT_LOCALE).equals("Iglu");
    }
}
