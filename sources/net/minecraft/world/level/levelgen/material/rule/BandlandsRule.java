package net.minecraft.world.level.levelgen.material.rule;

import com.mojang.serialization.MapCodec;
import java.util.Objects;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/rule/BandlandsRule.class */
public enum BandlandsRule implements MaterialRule {
    INSTANCE;
    
    public static final MapCodec<BandlandsRule> CODEC = MapCodec.unit(INSTANCE);

    @Override // net.minecraft.world.level.levelgen.material.rule.MaterialRule
    public MapCodec<BandlandsRule> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.material.rule.MaterialRule
    public RuleEvaluator compile(final MaterialRuleContext context) {
        Objects.requireNonNull(context);
        return this::getBand;
    }
}
