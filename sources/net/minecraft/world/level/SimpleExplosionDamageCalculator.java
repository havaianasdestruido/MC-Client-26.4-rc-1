package net.minecraft.world.level;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/world/level/SimpleExplosionDamageCalculator.class */
public class SimpleExplosionDamageCalculator extends ExplosionDamageCalculator {
    private final boolean explodesBlocks;
    private final boolean damagesEntities;
    private final Optional<Float> knockbackMultiplier;
    private final Optional<HolderSet<Block>> immuneBlocks;

    public SimpleExplosionDamageCalculator(final boolean explodesBlocks, final boolean damagesEntities, final Optional<Float> knockbackMultiplier, final Optional<HolderSet<Block>> immuneBlocks) {
        this.explodesBlocks = explodesBlocks;
        this.damagesEntities = damagesEntities;
        this.knockbackMultiplier = knockbackMultiplier;
        this.immuneBlocks = immuneBlocks;
    }

    @Override // net.minecraft.world.level.ExplosionDamageCalculator
    public Optional<Float> getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState block, final FluidState fluid) {
        if (this.immuneBlocks.isPresent()) {
            if (block.is((HolderSet) this.immuneBlocks.get())) {
                return Optional.of(Float.valueOf(3600000.0f));
            }
            return Optional.empty();
        }
        return super.getBlockExplosionResistance(explosion, level, pos, block, fluid);
    }

    @Override // net.minecraft.world.level.ExplosionDamageCalculator
    public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float power) {
        return this.explodesBlocks;
    }

    @Override // net.minecraft.world.level.ExplosionDamageCalculator
    public boolean shouldDamageEntity(final Explosion explosion, final Entity entity) {
        return this.damagesEntities;
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0020 A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:11:0x0024  */
    @Override // net.minecraft.world.level.ExplosionDamageCalculator
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public float getKnockbackMultiplier(final net.minecraft.world.entity.Entity r5) {
        /*
            r4 = this;
            r0 = r5
            boolean r0 = r0 instanceof net.minecraft.world.entity.player.Player
            if (r0 == 0) goto L1a
            r0 = r5
            net.minecraft.world.entity.player.Player r0 = (net.minecraft.world.entity.player.Player) r0
            r7 = r0
            r0 = r7
            net.minecraft.world.entity.player.Abilities r0 = r0.getAbilities()
            boolean r0 = r0.flying
            if (r0 == 0) goto L1a
            r0 = 1
            goto L1b
        L1a:
            r0 = 0
        L1b:
            r6 = r0
            r0 = r6
            if (r0 == 0) goto L24
            r0 = 0
            goto L38
        L24:
            r0 = r4
            java.util.Optional<java.lang.Float> r0 = r0.knockbackMultiplier
            r1 = r4
            r2 = r5
            float r1 = () -> { // java.util.function.Supplier.get():java.lang.Object
                return r1.lambda$getKnockbackMultiplier$0(r2);
            }
            java.lang.Object r0 = r0.orElseGet(r1)
            java.lang.Float r0 = (java.lang.Float) r0
            float r0 = r0.floatValue()
        L38:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.SimpleExplosionDamageCalculator.getKnockbackMultiplier(net.minecraft.world.entity.Entity):float");
    }
}
