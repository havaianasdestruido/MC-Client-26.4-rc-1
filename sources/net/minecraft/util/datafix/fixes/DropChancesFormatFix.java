package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.List;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.world.entity.Mob;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/DropChancesFormatFix.class */
public class DropChancesFormatFix extends DataFix {
    private static final List<String> ARMOR_SLOT_NAMES = List.of(PartNames.FEET, "legs", "chest", PartNames.HEAD);
    private static final List<String> HAND_SLOT_NAMES = List.of("mainhand", "offhand");
    private static final float DEFAULT_CHANCE = 0.085f;

    public DropChancesFormatFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("DropChancesFormatFix", getInputSchema().getType(References.ENTITY), input -> {
            return input.update(DSL.remainderFinder(), remainder -> {
                List<Float> armorDropChances = parseDropChances(remainder.get("ArmorDropChances"));
                List<Float> handDropChances = parseDropChances(remainder.get("HandDropChances"));
                float bodyArmorDropChance = ((Float) remainder.get("body_armor_drop_chance").asNumber().result().map((v0) -> {
                    return v0.floatValue();
                }).orElse(Float.valueOf(0.085f))).floatValue();
                Dynamic remainder = remainder.remove("ArmorDropChances").remove("HandDropChances").remove("body_armor_drop_chance");
                Dynamic<?> slotChances = addSlotChances(addSlotChances(remainder.emptyMap(), armorDropChances, ARMOR_SLOT_NAMES), handDropChances, HAND_SLOT_NAMES);
                if (bodyArmorDropChance != 0.085f) {
                    slotChances = slotChances.set(PartNames.BODY, remainder.createFloat(bodyArmorDropChance));
                }
                if (!slotChances.equals(remainder.emptyMap())) {
                    return remainder.set(Mob.TAG_DROP_CHANCES, slotChances);
                }
                return remainder;
            });
        });
    }

    private static Dynamic<?> addSlotChances(Dynamic<?> output, final List<Float> chances, final List<String> slotNames) {
        for (int i = 0; i < slotNames.size() && i < chances.size(); i++) {
            String slot = slotNames.get(i);
            float chance = chances.get(i).floatValue();
            if (chance != 0.085f) {
                output = output.set(slot, output.createFloat(chance));
            }
        }
        return output;
    }

    private static List<Float> parseDropChances(final OptionalDynamic<?> value) {
        return value.asStream().map(dynamic -> {
            return Float.valueOf(dynamic.asFloat(0.085f));
        }).toList();
    }
}
