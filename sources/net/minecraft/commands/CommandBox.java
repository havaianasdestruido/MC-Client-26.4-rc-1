package net.minecraft.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import java.lang.ScopedValue;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.commands.ParseContext;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;

/* loaded from: client (1).jar:net/minecraft/commands/CommandBox.class */
public class CommandBox<C extends ParseContext> {
    private static final ScopedValue<ParseContext> CONTEXT = ScopedValue.newInstance();
    private static final Predicate<?> DEFAULT_ARGUMENT_PREDICATE = Commands.literal("test").getRequirement();
    protected final CommandDispatcher<C> dispatcher;

    /* JADX INFO: Access modifiers changed from: protected */
    public CommandBox(final CommandDispatcher<C> dispatcher) {
        this.dispatcher = dispatcher;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean canNodeRun(final CommandNode<? extends PermissionSetSupplier> node, final PermissionSetSupplier context) {
        if (node instanceof RootCommandNode) {
            return true;
        }
        Predicate<? extends PermissionSetSupplier> requirement = node.getRequirement();
        if (requirement instanceof PermissionProviderCheck) {
            PermissionProviderCheck<?> check = (PermissionProviderCheck) requirement;
            return check.test(context);
        }
        throw new UnsupportedOperationException("Unsupported predicate: " + String.valueOf(requirement) + ", use PermissionProviderCheck instead");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends PermissionSetSupplier> Predicate<T> convertNodePermissionCheck(final Predicate<? extends PermissionSetSupplier> original) {
        if (original instanceof PermissionProviderCheck) {
            PermissionProviderCheck<?> check = (PermissionProviderCheck) original;
            return check.cast();
        } else if (original == DEFAULT_ARGUMENT_PREDICATE) {
            return PermissionProviderCheck.ALWAYS_PASS.cast();
        } else {
            throw new UnsupportedOperationException("Unsupported predicate: " + String.valueOf(original) + ", use PermissionProviderCheck instead");
        }
    }

    protected static <T> T runWithParseContext(final ScopedValue.CallableOp<T, RuntimeException> action, final ParseContext context) {
        return (T) ScopedValue.where(CONTEXT, context).call(action);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void runWithParseContext(final Runnable action, final ParseContext context) {
        ScopedValue.where(CONTEXT, context).run(action);
    }

    public static ParseContext grabParseContext() {
        return (ParseContext) CONTEXT.get();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ParseResults<C> parseWithContext(final String commandString, final C context) {
        return (ParseResults) runWithParseContext(() -> {
            return this.dispatcher.parse(commandString, context);
        }, context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ParseResults<C> parseWithContext(final StringReader commandString, final C context) {
        return (ParseResults) runWithParseContext(() -> {
            return this.dispatcher.parse(commandString, context);
        }, context);
    }

    public Map<CommandNode<C>, String> getSmartUsage(final CommandNode<? extends C> node, final C context) {
        return this.dispatcher.getSmartUsage(node, context);
    }

    /* loaded from: client (1).jar:net/minecraft/commands/CommandBox$NodeConverter.class */
    public static abstract class NodeConverter<I extends PermissionSetSupplier, O extends PermissionSetSupplier> {
        private final Map<CommandNode<I>, CommandNode<O>> clonedNodes = new IdentityHashMap();
        private final List<CommandNode<I>> postponedNodes = new ArrayList();

        /*  JADX ERROR: Dependency scan failed at insn: 0x000B: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.commands.CommandBox.NodeConverter.convertTypeSpecific(com.mojang.brigadier.tree.CommandNode<I extends net.minecraft.server.permissions.PermissionSetSupplier>):com.mojang.brigadier.builder.ArgumentBuilder<O extends net.minecraft.server.permissions.PermissionSetSupplier, ?>
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        private com.mojang.brigadier.builder.ArgumentBuilder<O, ?> convertTypeSpecific(com.mojang.brigadier.tree.CommandNode<I> r5) {
            /*
                r4 = this;
                r0 = r5
                r1 = r0
                java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
                r6 = r0
                r0 = 0
                r7 = r0
                r0 = r6
                r1 = r7
                // decode failed: Can't encode constant CLASS as encoded value
                double r0 = r0 + r1
                r1 = -1
                r2 = r6
                r3 = 0
                r1[r2] = r3
                r1 = r6
                com.mojang.brigadier.tree.ArgumentCommandNode r1 = (com.mojang.brigadier.tree.ArgumentCommandNode) r1
                r8 = r1
                r1 = r8
                java.lang.String r1 = r1.getName()
                r2 = r4
                r3 = r8
                com.mojang.brigadier.arguments.ArgumentType r3 = r3.getType()
                com.mojang.brigadier.arguments.ArgumentType r2 = r2.convert(r3)
                com.mojang.brigadier.builder.RequiredArgumentBuilder r1 = com.mojang.brigadier.builder.RequiredArgumentBuilder.argument(r1, r2)
                r9 = r1
                r1 = r8
                com.mojang.brigadier.suggestion.SuggestionProvider r1 = r1.getCustomSuggestions()
                r10 = r1
                r1 = r10
                if (r1 == 0) goto L59
                r1 = r9
                r2 = r4
                r3 = r10
                com.mojang.brigadier.suggestion.SuggestionProvider r2 = r2.convert(r3)
                com.mojang.brigadier.builder.RequiredArgumentBuilder r1 = r1.suggests(r2)
                r1 = r9
                goto L80
                r2 = r6
                com.mojang.brigadier.tree.LiteralCommandNode r2 = (com.mojang.brigadier.tree.LiteralCommandNode) r2
                r9 = r2
                r2 = r9
                java.lang.String r2 = r2.getName()
                com.mojang.brigadier.builder.LiteralArgumentBuilder r2 = com.mojang.brigadier.builder.LiteralArgumentBuilder.literal(r2)
                goto L80
                java.lang.UnsupportedOperationException r3 = new java.lang.UnsupportedOperationException
                r4 = r3
                r5 = r5
                java.lang.String r5 = java.lang.String.valueOf(r5)
                java.lang.String r5 = "Unknown node " + r5
                r4.<init>(r5)
                throw r3
                return r1
                r1 = 1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.CommandBox.NodeConverter.convertTypeSpecific(com.mojang.brigadier.tree.CommandNode):com.mojang.brigadier.builder.ArgumentBuilder");
        }

        protected abstract Predicate<O> convert(Predicate<I> requirement);

        protected abstract Command<O> convert(Command<I> command);

        protected abstract RedirectModifier<O> convert(RedirectModifier<I> redirectModifier);

        protected abstract SuggestionProvider<O> convert(SuggestionProvider<I> customSuggestions);

        public CommandDispatcher<O> convert(final CommandDispatcher<I> input) {
            return new CommandDispatcher<>(convert(input.getRoot()));
        }

        public RootCommandNode<O> convert(final RootCommandNode<I> input) {
            CommandNode<O> rootCommandNode = new RootCommandNode<>();
            this.clonedNodes.put(input, rootCommandNode);
            for (CommandNode<I> child : input.getChildren()) {
                discoverNodes(child);
            }
            for (CommandNode<I> postponedNode : this.postponedNodes) {
                resolvePostponedNodes(postponedNode);
            }
            this.clonedNodes.forEach(this::linkNodes);
            return rootCommandNode;
        }

        private void discoverNodes(final CommandNode<I> input) {
            CommandNode<I> redirect = input.getRedirect();
            for (CommandNode<I> child : input.getChildren()) {
                discoverNodes(child);
            }
            CommandNode<O> convertedRedirect = null;
            if (redirect != null) {
                convertedRedirect = this.clonedNodes.get(redirect);
                if (convertedRedirect == null) {
                    this.postponedNodes.add(input);
                    return;
                }
            }
            cloneNode(input, convertedRedirect);
        }

        private void resolvePostponedNodes(final CommandNode<I> input) {
            CommandNode<O> convertedRedirect = this.clonedNodes.get(input.getRedirect());
            if (convertedRedirect == null) {
                throw new UnsupportedOperationException("Double redirect or hidden subtree detected");
            }
            cloneNode(input, convertedRedirect);
        }

        private void cloneNode(final CommandNode<I> input, final CommandNode<O> convertedRedirect) {
            ArgumentBuilder<O, ?> output = convertTypeSpecific(input);
            Predicate<O> convertedPredicate = convert(input.getRequirement());
            if (convertedPredicate != null) {
                output.requires(convertedPredicate);
            }
            Command<I> command = input.getCommand();
            if (command != null) {
                output.executes(convert(command));
            }
            if (convertedRedirect != null) {
                RedirectModifier<I> redirectModifier = input.getRedirectModifier();
                RedirectModifier<O> convertedRedirectModifier = redirectModifier != null ? convert(redirectModifier) : null;
                output.forward(convertedRedirect, convertedRedirectModifier, input.isFork());
            }
            this.clonedNodes.put(input, output.build());
        }

        private void linkNodes(final CommandNode<I> input, final CommandNode<O> output) {
            for (CommandNode<I> child : input.getChildren()) {
                CommandNode<O> clonedChild = this.clonedNodes.get(child);
                if (clonedChild == null) {
                    throw new IllegalStateException();
                }
                output.addChild(clonedChild);
            }
        }

        protected ArgumentType<?> convert(final ArgumentType<?> type) {
            return type;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public static Command<?> loosen(final Command<?> input) {
            return input;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        public static RedirectModifier<?> loosen(final RedirectModifier<?> input) {
            return input;
        }
    }
}
