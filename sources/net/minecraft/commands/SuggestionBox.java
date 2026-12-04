package net.minecraft.commands;

import com.google.gson.JsonElement;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import net.minecraft.commands.ArgumentVisitor;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.CustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.PermissionSetSupplier;

/* loaded from: client (1).jar:net/minecraft/commands/SuggestionBox.class */
public class SuggestionBox extends CommandBox<SuggestionContext> {
    public static final Permission RESTRICTED_COMMAND = Permission.Atom.create("client/commands/restricted");
    public static final PermissionCheck RESTRICTED_COMMAND_CHECK = new PermissionCheck.Require(RESTRICTED_COMMAND);
    public static final PermissionSet ALLOW_RESTRICTED_COMMANDS = permission -> {
        return permission.equals(RESTRICTED_COMMAND);
    };
    public static final SuggestionBox EMPTY = new SuggestionBox(new CommandDispatcher());
    private static final ClientboundCommandsPacket.NodeInspector<PermissionSetSupplier> COMMAND_NODE_INSPECTOR = new ClientboundCommandsPacket.NodeInspector<PermissionSetSupplier>() { // from class: net.minecraft.commands.SuggestionBox.1
        private final PermissionSetSupplier noPermissionSource = () -> {
            return PermissionSet.NO_PERMISSIONS;
        };

        @Override // net.minecraft.network.protocol.game.ClientboundCommandsPacket.NodeInspector
        public boolean isExecutable(final CommandNode<? extends PermissionSetSupplier> node) {
            return node.getCommand() != null;
        }

        @Override // net.minecraft.network.protocol.game.ClientboundCommandsPacket.NodeInspector
        public boolean isRestricted(final CommandNode<? extends PermissionSetSupplier> node) {
            return !CommandBox.canNodeRun(node, this.noPermissionSource);
        }
    };
    private static final ClientboundCommandsPacket.NodeBuilder<SuggestionContext> COMMAND_NODE_BUILDER = new ClientboundCommandsPacket.NodeBuilder<SuggestionContext>() { // from class: net.minecraft.commands.SuggestionBox.2
        @Override // net.minecraft.network.protocol.game.ClientboundCommandsPacket.NodeBuilder
        public ArgumentBuilder<SuggestionContext, ?> createLiteral(final String id) {
            return LiteralArgumentBuilder.literal(id);
        }

        @Override // net.minecraft.network.protocol.game.ClientboundCommandsPacket.NodeBuilder
        public ArgumentBuilder<SuggestionContext, ?> createArgument(final String id, final ArgumentType<?> argumentType, final CustomSuggestion suggestion) {
            RequiredArgumentBuilder<SuggestionContext, ?> builder = RequiredArgumentBuilder.argument(id, argumentType);
            if (suggestion != null) {
                builder.suggests(suggestion.toBrigadier());
            }
            return builder;
        }

        @Override // net.minecraft.network.protocol.game.ClientboundCommandsPacket.NodeBuilder
        public ArgumentBuilder<SuggestionContext, ?> configure(final ArgumentBuilder<SuggestionContext, ?> builder, final boolean executable, final boolean restricted) {
            if (executable) {
                builder.executes(commandContext -> {
                    return 0;
                });
            }
            if (restricted) {
                builder.requires(Commands.hasPermission(SuggestionBox.RESTRICTED_COMMAND_CHECK));
            }
            return builder;
        }
    };

    /* loaded from: client (1).jar:net/minecraft/commands/SuggestionBox$CommandCheckResult.class */
    public enum CommandCheckResult {
        NO_ISSUES,
        PARSE_ERRORS,
        SIGNATURE_REQUIRED,
        PERMISSIONS_REQUIRED
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/SuggestionBox$SuggestionNodeConverter.class */
    public static class SuggestionNodeConverter extends CommandBox.NodeConverter<CommandSourceStack, SuggestionContext> {
        private final Command<SuggestionContext> commandPlaceholder = commandContext -> {
            throw new IllegalStateException("Can't execute commands in suggestion mode");
        };
        private final RedirectModifier<SuggestionContext> redirectPlaceholder = commandContext -> {
            throw new IllegalStateException("Can't execute redirections in suggestion mode");
        };

