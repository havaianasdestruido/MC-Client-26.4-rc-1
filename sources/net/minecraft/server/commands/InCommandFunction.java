package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/server/commands/InCommandFunction.class */
public interface InCommandFunction<T, R> {
    R apply(T t) throws CommandSyntaxException;
}
