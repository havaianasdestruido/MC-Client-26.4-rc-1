package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BeehiveFieldRenameFix.class */
public class BeehiveFieldRenameFix extends DataFix {
    public BeehiveFieldRenameFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    private Dynamic<?> fixBeehive(final Dynamic<?> beehive) {
        return beehive.remove("Bees");
    }

    private Dynamic<?> fixBee(Dynamic<?> bee) {
        return bee.remove("EntityData").renameField("TicksInHive", "ticks_in_hive").renameField("MinOccupationTicks", "min_ticks_in_hive");
    }

    public TypeRewriteRule makeRule() {
        Type<?> beehiveType = getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:beehive");
        OpticFinder<?> beehiveF = DSL.namedChoice("minecraft:beehive", beehiveType);
        List.ListType<?> beesType = beehiveType.findFieldType("Bees");
        Type<?> beeType = beesType.getElement();
        OpticFinder<?> beesF = DSL.fieldFinder("Bees", beesType);
        OpticFinder<?> beeF = DSL.typeFinder(beeType);
        Type<?> entityType = getInputSchema().getType(References.BLOCK_ENTITY);
        Type<?> newEntityType = getOutputSchema().getType(References.BLOCK_ENTITY);
        return fixTypeEverywhereTyped("BeehiveFieldRenameFix", entityType, newEntityType, input -> {
            return ExtraDataFixUtils.cast(newEntityType, input.updateTyped(beehiveF, beehive -> {
                return beehive.update(DSL.remainderFinder(), this::fixBeehive).updateTyped(beesF, bees -> {
                    return bees.updateTyped(beeF, bee -> {
                        return bee.update(DSL.remainderFinder(), this::fixBee);
                    });
                });
            }));
        });
    }
}
