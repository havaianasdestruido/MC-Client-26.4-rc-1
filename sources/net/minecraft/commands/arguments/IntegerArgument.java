package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/IntegerArgument.class */
public class IntegerArgument extends BrigadierWrapperArgument<Integer, IntegerArgumentType> {
    private static final Integer MIN = Integer.valueOf((int) ChunkSkyLightSources.NEGATIVE_INFINITY);
    private static final Integer MAX = Integer.MAX_VALUE;
    private static final MapCodec<IntegerArgument> MAP_CODEC = MinMaxBounds.Bounds.createMapCodec(Codec.INT).xmap(IntegerArgument::new, arg -> {
        return arg.bounds;
    });
    private static final StreamCodec<ByteBuf, IntegerArgument> STREAM_CODEC = MinMaxBounds.Bounds.createStreamCodec(ByteBufCodecs.INT).map(IntegerArgument::new, arg -> {
        return arg.bounds;
    });
    public static final SerializableArgument.Type<IntegerArgument> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);
    private final MinMaxBounds.Bounds<Integer> bounds;

    public IntegerArgument(final MinMaxBounds.Bounds<Integer> bounds) {
        super(IntegerArgumentType.integer(bounds.min().orElse(MIN).intValue(), bounds.max().orElse(MAX).intValue()));
        this.bounds = bounds;
    }

    @Override // net.minecraft.commands.arguments.BrigadierWrapperArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<IntegerArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Integer> integer(final MinMaxBounds.Bounds<Integer> bounds) {
        return new IntegerArgument(bounds).toBrigadier();
    }

    public static ArgumentType<Integer> integer() {
        return integer(MinMaxBounds.Bounds.any());
    }

    public static ArgumentType<Integer> integer(final int min) {
        return integer(MinMaxBounds.Bounds.atLeast(Integer.valueOf(min)));
    }

    public static ArgumentType<Integer> integer(final int min, final int max) {
        return integer(MinMaxBounds.Bounds.between(Integer.valueOf(min), Integer.valueOf(max)));
    }

    public static int getInteger(final CommandContext<?> context, final String name) {
        return IntegerArgumentType.getInteger(context, name);
    }
}
