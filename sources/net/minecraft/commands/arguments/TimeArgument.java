package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/TimeArgument.class */
public class TimeArgument implements SerializableArgument.ContextFree<Integer> {
    private static final Integer MIN = Integer.valueOf((int) ChunkSkyLightSources.NEGATIVE_INFINITY);
    private static final Integer MAX = Integer.MAX_VALUE;
    private static final MapCodec<TimeArgument> MAP_CODEC = MinMaxBounds.Bounds.createMapCodec(Codec.INT).xmap(TimeArgument::new, arg -> {
        return arg.bounds;
    });
    private static final StreamCodec<ByteBuf, TimeArgument> STREAM_CODEC = MinMaxBounds.Bounds.createStreamCodec(ByteBufCodecs.INT).map(TimeArgument::new, arg -> {
        return arg.bounds;
    });
    public static final SerializableArgument.Type<TimeArgument> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);
    private static final Collection<String> EXAMPLES = List.of("0d", "0s", "0t", "0");
    private static final SimpleCommandExceptionType ERROR_INVALID_UNIT = new SimpleCommandExceptionType(Component.translatable("argument.time.invalid_unit"));
    private static final Dynamic2CommandExceptionType ERROR_TICK_COUNT_TOO_LOW = new Dynamic2CommandExceptionType(value, limit -> {
        return Component.translatableEscape("argument.time.tick_count_too_low", limit, value);
    });
    private static final Dynamic2CommandExceptionType ERROR_TICK_COUNT_TOO_HIGH = new Dynamic2CommandExceptionType(value, limit -> {
        return Component.translatableEscape("argument.time.tick_count_too_high", limit, value);
    });
    private static final Object2IntMap<String> UNITS = Object2IntMap.ofEntries(new Object2IntMap.Entry[]{Object2IntMap.entry("d", 24000), Object2IntMap.entry("s", 20), Object2IntMap.entry("t", 1), Object2IntMap.entry(LocalTime.ROOT_LOCALE, 1)});
    private final MinMaxBounds.Bounds<Integer> bounds;

    public TimeArgument(final MinMaxBounds.Bounds<Integer> bounds) {
        this.bounds = bounds;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<TimeArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Integer> unboundedTime() {
        return new TimeArgument(MinMaxBounds.Bounds.any()).toBrigadier();
    }

    public static ArgumentType<Integer> time(final int minimum) {
        return new TimeArgument(MinMaxBounds.Bounds.atLeast(Integer.valueOf(minimum))).toBrigadier();
    }

    public static ArgumentType<Integer> time(final int minimum, final int maximum) {
        return new TimeArgument(MinMaxBounds.Bounds.between(Integer.valueOf(minimum), Integer.valueOf(maximum))).toBrigadier();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public Integer parse(final StringReader reader) throws CommandSyntaxException {
        double value = reader.readDouble();
        String unit = reader.readUnquotedString();
        int factor = UNITS.getOrDefault(unit, 0);
        if (factor == 0) {
            throw ERROR_INVALID_UNIT.createWithContext(reader);
        }
        long ticks = Math.round(value * factor);
        Integer minimum = this.bounds.min().orElse(MIN);
        if (ticks < minimum.intValue()) {
            throw ERROR_TICK_COUNT_TOO_LOW.createWithContext(reader, Long.valueOf(ticks), minimum);
        }
        Integer maximum = this.bounds.max().orElse(MAX);
        if (ticks > maximum.intValue()) {
            throw ERROR_TICK_COUNT_TOO_HIGH.createWithContext(reader, Long.valueOf(ticks), maximum);
        }
        return Integer.valueOf((int) ticks);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        StringReader reader = new StringReader(builder.getRemaining());
        try {
            reader.readFloat();
            return SuggestionContext.suggest((Iterable<String>) UNITS.keySet(), builder.createOffset(builder.getStart() + reader.getCursor()));
        } catch (CommandSyntaxException e) {
            return builder.buildFuture();
        }
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
