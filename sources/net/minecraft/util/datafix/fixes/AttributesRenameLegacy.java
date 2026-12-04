package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.nbt.NbtUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AttributesRenameLegacy.class */
public class AttributesRenameLegacy extends DataFix {
    private final String name;
    private final UnaryOperator<String> renames;

    public AttributesRenameLegacy(final Schema outputSchema, final String name, final UnaryOperator<String> renames) {
        super(outputSchema, false);
        this.name = name;
        this.renames = renames;
    }

    protected TypeRewriteRule makeRule() {
        Type<?> itemStackType = getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<?> tagF = itemStackType.findField("tag");
        return TypeRewriteRule.seq(fixTypeEverywhereTyped(this.name + " (ItemStack)", itemStackType, itemStack -> {
            return itemStack.updateTyped(tagF, this::fixItemStackTag);
        }), new TypeRewriteRule[]{fixTypeEverywhereTyped(this.name + " (Entity)", getInputSchema().getType(References.ENTITY), this::fixEntity), fixTypeEverywhereTyped(this.name + " (Player)", getInputSchema().getType(References.PLAYER), this::fixEntity)});
    }

    private Dynamic<?> fixName(final Dynamic<?> name) {
        Optional map = name.asString().result().map(this.renames);
        Objects.requireNonNull(name);
        return (Dynamic) DataFixUtils.orElse(map.map(this::createString), name);
    }

    private Typed<?> fixItemStackTag(final Typed<?> itemStack) {
        return itemStack.update(DSL.remainderFinder(), tag -> {
            return tag.update("AttributeModifiers", modifiers -> {
                Optional map = modifiers.asStreamOpt().result().map(s -> {
                    return s.map(modifier -> {
                        return modifier.update("AttributeName", this::fixName);
                    });
                });
                Objects.requireNonNull(modifiers);
                return (Dynamic) DataFixUtils.orElse(map.map(this::createList), modifiers);
            });
        });
    }

    private Typed<?> fixEntity(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), tag -> {
            return tag.update("Attributes", attributeList -> {
                Optional map = attributeList.asStreamOpt().result().map(s -> {
                    return s.map(attribute -> {
                        return attribute.update(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, this::fixName);
                    });
                });
                Objects.requireNonNull(attributeList);
                return (Dynamic) DataFixUtils.orElse(map.map(this::createList), attributeList);
            });
        });
    }
}
