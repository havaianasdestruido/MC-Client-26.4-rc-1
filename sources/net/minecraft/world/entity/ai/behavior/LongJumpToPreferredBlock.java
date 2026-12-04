package net.minecraft.world.entity.ai.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos;
import net.minecraft.world.level.block.Block;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/LongJumpToPreferredBlock.class */
public class LongJumpToPreferredBlock<E extends Mob> extends LongJumpToRandomPos<E> {
    private final TagKey<Block> preferredBlockTag;
    private final float preferredBlocksChance;
    private final List<LongJumpToRandomPos.PossibleJump> notPrefferedJumpCandidates;
    private boolean currentlyWantingPreferredOnes;

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos, net.minecraft.world.entity.ai.behavior.Behavior
    public /* bridge */ /* synthetic */ void start(final ServerLevel level, final LivingEntity body, final long timestamp) {
        start(level, (ServerLevel) ((Mob) body), timestamp);
    }

    public LongJumpToPreferredBlock(final UniformInt timeBetweenLongJumps, final int maxLongJumpHeight, final int maxLongJumpWidth, final float maxJumpVelocity, final Function<E, SoundEvent> getJumpSound, final TagKey<Block> preferredBlockTag, final float preferredBlocksChance, final BiPredicate<E, BlockPos> acceptableLandingSpot) {
        super(timeBetweenLongJumps, maxLongJumpHeight, maxLongJumpWidth, maxJumpVelocity, getJumpSound, acceptableLandingSpot);
        this.notPrefferedJumpCandidates = new ArrayList();
        this.preferredBlockTag = preferredBlockTag;
        this.preferredBlocksChance = preferredBlocksChance;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos
    public void start(final ServerLevel level, final E body, final long timestamp) {
        super.start(level, (ServerLevel) body, timestamp);
        this.notPrefferedJumpCandidates.clear();
        this.currentlyWantingPreferredOnes = body.getRandom().nextFloat() < this.preferredBlocksChance;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.LongJumpToRandomPos
    public Optional<LongJumpToRandomPos.PossibleJump> getJumpCandidate(final ServerLevel level) {
        if (!this.currentlyWantingPreferredOnes) {
            return super.getJumpCandidate(level);
        }
        BlockPos.MutableBlockPos testPos = new BlockPos.MutableBlockPos();
        while (!this.jumpCandidates.isEmpty()) {
            Optional<LongJumpToRandomPos.PossibleJump> jumpCandidate = super.getJumpCandidate(level);
            if (jumpCandidate.isPresent()) {
                LongJumpToRandomPos.PossibleJump possibleJump = jumpCandidate.get();
                if (level.getBlockState(testPos.setWithOffset(possibleJump.targetPos(), Direction.DOWN)).is((TagKey) this.preferredBlockTag)) {
                    return jumpCandidate;
                }
                this.notPrefferedJumpCandidates.add(possibleJump);
            }
        }
        if (!this.notPrefferedJumpCandidates.isEmpty()) {
            return Optional.of(this.notPrefferedJumpCandidates.remove(0));
        }
        return Optional.empty();
    }
}
