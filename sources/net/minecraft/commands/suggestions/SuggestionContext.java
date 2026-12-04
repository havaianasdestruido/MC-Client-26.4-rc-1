package net.minecraft.commands.suggestions;

import com.google.common.base.CharMatcher;
import com.google.common.base.Strings;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;

/* loaded from: client (1).jar:net/minecraft/commands/suggestions/SuggestionContext.class */
public interface SuggestionContext extends ParseContext {
    public static final CharMatcher MATCH_SPLITTER = CharMatcher.anyOf("._/");

    Collection<String> onlinePlayerNames();

    Collection<String> allTeams();

    Stream<Identifier> availableSounds();

    Stream<Identifier> availablePostEffects();

    MinecraftServer server();

    Level level();

    Set<ResourceKey<Level>> levels();

    Entity entity();

    Vec3 position();

    HolderLookup.Provider holderLookups();

    CompletableFuture<Suggestions> suggestObjectiveNames(CommandContext<?> context, SuggestionsBuilder builder);

    CompletableFuture<Suggestions> customSuggestion(CommandContext<?> context);

    <E> CompletableFuture<Suggestions> suggestRegistryElements(CommandContext<?> context, ResourceKey<? extends Registry<? extends E>> key, ElementSuggestionType elements, SuggestionsBuilder builder, Predicate<E> filter);

    /* loaded from: client (1).jar:net/minecraft/commands/suggestions/SuggestionContext$TextCoordinates.class */
    public static final class TextCoordinates extends Record {
        private final String x;
        private final String y;
        private final String z;
        public static final TextCoordinates DEFAULT_LOCAL = new TextCoordinates("^", "^", "^");
        public static final TextCoordinates DEFAULT_GLOBAL = new TextCoordinates("~", "~", "~");

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.commands.suggestions.SuggestionContext.TextCoordinates.toString():java.lang.String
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
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.suggestions.SuggestionContext.TextCoordinates.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.commands.suggestions.SuggestionContext.TextCoordinates.hashCode():int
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
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.suggestions.SuggestionContext.TextCoordinates.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.commands.suggestions.SuggestionContext.TextCoordinates.equals(java.lang.Object):boolean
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
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.suggestions.SuggestionContext.TextCoordinates.equals(java.lang.Object):boolean");
        }

        public TextCoordinates(String x, String y, String z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public String x() {
            return this.x;
        }

        public String y() {
            return this.y;
        }

        public String z() {
            return this.z;
        }
    }

    default Collection<String> customTabSuggestions() {
        return onlinePlayerNames();
    }

    default Collection<String> selectedEntities() {
        return Collections.emptyList();
    }

    default Collection<TextCoordinates> relevantCoordinates() {
        return Collections.singleton(TextCoordinates.DEFAULT_GLOBAL);
    }

    default Collection<TextCoordinates> absoluteCoordinates() {
        return Collections.singleton(TextCoordinates.DEFAULT_GLOBAL);
    }

    @Override // net.minecraft.commands.ParseContext
    default HolderGetter.Provider holderGetters() {
        return holderLookups();
    }

    @Override // net.minecraft.commands.ParseContext
    default <T extends Validatable> ValidationWrapper<T> getOrCreateValidationWrapper(final Holder<T> element, final ContextKeySet contextKeySet) throws CommandSyntaxException {
        return ValidationWrapper.Provider.LAZY.getOrCreate(element, contextKeySet);
    }

    /* loaded from: client (1).jar:net/minecraft/commands/suggestions/SuggestionContext$ElementSuggestionType.class */
    public enum ElementSuggestionType {
        TAGS_WITH_PREFIX,
        TAGS_WITHOUT_PREFIX,
        ELEMENTS,
        ALL;

        public boolean shouldPrefixTags() {
            return this != TAGS_WITHOUT_PREFIX;
        }

        public boolean shouldSuggestTags() {
            return this == TAGS_WITH_PREFIX || this == TAGS_WITHOUT_PREFIX || this == ALL;
        }

        public boolean shouldSuggestElements() {
            return this == ELEMENTS || this == ALL;
        }
    }

