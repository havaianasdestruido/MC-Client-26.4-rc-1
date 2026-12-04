package net.minecraft.util.valueproviders;

import java.util.Arrays;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/util/valueproviders/MultipliedFloats.class */
public class MultipliedFloats implements SampledFloat {
    private final SampledFloat[] values;

    public MultipliedFloats(final SampledFloat... values) {
        this.values = values;
    }

    @Override // net.minecraft.util.valueproviders.SampledFloat
    public float sample(final RandomSource random) {
        SampledFloat[] sampledFloatArr;
        float result = 1.0f;
        for (SampledFloat value : this.values) {
            result *= value.sample(random);
        }
        return result;
    }

    public String toString() {
        return "MultipliedFloats" + Arrays.toString(this.values);
    }
}
