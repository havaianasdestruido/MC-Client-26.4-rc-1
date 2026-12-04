package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/heightproviders/ConstantHeight.class */
public class ConstantHeight extends HeightProvider {
    public static final ConstantHeight ZERO = new ConstantHeight(VerticalAnchor.absolute(0));
    public static final MapCodec<ConstantHeight> CODEC = VerticalAnchor.CODEC.fieldOf("value").xmap(ConstantHeight::new, (v0) -> {
        return v0.getValue();
    });
    private final VerticalAnchor value;

    public static ConstantHeight of(final VerticalAnchor value) {
        return new ConstantHeight(value);
    }

    private ConstantHeight(final VerticalAnchor value) {
        this.value = value;
    }

    public VerticalAnchor getValue() {
        return this.value;
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public int sample(final RandomSource random, final VerticalAnchor.Context anchorContext) {
        return this.value.resolveY(anchorContext);
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public HeightProviderType<?> getType() {
        return HeightProviderType.CONSTANT;
    }

    public String toString() {
        return this.value.toString();
    }
}
