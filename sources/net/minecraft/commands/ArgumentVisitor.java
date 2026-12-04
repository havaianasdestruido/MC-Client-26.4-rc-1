package net.minecraft.commands;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import java.util.Map;

/* loaded from: client (1).jar:net/minecraft/commands/ArgumentVisitor.class */
public class ArgumentVisitor {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/commands/ArgumentVisitor$Output.class */
    public interface Output<S> {
        <T> void accept(CommandContextBuilder<S> context, ArgumentCommandNode<S, T> argument, final ParsedArgument<S, T> value);
    }

    public static <S> void visitArguments(final ParseResults<S> command, final Output<S> output, final boolean rejectRootRedirects) {
        CommandContextBuilder<S> rootContext = command.getContext();
        CommandContextBuilder<S> context = rootContext;
        visitNodeArguments(context, output);
        while (true) {
            CommandContextBuilder<S> child = context.getChild();
            if (child != null) {
                if (!rejectRootRedirects || child.getRootNode() != rootContext.getRootNode()) {
                    visitNodeArguments(child, output);
                    context = child;
                } else {
                    return;
                }
            } else {
                return;
            }
        }
    }

    private static <S> void visitNodeArguments(final CommandContextBuilder<S> context, final Output<S> output) {
        Map<String, ParsedArgument<S, ?>> values = context.getArguments();
        for (ParsedCommandNode<S> node : context.getNodes()) {
            ArgumentCommandNode<S, ?> node2 = node.getNode();
            if (node2 instanceof ArgumentCommandNode) {
                ArgumentCommandNode<S, ?> argument = node2;
                ParsedArgument<S, ?> value = values.get(argument.getName());
                callVisitor(context, output, argument, value);
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static <S, T> void callVisitor(final CommandContextBuilder<S> context, final Output<S> output, final ArgumentCommandNode<S, T> argument, final ParsedArgument<S, ?> value) {
        output.accept(context, argument, value);
    }
}
