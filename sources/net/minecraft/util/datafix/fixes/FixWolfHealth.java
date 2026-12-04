package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicLike;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.entity.LivingEntity;
import org.apache.commons.lang3.mutable.MutableBoolean;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/FixWolfHealth.class */
public class FixWolfHealth extends NamedEntityFix {
    private static final String WOLF_ID = "minecraft:wolf";
    private static final String WOLF_HEALTH = "minecraft:generic.max_health";

    public FixWolfHealth(final Schema outputSchema) {
        super(outputSchema, false, "FixWolfHealth", References.ENTITY, WOLF_ID);
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), dynamic -> {
            MutableBoolean healthAdjusted = new MutableBoolean(false);
            Dynamic dynamic = dynamic.update("Attributes", attributes -> {
                return attributes.createList(attributes.asStream().map(attribute -> {
                    if (NamespacedSchema.namespacedIdMatches((DynamicLike<?>) attribute.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG), WOLF_HEALTH)) {
                        return attribute.update("Base", base -> {
                            if (base.asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) == 20.0d) {
                                healthAdjusted.setTrue();
                                return base.createDouble(40.0d);
                            }
                            return base;
                        });
                    }
                    return attribute;
                }));
            });
            if (healthAdjusted.isTrue()) {
                dynamic = dynamic.update(LivingEntity.TAG_HEALTH, health -> {
                    return health.createFloat(health.asFloat(0.0f) * 2.0f);
                });
            }
            return dynamic;
        });
    }
}
