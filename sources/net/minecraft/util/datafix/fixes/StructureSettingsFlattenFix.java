package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/StructureSettingsFlattenFix.class */
public class StructureSettingsFlattenFix extends DataFix {
    public StructureSettingsFlattenFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> worldGenSettingsType = getInputSchema().getType(References.WORLD_GEN_SETTINGS);
        OpticFinder<?> dimensions = worldGenSettingsType.findField("dimensions");
        return fixTypeEverywhereTyped("StructureSettingsFlatten", worldGenSettingsType, input -> {
            return input.updateTyped(dimensions, typed -> {
                return ExtraDataFixUtils.writeAndReadTypedOrThrow(typed, dimensions.type(), serialized -> {
                    return serialized.updateMapValues(StructureSettingsFlattenFix::fixDimension);
                });
            });
        });
    }

    private static Pair<Dynamic<?>, Dynamic<?>> fixDimension(final Pair<Dynamic<?>, Dynamic<?>> entry) {
        Dynamic<?> dimension = (Dynamic) entry.getSecond();
        return Pair.of((Dynamic) entry.getFirst(), dimension.update("generator", g -> {
            return g.update("settings", s -> {
                return s.update("structures", StructureSettingsFlattenFix::fixStructures);
            });
        }));
    }

    private static Dynamic<?> fixStructures(final Dynamic<?> input) {
        Dynamic<?> structures = input.get("structures").orElseEmptyMap().updateMapValues(p -> {
            return p.mapSecond(s -> {
                return s.set(ChunkRegionIoEvent.Fields.TYPE, input.createString("minecraft:random_spread"));
            });
        });
        return (Dynamic) DataFixUtils.orElse(input.get("stronghold").result().map(stronghold -> {
            return structures.set("minecraft:stronghold", stronghold.set(ChunkRegionIoEvent.Fields.TYPE, input.createString("minecraft:concentric_rings")));
        }), structures);
    }
}
