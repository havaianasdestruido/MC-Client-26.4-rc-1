package net.minecraft.commands;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.commands.CommandBox;
import net.minecraft.network.chat.SignableCommand;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/commands/ParseBox.class */
public class ParseBox extends CommandBox<ParseContext> {
    private static final Logger LOGGER = LogUtils.getLogger();

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/ParseBox$ParseNodeConverter.class */
    public static class ParseNodeConverter extends CommandBox.NodeConverter<CommandSourceStack, ParseContext> {
        private ParseNodeConverter() {
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected Predicate<ParseContext> convert(final Predicate<CommandSourceStack> requirement) {
            return CommandBox.convertNodePermissionCheck(requirement);
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected Command<ParseContext> convert(final Command<CommandSourceStack> command) {
            return loosen(command);
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected RedirectModifier<ParseContext> convert(final RedirectModifier<CommandSourceStack> redirectModifier) {
            return loosen(redirectModifier);
        }

        @Override // net.minecraft.commands.CommandBox.NodeConverter
        protected SuggestionProvider<ParseContext> convert(final SuggestionProvider<CommandSourceStack> customSuggestions) {
            return null;
        }
    }

    private ParseBox(final CommandDispatcher<ParseContext> dispatcher) {
        super(dispatcher);
    }

    public static ParseBox fromFullTree(final CommandDispatcher<CommandSourceStack> dispatcher) {
        return new ParseBox(new ParseNodeConverter().convert(dispatcher));
    }

    public void findAmbiguities(final ParseContext context) {
        runWithParseContext(() -> {
            this.dispatcher.findAmbiguities(commandNode, child, sibling, ambiguities -> {
                LOGGER.warn("Ambiguity between arguments {} and {} with inputs: {}", new Object[]{this.dispatcher.getPath(child), this.dispatcher.getPath(sibling), ambiguities});
            });
        }, context);
    }

    public Result parse(final String commandString, final ParseContext context) {
        return new Result(commandString, parseWithContext(commandString, (String) context));
    }

    public Result parse(final StringReader commandReader, final ParseContext context) {
        return new Result(commandReader.getString(), parseWithContext(commandReader, (StringReader) context));
    }

    public Map<CommandNode<ParseContext>, String> getSmartUsage(final Result result, final ParseContext parseContext) {
        return getSmartUsage((CommandNode<? extends CommandNode>) ((ParsedCommandNode) Iterables.getLast(result.parseResults.getContext().getNodes())).getNode(), (CommandNode) parseContext);
    }

    /* loaded from: client (1).jar:net/minecraft/commands/ParseBox$Result.class */
    public static class Result {
        private final String commandString;
        private final ParseResults<ParseContext> parseResults;

        public Result(final String commandString, final ParseResults<ParseContext> parseResults) {
            this.commandString = commandString;
            this.parseResults = parseResults;
        }

        public String commandString() {
            return this.commandString;
        }

        public ContextChain<CommandSourceStack> unpack() throws CommandSyntaxException {
            Commands.validateParseResults(this.parseResults);
            CommandContext<ParseContext> parsedContext = this.parseResults.getContext().build(this.commandString);
            return (ContextChain) ContextChain.tryFlatten(parsedContext).orElseThrow(() -> {
                return CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(this.parseResults.getReader());
            });
        }

        public SignableCommand<?> signables() {
            return SignableCommand.of(this.parseResults);
        }

        public boolean isEmpty() {
            return this.parseResults.getContext().getNodes().isEmpty();
        }
    }
}
