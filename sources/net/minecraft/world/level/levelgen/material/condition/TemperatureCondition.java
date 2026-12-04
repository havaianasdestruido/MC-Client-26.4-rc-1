package net.minecraft.world.level.levelgen.material.condition;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/condition/TemperatureCondition.class */
public enum TemperatureCondition implements MaterialCondition {
    INSTANCE;
    
    public static final MapCodec<TemperatureCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override // net.minecraft.world.level.levelgen.material.condition.MaterialCondition
    public MapCodec<TemperatureCondition> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.material.condition.MaterialCondition
    public ConditionEvaluator compile(final MaterialRuleContext context) {
        return () -> {
            return context.getBiome().value().coldEnoughToSnow(context.blockPos(), context.getSeaLevel());
        };
    }
}
