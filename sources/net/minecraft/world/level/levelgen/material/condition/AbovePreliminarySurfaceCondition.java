package net.minecraft.world.level.levelgen.material.condition;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/condition/AbovePreliminarySurfaceCondition.class */
public enum AbovePreliminarySurfaceCondition implements MaterialCondition {
    INSTANCE;
    
    public static final MapCodec<AbovePreliminarySurfaceCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override // net.minecraft.world.level.levelgen.material.condition.MaterialCondition
    public MapCodec<AbovePreliminarySurfaceCondition> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.material.condition.MaterialCondition
    public ConditionEvaluator compile(final MaterialRuleContext context) {
        return () -> {
            return context.blockY() >= context.getMinSurfaceLevel();
        };
    }
}
