package net.minecraft.world.level.levelgen.material.rule;

import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/rule/RuleEvaluator.class */
public interface RuleEvaluator {
    BlockState tryApply(int blockX, int blockY, int blockZ);
}
