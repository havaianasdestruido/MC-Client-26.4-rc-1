package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LegacyDimensionIdFix.class */
public class LegacyDimensionIdFix extends DataFix {
    public LegacyDimensionIdFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        TypeRewriteRule playerRule = fixTypeEverywhereTyped("PlayerLegacyDimensionFix", getInputSchema().getType(References.PLAYER), input -> {
            return input.update(DSL.remainderFinder(), this::fixPlayer);
        });
        Type<?> dataType = getInputSchema().getType(References.SAVED_DATA_MAP_DATA);
        OpticFinder<?> mapDataF = dataType.findField("data");
        TypeRewriteRule mapRule = fixTypeEverywhereTyped("MapLegacyDimensionFix", dataType, input2 -> {
            return input2.updateTyped(mapDataF, data -> {
                return data.update(DSL.remainderFinder(), this::fixMap);
            });
        });
        return TypeRewriteRule.seq(playerRule, mapRule);
    }

    private <T> Dynamic<T> fixMap(final Dynamic<T> remainder) {
        return remainder.update(ChunkRegionIoEvent.Fields.DIMENSION, this::fixDimensionId);
    }

    private <T> Dynamic<T> fixPlayer(final Dynamic<T> remainder) {
        return remainder.update(ServerPlayer.TAG_DIMENSION, this::fixDimensionId);
    }

    private <T> Dynamic<T> fixDimensionId(final Dynamic<T> id) {
        return (Dynamic) DataFixUtils.orElse(id.asNumber().result().map(legacyId -> {
            switch (legacyId.intValue()) {
                case -1:
                    return id.createString("minecraft:the_nether");
                case 1:
                    return id.createString("minecraft:the_end");
                default:
                    return id.createString("minecraft:overworld");
            }
        }), id);
    }
}
