package net.minecraft.commands.functions;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.functions.CommandParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/commands/functions/CommandFunction.class */
public interface CommandFunction<Runtime> {
    Identifier id();

    InstantiatedFunction<Runtime> instantiate(CompoundTag arguments) throws FunctionInstantiationException;

    private static boolean shouldConcatenateNextLine(final CharSequence line) {
        int length = line.length();
        return length > 0 && line.charAt(length - 1) == '\\';
    }

    static <Runtime extends ExecutionCommandSource<Runtime>> CommandFunction<Runtime> fromLines(final Identifier id, final CommandParser.Provider<Runtime> parserProvider, final List<String> lines) {
        String line;
        FunctionBuilder<Runtime> functionBuilder = new FunctionBuilder<>();
        int i = 0;
        while (i < lines.size()) {
            int lineNumber = i + 1;
            String inputLine = lines.get(i).trim();
            if (shouldConcatenateNextLine(inputLine)) {
                StringBuilder builder = new StringBuilder(inputLine);
                do {
                    i++;
                    if (i == lines.size()) {
                        throw new IllegalArgumentException("Line continuation at end of file");
                    }
                    builder.deleteCharAt(builder.length() - 1);
                    String innerLine = lines.get(i).trim();
                    builder.append(innerLine);
                    checkCommandLineLength(builder);
                } while (shouldConcatenateNextLine(builder));
                line = builder.toString();
            } else {
                line = inputLine;
            }
            checkCommandLineLength(line);
            StringReader input = new StringReader(line);
            if (input.canRead() && input.peek() != '#') {
                CommandParser<Runtime> parser = parserProvider.create(id);
                try {
                    if (input.peek() == '/') {
                        input.skip();
                        if (input.peek() == '/') {
                            throw new IllegalArgumentException("Unknown or invalid command '" + line + "' on line " + lineNumber + " (if you intended to make a comment, use '#' not '//')");
                        }
                        String name = input.readUnquotedString();
                        throw new IllegalArgumentException("Unknown or invalid command '" + line + "' on line " + lineNumber + " (did you mean '" + name + "'? Do not use a preceding forwards slash.)");
                    }
                    if (input.peek() == '$') {
                        functionBuilder.addMacro(line.substring(1), lineNumber);
                    } else {
                        try {
                            functionBuilder.addCommand(parseCommand(parser, input));
                        } catch (CommandSyntaxException e) {
                            throw new IllegalArgumentException("Whilst parsing command on line " + lineNumber + ": " + e.getMessage());
                        }
                    }
                    if (parser != null) {
                        parser.close();
                    }
                } catch (Throwable th) {
                    if (parser != null) {
                        try {
                            parser.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
            i++;
        }
        return functionBuilder.build(id, parserProvider);
    }

    static void checkCommandLineLength(final CharSequence line) {
        if (line.length() > 2000000) {
            CharSequence truncated = line.subSequence(0, Math.min(512, (int) SharedConstants.MAX_FUNCTION_COMMAND_LENGTH));
            throw new IllegalStateException("Command too long: " + line.length() + " characters, contents: " + String.valueOf(truncated) + "...");
        }
    }

    static <Runtime extends ExecutionCommandSource<Runtime>> UnboundEntryAction<Runtime> parseCommand(final CommandParser<Runtime> parser, final StringReader input) throws CommandSyntaxException {
        ContextChain<Runtime> parsedChain = parser.parse(input);
        return new BuildContexts.Unbound(input.getString(), parsedChain);
    }
}
