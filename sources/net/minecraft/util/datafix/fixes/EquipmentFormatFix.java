package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EquipmentFormatFix.class */
public class EquipmentFormatFix extends DataFix {
    public EquipmentFormatFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> oldItemStackType = getInputSchema().getTypeRaw(References.ITEM_STACK);
        Type<?> newItemStackType = getOutputSchema().getTypeRaw(References.ITEM_STACK);
        OpticFinder<?> idFinder = oldItemStackType.findField("id");
        return fix(oldItemStackType, newItemStackType, idFinder);
    }

    private <ItemStackOld, ItemStackNew> TypeRewriteRule fix(final Type<ItemStackOld> oldItemStackType, final Type<ItemStackNew> newItemStackType, final OpticFinder<?> idFinder) {
        Type<Pair<String, Pair<Either<List<ItemStackOld>, Unit>, Pair<Either<List<ItemStackOld>, Unit>, Pair<Either<ItemStackOld, Unit>, Either<ItemStackOld, Unit>>>>>> oldEquipmentType = DSL.named(References.ENTITY_EQUIPMENT.typeName(), DSL.and(DSL.optional(DSL.field("ArmorItems", DSL.list(oldItemStackType))), DSL.optional(DSL.field("HandItems", DSL.list(oldItemStackType))), DSL.optional(DSL.field("body_armor_item", oldItemStackType)), DSL.optional(DSL.field("saddle", oldItemStackType))));
        Type<Pair<String, Either<Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Pair<Either<ItemStackNew, Unit>, Dynamic<?>>>>>>>>>, Unit>>> newEquipmentType = DSL.named(References.ENTITY_EQUIPMENT.typeName(), DSL.optional(DSL.field(LivingEntity.TAG_EQUIPMENT, DSL.and(DSL.optional(DSL.field("mainhand", newItemStackType)), DSL.optional(DSL.field("offhand", newItemStackType)), DSL.optional(DSL.field(PartNames.FEET, newItemStackType)), DSL.and(DSL.optional(DSL.field("legs", newItemStackType)), DSL.optional(DSL.field("chest", newItemStackType)), DSL.optional(DSL.field(PartNames.HEAD, newItemStackType)), DSL.and(DSL.optional(DSL.field(PartNames.BODY, newItemStackType)), DSL.optional(DSL.field("saddle", newItemStackType)), DSL.remainderType()))))));
        if (!oldEquipmentType.equals(getInputSchema().getType(References.ENTITY_EQUIPMENT))) {
            throw new IllegalStateException("Input entity_equipment type does not match expected");
        }
        if (!newEquipmentType.equals(getOutputSchema().getType(References.ENTITY_EQUIPMENT))) {
            throw new IllegalStateException("Output entity_equipment type does not match expected");
        }
        return fixTypeEverywhere("EquipmentFormatFix", oldEquipmentType, newEquipmentType, ops -> {
            Predicate predicate = itemStack -> {
                return new Typed(oldItemStackType, ops, itemStack).getOptional(idFinder).isEmpty();
            };
            return namedOldEquipment -> {
                String typeName = (String) namedOldEquipment.getFirst();
                Pair pair = (Pair) namedOldEquipment.getSecond();
                List list = (List) ((Either) pair.getFirst()).map(Function.identity(), ignored -> {
                    return List.of();
                });
                List list2 = (List) ((Either) ((Pair) pair.getSecond()).getFirst()).map(Function.identity(), ignored2 -> {
                    return List.of();
                });
                Either either = (Either) ((Pair) ((Pair) pair.getSecond()).getSecond()).getFirst();
                Either either2 = (Either) ((Pair) ((Pair) pair.getSecond()).getSecond()).getSecond();
                Either itemFromList = getItemFromList(0, list, predicate);
                Either itemFromList2 = getItemFromList(1, list, predicate);
                Either itemFromList3 = getItemFromList(2, list, predicate);
                Either itemFromList4 = getItemFromList(3, list, predicate);
                Either itemFromList5 = getItemFromList(0, list2, predicate);
                Either itemFromList6 = getItemFromList(1, list2, predicate);
                if (areAllEmpty(either, either2, itemFromList, itemFromList2, itemFromList3, itemFromList4, itemFromList5, itemFromList6)) {
                    return Pair.of(typeName, Either.right(Unit.INSTANCE));
                }
                return Pair.of(typeName, Either.left(Pair.of(itemFromList5, Pair.of(itemFromList6, Pair.of(itemFromList, Pair.of(itemFromList2, Pair.of(itemFromList3, Pair.of(itemFromList4, Pair.of(either, Pair.of(either2, new Dynamic(ops)))))))))));
            };
        });
    }

    @SafeVarargs
    private static boolean areAllEmpty(final Either<?, Unit>... fields) {
        for (Either<?, Unit> field : fields) {
            if (field.right().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static <ItemStack> Either<ItemStack, Unit> getItemFromList(final int index, final List<ItemStack> items, final Predicate<ItemStack> isPlaceholder) {
        if (index >= items.size()) {
            return Either.right(Unit.INSTANCE);
        }
        ItemStack item = items.get(index);
        if (isPlaceholder.test(item)) {
            return Either.right(Unit.INSTANCE);
        }
        return Either.left(item);
    }
}
