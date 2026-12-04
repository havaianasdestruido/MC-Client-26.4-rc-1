package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.ContextChain;
import java.util.List;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomCommandExecutor;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.FallthroughTask;

/* loaded from: client (1).jar:net/minecraft/server/commands/ReturnCommand.class */
public class ReturnCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(createCommandNode(dispatcher, IntegerArgument.integer()).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)));
    }

    public static <T extends ExecutionCommandSource<T>> LiteralArgumentBuilder<T> createCommandNode(final CommandDispatcher<T> dispatcher, final ArgumentType<Integer> resultArgumentType) {
        return LiteralArgumentBuilder.literal("return").then(RequiredArgumentBuilder.argument("value", resultArgumentType).executes(new ReturnValueCustomExecutor())).then(LiteralArgumentBuilder.literal("fail").executes(new ReturnFailCustomExecutor())).then(LiteralArgumentBuilder.literal("run").forward(dispatcher.getRoot(), new ReturnFromCommandCustomModifier(), false));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/ReturnCommand$ReturnValueCustomExecutor.class */
    public static class ReturnValueCustomExecutor<T extends ExecutionCommandSource<T>> implements CustomCommandExecutor.CommandAdapter<T> {
        private ReturnValueCustomExecutor() {
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.commands.execution.CustomCommandExecutor
        public /* bridge */ /* synthetic */ void run(final Object sender, final ContextChain currentStep, final ChainModifiers modifiers, final ExecutionControl output) {
            run((ReturnValueCustomExecutor<T>) ((ExecutionCommandSource) sender), (ContextChain<ReturnValueCustomExecutor<T>>) currentStep, modifiers, (ExecutionControl<ReturnValueCustomExecutor<T>>) output);
        }

        public void run(final T sender, final ContextChain<T> currentStep, final ChainModifiers modifiers, final ExecutionControl<T> output) {
            int returnValue = IntegerArgument.getInteger(currentStep.getTopContext(), "value");
            sender.callback().onSuccess(returnValue);
            Frame frame = output.currentFrame();
            frame.returnSuccess(returnValue);
            frame.discard();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/ReturnCommand$ReturnFailCustomExecutor.class */
    public static class ReturnFailCustomExecutor<T extends ExecutionCommandSource<T>> implements CustomCommandExecutor.CommandAdapter<T> {
        private ReturnFailCustomExecutor() {
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.commands.execution.CustomCommandExecutor
        public /* bridge */ /* synthetic */ void run(final Object sender, final ContextChain currentStep, final ChainModifiers modifiers, final ExecutionControl output) {
            run((ReturnFailCustomExecutor<T>) ((ExecutionCommandSource) sender), (ContextChain<ReturnFailCustomExecutor<T>>) currentStep, modifiers, (ExecutionControl<ReturnFailCustomExecutor<T>>) output);
        }

        public void run(final T sender, final ContextChain<T> currentStep, final ChainModifiers modifiers, final ExecutionControl<T> output) {
            sender.callback().onFailure();
            Frame frame = output.currentFrame();
            frame.returnFailure();
            frame.discard();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/ReturnCommand$ReturnFromCommandCustomModifier.class */
    public static class ReturnFromCommandCustomModifier<T extends ExecutionCommandSource<T>> implements CustomModifierExecutor.ModifierAdapter<T> {
        private ReturnFromCommandCustomModifier() {
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.commands.execution.CustomModifierExecutor
        public /* bridge */ /* synthetic */ void apply(final Object originalSource, final List currentSources, final ContextChain currentStep, final ChainModifiers modifiers, final ExecutionControl output) {
            apply((ReturnFromCommandCustomModifier<T>) ((ExecutionCommandSource) originalSource), (List<ReturnFromCommandCustomModifier<T>>) currentSources, (ContextChain<ReturnFromCommandCustomModifier<T>>) currentStep, modifiers, (ExecutionControl<ReturnFromCommandCustomModifier<T>>) output);
        }

        public void apply(final T originalSource, final List<T> currentSources, final ContextChain<T> currentStep, final ChainModifiers modifiers, final ExecutionControl<T> output) {
            if (currentSources.isEmpty()) {
                if (modifiers.isReturn()) {
                    output.queueNext(FallthroughTask.instance());
                    return;
                }
                return;
            }
            output.currentFrame().discard();
            ContextChain<T> nextState = currentStep.nextStage();
            String command = nextState.getTopContext().getInput();
            output.queueNext(new BuildContexts.Continuation(command, nextState, modifiers.setReturn(), originalSource, currentSources));
        }
    }
}
