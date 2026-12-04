package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/AxisAlignedLinearPosTest.class */
public class AxisAlignedLinearPosTest extends PosRuleTest {
    public static final MapCodec<AxisAlignedLinearPosTest> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.FLOAT.optionalFieldOf("min_chance", Float.valueOf(0.0f)).forGetter(p -> {
            return Float.valueOf(p.minChance);
        }), Codec.FLOAT.optionalFieldOf("max_chance", Float.valueOf(0.0f)).forGetter(p2 -> {
            return Float.valueOf(p2.maxChance);
        }), Codec.INT.optionalFieldOf("min_dist", 0).forGetter(p3 -> {
            return Integer.valueOf(p3.minDist);
        }), Codec.INT.optionalFieldOf("max_dist", 0).forGetter(p4 -> {
            return Integer.valueOf(p4.maxDist);
        }), Direction.Axis.CODEC.optionalFieldOf("axis", Direction.Axis.Y).forGetter(p5 -> {
            return p5.axis;
        })).apply(i, (v1, v2, v3, v4, v5) -> {
            return new AxisAlignedLinearPosTest(v1, v2, v3, v4, v5);
        });
    });
    private final float minChance;
    private final float maxChance;
    private final int minDist;
    private final int maxDist;
    private final Direction.Axis axis;

    public AxisAlignedLinearPosTest(final float minChance, final float maxChance, final int minDist, final int maxDist, final Direction.Axis axis) {
        if (minDist >= maxDist) {
            throw new IllegalArgumentException("Invalid range: [" + minDist + "," + maxDist + "]");
        }
        this.minChance = minChance;
        this.maxChance = maxChance;
        this.minDist = minDist;
        this.maxDist = maxDist;
        this.axis = axis;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTest
    public boolean test(final BlockPos inTemplatePos, final BlockPos worldPos, final BlockPos worldReference, final RandomSource random) {
        Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, this.axis);
        float xd = Math.abs((worldPos.getX() - worldReference.getX()) * direction.getStepX());
        float yd = Math.abs((worldPos.getY() - worldReference.getY()) * direction.getStepY());
        float zd = Math.abs((worldPos.getZ() - worldReference.getZ()) * direction.getStepZ());
        int dist = (int) (xd + yd + zd);
        float rnd = random.nextFloat();
        return rnd <= Mth.clampedLerp(Mth.inverseLerp((float) dist, (float) this.minDist, (float) this.maxDist), this.minChance, this.maxChance);
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTest
    protected PosRuleTestType<?> getType() {
        return PosRuleTestType.AXIS_ALIGNED_LINEAR_POS_TEST;
    }
}
