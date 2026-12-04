package net.minecraft.commands.arguments.coordinates;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/coordinates/Vec2Argument.class */
public class Vec2Argument implements SerializableArgument.ContextFree<Coordinates> {
    private static final MapCodec<Vec2Argument> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.BOOL.fieldOf("auto_center").forGetter(o -> {
            return Boolean.valueOf(o.centerCorrect);
        })).apply(i, (v1) -> {
            return new Vec2Argument(v1);
        });
    });
    private static final StreamCodec<ByteBuf, Vec2Argument> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, o -> {
        return Boolean.valueOf(o.centerCorrect);
    }, (v1) -> {
        return new Vec2Argument(v1);
    });
    public static final SerializableArgument.Type<Vec2Argument> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);
    private static final Collection<String> EXAMPLES = List.of("0 0", "~ ~", "0.1 -0.5", "~1 ~-2", "^ ^", "^1 ^2");
    private final boolean centerCorrect;

    @VisibleForTesting
    public Vec2Argument(final boolean centerCorrect) {
        this.centerCorrect = centerCorrect;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<Vec2Argument> type() {
        return TYPE;
    }

    public static ArgumentType<Coordinates> vec2() {
        return vec2(true);
    }

    public static ArgumentType<Coordinates> vec2(final boolean centerCorrect) {
        return new Vec2Argument(centerCorrect).toBrigadier();
    }

    public static Vec2 getVec2(final CommandContext<CommandSourceStack> context, final String name) {
        Vec3 vec3 = ((Coordinates) context.getArgument(name, Coordinates.class)).getPosition((CommandSourceStack) context.getSource());
        return new Vec2((float) vec3.x, (float) vec3.z);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public Coordinates parse(final StringReader reader) throws CommandSyntaxException {
        return Coordinates.parseXZ(reader, WorldCoordinate.doubleParser(this.centerCorrect));
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        String remainder = builder.getRemaining();
        return SuggestionContext.suggestXZCoordinates(remainder, Coordinates.suggestAbsoluteCoordinates(context, remainder), builder, Commands.createValidator(this::parse));
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
