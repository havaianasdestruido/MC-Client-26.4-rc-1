package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/WorldBorderWarningTimeFix.class */
public class WorldBorderWarningTimeFix extends DataFix {
    private static final int TICKS_PER_SECOND = 20;

    public WorldBorderWarningTimeFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return writeFixAndRead("WorldBorderWarningTimeFix", getInputSchema().getType(References.SAVED_DATA_WORLD_BORDER), getOutputSchema().getType(References.SAVED_DATA_WORLD_BORDER), input -> {
            return input.update("data", tag -> {
                return tag.update("warning_time", warningTime -> {
                    return tag.createInt(warningTime.asInt(15) * 20);
                });
            });
        });
    }
}
