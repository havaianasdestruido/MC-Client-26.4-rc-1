package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/DoubleArgument.class */
public class DoubleArgument extends BrigadierWrapperArgument<Double, DoubleArgumentType> {
    private static final Double MIN = Double.valueOf(-1.7976931348623157E308d);
    private static final Double MAX = Double.valueOf(Double.MAX_VALUE);
    private static final MapCodec<DoubleArgument> MAP_CODEC = MinMaxBounds.Bounds.createMapCodec(Codec.DOUBLE).xmap(DoubleArgument::new, arg -> {
        return arg.bounds;
    });
    private static final StreamCodec<ByteBuf, DoubleArgument> STREAM_CODEC = MinMaxBounds.Bounds.createStreamCodec(ByteBufCodecs.DOUBLE).map(DoubleArgument::new, arg -> {
        return arg.bounds;
    });
    public static final SerializableArgument.Type<DoubleArgument> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);
    private final MinMaxBounds.Bounds<Double> bounds;

    public DoubleArgument(final MinMaxBounds.Bounds<Double> bounds) {
        super(DoubleArgumentType.doubleArg(bounds.min().orElse(MIN).doubleValue(), bounds.max().orElse(MAX).doubleValue()));
        this.bounds = bounds;
    }

    @Override // net.minecraft.commands.arguments.BrigadierWrapperArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<DoubleArgument> type() {
        return TYPE;
    }

    private static ArgumentType<Double> doubleArg(final MinMaxBounds.Bounds<Double> bounds) {
        return new DoubleArgument(bounds).toBrigadier();
    }

    public static ArgumentType<Double> doubleArg() {
        return doubleArg(MinMaxBounds.Bounds.any());
    }

    public static ArgumentType<Double> doubleArg(final double min) {
        return doubleArg(MinMaxBounds.Bounds.atLeast(Double.valueOf(min)));
    }

    public static ArgumentType<Double> doubleArg(final double min, final double max) {
        return doubleArg(MinMaxBounds.Bounds.between(Double.valueOf(min), Double.valueOf(max)));
    }

    public static double getDouble(final CommandContext<?> context, final String name) {
        return DoubleArgumentType.getDouble(context, name);
    }
}
