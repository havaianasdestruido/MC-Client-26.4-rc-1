package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.SerializableArgument;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/RangeArgument.class */
public interface RangeArgument<T extends MinMaxBounds<?>> extends SerializableArgument.ContextFree<T> {
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    SerializableArgument.Type<? extends RangeArgument<T>> type();

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/RangeArgument$Ints.class */
    public static class Ints implements RangeArgument<MinMaxBounds.Ints> {
        public static final Ints INSTANCE = new Ints();
        public static final SerializableArgument.Type<Ints> TYPE = SerializableArgument.singletonType(INSTANCE);
        private static final Collection<String> EXAMPLES = List.of("0..5", "0", "-5", "-100..", "..100");

        private Ints() {
        }

        @Override // net.minecraft.commands.arguments.RangeArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
        public SerializableArgument.Type<Ints> type() {
            return TYPE;
        }

        public static MinMaxBounds.Ints getRange(final CommandContext<?> context, final String name) {
            return (MinMaxBounds.Ints) context.getArgument(name, MinMaxBounds.Ints.class);
        }

        @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
        public MinMaxBounds.Ints parse(final StringReader reader) throws CommandSyntaxException {
            return MinMaxBounds.Ints.fromReader(reader);
        }

        @Override // net.minecraft.commands.arguments.SerializableArgument
        public Collection<String> getExamples() {
            return EXAMPLES;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/RangeArgument$Floats.class */
    public static class Floats implements RangeArgument<MinMaxBounds.Doubles> {
        public static final Floats INSTANCE = new Floats();
        public static final SerializableArgument.Type<Floats> TYPE = SerializableArgument.singletonType(INSTANCE);
        private static final Collection<String> EXAMPLES = List.of("0..5.2", "0", "-5.4", "-100.76..", "..100");

        private Floats() {
        }

        @Override // net.minecraft.commands.arguments.RangeArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
        public SerializableArgument.Type<Floats> type() {
            return TYPE;
        }

        public static MinMaxBounds.Doubles getRange(final CommandContext<?> context, final String name) {
            return (MinMaxBounds.Doubles) context.getArgument(name, MinMaxBounds.Doubles.class);
        }

        @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
        public MinMaxBounds.Doubles parse(final StringReader reader) throws CommandSyntaxException {
            return MinMaxBounds.Doubles.fromReader(reader);
        }

        @Override // net.minecraft.commands.arguments.SerializableArgument
        public Collection<String> getExamples() {
            return EXAMPLES;
        }
    }

    static ArgumentType<MinMaxBounds.Ints> intRange() {
        return Ints.INSTANCE.toBrigadier();
    }

    static ArgumentType<MinMaxBounds.Doubles> floatRange() {
        return Floats.INSTANCE.toBrigadier();
    }
}
