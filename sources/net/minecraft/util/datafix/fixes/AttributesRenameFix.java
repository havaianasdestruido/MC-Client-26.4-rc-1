package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AttributesRenameFix.class */
public class AttributesRenameFix extends DataFix {
    private final String name;
    private final UnaryOperator<String> renames;
    private final boolean oldDataComponentFormat;

    public AttributesRenameFix(final Schema outputSchema, final String name, final UnaryOperator<String> renames) {
        this(outputSchema, name, renames, false);
    }

    public AttributesRenameFix(final Schema outputSchema, final String name, final UnaryOperator<String> renames, final boolean oldDataComponentFormat) {
        super(outputSchema, false);
        this.name = name;
        this.renames = renames;
        this.oldDataComponentFormat = oldDataComponentFormat;
    }

    protected TypeRewriteRule makeRule() {
        return TypeRewriteRule.seq(fixTypeEverywhereTyped(this.name + " (Components)", getInputSchema().getType(References.DATA_COMPONENTS), this.oldDataComponentFormat ? this::fixDataComponentsOld : this::fixDataComponents), new TypeRewriteRule[]{fixTypeEverywhereTyped(this.name + " (Entity)", getInputSchema().getType(References.ENTITY), this::fixEntity), fixTypeEverywhereTyped(this.name + " (Player)", getInputSchema().getType(References.PLAYER), this::fixEntity)});
    }

    private Typed<?> fixDataComponents(final Typed<?> components) {
        return components.update(DSL.remainderFinder(), componentData -> {
            return componentData.update("minecraft:attribute_modifiers", attributeModifiers -> {
                Optional map = attributeModifiers.asStreamOpt().result().map(modifierStream -> {
                    return modifierStream.map(this::fixTypeField);
                });
                Objects.requireNonNull(attributeModifiers);
                return (Dynamic) DataFixUtils.orElse(map.map(this::createList), attributeModifiers);
            });
        });
    }

    private Typed<?> fixDataComponentsOld(final Typed<?> components) {
        return components.update(DSL.remainderFinder(), componentData -> {
            return componentData.update("minecraft:attribute_modifiers", attributeModifiers -> {
                return attributeModifiers.update("modifiers", modifiers -> {
                    Optional map = modifiers.asStreamOpt().result().map(modifierStream -> {
                        return modifierStream.map(this::fixTypeField);
                    });
                    Objects.requireNonNull(modifiers);
                    return (Dynamic) DataFixUtils.orElse(map.map(this::createList), modifiers);
                });
            });
        });
    }

    private Typed<?> fixEntity(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), tag -> {
            return tag.update(LivingEntity.TAG_ATTRIBUTES, attributeList -> {
                Optional map = attributeList.asStreamOpt().result().map(s -> {
                    return s.map(this::fixIdField);
                });
                Objects.requireNonNull(attributeList);
                return (Dynamic) DataFixUtils.orElse(map.map(this::createList), attributeList);
            });
        });
    }

    private Dynamic<?> fixIdField(final Dynamic<?> dynamic) {
        return ExtraDataFixUtils.fixStringField(dynamic, "id", this.renames);
    }

    private Dynamic<?> fixTypeField(final Dynamic<?> dynamic) {
        return ExtraDataFixUtils.fixStringField(dynamic, ChunkRegionIoEvent.Fields.TYPE, this.renames);
    }
}
