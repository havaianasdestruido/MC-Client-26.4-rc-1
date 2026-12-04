package net.minecraft.commands.functions;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.commands.functions.CommandParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.scores.Scoreboard;

/* loaded from: client (1).jar:net/minecraft/commands/functions/MacroFunction.class */
public class MacroFunction<Runtime extends ExecutionCommandSource<Runtime>> implements CommandFunction<Runtime> {
    private static final DecimalFormat DECIMAL_FORMAT = (DecimalFormat) Util.make(new DecimalFormat(Scoreboard.HIDDEN_SCORE_PREFIX, DecimalFormatSymbols.getInstance(Locale.ROOT)), format -> {
        format.setMaximumFractionDigits(15);
    });
    private static final int MAX_CACHE_ENTRIES = 8;
    private final CommandParser.Provider<Runtime> parserProvider;
    private final Identifier id;
    private final List<Entry<Runtime>> entries;
    private final List<String> parameters;
    private final Object2ObjectLinkedOpenHashMap<List<String>, InstantiatedFunction<Runtime>> cache = new Object2ObjectLinkedOpenHashMap<>(8, 0.25f);

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: client (1).jar:net/minecraft/commands/functions/MacroFunction$Entry.class */
    public interface Entry<Runtime> {
        IntList parameters();

        UnboundEntryAction<Runtime> instantiate(List<String> substitutions, CommandParser<Runtime> parser, Identifier funtionId) throws FunctionInstantiationException;
    }

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: JavaClassParseException: Unknown opcode: 0xa8 in method: net.minecraft.commands.functions.MacroFunction.stringify(net.minecraft.nbt.Tag):java.lang.String, file: client (1).jar:net/minecraft/commands/functions/MacroFunction.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: jadx.plugins.input.java.utils.JavaClassParseException: Unknown opcode: 0xa8
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:71)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	... 5 more
        */
    private static java.lang.String stringify(net.minecraft.nbt.Tag r0) {
        /*
        // Can't load method instructions: Load method exception: JavaClassParseException: Unknown opcode: 0xa8 in method: net.minecraft.commands.functions.MacroFunction.stringify(net.minecraft.nbt.Tag):java.lang.String, file: client (1).jar:net/minecraft/commands/functions/MacroFunction.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.functions.MacroFunction.stringify(net.minecraft.nbt.Tag):java.lang.String");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public MacroFunction(final CommandParser.Provider<Runtime> parserProvider, final Identifier id, final List<Entry<Runtime>> entries, final List<String> parameters) {
        this.parserProvider = parserProvider;
        this.id = id;
        this.entries = entries;
        this.parameters = parameters;
    }

    @Override // net.minecraft.commands.functions.CommandFunction
    public Identifier id() {
        return this.id;
    }

    @Override // net.minecraft.commands.functions.CommandFunction
    public InstantiatedFunction<Runtime> instantiate(final CompoundTag arguments) throws FunctionInstantiationException {
        if (arguments == null) {
            throw new FunctionInstantiationException(Component.translatable("commands.function.error.missing_arguments", Component.translationArg(id())));
        }
        List<String> parameterValues = new ArrayList<>(this.parameters.size());
        for (String argument : this.parameters) {
            Tag argumentValue = arguments.get(argument);
            if (argumentValue == null) {
                throw new FunctionInstantiationException(Component.translatable("commands.function.error.missing_argument", Component.translationArg(id()), argument));
            }
            parameterValues.add(stringify(argumentValue));
        }
        InstantiatedFunction<Runtime> cachedFunction = (InstantiatedFunction) this.cache.getAndMoveToLast(parameterValues);
        if (cachedFunction != null) {
            return cachedFunction;
        }
        if (this.cache.size() >= 8) {
            this.cache.removeFirst();
        }
        InstantiatedFunction<Runtime> function = substituteAndParse(this.parameters, parameterValues);
        this.cache.put(parameterValues, function);
        return function;
    }

    private static void lookupValues(final List<String> values, final IntList indicesToSelect, final List<String> selectedValuesOutput) {
        selectedValuesOutput.clear();
        indicesToSelect.forEach(index -> {
            selectedValuesOutput.add((String) values.get(index));
        });
    }

    private InstantiatedFunction<Runtime> substituteAndParse(final List<String> keys, final List<String> values) throws FunctionInstantiationException {
        List<UnboundEntryAction<Runtime>> newEntries = new ArrayList<>(this.entries.size());
        List<String> entryArguments = new ArrayList<>(values.size());
        try {
            CommandParser<Runtime> parser = this.parserProvider.create(this.id);
            for (Entry<Runtime> entry : this.entries) {
                lookupValues(values, entry.parameters(), entryArguments);
                newEntries.add(entry.instantiate(entryArguments, parser, this.id));
            }
            if (parser != null) {
                parser.close();
            }
            return new PlainTextFunction(id().withPath(id -> {
                return id + "/" + keys.hashCode();
            }), newEntries);
        } catch (FunctionInstantiationException e) {
            throw e;
        } catch (Exception e2) {
            throw new FunctionInstantiationException(Component.translatable("commands.function.error.validation", Component.translationArg(this.id), e2.getMessage()));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: client (1).jar:net/minecraft/commands/functions/MacroFunction$PlainTextEntry.class */
    public static class PlainTextEntry<Runtime> implements Entry<Runtime> {
        private final UnboundEntryAction<Runtime> compiledAction;

        public PlainTextEntry(final UnboundEntryAction<Runtime> compiledAction) {
            this.compiledAction = compiledAction;
        }

        @Override // net.minecraft.commands.functions.MacroFunction.Entry
        public IntList parameters() {
            return IntLists.emptyList();
        }

        @Override // net.minecraft.commands.functions.MacroFunction.Entry
        public UnboundEntryAction<Runtime> instantiate(final List<String> substitutions, final CommandParser<Runtime> parser, final Identifier functionId) {
            return this.compiledAction;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: client (1).jar:net/minecraft/commands/functions/MacroFunction$MacroEntry.class */
    public static class MacroEntry<Runtime extends ExecutionCommandSource<Runtime>> implements Entry<Runtime> {
        private final StringTemplate template;
        private final IntList parameters;

        public MacroEntry(final StringTemplate template, final IntList parameters) {
            this.template = template;
            this.parameters = parameters;
        }

        @Override // net.minecraft.commands.functions.MacroFunction.Entry
        public IntList parameters() {
            return this.parameters;
        }

        @Override // net.minecraft.commands.functions.MacroFunction.Entry
        public UnboundEntryAction<Runtime> instantiate(final List<String> substitutions, final CommandParser<Runtime> parse, final Identifier functionId) throws FunctionInstantiationException {
            String command = this.template.substitute(substitutions);
            try {
                return CommandFunction.parseCommand(parse, new StringReader(command));
            } catch (CommandSyntaxException e) {
                throw new FunctionInstantiationException(Component.translatable("commands.function.error.parse", Component.translationArg(functionId), command, e.getMessage()));
            }
        }
    }
}
