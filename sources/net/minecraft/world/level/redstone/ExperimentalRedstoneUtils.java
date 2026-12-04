package net.minecraft.world.level.redstone;

import net.minecraft.core.Direction;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

/* loaded from: client (1).jar:net/minecraft/world/level/redstone/ExperimentalRedstoneUtils.class */
public class ExperimentalRedstoneUtils {
    public static Orientation initialOrientation(final Level level, final Direction front, final Direction up) {
        if (level.enabledFeatures().contains(FeatureFlags.REDSTONE_EXPERIMENTS)) {
            Orientation orientation = Orientation.random(level.getRandom()).withSideBias(Orientation.SideBias.LEFT);
            if (up != null) {
                orientation = orientation.withUp(up);
            }
            if (front != null) {
                orientation = orientation.withFront(front);
            }
            return orientation;
        }
        return null;
    }

    public static Orientation withFront(final Orientation orientation, final Direction front) {
        if (orientation == null) {
            return null;
        }
        return orientation.withFront(front);
    }
}
