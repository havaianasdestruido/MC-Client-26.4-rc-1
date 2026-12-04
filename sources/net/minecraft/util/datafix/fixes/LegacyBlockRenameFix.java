package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LegacyBlockRenameFix.class */
public abstract class LegacyBlockRenameFix extends DataFix {
    private final String name;

    protected abstract String renameBlock(String block);

    public LegacyBlockRenameFix(final Schema outputSchema, final String name) {
        super(outputSchema, false);
        this.name = name;
    }

    public TypeRewriteRule makeRule() {
        Type<?> blockType = getInputSchema().getType(References.BLOCK_NAME);
        Type<Pair<String, String>> expectedType = DSL.named(References.BLOCK_NAME.typeName(), NamespacedSchema.namespacedString());
        if (!Objects.equals(blockType, expectedType)) {
            throw new IllegalStateException("block type is not what was expected.");
        }
        TypeRewriteRule blockRule = fixTypeEverywhere(this.name + " for block", expectedType, ops -> {
            return input -> {
                return input.mapSecond(this::renameBlock);
            };
        });
        TypeRewriteRule blockStateRule = fixTypeEverywhereTyped(this.name + " for block_state", getInputSchema().getType(References.BLOCK_STATE), input -> {
            return input.update(DSL.remainderFinder(), this::fixBlockState);
        });
        TypeRewriteRule flatBlockStateRule = fixTypeEverywhereTyped(this.name + " for flat_block_state", getInputSchema().getType(References.FLAT_BLOCK_STATE), input2 -> {
            return input2.update(DSL.remainderFinder(), tag -> {
                Optional map = tag.asString().result().map(this::fixFlatBlockState);
                Objects.requireNonNull(tag);
                return (Dynamic) DataFixUtils.orElse(map.map(this::createString), tag);
            });
        });
        return TypeRewriteRule.seq(blockRule, new TypeRewriteRule[]{blockStateRule, flatBlockStateRule});
    }

    private Dynamic<?> fixBlockState(final Dynamic<?> tag) {
        Optional<String> name = tag.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString().result();
        if (name.isPresent()) {
            return tag.set(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, tag.createString(renameBlock(name.get())));
        }
        return tag;
    }

    private String fixFlatBlockState(final String string) {
        int startProperties = string.indexOf(91);
        int startNbt = string.indexOf(123);
        int end = string.length();
        if (startProperties > 0) {
            end = startProperties;
        }
        if (startNbt > 0) {
            end = Math.min(end, startNbt);
        }
        String name = string.substring(0, end);
        String newName = renameBlock(name);
        return newName + string.substring(end);
    }

    public static DataFix create(final Schema outputSchema, final String name, final Function<String, String> renamer) {
        return new LegacyBlockRenameFix(outputSchema, name) { // from class: net.minecraft.util.datafix.fixes.LegacyBlockRenameFix.1
            @Override // net.minecraft.util.datafix.fixes.LegacyBlockRenameFix
            protected String renameBlock(final String block) {
                return (String) renamer.apply(block);
            }
        };
    }
}
