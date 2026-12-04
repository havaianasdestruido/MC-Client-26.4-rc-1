package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/VillagerDataFix.class */
public class VillagerDataFix extends NamedEntityFix {
    public VillagerDataFix(final Schema schema, final String entityType) {
        super(schema, false, "Villager profession data fix (" + entityType + ")", References.ENTITY, entityType);
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        Dynamic<?> remainder = (Dynamic) entity.get(DSL.remainderFinder());
        return entity.set(DSL.remainderFinder(), remainder.remove("Profession").remove("Career").remove("CareerLevel").set("VillagerData", remainder.createMap(ImmutableMap.of(remainder.createString(ChunkRegionIoEvent.Fields.TYPE), remainder.createString(ChunkHeightAndBiomeFix.DEFAULT_BIOME), remainder.createString("profession"), remainder.createString(upgradeData(remainder.get("Profession").asInt(0), remainder.get("Career").asInt(0))), remainder.createString("level"), (Dynamic) DataFixUtils.orElse(remainder.get("CareerLevel").result(), remainder.createInt(1))))));
    }

    private static String upgradeData(final int profession, final int career) {
        if (profession == 0) {
            if (career == 2) {
                return "minecraft:fisherman";
            }
            if (career == 3) {
                return "minecraft:shepherd";
            }
            if (career == 4) {
                return "minecraft:fletcher";
            }
            return "minecraft:farmer";
        } else if (profession == 1) {
            if (career == 2) {
                return "minecraft:cartographer";
            }
            return "minecraft:librarian";
        } else if (profession == 2) {
            return "minecraft:cleric";
        } else {
            if (profession == 3) {
                if (career == 2) {
                    return "minecraft:weaponsmith";
                }
                if (career == 3) {
                    return "minecraft:toolsmith";
                }
                return "minecraft:armorer";
            } else if (profession == 4) {
                if (career == 2) {
                    return "minecraft:leatherworker";
                }
                return "minecraft:butcher";
            } else if (profession == 5) {
                return "minecraft:nitwit";
            } else {
                return "minecraft:none";
            }
        }
    }
}
