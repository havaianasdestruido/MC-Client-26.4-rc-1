package net.minecraft.world.level.levelgen.material.condition;

import com.mojang.serialization.MapCodec;
import java.util.Objects;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/condition/SteepCondition.class */
public enum SteepCondition implements MaterialCondition {
    INSTANCE;
    
    public static final MapCodec<SteepCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override // net.minecraft.world.level.levelgen.material.condition.MaterialCondition
    public MapCodec<SteepCondition> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.material.condition.MaterialCondition
    public ConditionEvaluator compile(final MaterialRuleContext context) {
        return new MaterialRuleContext.LazyXZCondition(this, context) { // from class: net.minecraft.world.level.levelgen.material.condition.SteepCondition.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.level.levelgen.material.MaterialRuleContext.LazyXZCondition
            protected boolean compute() {
                return this.context.surfaceGradientX() <= -4 || this.context.surfaceGradientZ() >= 4;
            }
        };
    }
}
