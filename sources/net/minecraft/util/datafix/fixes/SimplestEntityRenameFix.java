package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.util.Pair;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/SimplestEntityRenameFix.class */
public abstract class SimplestEntityRenameFix extends DataFix {
    private final String name;

    protected abstract String rename(final String name);

    public SimplestEntityRenameFix(final String name, final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
        this.name = name;
    }

    public TypeRewriteRule makeRule() {
        TaggedChoice.TaggedChoiceType<String> oldType = getInputSchema().findChoiceType(References.ENTITY);
        TaggedChoice.TaggedChoiceType<String> newType = getOutputSchema().findChoiceType(References.ENTITY);
        Type<Pair<String, String>> entityNameType = DSL.named(References.ENTITY_NAME.typeName(), NamespacedSchema.namespacedString());
        if (!Objects.equals(getOutputSchema().getType(References.ENTITY_NAME), entityNameType)) {
            throw new IllegalStateException("Entity name type is not what was expected.");
        }
        return TypeRewriteRule.seq(fixTypeEverywhere(this.name, oldType, newType, ops -> {
            return input -> {
                return input.mapFirst(oldName -> {
                    String newName = rename(oldName);
                    Type<?> oldEntityType = (Type) oldType.types().get(oldName);
                    Type<?> newEntityType = (Type) newType.types().get(newName);
                    if (!newEntityType.equals(oldEntityType, true, true)) {
                        throw new IllegalStateException(String.format(Locale.ROOT, "Dynamic type check failed: %s not equal to %s", newEntityType, oldEntityType));
                    }
                    return newName;
                });
            };
        }), fixTypeEverywhere(this.name + " for entity name", entityNameType, ops2 -> {
            return input -> {
                return input.mapSecond(this::rename);
            };
        }));
    }
}
