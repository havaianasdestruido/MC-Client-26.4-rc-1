package net.minecraft.commands.functions;

import java.util.List;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/commands/functions/InstantiatedFunction.class */
public interface InstantiatedFunction<T> {
    Identifier id();

    List<UnboundEntryAction<T>> entries();
}
