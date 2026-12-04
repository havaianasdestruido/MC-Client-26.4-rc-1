package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Set;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemInstance;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/SaddleEquipmentSlotFix.class */
public class SaddleEquipmentSlotFix extends DataFix {
    private static final Set<String> ENTITIES_WITH_SADDLE_ITEM = Set.of("minecraft:horse", "minecraft:skeleton_horse", "minecraft:zombie_horse", "minecraft:donkey", "minecraft:mule", "minecraft:camel", "minecraft:llama", "minecraft:trader_llama");
    private static final Set<String> ENTITIES_WITH_SADDLE_FLAG = Set.of("minecraft:pig", "minecraft:strider");
    private static final String SADDLE_FLAG = "Saddle";
    private static final String NEW_SADDLE = "saddle";

    public SaddleEquipmentSlotFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        TaggedChoice.TaggedChoiceType<String> entityIdType = getInputSchema().findChoiceType(References.ENTITY);
        OpticFinder<Pair<String, ?>> entityIdF = DSL.typeFinder(entityIdType);
        Type<?> inputType = getInputSchema().getType(References.ENTITY);
        Type<?> outputType = getOutputSchema().getType(References.ENTITY);
        Type<?> patchedInputType = ExtraDataFixUtils.patchSubType(inputType, inputType, outputType);
        return fixTypeEverywhereTyped("SaddleEquipmentSlotFix", inputType, outputType, input -> {
            String entityId = (String) input.getOptional(entityIdF).map((v0) -> {
                return v0.getFirst();
            }).map(NamespacedSchema::ensureNamespaced).orElse(LocalTime.ROOT_LOCALE);
            Typed<?> fixedInput = ExtraDataFixUtils.cast(patchedInputType, input);
            if (ENTITIES_WITH_SADDLE_ITEM.contains(entityId)) {
                return ExtraDataFixUtils.writeAndReadTypedOrThrow(fixedInput, outputType, SaddleEquipmentSlotFix::fixEntityWithSaddleItem);
            }
            if (ENTITIES_WITH_SADDLE_FLAG.contains(entityId)) {
                return ExtraDataFixUtils.writeAndReadTypedOrThrow(fixedInput, outputType, SaddleEquipmentSlotFix::fixEntityWithSaddleFlag);
            }
            return ExtraDataFixUtils.cast(outputType, input);
        });
    }

    private static Dynamic<?> fixEntityWithSaddleItem(final Dynamic<?> input) {
        if (input.get("SaddleItem").result().isEmpty()) {
            return input;
        }
        return fixDropChances(input.renameField("SaddleItem", NEW_SADDLE));
    }

    private static Dynamic<?> fixEntityWithSaddleFlag(Dynamic<?> tag) {
        boolean hasSaddle = tag.get(SADDLE_FLAG).asBoolean(false);
        Dynamic<?> tag2 = tag.remove(SADDLE_FLAG);
        if (!hasSaddle) {
            return tag2;
        }
        Dynamic<?> saddleItem = tag2.emptyMap().set("id", tag2.createString("minecraft:saddle")).set(ItemInstance.FIELD_COUNT, tag2.createInt(1));
        return fixDropChances(tag2.set(NEW_SADDLE, saddleItem));
    }

    private static Dynamic<?> fixDropChances(final Dynamic<?> tag) {
        Dynamic<?> dropChances = tag.get(Mob.TAG_DROP_CHANCES).orElseEmptyMap().set(NEW_SADDLE, tag.createFloat(2.0f));
        return tag.set(Mob.TAG_DROP_CHANCES, dropChances);
    }
}
