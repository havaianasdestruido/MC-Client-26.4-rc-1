package net.minecraft.client.color.block;

import java.util.Set;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.DryFoliageColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;

/* loaded from: client (1).jar:net/minecraft/client/color/block/BlockTintSources.class */
public class BlockTintSources {
    public static BlockTintSource constant(final int color) {
        return blockState -> {
            return color;
        };
    }

    public static BlockTintSource constant(final int colorInHand, final int colorInWorld) {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.1
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return colorInHand;
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return colorInWorld;
            }
        };
    }

    public static BlockTintSource doubleTallGrass() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.2
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return GrassColor.getDefaultColor();
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return BiomeColors.getAverageGrassColor(level, state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos);
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public Set<Property<?>> relevantProperties() {
                return Set.of(DoublePlantBlock.HALF);
            }
        };
    }

    public static BlockTintSource grass() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.3
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return GrassColor.getDefaultColor();
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return BiomeColors.getAverageGrassColor(level, pos);
            }
        };
    }

    public static BlockTintSource grassBlock() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.4
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return GrassColor.getDefaultColor();
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return BiomeColors.getAverageGrassColor(level, pos);
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorAsTerrainParticle(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return -1;
            }
        };
    }

    public static BlockTintSource sugarCane() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.5
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return -1;
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return BiomeColors.getAverageGrassColor(level, pos);
            }
        };
    }

    public static BlockTintSource foliage() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.6
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return FoliageColor.FOLIAGE_DEFAULT;
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return BiomeColors.getAverageFoliageColor(level, pos);
            }
        };
    }

    public static BlockTintSource dryFoliage() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.7
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return DryFoliageColor.FOLIAGE_DRY_DEFAULT;
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return BiomeColors.getAverageDryFoliageColor(level, pos);
            }
        };
    }

    public static BlockTintSource water() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.8
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return -1;
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return BiomeColors.getAverageWaterColor(level, pos);
            }
        };
    }

    public static BlockTintSource waterParticles() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.9
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return -1;
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public int colorAsTerrainParticle(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
                return BiomeColors.getAverageWaterColor(level, pos);
            }
        };
    }

    public static BlockTintSource redstone() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.10
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                return RedstoneWireBlock.getColorForPower(((Integer) state.getValue(RedstoneWireBlock.POWER)).intValue());
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public Set<Property<?>> relevantProperties() {
                return Set.of(RedstoneWireBlock.POWER);
            }
        };
    }

    public static BlockTintSource stem() {
        return new BlockTintSource() { // from class: net.minecraft.client.color.block.BlockTintSources.11
            @Override // net.minecraft.client.color.block.BlockTintSource
            public int color(final BlockState state) {
                int age = ((Integer) state.getValue(StemBlock.AGE)).intValue();
                return ARGB.color(age * 32, 255 - (age * 8), age * 4);
            }

            @Override // net.minecraft.client.color.block.BlockTintSource
            public Set<Property<?>> relevantProperties() {
                return Set.of(StemBlock.AGE);
            }
        };
    }
}
