package net.minecraft.world.phys.shapes;

import com.google.common.math.IntMath;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.world.phys.shapes.IndexMerger;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/DiscreteCubeMerger.class */
public final class DiscreteCubeMerger implements IndexMerger {
    private final CubePointRange result;
    private final int firstDiv;
    private final int secondDiv;

    /* JADX INFO: Access modifiers changed from: package-private */
    public DiscreteCubeMerger(final int firstSize, final int secondSize) {
        this.result = new CubePointRange((int) Shapes.lcm(firstSize, secondSize));
        int gcd = IntMath.gcd(firstSize, secondSize);
        this.firstDiv = firstSize / gcd;
        this.secondDiv = secondSize / gcd;
    }

    @Override // net.minecraft.world.phys.shapes.IndexMerger
    public boolean forMergedIndexes(final IndexMerger.IndexConsumer consumer) {
        int size = this.result.size() - 1;
        for (int i = 0; i < size; i++) {
            if (!consumer.merge(i / this.secondDiv, i / this.firstDiv, i)) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.phys.shapes.IndexMerger
    public int size() {
        return this.result.size();
    }

    @Override // net.minecraft.world.phys.shapes.IndexMerger
    public DoubleList getList() {
        return this.result;
    }
}
