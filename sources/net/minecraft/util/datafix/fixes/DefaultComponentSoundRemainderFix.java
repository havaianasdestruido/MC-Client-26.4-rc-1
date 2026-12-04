package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/DefaultComponentSoundRemainderFix.class */
public class DefaultComponentSoundRemainderFix extends DataFix {
    public DefaultComponentSoundRemainderFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public final TypeRewriteRule makeRule() {
        Type<?> dataComponentsType = getInputSchema().getType(References.DATA_COMPONENTS);
        OpticFinder<?> equippableField = dataComponentsType.findField("minecraft:equippable");
        return fixTypeEverywhereTyped("Default sounds in consumable and equippable components fix", dataComponentsType, components -> {
            return components.updateTyped(equippableField, equippable -> {
                return equippable.update(DSL.remainderFinder(), remainder -> {
                    return setFieldIfNotPresent(setFieldIfNotPresent(remainder, "equip_sound", "minecraft:item.armor.equip_generic"), "shearing_sound", "minecraft:item.shears.snip");
                });
            }).update(DSL.remainderFinder(), componentsRemainder -> {
                return componentsRemainder.update("minecraft:consumable", consumable -> {
                    return setFieldIfNotPresent(consumable, "sound", "minecraft:entity.generic.eat");
                });
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T> Dynamic<T> setFieldIfNotPresent(final Dynamic<T> input, final String field, final String value) {
        if (input.get(field).result().isEmpty()) {
            return input.set(field, input.createString(value));
        }
        return input;
    }
}
