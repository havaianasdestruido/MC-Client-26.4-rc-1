package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.SerializableArgument;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/StringArgument.class */
public abstract class StringArgument extends BrigadierWrapperArgument<String, StringArgumentType> {
    @Override // net.minecraft.commands.arguments.BrigadierWrapperArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public abstract SerializableArgument.Type<? extends StringArgument> type();

    private StringArgument(final StringArgumentType type) {
        super(type);
    }

    public static ArgumentType<String> word() {
        return Word.INSTANCE.toBrigadier();
    }

    public static ArgumentType<String> string() {
        return Quoted.INSTANCE.toBrigadier();
    }

    public static ArgumentType<String> greedyString() {
        return Greedy.INSTANCE.toBrigadier();
    }

    public static String getString(final CommandContext<?> context, final String name) {
        return (String) context.getArgument(name, String.class);
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/StringArgument$Word.class */
    public static class Word extends StringArgument {
        public static final Word INSTANCE = new Word();
        public static final SerializableArgument.Type<Word> TYPE = SerializableArgument.singletonType(INSTANCE);

        private Word() {
            super(StringArgumentType.word());
        }

        @Override // net.minecraft.commands.arguments.StringArgument, net.minecraft.commands.arguments.BrigadierWrapperArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
        public SerializableArgument.Type<Word> type() {
            return TYPE;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/StringArgument$Quoted.class */
    public static class Quoted extends StringArgument {
        public static final Quoted INSTANCE = new Quoted();
        public static final SerializableArgument.Type<Quoted> TYPE = SerializableArgument.singletonType(INSTANCE);

        private Quoted() {
            super(StringArgumentType.string());
        }

        @Override // net.minecraft.commands.arguments.StringArgument, net.minecraft.commands.arguments.BrigadierWrapperArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
        public SerializableArgument.Type<Quoted> type() {
            return TYPE;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/StringArgument$Greedy.class */
    public static class Greedy extends StringArgument {
        public static final Greedy INSTANCE = new Greedy();
        public static final SerializableArgument.Type<Greedy> TYPE = SerializableArgument.singletonType(INSTANCE);

        private Greedy() {
            super(StringArgumentType.greedyString());
        }

        @Override // net.minecraft.commands.arguments.StringArgument, net.minecraft.commands.arguments.BrigadierWrapperArgument, net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
        public SerializableArgument.Type<Greedy> type() {
            return TYPE;
        }
    }
}
