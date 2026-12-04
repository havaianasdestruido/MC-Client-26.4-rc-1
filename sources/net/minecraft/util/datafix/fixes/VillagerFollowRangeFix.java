package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.NbtUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/VillagerFollowRangeFix.class */
public class VillagerFollowRangeFix extends NamedEntityFix {
    private static final double ORIGINAL_VALUE = 16.0d;
    private static final double NEW_BASE_VALUE = 48.0d;

    public VillagerFollowRangeFix(final Schema outputSchema) {
        super(outputSchema, false, "Villager Follow Range Fix", References.ENTITY, "minecraft:villager");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), VillagerFollowRangeFix::fixValue);
    }

    private static Dynamic<?> fixValue(final Dynamic<?> tag) {
        return tag.update("Attributes", attributes -> {
            return tag.createList(attributes.asStream().map(attribute -> {
                if (!attribute.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(LocalTime.ROOT_LOCALE).equals("generic.follow_range") || attribute.get("Base").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) != 16.0d) {
                    return attribute;
                }
                return attribute.set("Base", attribute.createDouble((double) NEW_BASE_VALUE));
            }));
        });
    }
}
