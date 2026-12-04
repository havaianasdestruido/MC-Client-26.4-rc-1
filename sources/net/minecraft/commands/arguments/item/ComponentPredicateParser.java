package net.minecraft.commands.arguments.item;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.parsing.packrat.Atom;
import net.minecraft.util.parsing.packrat.Dictionary;
import net.minecraft.util.parsing.packrat.NamedRule;
import net.minecraft.util.parsing.packrat.Scope;
import net.minecraft.util.parsing.packrat.Suggestion;
import net.minecraft.util.parsing.packrat.Term;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;
import net.minecraft.util.parsing.packrat.commands.Grammar;
import net.minecraft.util.parsing.packrat.commands.IdentifierParseRule;
import net.minecraft.util.parsing.packrat.commands.ResourceLookupRule;
import net.minecraft.util.parsing.packrat.commands.StringReaderTerms;
import net.minecraft.util.parsing.packrat.commands.TagParseRule;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ComponentPredicateParser.class */
public class ComponentPredicateParser {

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ComponentPredicateParser$Context.class */
    public interface Context<T, C, P> extends CommandParserState {
        T forElementType(Identifier id) throws CommandSyntaxException;

        Suggestion elementTypeSuggestion();

        T forTagType(Identifier id) throws CommandSyntaxException;

        Suggestion tagTypeSuggestion();

        C lookupComponentType(Identifier id) throws CommandSyntaxException;

        Suggestion componentTypeSuggestion();

        T createComponentTest(C componentType, Dynamic<?> value) throws CommandSyntaxException;

        T createComponentTest(C componentType);

        P lookupPredicateType(Identifier id) throws CommandSyntaxException;

        Suggestion predicateTypeSuggestion();

        T createPredicateTest(P predicateType, Dynamic<?> value) throws CommandSyntaxException;

        T negate(T value);

        T anyOf(List<T> alternatives);
    }