        private SuggestionNodeConverter() {
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected Predicate<SuggestionContext> convert(final Predicate<CommandSourceStack> requirement) {
            return CommandBox.convertNodePermissionCheck(requirement);
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected Command<SuggestionContext> convert(final Command<CommandSourceStack> command) {
            return this.commandPlaceholder;
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected RedirectModifier<SuggestionContext> convert(final RedirectModifier<CommandSourceStack> redirectModifier) {
            return this.redirectPlaceholder;
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected SuggestionProvider<SuggestionContext> convert(final SuggestionProvider<CommandSourceStack> customSuggestions) {
            return CustomSuggestion.castOrThrow(customSuggestions).cast();
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected ArgumentType<?> convert(final ArgumentType<?> type) {
            return SerializableArgument.castOrThrow(type);
        }
    }

    private SuggestionBox(final CommandDispatcher<SuggestionContext> dispatcher) {
        super(dispatcher);
    }

    public static SuggestionBox fromFullTree(final CommandDispatcher<CommandSourceStack> dispatcher) {
        return new SuggestionBox(new SuggestionNodeConverter().convert(dispatcher));
    }

    public static SuggestionBox fromPacket(final ClientboundCommandsPacket packet) {
        return new SuggestionBox(new CommandDispatcher(packet.getRoot(COMMAND_NODE_BUILDER)));
    }

    public ClientboundCommandsPacket toPacket(final ServerPlayer player) {
        Map<CommandNode<SuggestionContext>, CommandNode<SuggestionContext>> playerCommands = new HashMap<>();
        RootCommandNode<SuggestionContext> root = new RootCommandNode<>();
        playerCommands.put(this.dispatcher.getRoot(), root);
        fillUsableCommands(this.dispatcher.getRoot(), root, new ServerPlayerSuggestionContext(player), playerCommands);
        return new ClientboundCommandsPacket(root, COMMAND_NODE_INSPECTOR);
    }

    private static <S> void fillUsableCommands(final CommandNode<S> source, final CommandNode<S> target, final S commandFilter, final Map<CommandNode<S>, CommandNode<S>> converted) {
        for (CommandNode<S> child : source.getChildren()) {
            if (child.canUse(commandFilter)) {
                ArgumentBuilder<S, ?> builder = child.createBuilder();
                if (builder.getRedirect() != null) {
                    builder.redirect(converted.get(builder.getRedirect()));
                }
                CommandNode<S> node = builder.build();
                converted.put(child, node);
                target.addChild(node);
                if (!child.getChildren().isEmpty()) {
                    fillUsableCommands(child, node, commandFilter, converted);
                }
            }
        }
    }

    public Result parse(final StringReader commandReader, final SuggestionContext context) {
        return new Result(this, parseWithContext(commandReader, (StringReader) context));
    }

    public Result parse(final String commandString, final SuggestionContext context) {
        return new Result(this, parseWithContext(commandString, (String) context));
    }

    public CommandCheckResult verifyCommand(final String command, final SuggestionContext normalContext, final SuggestionContext restrictedContext) {
        ParseResults<SuggestionContext> parseWithCurrentPermissions = parseWithContext(command, (String) normalContext);
        if (!isValidCommand(parseWithCurrentPermissions)) {
            return CommandCheckResult.PARSE_ERRORS;
        }
        if (SignableCommand.requiresSignature(parseWithCurrentPermissions)) {
            return CommandCheckResult.SIGNATURE_REQUIRED;
        }
        ParseResults<SuggestionContext> parseWithoutPermissions = parseWithContext(command, (String) restrictedContext);
        if (!isValidCommand(parseWithoutPermissions)) {
            return CommandCheckResult.PERMISSIONS_REQUIRED;
        }
        return CommandCheckResult.NO_ISSUES;
    }

    private static boolean isValidCommand(final ParseResults<?> parseResults) {
        return (parseResults.getReader().canRead() || !parseResults.getExceptions().isEmpty() || parseResults.getContext().getLastChild().getCommand() == null) ? false : true;
    }

    public JsonElement dumpReport() {
        return ArgumentUtils.serializeNodeToJson(this.dispatcher, this.dispatcher.getRoot());
    }

    /* loaded from: client (1).jar:net/minecraft/commands/SuggestionBox$Result.class */
    public class Result {
        private final ParseResults<SuggestionContext> parseResults;
        final /* synthetic */ SuggestionBox this$0;

        private Result(final SuggestionBox this$0, final ParseResults<SuggestionContext> parseResults) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.parseResults = parseResults;
        }

        /* renamed from: net.minecraft.commands.SuggestionBox$Result$1Visitor  reason: invalid class name */
        /* loaded from: client (1).jar:net/minecraft/commands/SuggestionBox$Result$1Visitor.class */
        class C1Visitor implements ArgumentVisitor.Output<SuggestionContext> {
            private boolean foundMessageArgument;

            C1Visitor(final Result this$1) {
                Objects.requireNonNull(this$1);
            }

            @Override // net.minecraft.commands.ArgumentVisitor.Output
            public <T> void accept(final CommandContextBuilder<SuggestionContext> context, final ArgumentCommandNode<SuggestionContext, T> argument, final ParsedArgument<SuggestionContext, T> value) {
                this.foundMessageArgument |= value != null && (value.getResult() instanceof MessageArgument.Message);
            }
        }

        public boolean hasMessageArguments() {
            C1Visitor visitor = new C1Visitor(this);
            ArgumentVisitor.visitArguments(this.parseResults, visitor, false);
            return visitor.foundMessageArgument;
        }

        public CompletableFuture<Suggestions> computeSuggestions(final int cursorPosition) {
            return this.this$0.dispatcher.getCompletionSuggestions(this.parseResults, cursorPosition);
        }

        public CompletableFuture<Suggestions> computeSuggestions() {
            return this.this$0.dispatcher.getCompletionSuggestions(this.parseResults);
        }

        public ParseResults<SuggestionContext> parseResults() {
            return this.parseResults;
        }

        public SignableCommand<?> signables() {
            return SignableCommand.of(this.parseResults);
        }
    }
}
