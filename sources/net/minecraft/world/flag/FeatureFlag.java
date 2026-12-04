package net.minecraft.world.flag;

/* loaded from: client (1).jar:net/minecraft/world/flag/FeatureFlag.class */
public class FeatureFlag {
    final FeatureFlagUniverse universe;
    final long mask;

    /* JADX INFO: Access modifiers changed from: package-private */
    public FeatureFlag(final FeatureFlagUniverse universe, final int bit) {
        this.universe = universe;
        this.mask = 1 << bit;
    }
}