    default <E> void suggestRegistryElements(final HolderLookup<E> registry, final ElementSuggestionType elements, final SuggestionsBuilder builder, final Predicate<E> filter) {
        if (elements.shouldSuggestTags()) {
            if (elements.shouldPrefixTags()) {
                suggestResource((Stream<Identifier>) registry.listTagIds().map((v0) -> {
                    return v0.location();
                }), builder, Scoreboard.HIDDEN_SCORE_PREFIX);
            } else {
                suggestResource((Stream<Identifier>) registry.listTagIds().map((v0) -> {
                    return v0.location();
                }), builder);
            }
        }
        if (elements.shouldSuggestElements()) {
            suggestResource(registry.listElements().filter(holder -> {
                return filter.test(holder.value());
            }).map((v0) -> {
                return v0.key();
            }).map((v0) -> {
                return v0.identifier();
            }), builder);
        }
    }

    default <E> CompletableFuture<Suggestions> suggestRegistryElements(final CommandContext<?> context, final ResourceKey<? extends Registry<? extends E>> key, final ElementSuggestionType elements, final SuggestionsBuilder builder) {
        return suggestRegistryElements(context, key, elements, builder, obj -> {
            return true;
        });
    }

    static <T> void filterResources(final Iterable<T> values, final String contents, final Function<T, Identifier> converter, final Consumer<T> consumer) {
        boolean hasNamespace = contents.indexOf(58) > -1;
        for (T value : values) {
            Identifier id = converter.apply(value);
            if (hasNamespace) {
                String name = id.toString();
                if (matchesSubStr(contents, name)) {
                    consumer.accept(value);
                }
            } else if (matchesSubStr(contents, id.getNamespace()) || matchesSubStr(contents, id.getPath())) {
                consumer.accept(value);
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    static <T> void filterResources(final Iterable<T> values, final String contents, final String prefix, final Function<T, Identifier> converter, final Consumer<T> consumer) {
        if (contents.isEmpty()) {
            values.forEach(consumer);
            return;
        }
        String commonPrefix = Strings.commonPrefix(contents, prefix);
        if (!commonPrefix.isEmpty()) {
            String strippedContents = contents.substring(commonPrefix.length());
            filterResources(values, strippedContents, converter, consumer);
        }
    }

    static CompletableFuture<Suggestions> suggestResource(final Iterable<Identifier> values, final SuggestionsBuilder builder, final String prefix) {
        String contents = builder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(values, contents, prefix, t -> {
            return t;
        }, v -> {
            builder.suggest(prefix + String.valueOf(v));
        });
        return builder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestResource(final Stream<Identifier> values, final SuggestionsBuilder builder, final String prefix) {
        Objects.requireNonNull(values);
        return suggestResource(this::iterator, builder, prefix);
    }

    static CompletableFuture<Suggestions> suggestResource(final Iterable<Identifier> values, final SuggestionsBuilder builder) {
        String contents = builder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(values, contents, t -> {
            return t;
        }, v -> {
            builder.suggest(v.toString());
        });
        return builder.buildFuture();
    }

    static <T> CompletableFuture<Suggestions> suggestResource(final Iterable<T> values, final SuggestionsBuilder builder, final Function<T, Identifier> id, final Function<T, Message> tooltip) {
        String contents = builder.getRemaining().toLowerCase(Locale.ROOT);
        filterResources(values, contents, id, v -> {
            builder.suggest(((Identifier) id.apply(v)).toString(), (Message) tooltip.apply(v));
        });
        return builder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestResource(final Stream<Identifier> values, final SuggestionsBuilder builder) {
        Objects.requireNonNull(values);
        return suggestResource(this::iterator, builder);
    }

    static <T> CompletableFuture<Suggestions> suggestResource(final Stream<T> values, final SuggestionsBuilder builder, final Function<T, Identifier> id, final Function<T, Message> tooltip) {
        Objects.requireNonNull(values);
        return suggestResource(this::iterator, builder, id, tooltip);
    }

    static CompletableFuture<Suggestions> suggestCoordinates(final String currentInput, final Collection<TextCoordinates> allSuggestions, final SuggestionsBuilder builder, final Predicate<String> validator) {
        List<String> result = new ArrayList<>();
        if (Strings.isNullOrEmpty(currentInput)) {
            for (TextCoordinates coordinate : allSuggestions) {
                String fullValue = coordinate.x + " " + coordinate.y + " " + coordinate.z;
                if (validator.test(fullValue)) {
                    result.add(coordinate.x);
                    result.add(coordinate.x + " " + coordinate.y);
                    result.add(fullValue);
                }
            }
        } else {
            String[] fields = currentInput.split(" ");
            if (fields.length == 1) {
                for (TextCoordinates coordinate2 : allSuggestions) {
                    String fullValue2 = fields[0] + " " + coordinate2.y + " " + coordinate2.z;
                    if (validator.test(fullValue2)) {
                        result.add(fields[0] + " " + coordinate2.y);
                        result.add(fullValue2);
                    }
                }
            } else if (fields.length == 2) {
                for (TextCoordinates coordinate3 : allSuggestions) {
                    String fullValue3 = fields[0] + " " + fields[1] + " " + coordinate3.z;
                    if (validator.test(fullValue3)) {
                        result.add(fullValue3);
                    }
                }
            }
        }
        return suggest(result, builder);
    }

    static CompletableFuture<Suggestions> suggestXZCoordinates(final String currentInput, final Collection<TextCoordinates> allSuggestions, final SuggestionsBuilder builder, final Predicate<String> validator) {
        List<String> result = new ArrayList<>();
        if (Strings.isNullOrEmpty(currentInput)) {
            for (TextCoordinates coordinate : allSuggestions) {
                String fullValue = coordinate.x + " " + coordinate.z;
                if (validator.test(fullValue)) {
                    result.add(coordinate.x);
                    result.add(fullValue);
                }
            }
        } else {
            String[] fields = currentInput.split(" ");
            if (fields.length == 1) {
                for (TextCoordinates coordinate2 : allSuggestions) {
                    String fullValue2 = fields[0] + " " + coordinate2.z;
                    if (validator.test(fullValue2)) {
                        result.add(fullValue2);
                    }
                }
            }
        }
        return suggest(result, builder);
    }

    static CompletableFuture<Suggestions> suggest(final Iterable<String> values, final SuggestionsBuilder builder) {
        String lowerPrefix = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String name : values) {
            if (matchesSubStr(lowerPrefix, name.toLowerCase(Locale.ROOT))) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggest(final Stream<String> values, final SuggestionsBuilder builder) {
        String lowerPrefix = builder.getRemaining().toLowerCase(Locale.ROOT);
        Stream<String> filter = values.filter(v -> {
            return matchesSubStr(lowerPrefix, v.toLowerCase(Locale.ROOT));
        });
        Objects.requireNonNull(builder);
        filter.forEach(this::suggest);
        return builder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggest(final String[] values, final SuggestionsBuilder builder) {
        String lowerPrefix = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String name : values) {
            if (matchesSubStr(lowerPrefix, name.toLowerCase(Locale.ROOT))) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    }

    static <T> CompletableFuture<Suggestions> suggest(final Iterable<T> values, final SuggestionsBuilder builder, final Function<T, String> toString, final Function<T, Message> tooltip) {
        String lowerPrefix = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (T value : values) {
            String name = toString.apply(value);
            if (matchesSubStr(lowerPrefix, name.toLowerCase(Locale.ROOT))) {
                builder.suggest(name, tooltip.apply(value));
            }
        }
        return builder.buildFuture();
    }

    static boolean matchesSubStr(final String pattern, final String input) {
        int i = 0;
        while (true) {
            int index = i;
            if (!input.startsWith(pattern, index)) {
                int indexOfSplitter = MATCH_SPLITTER.indexIn(input, index);
                if (indexOfSplitter < 0) {
                    return false;
                }
                i = indexOfSplitter + 1;
            } else {
                return true;
            }
        }
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/commands/suggestions/SuggestionContext$Provider.class */
    public interface Provider {
        CompletableFuture<Suggestions> getSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException;

        static Provider suggestNothing() {
            return commandContext, builder -> {
                return builder.buildFuture();
            };
        }
    }
}
