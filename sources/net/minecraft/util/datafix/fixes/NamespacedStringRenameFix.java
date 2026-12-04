package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/NamespacedStringRenameFix.class */
public abstract class NamespacedStringRenameFix extends DataFix {
    private final String name;
    private final DSL.TypeReference namespacedStringType;

    protected abstract String fixName(final String name);

    public NamespacedStringRenameFix(final Schema outputSchema, final DSL.TypeReference namespacedStringType, final String name) {
        super(outputSchema, false);
        this.name = name;
        this.namespacedStringType = namespacedStringType;
    }

    public TypeRewriteRule makeRule() {
        Type<Pair<String, String>> itemNameType = DSL.named(this.namespacedStringType.typeName(), NamespacedSchema.namespacedString());
        if (!Objects.equals(getInputSchema().getType(this.namespacedStringType), itemNameType)) {
            throw new IllegalStateException(this.namespacedStringType.typeName() + " name type is not what was expected.");
        }
        return fixTypeEverywhere(this.name, itemNameType, dynamicOps -> {
            return input -> {
                return input.mapSecond(this::fixName);
            };
        });
    }

    public static DataFix create(final Schema outputSchema, final DSL.TypeReference namespacedStringType, final String name, final Function<String, String> fixItem) {
        return new NamespacedStringRenameFix(outputSchema, namespacedStringType, name) { // from class: net.minecraft.util.datafix.fixes.NamespacedStringRenameFix.1
            @Override // net.minecraft.util.datafix.fixes.NamespacedStringRenameFix
            protected String fixName(final String name2) {
                return (String) fixItem.apply(name2);
            }
        };
    }
}
