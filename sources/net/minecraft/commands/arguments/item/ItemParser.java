package net.minecraft.commands.arguments.item;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ItemParser.class */
public class ItemParser {
    public static final char SYNTAX_START_COMPONENTS = '[';
    public static final char SYNTAX_END_COMPONENTS = ']';
    public static final char SYNTAX_COMPONENT_SEPARATOR = ',';
    public static final char SYNTAX_COMPONENT_ASSIGNMENT = '=';
    public static final char SYNTAX_REMOVED_COMPONENT = '!';
    private final HolderGetter<Item> items;
    private final RegistryOps<Tag> registryOps;
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("argument.item.id.invalid", id);
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_COMPONENT = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("arguments.item.component.unknown", id);
    });
    private static final Dynamic2CommandExceptionType ERROR_MALFORMED_COMPONENT = new Dynamic2CommandExceptionType(type, message -> {
        return Component.translatableEscape("arguments.item.component.malformed", type, message);
    });
    private static final SimpleCommandExceptionType ERROR_EXPECTED_COMPONENT = new SimpleCommandExceptionType(Component.translatable("arguments.item.component.expected"));
    private static final DynamicCommandExceptionType ERROR_REPEATED_COMPONENT = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("arguments.item.component.repeated", id);
    });
    private static final TagParser<Tag> TAG_PARSER = TagParser.create(NbtOps.INSTANCE);

    public ItemParser(final HolderGetter.Provider registries) {
        this.items = registries.lookupOrThrow(Registries.ITEM);
        this.registryOps = registries.createSerializationContext(NbtOps.INSTANCE);
    }

    public ItemInput parse(final StringReader reader) throws CommandSyntaxException {
        final MutableObject<Holder<Item>> itemResult = new MutableObject<>();
        final DataComponentPatch.Builder componentsBuilder = DataComponentPatch.builder();
        parse(reader, new Visitor(this) { // from class: net.minecraft.commands.arguments.item.ItemParser.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.commands.arguments.item.ItemParser.Visitor
            public void visitItem(final Holder<Item> item) {
                itemResult.setValue(item);
            }

            @Override // net.minecraft.commands.arguments.item.ItemParser.Visitor
            public <T> void visitComponent(final DataComponentType<T> type, final T value) {
                componentsBuilder.set(type, value);
            }

            @Override // net.minecraft.commands.arguments.item.ItemParser.Visitor
            public <T> void visitRemovedComponent(final DataComponentType<T> type) {
                componentsBuilder.remove(type);
            }
        });
        Holder<Item> item = (Holder) Objects.requireNonNull((Holder) itemResult.get(), "Parser gave no item");
        DataComponentPatch components = componentsBuilder.build();
        return new ItemInput(item, components);
    }

    public void parse(final StringReader reader, final Visitor visitor) throws CommandSyntaxException {
        int cursor = reader.getCursor();
        try {
            new State(this, reader, visitor).parse();
        } catch (CommandSyntaxException e) {
            reader.setCursor(cursor);
            throw e;
        }
    }

    public CompletableFuture<Suggestions> fillSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
        StringReader reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        SuggestionsVisitor handler = new SuggestionsVisitor();
        State state = new State(this, reader, handler);
        try {
            state.parse();
        } catch (CommandSyntaxException e) {
        }
        return handler.resolveSuggestions(context, builder, reader);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ItemParser$State.class */
    public class State {
        private final StringReader reader;
        private final Visitor visitor;
        final /* synthetic */ ItemParser this$0;

        private State(final ItemParser this$0, final StringReader reader, final Visitor visitor) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.reader = reader;
            this.visitor = visitor;
        }

        public void parse() throws CommandSyntaxException {
            this.visitor.visitSuggestions(State::suggestItem);
            readItem();
            this.visitor.visitSuggestions(State::suggestStartComponents);
            if (this.reader.canRead() && this.reader.peek() == '[') {
                this.visitor.visitSuggestions(SuggestionContext.Provider.suggestNothing());
                readComponents();
            }
        }

        private void readItem() throws CommandSyntaxException {
            int cursor = this.reader.getCursor();
            Identifier id = Identifier.read(this.reader);
            this.visitor.visitItem(this.this$0.items.get(ResourceKey.create(Registries.ITEM, id)).orElseThrow(() -> {
                this.reader.setCursor(cursor);
                return ItemParser.ERROR_UNKNOWN_ITEM.createWithContext(this.reader, id);
            }));
        }

        private void readComponents() throws CommandSyntaxException {
            this.reader.expect('[');
            this.visitor.visitSuggestions(State::suggestComponentAssignmentOrRemoval);
            ReferenceArraySet referenceArraySet = new ReferenceArraySet();
            while (this.reader.canRead() && this.reader.peek() != ']') {
                this.reader.skipWhitespace();
                if (this.reader.canRead() && this.reader.peek() == '!') {
                    this.reader.skip();
                    this.visitor.visitSuggestions(State::suggestComponent);
                    DataComponentType<?> componentType = readComponentType(this.reader);
                    if (!referenceArraySet.add(componentType)) {
                        throw ItemParser.ERROR_REPEATED_COMPONENT.create(componentType);
                    }
                    this.visitor.visitRemovedComponent(componentType);
                    this.visitor.visitSuggestions(SuggestionContext.Provider.suggestNothing());
                    this.reader.skipWhitespace();
                } else {
                    DataComponentType<?> componentType2 = readComponentType(this.reader);
                    if (!referenceArraySet.add(componentType2)) {
                        throw ItemParser.ERROR_REPEATED_COMPONENT.create(componentType2);
                    }
                    this.visitor.visitSuggestions(State::suggestAssignment);
                    this.reader.skipWhitespace();
                    this.reader.expect('=');
                    this.visitor.visitSuggestions(SuggestionContext.Provider.suggestNothing());
                    this.reader.skipWhitespace();
                    readComponent(ItemParser.TAG_PARSER, this.this$0.registryOps, componentType2);
                    this.reader.skipWhitespace();
                }
                this.visitor.visitSuggestions(State::suggestNextOrEndComponents);
                if (!this.reader.canRead() || this.reader.peek() != ',') {
                    break;
                }
                this.reader.skip();
                this.reader.skipWhitespace();
                this.visitor.visitSuggestions(State::suggestComponentAssignmentOrRemoval);
                if (!this.reader.canRead()) {
                    throw ItemParser.ERROR_EXPECTED_COMPONENT.createWithContext(this.reader);
                }
            }
            this.reader.expect(']');
            this.visitor.visitSuggestions(SuggestionContext.Provider.suggestNothing());
        }

        public static DataComponentType<?> readComponentType(final StringReader reader) throws CommandSyntaxException {
            if (!reader.canRead()) {
                throw ItemParser.ERROR_EXPECTED_COMPONENT.createWithContext(reader);
            }
            int cursor = reader.getCursor();
            Identifier id = Identifier.read(reader);
            DataComponentType<?> component = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(id);
            if (component == null || component.isTransient()) {
                reader.setCursor(cursor);
                throw ItemParser.ERROR_UNKNOWN_COMPONENT.createWithContext(reader, id);
            }
            return component;
        }

        /* JADX WARN: Multi-variable type inference failed */
        private <T, O> void readComponent(final TagParser<O> tagParser, final RegistryOps<O> registryOps, final DataComponentType<T> componentType) throws CommandSyntaxException {
            int cursor = this.reader.getCursor();
            O tag = tagParser.parseAsArgument(this.reader);
            DataResult<T> result = componentType.codecOrThrow().parse(registryOps, tag);
            this.visitor.visitComponent(componentType, result.getOrThrow(message -> {
                this.reader.setCursor(cursor);
                return ItemParser.ERROR_MALFORMED_COMPONENT.createWithContext(this.reader, componentType.toString(), message);
            }));
        }

        private static CompletableFuture<Suggestions> suggestStartComponents(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
            if (builder.getRemaining().isEmpty()) {
                builder.suggest(String.valueOf('['));
            }
            return builder.buildFuture();
        }

        private static CompletableFuture<Suggestions> suggestNextOrEndComponents(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
            if (builder.getRemaining().isEmpty()) {
                builder.suggest(String.valueOf(','));
                builder.suggest(String.valueOf(']'));
            }
            return builder.buildFuture();
        }

        private static CompletableFuture<Suggestions> suggestAssignment(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
            if (builder.getRemaining().isEmpty()) {
                builder.suggest(String.valueOf('='));
            }
            return builder.buildFuture();
        }

        private static CompletableFuture<Suggestions> suggestItem(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
            return ((SuggestionContext) context.getSource()).suggestRegistryElements(context, Registries.ITEM, SuggestionContext.ElementSuggestionType.ELEMENTS, builder);
        }

        private static CompletableFuture<Suggestions> suggestComponentAssignmentOrRemoval(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
            builder.suggest(String.valueOf('!'));
            return suggestComponent(builder, String.valueOf('='));
        }

        private static CompletableFuture<Suggestions> suggestComponent(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
            return suggestComponent(builder, LocalTime.ROOT_LOCALE);
        }

        private static CompletableFuture<Suggestions> suggestComponent(final SuggestionsBuilder builder, final String suffix) {
            String contents = builder.getRemaining().toLowerCase(Locale.ROOT);
            SuggestionContext.filterResources(BuiltInRegistries.DATA_COMPONENT_TYPE.entrySet(), contents, entry -> {
                return ((ResourceKey) entry.getKey()).identifier();
            }, entry2 -> {
                DataComponentType<?> type = (DataComponentType) entry2.getValue();
                if (type.codec() != null) {
                    Identifier id = ((ResourceKey) entry2.getKey()).identifier();
                    builder.suggest(String.valueOf(id) + suffix);
                }
            });
            return builder.buildFuture();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ItemParser$SuggestionsVisitor.class */
    private static class SuggestionsVisitor implements Visitor {
        private SuggestionContext.Provider suggestions = SuggestionContext.Provider.suggestNothing();

        private SuggestionsVisitor() {
        }

        @Override // net.minecraft.commands.arguments.item.ItemParser.Visitor
        public void visitSuggestions(final SuggestionContext.Provider suggestions) {
            this.suggestions = suggestions;
        }

        public CompletableFuture<Suggestions> resolveSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder, final StringReader reader) throws CommandSyntaxException {
            return this.suggestions.getSuggestions(context, builder.createOffset(reader.getCursor()));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ItemParser$Visitor.class */
    public interface Visitor {
        default void visitItem(final Holder<Item> item) {
        }

        default <T> void visitComponent(final DataComponentType<T> type, final T value) {
        }

        default <T> void visitRemovedComponent(final DataComponentType<T> type) {
        }

        default void visitSuggestions(final SuggestionContext.Provider suggestions) {
        }
    }
}
