package net.minecraft.commands.arguments;

import net.minecraft.commands.arguments.SerializableArgument;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/SignedArgument.class */
public interface SignedArgument<T> extends SerializableArgument<T> {
    @Override // net.minecraft.commands.arguments.SerializableArgument
    SerializableArgument.Type<? extends SignedArgument<T>> type();
}
