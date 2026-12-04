package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicLike;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.class */
public class EntityAttributeBaseValueFix extends NamedEntityFix {
    private final String attributeId;
    private final DoubleUnaryOperator valueFixer;

    public EntityAttributeBaseValueFix(final Schema outputSchema, final String name, final String entityName, final String attributeId, final DoubleUnaryOperator valueFixer) {
        super(outputSchema, false, name, References.ENTITY, entityName);
        this.attributeId = attributeId;
        this.valueFixer = valueFixer;
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixValue);
    }

    private Dynamic<?> fixValue(final Dynamic<?> tag) {
        return tag.update(LivingEntity.TAG_ATTRIBUTES, attributes -> {
            return tag.createList(attributes.asStream().map(attribute -> {
                if (!NamespacedSchema.namespacedIdMatches((DynamicLike<?>) attribute.get("id"), this.attributeId)) {
                    return attribute;
                }
                double base = attribute.get("base").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                return attribute.set("base", attribute.createDouble(this.valueFixer.applyAsDouble(base)));
            }));
        });
    }
}
