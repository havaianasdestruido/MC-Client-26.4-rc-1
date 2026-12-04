package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LegacyAbstractBlockPropertyFix.class */
public abstract class LegacyAbstractBlockPropertyFix extends DataFix {
    private final String name;

    protected abstract boolean shouldFix(String blockId);

    protected abstract <T> Dynamic<T> fixProperties(String blockId, Dynamic<T> properties);

    public LegacyAbstractBlockPropertyFix(final Schema outputSchema, final String name) {
        super(outputSchema, false);
        this.name = name;
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped(this.name, getInputSchema().getType(References.BLOCK_STATE), input -> {
            return input.update(DSL.remainderFinder(), this::fixBlockState);
        });
    }

    private Dynamic<?> fixBlockState(final Dynamic<?> tag) {
        Optional<String> blockId = tag.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString().result().map(NamespacedSchema::ensureNamespaced);
        if (blockId.isPresent() && shouldFix(blockId.get())) {
            return tag.update(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, properties -> {
                return fixProperties((String) blockId.get(), properties);
            });
        }
        return tag;
    }
}
