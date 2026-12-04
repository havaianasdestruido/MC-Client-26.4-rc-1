package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import java.util.Map;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/StatsRenameFix.class */
public class StatsRenameFix extends DataFix {
    private final String name;
    private final Map<String, String> renames;

    public StatsRenameFix(final Schema outputSchema, final String name, final Map<String, String> renames) {
        super(outputSchema, false);
        this.name = name;
        this.renames = renames;
    }

    protected TypeRewriteRule makeRule() {
        return TypeRewriteRule.seq(createStatRule(), createCriteriaRule());
    }

    private TypeRewriteRule createCriteriaRule() {
        Type<?> outputType = getOutputSchema().getType(References.OBJECTIVE);
        Type<?> inputType = getInputSchema().getType(References.OBJECTIVE);
        OpticFinder<?> criteriaTypeFinder = inputType.findField("CriteriaType");
        TaggedChoice.TaggedChoiceType<?> choiceType = (TaggedChoice.TaggedChoiceType) criteriaTypeFinder.type().findChoiceType(ChunkRegionIoEvent.Fields.TYPE, -1).orElseThrow(() -> {
            return new IllegalStateException("Can't find choice type for criteria");
        });
        Type<?> customFieldType = (Type) choiceType.types().get("minecraft:custom");
        if (customFieldType == null) {
            throw new IllegalStateException("Failed to find custom criterion type variant");
        }
        OpticFinder<?> customTypeFinder = DSL.namedChoice("minecraft:custom", customFieldType);
        OpticFinder<String> idFinder = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        return fixTypeEverywhereTyped(this.name, inputType, outputType, input -> {
            return input.updateTyped(criteriaTypeFinder, stats -> {
                return stats.updateTyped(customTypeFinder, custom -> {
                    return custom.update(idFinder, value -> {
                        return this.renames.getOrDefault(value, value);
                    });
                });
            });
        });
    }

    private TypeRewriteRule createStatRule() {
        Type<?> outputType = getOutputSchema().getType(References.STATS);
        Type<?> inputType = getInputSchema().getType(References.STATS);
        OpticFinder<?> statsFinder = inputType.findField("stats");
        OpticFinder<?> customFinder = statsFinder.type().findField("minecraft:custom");
        OpticFinder<String> nameFinder = NamespacedSchema.namespacedString().finder();
        return fixTypeEverywhereTyped(this.name, inputType, outputType, input -> {
            return input.updateTyped(statsFinder, stats -> {
                return stats.updateTyped(customFinder, custom -> {
                    return custom.update(nameFinder, value -> {
                        return this.renames.getOrDefault(value, value);
                    });
                });
            });
        });
    }
}
