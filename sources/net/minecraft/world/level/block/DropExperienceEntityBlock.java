package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/DropExperienceEntityBlock.class */
public abstract class DropExperienceEntityBlock extends BaseEntityBlock {
    private final IntProvider xpRange;

    /* JADX INFO: Access modifiers changed from: protected */
    public DropExperienceEntityBlock(final IntProvider xpRange, final BlockBehaviour.Properties properties) {
        super(properties);
        this.xpRange = xpRange;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience, final Entity breaker) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience, breaker);
        if (dropExperience) {
            tryDropExperience(level, pos, tool, this.xpRange);
        }
    }
}
