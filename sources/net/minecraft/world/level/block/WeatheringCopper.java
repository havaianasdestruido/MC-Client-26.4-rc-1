package net.minecraft.world.level.block;

import com.google.common.base.Suppliers;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.mojang.serialization.Codec;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/WeatheringCopper.class */
public interface WeatheringCopper extends ChangeOverTimeBlock<WeatherState> {
    public static final Supplier<BiMap<Block, Block>> NEXT_BY_BLOCK = Suppliers.memoize(() -> {
        ImmutableBiMap.Builder<Block, Block> builder = ImmutableBiMap.builder();
        Stream.of((Object[]) new WeatheringCopperCollection[]{Blocks.COPPER_BLOCK, Blocks.CUT_COPPER, Blocks.CHISELED_COPPER, Blocks.CUT_COPPER_SLAB, Blocks.CUT_COPPER_STAIRS, Blocks.COPPER_DOOR, Blocks.COPPER_TRAPDOOR, Blocks.COPPER_BARS, Blocks.COPPER_GRATE, Blocks.COPPER_BULB, Blocks.COPPER_LANTERN, Blocks.COPPER_CHEST, Blocks.COPPER_GOLEM_STATUE, Blocks.LIGHTNING_ROD, Blocks.COPPER_CHAIN}).forEach(collection -> {
            WeatheringCopperCollection.ByState weathering = collection.weathering();
            Objects.requireNonNull(builder);
            weathering.progressMapping((v1, v2) -> {
                r1.put(v1, v2);
            });
        });
        return builder.build();
    });
    public static final Supplier<BiMap<Block, Block>> PREVIOUS_BY_BLOCK = Suppliers.memoize(() -> {
        return NEXT_BY_BLOCK.get().inverse();
    });

    static Optional<Block> getPrevious(final Block block) {
        return Optional.ofNullable((Block) PREVIOUS_BY_BLOCK.get().get(block));
    }

    static Block getFirst(final Block block) {
        Block candiate = block;
        Object obj = PREVIOUS_BY_BLOCK.get().get(candiate);
        while (true) {
            Block previous = (Block) obj;
            if (previous != null) {
                candiate = previous;
                obj = PREVIOUS_BY_BLOCK.get().get(candiate);
            } else {
                return candiate;
            }
        }
    }

    static Optional<BlockState> getPrevious(final BlockState state) {
        return getPrevious(state.getBlock()).map(s -> {
            return s.withPropertiesOf(state);
        });
    }

    static Optional<Block> getNext(final Block block) {
        return Optional.ofNullable((Block) NEXT_BY_BLOCK.get().get(block));
    }

    static BlockState getFirst(final BlockState state) {
        return getFirst(state.getBlock()).withPropertiesOf(state);
    }

    @Override // net.minecraft.world.level.block.ChangeOverTimeBlock
    default Optional<BlockState> getNext(final BlockState state) {
        return getNext(state.getBlock()).map(s -> {
            return s.withPropertiesOf(state);
        });
    }

    @Override // net.minecraft.world.level.block.ChangeOverTimeBlock
    default float getChanceModifier() {
        if (getAge() == WeatherState.UNAFFECTED) {
            return 0.75f;
        }
        return 1.0f;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/WeatheringCopper$WeatherState.class */
    public enum WeatherState implements StringRepresentable {
        UNAFFECTED(0, "unaffected"),
        EXPOSED(1, "exposed"),
        WEATHERED(2, "weathered"),
        OXIDIZED(3, "oxidized");
        
        public static final Codec<WeatherState> CODEC = StringRepresentable.fromEnum(WeatherState::values);
        public static final EnumStreamCodec<WeatherState> STREAM_CODEC = ByteBufCodecs.enumCodec(WeatherState.class, (v0) -> {
            return v0.getId();
        }, ByIdMap.OutOfBoundsStrategy.CLAMP);
        private final int id;
        private final String name;

        WeatherState(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return this.id;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public static void forEach(final Consumer<WeatherState> consumer) {
            WeatherState[] values;
            for (WeatherState weatherState : values()) {
                consumer.accept(weatherState);
            }
        }

        public WeatherState next() {
            return STREAM_CODEC.byId(getId() + 1);
        }

        public WeatherState previous() {
            return STREAM_CODEC.byId(getId() - 1);
        }
    }
}
