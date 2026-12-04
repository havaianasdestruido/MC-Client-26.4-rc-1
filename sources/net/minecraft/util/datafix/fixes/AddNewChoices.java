package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TaggedChoice;
import java.util.Locale;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AddNewChoices.class */
public class AddNewChoices extends DataFix {
    private final String name;
    private final DSL.TypeReference type;

    public AddNewChoices(final Schema outputSchema, final String name, final DSL.TypeReference type) {
        super(outputSchema, true);
        this.name = name;
        this.type = type;
    }

    public TypeRewriteRule makeRule() {
        TaggedChoice.TaggedChoiceType<?> inputType = getInputSchema().findChoiceType(this.type);
        TaggedChoice.TaggedChoiceType<?> outputType = getOutputSchema().findChoiceType(this.type);
        return cap(inputType, outputType);
    }

    private <K> TypeRewriteRule cap(final TaggedChoice.TaggedChoiceType<K> inputType, final TaggedChoice.TaggedChoiceType<?> outputType) {
        if (inputType.getKeyType() != outputType.getKeyType()) {
            throw new IllegalStateException("Could not inject: key type is not the same");
        }
        return fixTypeEverywhere(this.name, inputType, outputType, ops -> {
            return input -> {
                if (!outputType.hasType(input.getFirst())) {
                    throw new IllegalArgumentException(String.format(Locale.ROOT, "%s: Unknown type %s in '%s'", this.name, input.getFirst(), this.type.typeName()));
                }
                return input;
            };
        });
    }
}
