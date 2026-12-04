package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/TextComponentStringifiedFlagsFix.class */
public class TextComponentStringifiedFlagsFix extends DataFix {
    public TextComponentStringifiedFlagsFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<Pair<String, Either<?, Pair<?, Pair<?, Pair<?, Dynamic<?>>>>>>> textComponentType = getInputSchema().getType(References.TEXT_COMPONENT);
        return fixTypeEverywhere("TextComponentStringyFlagsFix", textComponentType, ops -> {
            return named -> {
                return named.mapSecond(e1 -> {
                    return e1.mapRight(p2 -> {
                        return p2.mapSecond(p3 -> {
                            return p3.mapSecond(p4 -> {
                                return p4.mapSecond(remainder -> {
                                    return remainder.update("bold", TextComponentStringifiedFlagsFix::stringToBool).update("italic", TextComponentStringifiedFlagsFix::stringToBool).update("underlined", TextComponentStringifiedFlagsFix::stringToBool).update("strikethrough", TextComponentStringifiedFlagsFix::stringToBool).update("obfuscated", TextComponentStringifiedFlagsFix::stringToBool);
                                });
                            });
                        });
                    });
                });
            };
        });
    }

    private static <T> Dynamic<T> stringToBool(final Dynamic<T> input) {
        Optional<String> string = input.asString().result();
        if (string.isPresent()) {
            return input.createBoolean(Boolean.parseBoolean(string.get()));
        }
        return input;
    }
}
