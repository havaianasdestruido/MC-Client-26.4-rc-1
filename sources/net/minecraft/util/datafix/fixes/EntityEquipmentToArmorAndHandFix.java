package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityEquipmentToArmorAndHandFix.class */
public class EntityEquipmentToArmorAndHandFix extends DataFix {
    public EntityEquipmentToArmorAndHandFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    public TypeRewriteRule makeRule() {
        return cap(getInputSchema().getTypeRaw(References.ITEM_STACK), getOutputSchema().getTypeRaw(References.ITEM_STACK));
    }

    private <ItemStackOld, ItemStackNew> TypeRewriteRule cap(final Type<ItemStackOld> oldItemStackType, final Type<ItemStackNew> newItemStackType) {
        Type<Pair<String, Either<List<ItemStackOld>, Unit>>> oldEquipmentType = DSL.named(References.ENTITY_EQUIPMENT.typeName(), DSL.optional(DSL.field("Equipment", DSL.list(oldItemStackType))));
        Type<Pair<String, Pair<Either<List<ItemStackNew>, Unit>, Pair<Either<List<ItemStackNew>, Unit>, Pair<Either<ItemStackNew, Unit>, Either<ItemStackNew, Unit>>>>>> newEquipmentType = DSL.named(References.ENTITY_EQUIPMENT.typeName(), DSL.and(DSL.optional(DSL.field("ArmorItems", DSL.list(newItemStackType))), DSL.optional(DSL.field("HandItems", DSL.list(newItemStackType))), DSL.optional(DSL.field("body_armor_item", newItemStackType)), DSL.optional(DSL.field("saddle", newItemStackType))));
        if (!oldEquipmentType.equals(getInputSchema().getType(References.ENTITY_EQUIPMENT))) {
            throw new IllegalStateException("Input entity_equipment type does not match expected");
        }
        if (!newEquipmentType.equals(getOutputSchema().getType(References.ENTITY_EQUIPMENT))) {
            throw new IllegalStateException("Output entity_equipment type does not match expected");
        }
        return TypeRewriteRule.seq(fixTypeEverywhereTyped("EntityEquipmentToArmorAndHandFix - drop chances", getInputSchema().getType(References.ENTITY), typed -> {
            return typed.update(DSL.remainderFinder(), EntityEquipmentToArmorAndHandFix::fixDropChances);
        }), fixTypeEverywhere("EntityEquipmentToArmorAndHandFix - equipment", oldEquipmentType, newEquipmentType, ops -> {
            Object first = ((Pair) newItemStackType.read(new Dynamic(ops).emptyMap()).result().orElseThrow(() -> {
                return new IllegalStateException("Could not parse newly created empty itemstack.");
            })).getFirst();
            Either right = Either.right(DSL.unit());
            return named -> {
                return named.mapSecond(equipmentField -> {
                    List list = (List) equipmentField.map(Function.identity(), ignored -> {
                        return List.of();
                    });
                    Either right2 = Either.right(DSL.unit());
                    Either right3 = Either.right(DSL.unit());
                    if (!list.isEmpty()) {
                        right2 = Either.left(List.of(list.getFirst(), first));
                    }
                    if (list.size() > 1) {
                        ArrayList arrayList = new ArrayList(List.of(first, first, first, first));
                        for (int i = 1; i < Math.min(list.size(), 5); i++) {
                            arrayList.set(i - 1, list.get(i));
                        }
                        right3 = Either.left(arrayList);
                    }
                    return Pair.of(right3, Pair.of(right2, Pair.of(right, right)));
                });
            };
        }));
    }

    private static Dynamic<?> fixDropChances(Dynamic<?> tag) {
        Optional<? extends Stream<? extends Dynamic<?>>> dropChances = tag.get("DropChances").asStreamOpt().result();
        Dynamic<?> tag2 = tag.remove("DropChances");
        if (dropChances.isPresent()) {
            Iterator<Float> chances = Stream.concat(((Stream) dropChances.get()).map(value -> {
                return Float.valueOf(value.asFloat(0.0f));
            }), Stream.generate(() -> {
                return Float.valueOf(0.0f);
            })).iterator();
            float handChance = chances.next().floatValue();
            if (tag2.get("HandDropChances").result().isEmpty()) {
                Stream of = Stream.of((Object[]) new Float[]{Float.valueOf(handChance), Float.valueOf(0.0f)});
                Objects.requireNonNull(tag2);
                tag2 = tag2.set("HandDropChances", tag2.createList(of.map((v1) -> {
                    return r4.createFloat(v1);
                })));
            }
            if (tag2.get("ArmorDropChances").result().isEmpty()) {
                Stream of2 = Stream.of((Object[]) new Float[]{chances.next(), chances.next(), chances.next(), chances.next()});
                Dynamic<?> dynamic = tag2;
                Objects.requireNonNull(dynamic);
                tag2 = tag2.set("ArmorDropChances", tag2.createList(of2.map((v1) -> {
                    return r4.createFloat(v1);
                })));
            }
        }
        return tag2;
    }
}
