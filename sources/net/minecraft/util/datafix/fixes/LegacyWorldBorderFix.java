package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LegacyWorldBorderFix.class */
public class LegacyWorldBorderFix extends DataFix {
    private static final double MAX_BORDER_SIZE = 5.9999968E7d;

    public LegacyWorldBorderFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("LegacyWorldBorderFix", getInputSchema().getType(References.LEVEL), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                Dynamic<?> worldBorder = tag.emptyMap().set("center_x", tag.createDouble(tag.get("BorderCenterX").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))).set("center_z", tag.createDouble(tag.get("BorderCenterZ").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))).set(StructureTemplate.SIZE_TAG, tag.createDouble(tag.get("BorderSize").asDouble(5.9999968E7d))).set("lerp_time", tag.createLong(tag.get("BorderSizeLerpTime").asLong(0L))).set("lerp_target", tag.createDouble(tag.get("BorderSizeLerpTarget").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))).set("safe_zone", tag.createDouble(tag.get("BorderSafeZone").asDouble(5.0d))).set("damage_per_block", tag.createDouble(tag.get("BorderDamagePerBlock").asDouble(0.2d))).set("warning_blocks", tag.createInt(tag.get("BorderWarningBlocks").asInt(5))).set("warning_time", tag.createInt(tag.get("BorderWarningTime").asInt(15)));
                return tag.remove("BorderCenterX").remove("BorderCenterZ").remove("BorderSize").remove("BorderSizeLerpTime").remove("BorderSizeLerpTarget").remove("BorderSafeZone").remove("BorderDamagePerBlock").remove("BorderWarningBlocks").remove("BorderWarningTime").set("world_border", worldBorder);
            });
        });
    }
}
