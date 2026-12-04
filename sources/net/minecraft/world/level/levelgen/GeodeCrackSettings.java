package net.minecraft.world.level.levelgen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/GeodeCrackSettings.class */
public class GeodeCrackSettings {
    public static final Codec<GeodeCrackSettings> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(GeodeFeature.CHANCE_RANGE.optionalFieldOf("generate_crack_chance", Double.valueOf(1.0d)).forGetter(c -> {
            return Double.valueOf(c.generateCrackChance);
        }), Codec.doubleRange((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 5.0d).optionalFieldOf("base_crack_size", Double.valueOf(2.0d)).forGetter(c2 -> {
            return Double.valueOf(c2.baseCrackSize);
        }), Codec.intRange(0, 10).optionalFieldOf("crack_point_offset", 2).forGetter(c3 -> {
            return Integer.valueOf(c3.crackPointOffset);
        })).apply(i, (v1, v2, v3) -> {
            return new GeodeCrackSettings(v1, v2, v3);
        });
    });
    public final double generateCrackChance;
    public final double baseCrackSize;
    public final int crackPointOffset;

    public GeodeCrackSettings(final double generateCrackChance, final double baseCrackSize, final int crackPointOffset) {
        this.generateCrackChance = generateCrackChance;
        this.baseCrackSize = baseCrackSize;
        this.crackPointOffset = crackPointOffset;
    }
}
