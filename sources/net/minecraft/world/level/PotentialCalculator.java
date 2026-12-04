package net.minecraft.world.level;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

/* loaded from: client (1).jar:net/minecraft/world/level/PotentialCalculator.class */
public class PotentialCalculator {
    private final List<PointCharge> charges = new ArrayList();

    /* loaded from: client (1).jar:net/minecraft/world/level/PotentialCalculator$PointCharge.class */
    private static class PointCharge {
        private final BlockPos pos;
        private final double charge;

        public PointCharge(final BlockPos pos, final double charge) {
            this.pos = pos;
            this.charge = charge;
        }

        public double getPotentialChange(final BlockPos pos) {
            double distSqr = this.pos.distSqr(pos);
            if (distSqr == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                return Double.POSITIVE_INFINITY;
            }
            return this.charge / Math.sqrt(distSqr);
        }
    }

    public void addCharge(final BlockPos pos, final double charge) {
        if (charge != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            this.charges.add(new PointCharge(pos, charge));
        }
    }

    public double getPotentialEnergyChange(final BlockPos pos, final double charge) {
        if (charge == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        double potentialChange = 0.0d;
        for (PointCharge point : this.charges) {
            potentialChange += point.getPotentialChange(pos);
        }
        return potentialChange * charge;
    }
}
