package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Streams;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/DropInvalidSignDataFix.class */
public class DropInvalidSignDataFix extends DataFix {
    private final String entityName;

    public DropInvalidSignDataFix(final Schema outputSchema, final String entityName) {
        super(outputSchema, false);
        this.entityName = entityName;
    }

    private <T> Dynamic<T> fix(Dynamic<T> tag) {
        Dynamic<T> tag2 = tag.update("front_text", DropInvalidSignDataFix::fixText).update("back_text", DropInvalidSignDataFix::fixText);
        for (String field : BlockEntitySignDoubleSidedEditableTextFix.FIELDS_TO_DROP) {
            tag2 = tag2.remove(field);
        }
        return tag2;
    }

    private static <T> Dynamic<T> fixText(final Dynamic<T> tag) {
        Optional<Stream<Dynamic<T>>> filteredLines = tag.get("filtered_messages").asStreamOpt().result();
        if (filteredLines.isEmpty()) {
            return tag;
        }
        Dynamic<T> emptyComponent = LegacyComponentDataFixUtils.createEmptyComponent(tag.getOps());
        List<Dynamic<T>> lines = ((Stream) tag.get("messages").asStreamOpt().result().orElse(Stream.of((Object[]) new Dynamic[0]))).toList();
        List<Dynamic<T>> newFilteredLines = Streams.mapWithIndex(filteredLines.get(), line, index -> {
            return line.equals(emptyComponent) ? index < ((long) lines.size()) ? (Dynamic) lines.get((int) index) : emptyComponent : line;
        }).toList();
        if (newFilteredLines.equals(lines)) {
            return tag.remove("filtered_messages");
        }
        return tag.set("filtered_messages", tag.createList(newFilteredLines.stream()));
    }

    public TypeRewriteRule makeRule() {
        Type<?> entityType = getInputSchema().getType(References.BLOCK_ENTITY);
        Type<?> entityChoiceType = getInputSchema().getChoiceType(References.BLOCK_ENTITY, this.entityName);
        OpticFinder<?> entityF = DSL.namedChoice(this.entityName, entityChoiceType);
        return fixTypeEverywhereTyped("DropInvalidSignDataFix for " + this.entityName, entityType, input -> {
            return input.updateTyped(entityF, entityChoiceType, entity -> {
                boolean filteredCorrect = ((Dynamic) entity.get(DSL.remainderFinder())).get(BlockEntitySignDoubleSidedEditableTextFix.FILTERED_CORRECT).asBoolean(false);
                if (filteredCorrect) {
                    return entity.update(DSL.remainderFinder(), remainder -> {
                        return remainder.remove(BlockEntitySignDoubleSidedEditableTextFix.FILTERED_CORRECT);
                    });
                }
                return ExtraDataFixUtils.writeAndReadTypedOrThrow(entity, entityChoiceType, this::fix);
            });
        });
    }
}
