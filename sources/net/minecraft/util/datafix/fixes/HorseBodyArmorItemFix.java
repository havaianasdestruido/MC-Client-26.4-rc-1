package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Streams;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix.class */
public class HorseBodyArmorItemFix extends NamedEntityWriteReadFix {
    private final String previousBodyArmorTag;
    private final boolean clearArmorItems;

    public HorseBodyArmorItemFix(final Schema outputSchema, final String entityName, final String previousBodyArmorTag, final boolean clearArmorItems) {
        super(outputSchema, true, "Horse armor fix for " + entityName, References.ENTITY, entityName);
        this.previousBodyArmorTag = previousBodyArmorTag;
        this.clearArmorItems = clearArmorItems;
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityWriteReadFix
    protected <T> Dynamic<T> fix(final Dynamic<T> input) {
        Optional<? extends Dynamic<?>> previousBodyArmor = input.get(this.previousBodyArmorTag).result();
        if (previousBodyArmor.isPresent()) {
            Dynamic<?> bodyArmorItem = previousBodyArmor.get();
            Dynamic<T> output = input.remove(this.previousBodyArmorTag);
            if (this.clearArmorItems) {
                output = output.update("ArmorItems", armorItems -> {
                    return armorItems.createList(Streams.mapWithIndex(armorItems.asStream(), entry, index -> {
                        return index == 2 ? entry.emptyMap() : entry;
                    }));
                }).update("ArmorDropChances", armorDropChances -> {
                    return armorDropChances.createList(Streams.mapWithIndex(armorDropChances.asStream(), entry, index -> {
                        return index == 2 ? entry.createFloat(0.085f) : entry;
                    }));
                });
            }
            return output.set("body_armor_item", bodyArmorItem).set("body_armor_drop_chance", input.createFloat(2.0f));
        }
        return input;
    }
}
