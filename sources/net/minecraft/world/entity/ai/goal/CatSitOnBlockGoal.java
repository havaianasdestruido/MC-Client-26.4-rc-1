package net.minecraft.world.entity.ai.goal;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.apache.commons.lang3.function.TriFunction;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/CatSitOnBlockGoal.class */
public class CatSitOnBlockGoal extends MoveToBlockGoal {
    private final Cat cat;
    private static final List<Pair<Predicate<BlockState>, TriFunction<BlockState, LevelReader, BlockPos, Boolean>>> BLOCK_TYPE_VALIDATION = List.of(Pair.of(blockState -> {
        return blockState.is((BlockState) Blocks.CHEST);
    }, blockState2, level, pos -> {
        return Boolean.valueOf(ChestBlockEntity.getOpenCount(level, pos) < 1);
    }), Pair.of(blockState3 -> {
        return blockState3.is((BlockState) Blocks.FURNACE);
    }, blockState4, level2, pos2 -> {
        return (Boolean) blockState4.getValue(FurnaceBlock.LIT);
    }), Pair.of(blockState5 -> {
        return blockState5.is((TagKey) BlockTags.BEDS);
    }, blockState6, level3, pos3 -> {
        return (Boolean) blockState6.getOptionalValue(BedBlock.PART).map(v -> {
            return Boolean.valueOf(v != BedPart.HEAD);
        }).orElse(true);
    }));

    public CatSitOnBlockGoal(final Cat cat, final double speedModifier) {
        super(cat, speedModifier, 8);
        this.cat = cat;
    }

    @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return this.cat.isTame() && !this.cat.isOrderedToSit() && super.canUse();
    }

    @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        super.start();
        this.cat.setInSittingPose(false);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        super.stop();
        this.cat.setInSittingPose(false);
    }

    @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        super.tick();
        this.cat.setInSittingPose(isReachedTarget());
    }

    @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
    protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
        if (!level.isEmptyBlock(pos.above())) {
            return false;
        }
        BlockState blockState = level.getBlockState(pos);
        if (!blockState.is((TagKey) BlockTags.CATS_CAN_SIT_ON)) {
            return false;
        }
        for (Pair<Predicate<BlockState>, TriFunction<BlockState, LevelReader, BlockPos, Boolean>> blockValidation : BLOCK_TYPE_VALIDATION) {
            if (((Predicate) blockValidation.getFirst()).test(blockState)) {
                return ((Boolean) ((TriFunction) blockValidation.getSecond()).apply(blockState, level, pos)).booleanValue();
            }
        }
        return true;
    }
}
