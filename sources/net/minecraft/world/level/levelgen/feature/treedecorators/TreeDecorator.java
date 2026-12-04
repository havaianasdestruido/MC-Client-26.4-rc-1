package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Comparator;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/TreeDecorator.class */
public abstract class TreeDecorator {
    public static final Codec<TreeDecorator> CODEC = BuiltInRegistries.TREE_DECORATOR_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.codec();
    });

    protected abstract TreeDecoratorType<?> type();

    public abstract void place(final Context context);

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/treedecorators/TreeDecorator$Context.class */
    public static final class Context {
        private final WorldGenLevel level;
        private final BiConsumer<BlockPos, BlockState> decorationSetter;
        private final RandomSource random;
        private final ObjectArrayList<BlockPos> logs;
        private final ObjectArrayList<BlockPos> leaves;
        private final ObjectArrayList<BlockPos> roots;

        public Context(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> decorationSetter, final RandomSource random, final Set<BlockPos> trunkSet, final Set<BlockPos> foliageSet, final Set<BlockPos> rootSet) {
            this.level = level;
            this.decorationSetter = decorationSetter;
            this.random = random;
            this.roots = new ObjectArrayList<>(rootSet);
            this.logs = new ObjectArrayList<>(trunkSet);
            this.leaves = new ObjectArrayList<>(foliageSet);
            this.logs.sort(Comparator.comparingInt((v0) -> {
                return v0.getY();
            }));
            this.leaves.sort(Comparator.comparingInt((v0) -> {
                return v0.getY();
            }));
            this.roots.sort(Comparator.comparingInt((v0) -> {
                return v0.getY();
            }));
        }

        public void placeVine(final BlockPos pos, final BooleanProperty direction) {
            setBlock(pos, Blocks.VINE.defaultBlockState().setValue(direction, true));
        }

        public void setBlock(final BlockPos pos, final BlockState state) {
            this.decorationSetter.accept(pos, state);
        }

        public boolean isAir(final BlockPos pos) {
            return this.level.isStateAtPosition(pos, (v0) -> {
                return v0.isAir();
            });
        }

        public boolean checkBlock(final BlockPos pos, final Predicate<BlockState> predicate) {
            return this.level.isStateAtPosition(pos, predicate);
        }

        public boolean isReplaceable(final BlockPos pos) {
            return checkBlock(pos, (v0) -> {
                return v0.canBeReplaced();
            });
        }

        public boolean isWaterOrWaterNearby(final BlockPos pos) {
            return checkBlock(pos, state -> {
                return state.is((BlockState) Blocks.WATER);
            }) || checkBlock(pos.east(), state2 -> {
                return state2.is((BlockState) Blocks.WATER);
            }) || checkBlock(pos.west(), state3 -> {
                return state3.is((BlockState) Blocks.WATER);
            }) || checkBlock(pos.north(), state4 -> {
                return state4.is((BlockState) Blocks.WATER);
            }) || checkBlock(pos.south(), state5 -> {
                return state5.is((BlockState) Blocks.WATER);
            });
        }

        public WorldGenLevel level() {
            return this.level;
        }

        public RandomSource random() {
            return this.random;
        }

        public ObjectArrayList<BlockPos> logs() {
            return this.logs;
        }

        public ObjectArrayList<BlockPos> leaves() {
            return this.leaves;
        }

        public ObjectArrayList<BlockPos> roots() {
            return this.roots;
        }
    }
}
