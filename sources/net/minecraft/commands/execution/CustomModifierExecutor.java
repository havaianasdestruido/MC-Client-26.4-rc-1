package net.minecraft.commands.execution;

import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;

/* loaded from: client (1).jar:net/minecraft/commands/execution/CustomModifierExecutor.class */
public interface CustomModifierExecutor<T> {
    void apply(T originalSource, List<T> currentSources, ContextChain<T> currentStep, ChainModifiers modifiers, ExecutionControl<T> output);

    /* loaded from: client (1).jar:net/minecraft/commands/execution/CustomModifierExecutor$ModifierAdapter.class */
    public interface ModifierAdapter<T> extends CustomModifierExecutor<T>, RedirectModifier<T> {
        default Collection<T> apply(final CommandContext<T> context) throws CommandSyntaxException {
            throw new UnsupportedOperationException("This function should not run");
        }
    }
}
