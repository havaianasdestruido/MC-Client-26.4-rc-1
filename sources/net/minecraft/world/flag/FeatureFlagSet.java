package net.minecraft.world.flag;

import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import java.util.Collection;

/* loaded from: client (1).jar:net/minecraft/world/flag/FeatureFlagSet.class */
public final class FeatureFlagSet {
    private static final FeatureFlagSet EMPTY = new FeatureFlagSet(null, 0);
    public static final int MAX_CONTAINER_SIZE = 64;
    private final FeatureFlagUniverse universe;
    private final long mask;

    private FeatureFlagSet(final FeatureFlagUniverse universe, final long mask) {
        this.universe = universe;
        this.mask = mask;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static FeatureFlagSet create(final FeatureFlagUniverse universe, final Collection<FeatureFlag> flags) {
        if (flags.isEmpty()) {
            return EMPTY;
        }
        long mask = computeMask(universe, 0L, flags);
        return new FeatureFlagSet(universe, mask);
    }

    public static FeatureFlagSet of() {
        return EMPTY;
    }

    public static FeatureFlagSet of(final FeatureFlag flag) {
        return new FeatureFlagSet(flag.universe, flag.mask);
    }

    public static FeatureFlagSet of(final FeatureFlag flag, final FeatureFlag... flags) {
        long mask = flags.length == 0 ? flag.mask : computeMask(flag.universe, flag.mask, Arrays.asList(flags));
        return new FeatureFlagSet(flag.universe, mask);
    }

    private static long computeMask(final FeatureFlagUniverse universe, long mask, final Iterable<FeatureFlag> flags) {
        for (FeatureFlag f : flags) {
            if (universe != f.universe) {
                throw new IllegalStateException("Mismatched feature universe, expected '" + String.valueOf(universe) + "', but got '" + String.valueOf(f.universe) + "'");
            }
            mask |= f.mask;
        }
        return mask;
    }

    public boolean contains(final FeatureFlag flag) {
        return this.universe == flag.universe && (this.mask & flag.mask) != 0;
    }

    public boolean isEmpty() {
        return equals(EMPTY);
    }

    public boolean isSubsetOf(final FeatureFlagSet set) {
        if (this.universe == null) {
            return true;
        }
        return this.universe == set.universe && (this.mask & (set.mask ^ (-1))) == 0;
    }

    public boolean intersects(final FeatureFlagSet set) {
        return (this.universe == null || set.universe == null || this.universe != set.universe || (this.mask & set.mask) == 0) ? false : true;
    }

    public FeatureFlagSet join(final FeatureFlagSet other) {
        if (this.universe == null) {
            return other;
        }
        if (other.universe == null) {
            return this;
        }
        if (this.universe != other.universe) {
            throw new IllegalArgumentException("Mismatched set elements: '" + String.valueOf(this.universe) + "' != '" + String.valueOf(other.universe) + "'");
        }
        return new FeatureFlagSet(this.universe, this.mask | other.mask);
    }

    public FeatureFlagSet subtract(final FeatureFlagSet other) {
        if (this.universe == null || other.universe == null) {
            return this;
        }
        if (this.universe != other.universe) {
            throw new IllegalArgumentException("Mismatched set elements: '" + String.valueOf(this.universe) + "' != '" + String.valueOf(other.universe) + "'");
        }
        long newMask = this.mask & (other.mask ^ (-1));
        if (newMask == 0) {
            return EMPTY;
        }
        return new FeatureFlagSet(this.universe, newMask);
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof FeatureFlagSet) {
            FeatureFlagSet that = (FeatureFlagSet) o;
            if (this.universe == that.universe && this.mask == that.mask) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return (int) HashCommon.mix(this.mask);
    }
}
