package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/PaleMossDecorator.class */
public class PaleMossDecorator extends TreeDecorator {
    public static final MapCodec<PaleMossDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.floatRange(0.0f, 1.0f).fieldOf("leaves_probability").forGetter(p -> {
            return Float.valueOf(p.leavesProbability);
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("trunk_probability").forGetter(p2 -> {
            return Float.valueOf(p2.trunkProbability);
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("ground_probability").forGetter(p3 -> {
            return Float.valueOf(p3.groundProbability);
        })).apply(i, (v1, v2, v3) -> {
            return new PaleMossDecorator(v1, v2, v3);
        });
    });
    private final float leavesProbability;
    private final float trunkProbability;
    private final float groundProbability;

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.PALE_MOSS;
    }

    public PaleMossDecorator(final float leavesProbability, final float trunkProbability, final float groundProbability) {
        this.leavesProbability = leavesProbability;
        this.trunkProbability = trunkProbability;
        this.groundProbability = groundProbability;
    }

    @Override // net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator
    public void place(final TreeDecorator.Context context) {
        RandomSource random = context.random();
        WorldGenLevel level = context.level();
        List<BlockPos> logs = Util.shuffledCopy(context.logs(), random);
        if (logs.isEmpty()) {
            return;
        }
        BlockPos origin = (BlockPos) Collections.min(logs, Comparator.comparingInt((v0) -> {
            return v0.getY();
        }));
        if (random.nextFloat() < this.groundProbability) {
            level.registryAccess().lookup(Registries.FEATURE).flatMap(registry -> {
                return registry.get(VegetationFeatures.PALE_MOSS_PATCH);
            }).ifPresent(mossPatch -> {
                ((Feature) mossPatch.value()).place(level, level.getLevel().getChunkSource().getGenerator(), random, origin.above());
            });
        }
        context.logs().forEach(pos -> {
            if (random.nextFloat() < this.trunkProbability) {
                BlockPos down = pos.below();
                if (context.isAir(down)) {
                    addMossHanger(down, context);
                }
            }
        });
        context.leaves().forEach(pos2 -> {
            if (random.nextFloat() < this.leavesProbability) {
                BlockPos down = pos2.below();
                if (context.isAir(down)) {
                    addMossHanger(down, context);
                }
            }
        });
    }

    private static void addMossHanger(BlockPos pos, final TreeDecorator.Context context) {
        while (context.isAir(pos.below()) && context.random().nextFloat() >= 0.5d) {
            context.setBlock(pos, Blocks.PALE_HANGING_MOSS.defaultBlockState().setValue(HangingMossBlock.TIP, false));
            pos = pos.below();
        }
        context.setBlock(pos, Blocks.PALE_HANGING_MOSS.defaultBlockState().setValue(HangingMossBlock.TIP, true));
    }
}
