package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RemapChunkStatusFix.class */
public class RemapChunkStatusFix extends DataFix {
    private final String name;
    private final UnaryOperator<String> mapper;

    public RemapChunkStatusFix(final Schema schema, final String name, final UnaryOperator<String> mapper) {
        super(schema, false);
        this.name = name;
        this.mapper = mapper;
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped(this.name, getInputSchema().getType(References.CHUNK), input -> {
            return input.update(DSL.remainderFinder(), data -> {
                return data.update("Status", this::fixStatus).update("below_zero_retrogen", belowZeroRetrogen -> {
                    return belowZeroRetrogen.update("target_status", this::fixStatus);
                });
            });
        });
    }

    private <T> Dynamic<T> fixStatus(final Dynamic<T> dynamic) {
        Optional map = dynamic.asString().result().map(NamespacedSchema::ensureNamespaced).map(this.mapper);
        Objects.requireNonNull(dynamic);
        Optional<Dynamic<T>> remapped = map.map(this::createString);
        return (Dynamic) DataFixUtils.orElse(remapped, dynamic);
    }
}
