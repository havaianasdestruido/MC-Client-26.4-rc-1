package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityShulkerRotationFix.class */
public class EntityShulkerRotationFix extends NamedEntityFix {
    public EntityShulkerRotationFix(final Schema outputSchema) {
        super(outputSchema, false, "EntityShulkerRotationFix", References.ENTITY, "minecraft:shulker");
    }

    public Dynamic<?> fixTag(final Dynamic<?> input) {
        List<Double> rotation = input.get(Entity.TAG_ROTATION).asList(d -> {
            return Double.valueOf(d.asDouble(180.0d));
        });
        if (!rotation.isEmpty()) {
            rotation.set(0, Double.valueOf(rotation.get(0).doubleValue() - 180.0d));
            Stream<Double> stream = rotation.stream();
            Objects.requireNonNull(input);
            return input.set(Entity.TAG_ROTATION, input.createList(stream.map((v1) -> {
                return r4.createDouble(v1);
            })));
        }
        return input;
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixTag);
    }
}