    public static <T, C, P, S extends Context<T, C, P>> Grammar<S, List<T>> createGrammar() {
        Atom<T> of = Atom.of("top");
        Atom<T> of2 = Atom.of(ChunkRegionIoEvent.Fields.TYPE);
        Atom<T> of3 = Atom.of("any_type");
        Atom<T> elementType = Atom.of("element_type");
        Atom<T> tagType = Atom.of("tag_type");
        Atom<T> of4 = Atom.of("conditions");
        Atom<T> of5 = Atom.of("alternatives");
        Atom<T> term = Atom.of("term");
        Atom<T> negation = Atom.of("negation");
        Atom<T> test = Atom.of("test");
        Atom<T> of6 = Atom.of("component_type");
        Atom<T> of7 = Atom.of("predicate_type");
        Atom<T> of8 = Atom.of("id");
        Atom<T> of9 = Atom.of("tag");
        Dictionary<S> rules = new Dictionary<>();
        NamedRule<S, T> put = rules.put(of8, IdentifierParseRule.instance());
        NamedRule<S, T> put2 = rules.put(of, Term.alternative(Term.sequence(rules.named(of2), StringReaderTerms.character('['), Term.cut(), Term.optional(rules.named(of4)), StringReaderTerms.character(']')), rules.named(of2)), scope -> {
            ImmutableList.Builder builder = ImmutableList.builder();
            Objects.requireNonNull(builder);
            ((Optional) scope.getOrThrow(of2)).ifPresent(this::add);
            List list = (List) scope.get(of4);
            if (list != null) {
                builder.addAll(list);
            }
            return builder.build();
        });
        rules.put(of2, Term.alternative(rules.named(elementType), Term.sequence(StringReaderTerms.character('#'), Term.cut(), rules.named(tagType)), rules.named(of3)), scope2 -> {
            return Optional.ofNullable(scope2.getAny(elementType, tagType));
        });
        rules.put(of3, StringReaderTerms.character('*'), scope3 -> {
            return Unit.INSTANCE;
        });
        rules.put(elementType, new ElementLookupRule<>(put));
        rules.put(tagType, new TagLookupRule<>(put));
        rules.putStateful(of4, Term.sequence(rules.named(of5), Term.optional(Term.sequence(StringReaderTerms.character(','), rules.named(of4)))), scope4, context -> {
            Object anyOf = context.anyOf((List) scope4.getOrThrow(of5));
            return (List) Optional.ofNullable((List) scope4.get(of4)).map(rest -> {
                return Util.copyAndAdd(anyOf, rest);
            }).orElse(List.of(anyOf));
        });
        rules.put(of5, Term.sequence(rules.named(term), Term.optional(Term.sequence(StringReaderTerms.character('|'), rules.named(of5)))), scope5 -> {
            Object orThrow = scope5.getOrThrow(term);
            return (List) Optional.ofNullable((List) scope5.get(of5)).map(rest -> {
                return Util.copyAndAdd(orThrow, rest);
            }).orElse(List.of(orThrow));
        });
        rules.put(term, Term.alternative(rules.named(test), Term.sequence(StringReaderTerms.character('!'), rules.named(negation))), scope6 -> {
            return scope6.getAnyOrThrow(test, negation);
        });
        rules.putStateful(negation, rules.named(test), scope7, context2 -> {
            return context2.negate(scope7.getOrThrow(test));
        });
        rules.putComplex(test, Term.alternative(Term.sequence(rules.named(of6), StringReaderTerms.character('='), Term.cut(), rules.named(of9)), Term.sequence(rules.named(of7), StringReaderTerms.character('~'), Term.cut(), rules.named(of9)), rules.named(of6)), state -> {
            Scope scope8 = state.scope();
            Object obj = scope8.get(of7);
            try {
                if (obj != null) {
                    return ((Context) state.input()).createPredicateTest(obj, (Dynamic) scope8.getOrThrow(of9));
                }
                Object orThrow = scope8.getOrThrow(of6);
                Dynamic<?> value = (Dynamic) scope8.get(of9);
                if (value != null) {
                    return ((Context) state.input()).createComponentTest(orThrow, value);
                }
                return ((Context) state.input()).createComponentTest(orThrow);
            } catch (CommandSyntaxException e) {
                state.errorCollector().store(state.mark(), e);
                return null;
            }
        });
        rules.put(of6, new ComponentLookupRule<>(put));
        rules.put(of7, new PredicateLookupRule<>(put));
        rules.put(of9, new TagParseRule<>(NbtOps.INSTANCE));
        return new Grammar<>(rules, put2);
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ComponentPredicateParser$ElementLookupRule.class */
    private static class ElementLookupRule<T, S extends Context<T, ?, ?>> extends ResourceLookupRule<S, T> {
        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.util.parsing.packrat.commands.ResourceLookupRule
        protected /* bridge */ /* synthetic */ Suggestion suggestion(final CommandParserState context) {
            return suggestion((ElementLookupRule<T, S>) ((Context) context));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.util.parsing.packrat.commands.ResourceLookupRule
        protected /* bridge */ /* synthetic */ Object validateElement(final CommandParserState context, final Identifier id) throws Exception {
            return validateElement((ElementLookupRule<T, S>) ((Context) context), id);
        }

        private ElementLookupRule(final NamedRule<S, Identifier> idParser) {
            super(idParser);
        }

        protected T validateElement(final S context, final Identifier id) throws Exception {
            return (T) context.forElementType(id);
        }

        protected Suggestion suggestion(final S context) {
            return context.elementTypeSuggestion();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ComponentPredicateParser$TagLookupRule.class */
    private static class TagLookupRule<T, S extends Context<T, ?, ?>> extends ResourceLookupRule<S, T> {
        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.util.parsing.packrat.commands.ResourceLookupRule
        protected /* bridge */ /* synthetic */ Suggestion suggestion(final CommandParserState context) {
            return suggestion((TagLookupRule<T, S>) ((Context) context));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.util.parsing.packrat.commands.ResourceLookupRule
        protected /* bridge */ /* synthetic */ Object validateElement(final CommandParserState context, final Identifier id) throws Exception {
            return validateElement((TagLookupRule<T, S>) ((Context) context), id);
        }

        private TagLookupRule(final NamedRule<S, Identifier> idParser) {
            super(idParser);
        }

        protected T validateElement(final S context, final Identifier id) throws Exception {
            return (T) context.forTagType(id);
        }

        protected Suggestion suggestion(final S context) {
            return context.tagTypeSuggestion();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ComponentPredicateParser$ComponentLookupRule.class */
    private static class ComponentLookupRule<C, S extends Context<?, C, ?>> extends ResourceLookupRule<S, C> {
        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.util.parsing.packrat.commands.ResourceLookupRule
        protected /* bridge */ /* synthetic */ Suggestion suggestion(final CommandParserState context) {
            return suggestion((ComponentLookupRule<C, S>) ((Context) context));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.util.parsing.packrat.commands.ResourceLookupRule
        protected /* bridge */ /* synthetic */ Object validateElement(final CommandParserState context, final Identifier id) throws Exception {
            return validateElement((ComponentLookupRule<C, S>) ((Context) context), id);
        }

        private ComponentLookupRule(final NamedRule<S, Identifier> idParser) {
            super(idParser);
        }

        protected C validateElement(final S context, final Identifier id) throws Exception {
            return (C) context.lookupComponentType(id);
        }

        protected Suggestion suggestion(final S context) {
            return context.componentTypeSuggestion();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/ComponentPredicateParser$PredicateLookupRule.class */
    private static class PredicateLookupRule<P, S extends Context<?, ?, P>> extends ResourceLookupRule<S, P> {
        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.util.parsing.packrat.commands.ResourceLookupRule
        protected /* bridge */ /* synthetic */ Suggestion suggestion(final CommandParserState context) {
            return suggestion((PredicateLookupRule<P, S>) ((Context) context));
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.util.parsing.packrat.commands.ResourceLookupRule
        protected /* bridge */ /* synthetic */ Object validateElement(final CommandParserState context, final Identifier id) throws Exception {
            return validateElement((PredicateLookupRule<P, S>) ((Context) context), id);
        }

        private PredicateLookupRule(final NamedRule<S, Identifier> idParser) {
            super(idParser);
        }

        protected P validateElement(final S context, final Identifier id) throws Exception {
            return (P) context.lookupPredicateType(id);
        }

        protected Suggestion suggestion(final S context) {
            return context.predicateTypeSuggestion();
        }
    }
}
