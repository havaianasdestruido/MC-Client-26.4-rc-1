package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.NbtUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LevelUUIDFix.class */
public class LevelUUIDFix extends AbstractUUIDFix {
    private static final Logger LOGGER = LogUtils.getLogger();

    public LevelUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.LEVEL);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> type = getInputSchema().getType(this.typeReference);
        OpticFinder<?> customBossEventsF = type.findField("CustomBossEvents");
        OpticFinder<?> customBossEventF = DSL.typeFinder(DSL.and(DSL.optional(DSL.field(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, getInputSchema().getTypeRaw(References.TEXT_COMPONENT))), DSL.remainderType()));
        return fixTypeEverywhereTyped("LevelUUIDFix", type, input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return updateWanderingTrader(updateDragonFight(tag));
            }).updateTyped(customBossEventsF, customBossEvents -> {
                return customBossEvents.updateTyped(customBossEventF, event -> {
                    return event.update(DSL.remainderFinder(), this::updateCustomBossEvent);
                });
            });
        });
    }

    private Dynamic<?> updateWanderingTrader(final Dynamic<?> tag) {
        return replaceUUIDString(tag, "WanderingTraderId", "WanderingTraderId").orElse(tag);
    }

    private Dynamic<?> updateDragonFight(final Dynamic<?> tag) {
        return tag.update("DimensionData", dimensionDataMap -> {
            return dimensionDataMap.updateMapValues(dimensionDataPair -> {
                return dimensionDataPair.mapSecond(dimensionData -> {
                    return dimensionData.update("DragonFight", dragonfight -> {
                        return replaceUUIDLeastMost(dragonfight, "DragonUUID", "Dragon").orElse(dragonfight);
                    });
                });
            });
        });
    }

    private Dynamic<?> updateCustomBossEvent(final Dynamic<?> tag) {
        return tag.update("Players", players -> {
            return tag.createList(players.asStream().map(player -> {
                return createUUIDFromML(player).orElseGet(() -> {
                    LOGGER.warn("CustomBossEvents contains invalid UUIDs.");
                    return player;
                });
            }));
        });
    }
}
