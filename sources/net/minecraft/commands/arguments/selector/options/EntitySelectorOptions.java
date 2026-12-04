package net.minecraft.commands.arguments.selector.options;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.NbtPredicate;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/selector/options/EntitySelectorOptions.class */
public class EntitySelectorOptions {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, Option> OPTIONS = new HashMap();
    private static final Predicate<EntitySelectorParser> ALWAYS_AVAILABLE = entitySelectorParser -> {
        return true;
    };
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_OPTION = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("argument.entity.options.unknown", name);
    });
    public static final DynamicCommandExceptionType ERROR_INAPPLICABLE_OPTION = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("argument.entity.options.inapplicable", name);
    });
    public static final SimpleCommandExceptionType ERROR_RANGE_NEGATIVE = new SimpleCommandExceptionType(Component.translatable("argument.entity.options.distance.negative"));
    public static final SimpleCommandExceptionType ERROR_LEVEL_NEGATIVE = new SimpleCommandExceptionType(Component.translatable("argument.entity.options.level.negative"));
    public static final SimpleCommandExceptionType ERROR_LIMIT_TOO_SMALL = new SimpleCommandExceptionType(Component.translatable("argument.entity.options.limit.toosmall"));
    public static final DynamicCommandExceptionType ERROR_SORT_UNKNOWN = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("argument.entity.options.sort.irreversible", name);
    });
    public static final DynamicCommandExceptionType ERROR_GAME_MODE_INVALID = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("argument.entity.options.mode.invalid", name);
    });
    public static final DynamicCommandExceptionType ERROR_ENTITY_TYPE_INVALID = new DynamicCommandExceptionType(type -> {
        return Component.translatableEscape("argument.entity.options.type.invalid", type);
    });

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/selector/options/EntitySelectorOptions$Modifier.class */
    public interface Modifier {
        void handle(EntitySelectorParser parser) throws CommandSyntaxException;
    }

    private static void register(final String name, final Modifier modifier, final Predicate<EntitySelectorParser> predicate, final Component description) {
        OPTIONS.put(name, new Option(modifier, predicate, description));
    }

    public static void bootStrap() {
        if (!OPTIONS.isEmpty()) {
            return;
        }
        register(JigsawBlockEntity.NAME, parser -> {
            int start = parser.getReader().getCursor();
            boolean inverted = parser.shouldInvertValue();
            String name = parser.getReader().readString();
            InvertableSetOptionState state = parser.nameOption();
            if (!state.canParseElement(inverted)) {
                throw rollbackAndThrow(parser, start, ERROR_INAPPLICABLE_OPTION, JigsawBlockEntity.NAME);
            }
            state.markParsedElement(inverted);
            parser.addPredicate(e -> {
                return e.getPlainTextName().equals(name) != inverted;
            });
        }, s -> {
            return s.nameOption().canParseAny();
        }, Component.translatable("argument.entity.options.name.description"));
        register("distance", parser2 -> {
            int start = parser2.getReader().getCursor();
            MinMaxBounds.Doubles value = MinMaxBounds.Doubles.fromReader(parser2.getReader());
            if ((value.min().isPresent() && value.min().get().doubleValue() < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) || (value.max().isPresent() && value.max().get().doubleValue() < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)) {
                throw rollbackAndThrow(parser2, start, ERROR_RANGE_NEGATIVE);
            }
            parser2.setDistance(value);
            parser2.setWorldLimited();
        }, s2 -> {
            return s2.getDistance() == null;
        }, Component.translatable("argument.entity.options.distance.description"));
        register("level", parser3 -> {
            int start = parser3.getReader().getCursor();
            MinMaxBounds.Ints value = MinMaxBounds.Ints.fromReader(parser3.getReader());
            if ((value.min().isPresent() && value.min().get().intValue() < 0) || (value.max().isPresent() && value.max().get().intValue() < 0)) {
                throw rollbackAndThrow(parser3, start, ERROR_LEVEL_NEGATIVE);
            }
            parser3.setLevel(value);
            parser3.setIncludesEntities(false);
        }, s3 -> {
            return s3.getLevel() == null;
        }, Component.translatable("argument.entity.options.level.description"));
        register("x", parser4 -> {
            parser4.setWorldLimited();
            parser4.setX(parser4.getReader().readDouble());
        }, s4 -> {
            return s4.getX() == null;
        }, Component.translatable("argument.entity.options.x.description"));
        register("y", parser5 -> {
            parser5.setWorldLimited();
            parser5.setY(parser5.getReader().readDouble());
        }, s5 -> {
            return s5.getY() == null;
        }, Component.translatable("argument.entity.options.y.description"));
        register("z", parser6 -> {
            parser6.setWorldLimited();
            parser6.setZ(parser6.getReader().readDouble());
        }, s6 -> {
            return s6.getZ() == null;
        }, Component.translatable("argument.entity.options.z.description"));
        register("dx", parser7 -> {
            parser7.setWorldLimited();
            parser7.setDeltaX(parser7.getReader().readDouble());
        }, s7 -> {
            return s7.getDeltaX() == null;
        }, Component.translatable("argument.entity.options.dx.description"));
        register("dy", parser8 -> {
            parser8.setWorldLimited();
            parser8.setDeltaY(parser8.getReader().readDouble());
        }, s8 -> {
            return s8.getDeltaY() == null;
        }, Component.translatable("argument.entity.options.dy.description"));
        register("dz", parser9 -> {
            parser9.setWorldLimited();
            parser9.setDeltaZ(parser9.getReader().readDouble());
        }, s9 -> {
            return s9.getDeltaZ() == null;
        }, Component.translatable("argument.entity.options.dz.description"));
        register("x_rotation", parser10 -> {
            parser10.setRotX(MinMaxBounds.FloatDegrees.fromReader(parser10.getReader()));
        }, s10 -> {
            return s10.getRotX() == null;
        }, Component.translatable("argument.entity.options.x_rotation.description"));
        register("y_rotation", parser11 -> {
            parser11.setRotY(MinMaxBounds.FloatDegrees.fromReader(parser11.getReader()));
        }, s11 -> {
            return s11.getRotY() == null;
        }, Component.translatable("argument.entity.options.y_rotation.description"));
        register("limit", parser12 -> {
            int start = parser12.getReader().getCursor();
            int count = parser12.getReader().readInt();
            if (count < 1) {
                throw rollbackAndThrow(parser12, start, ERROR_LIMIT_TOO_SMALL);
            }
            parser12.setMaxResults(count);
            parser12.limitedOption().markParsed();
        }, s12 -> {
            return !s12.isCurrentEntity() && s12.limitedOption().canParse();
        }, Component.translatable("argument.entity.options.limit.description"));
        register("sort", parser13 -> {
            BiConsumer<Vec3, List<? extends Entity>> biConsumer;
            int start = parser13.getReader().getCursor();
            String name = parser13.getReader().readUnquotedString();
            parser13.setSuggestions(b, n -> {
                return SuggestionContext.suggest(List.of("nearest", "furthest", "random", "arbitrary"), b);
            });
            int tmp1$ = -1;
            switch (name.hashCode()) {
                case -938285885:
                    if (name.equals("random")) {
                        tmp1$ = 2;
                        break;
                    }
                    break;
                case 1510793967:
                    if (name.equals("furthest")) {
                        tmp1$ = 1;
                        break;
                    }
                    break;
                case 1780188658:
                    if (name.equals("arbitrary")) {
                        tmp1$ = 3;
                        break;
                    }
                    break;
                case 1825779806:
                    if (name.equals("nearest")) {
                        tmp1$ = 0;
                        break;
                    }
                    break;
            }
            switch (tmp1$) {
                case 0:
                    biConsumer = EntitySelectorParser.ORDER_NEAREST;
                    break;
                case 1:
                    biConsumer = EntitySelectorParser.ORDER_FURTHEST;
                    break;
                case 2:
                    biConsumer = EntitySelectorParser.ORDER_RANDOM;
                    break;
                case 3:
                    biConsumer = EntitySelector.ORDER_ARBITRARY;
                    break;
                default:
                    throw rollbackAndThrow(parser13, start, ERROR_SORT_UNKNOWN, name);
            }
            parser13.setOrder(biConsumer);
            parser13.sortedOption().markParsed();
        }, s13 -> {
            return !s13.isCurrentEntity() && s13.sortedOption().canParse();
        }, Component.translatable("argument.entity.options.sort.description"));
        register("gamemode", parser14 -> {
            InvertableSetOptionState state = parser14.gamemodeOption();
            parser14.setSuggestions(b, m -> {
                String prefix = b.getRemaining().toLowerCase(Locale.ROOT);
                boolean addNormal = state.canParsePositiveElement();
                boolean addInverted = state.canParseNegativeElement();
                if (!prefix.isEmpty()) {
                    if (prefix.charAt(0) == '!') {
                        addNormal = false;
                        prefix = prefix.substring(1);
                    } else {
                        addInverted = false;
                    }
                }
                GameType[] arr$ = GameType.values();
                for (GameType type : arr$) {
                    if (type.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                        if (addInverted) {
                            b.suggest("!" + type.getName());
                        }
                        if (addNormal) {
                            b.suggest(type.getName());
                        }
                    }
                }
                return b.buildFuture();
            });
            int start = parser14.getReader().getCursor();
            boolean inverted = parser14.shouldInvertValue();
            if (!state.canParseElement(inverted)) {
                throw rollbackAndThrow(parser14, start, ERROR_INAPPLICABLE_OPTION, "gamemode");
            }
            String name = parser14.getReader().readUnquotedString();
            GameType expected = GameType.byName(name, null);
            if (expected == null) {
                throw rollbackAndThrow(parser14, start, ERROR_GAME_MODE_INVALID, name);
            }
            parser14.setIncludesEntities(false);
            parser14.addPredicate(e -> {
                if (e instanceof ServerPlayer) {
                    ServerPlayer player = (ServerPlayer) e;
                    GameType current = player.gameMode();
                    return (current == expected) ^ inverted;
                }
                return false;
            });
            state.markParsedElement(inverted);
        }, s14 -> {
            return s14.gamemodeOption().canParseAny();
        }, Component.translatable("argument.entity.options.gamemode.description"));
        register("team", parser15 -> {
            InvertableSetOptionState state = parser15.teamOption();
            int start = parser15.getReader().getCursor();
            boolean inverted = parser15.shouldInvertValue();
            String expected = parser15.getReader().readUnquotedString();
            if (!state.canParseElement(inverted)) {
                throw rollbackAndThrow(parser15, start, ERROR_INAPPLICABLE_OPTION, "team");
            }
            parser15.addPredicate(e -> {
                Team current = e.getTeam();
                String currentName = current == null ? LocalTime.ROOT_LOCALE : current.getName();
                return currentName.equals(expected) != inverted;
            });
            state.markParsedElement(inverted);
        }, s15 -> {
            return s15.teamOption().canParseAny();
        }, Component.translatable("argument.entity.options.team.description"));
        register(ChunkRegionIoEvent.Fields.TYPE, parser16 -> {
            InvertableSetOptionState state = parser16.typeOption();
            parser16.setSuggestions(b, m -> {
                if (state.canParseNegativeElement()) {
                    SuggestionContext.suggestResource(BuiltInRegistries.ENTITY_TYPE.keySet(), b, String.valueOf('!'));
                }
                if (state.canParsePositiveElement()) {
                    SuggestionContext.suggestResource(BuiltInRegistries.ENTITY_TYPE.keySet(), b);
                }
                if (state.canParseAnyTag()) {
                    Stream<R> map = BuiltInRegistries.ENTITY_TYPE.getTags().map(tag -> {
                        return tag.key().location();
                    });
                    Objects.requireNonNull(state);
                    List<Identifier> allowedTags = map.filter(this::canParseTag).toList();
                    if (!allowedTags.isEmpty()) {
                        SuggestionContext.suggestResource(allowedTags, b, String.valueOf('#'));
                        SuggestionContext.suggestResource(allowedTags, b, "!#");
                    }
                }
                return b.buildFuture();
            });
            int start = parser16.getReader().getCursor();
            boolean inverted = parser16.shouldInvertValue();
            if (parser16.isTag()) {
                if (!state.canParseAnyTag()) {
                    throw rollbackAndThrow(parser16, start, ERROR_INAPPLICABLE_OPTION, ChunkRegionIoEvent.Fields.TYPE);
                }
                Identifier id = Identifier.read(parser16.getReader());
                if (!state.canParseTag(id)) {
                    throw rollbackAndThrow(parser16, start, ERROR_INAPPLICABLE_OPTION, ChunkRegionIoEvent.Fields.TYPE);
                }
                TagKey<EntityType<?>> key = TagKey.create(Registries.ENTITY_TYPE, id);
                parser16.addPredicate(e -> {
                    return e.is(key) != inverted;
                });
                state.markParsedTag(id);
            } else if (!state.canParseElement(inverted)) {
                throw rollbackAndThrow(parser16, start, ERROR_INAPPLICABLE_OPTION, ChunkRegionIoEvent.Fields.TYPE);
            } else {
                Identifier id2 = Identifier.read(parser16.getReader());
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id2).orElseThrow(() -> {
                    return rollbackAndThrow(parser16, start, ERROR_ENTITY_TYPE_INVALID, id2.toString());
                });
                if (Objects.equals(EntityTypes.PLAYER, type) && !inverted) {
                    parser16.setIncludesEntities(false);
                }
                parser16.addPredicate(e2 -> {
                    return Objects.equals(type, e2.getType()) != inverted;
                });
                if (!inverted) {
                    parser16.limitToType(type);
                }
                state.markParsedElement(inverted);
            }
        }, s16 -> {
            return s16.typeOption().canParseAny();
        }, Component.translatable("argument.entity.options.type.description"));
        register("tag", parser17 -> {
            boolean inverted = parser17.shouldInvertValue();
            String tag = parser17.getReader().readUnquotedString();
            parser17.addPredicate(e -> {
                return LocalTime.ROOT_LOCALE.equals(tag) ? e.entityTags().isEmpty() != inverted : e.entityTags().contains(tag) != inverted;
            });
        }, ALWAYS_AVAILABLE, Component.translatable("argument.entity.options.tag.description"));
        register("nbt", parser18 -> {
            boolean inverted = parser18.shouldInvertValue();
            CompoundTag tag = TagParser.parseCompoundAsArgument(parser18.getReader());
            parser18.addPredicate(e -> {
                ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(e.problemPath(), LOGGER);
                try {
                    TagValueOutput output = TagValueOutput.createWithContext(reporter, e.registryAccess());
                    e.saveWithoutId(output);
                    if (e instanceof ServerPlayer) {
                        ServerPlayer player = (ServerPlayer) e;
                        ItemStack selected = player.getInventory().getSelectedItem();
                        if (!selected.isEmpty()) {
                            output.store(NbtPredicate.SELECTED_ITEM_TAG, ItemStack.CODEC, selected);
                        }
                    }
                    boolean z = NbtUtils.compareNbt(tag, output.buildResult(), true) != inverted;
                    reporter.close();
                    return z;
                } catch (Throwable t$) {
                    try {
                        reporter.close();
                    } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                    }
                    throw t$;
                }
            });
        }, ALWAYS_AVAILABLE, Component.translatable("argument.entity.options.nbt.description"));
        register("scores", parser19 -> {
            StringReader reader = parser19.getReader();
            Map<String, MinMaxBounds.Ints> expected = new HashMap<>();
            reader.expect('{');
            reader.skipWhitespace();
            while (reader.canRead() && reader.peek() != '}') {
                reader.skipWhitespace();
                String name = reader.readUnquotedString();
                reader.skipWhitespace();
                reader.expect('=');
                reader.skipWhitespace();
                MinMaxBounds.Ints value = MinMaxBounds.Ints.fromReader(reader);
                expected.put(name, value);
                reader.skipWhitespace();
                if (reader.canRead() && reader.peek() == ',') {
                    reader.skip();
                }
            }
            reader.expect('}');
            if (!expected.isEmpty()) {
                parser19.addPredicate(entity -> {
                    ReadOnlyScoreInfo scoreInfo;
                    Scoreboard scoreboard = entity.level().getServer().getScoreboard();
                    for (Map.Entry<String, MinMaxBounds.Ints> entry : expected.entrySet()) {
                        Objective objective = scoreboard.getObjective(entry.getKey());
                        if (objective == null || (scoreInfo = scoreboard.getPlayerScoreInfo(entity, objective)) == null || !entry.getValue().matches(scoreInfo.value())) {
                            return false;
                        }
                        while (i$.hasNext()) {
                        }
                    }
                    return true;
                });
            }
            parser19.scoresOption().markParsed();
        }, s17 -> {
            return s17.scoresOption().canParse();
        }, Component.translatable("argument.entity.options.scores.description"));
        register("advancements", parser20 -> {
            StringReader reader = parser20.getReader();
            Map<Identifier, Predicate<AdvancementProgress>> expected = new HashMap<>();
            reader.expect('{');
            reader.skipWhitespace();
            while (reader.canRead() && reader.peek() != '}') {
                reader.skipWhitespace();
                Identifier name = Identifier.read(reader);
                reader.skipWhitespace();
                reader.expect('=');
                reader.skipWhitespace();
                if (reader.canRead() && reader.peek() == '{') {
                    Map<String, Predicate<CriterionProgress>> progress = new HashMap<>();
                    reader.skipWhitespace();
                    reader.expect('{');
                    reader.skipWhitespace();
                    while (reader.canRead() && reader.peek() != '}') {
                        reader.skipWhitespace();
                        String criterion = reader.readUnquotedString();
                        reader.skipWhitespace();
                        reader.expect('=');
                        reader.skipWhitespace();
                        boolean value = reader.readBoolean();
                        progress.put(criterion, p -> {
                            return p.isDone() == value;
                        });
                        reader.skipWhitespace();
                        if (reader.canRead() && reader.peek() == ',') {
                            reader.skip();
                        }
                    }
                    reader.skipWhitespace();
                    reader.expect('}');
                    reader.skipWhitespace();
                    expected.put(name, p2 -> {
                        for (Map.Entry<String, Predicate<CriterionProgress>> entry : progress.entrySet()) {
                            CriterionProgress criterion2 = p2.getCriterion(entry.getKey());
                            if (criterion2 == null || !entry.getValue().test(criterion2)) {
                                return false;
                            }
                            while (i$.hasNext()) {
                            }
                        }
                        return true;
                    });
                } else {
                    boolean value2 = reader.readBoolean();
                    expected.put(name, p3 -> {
                        return p3.isDone() == value2;
                    });
                }
                reader.skipWhitespace();
                if (reader.canRead() && reader.peek() == ',') {
                    reader.skip();
                }
            }
            reader.expect('}');
            if (!expected.isEmpty()) {
                parser20.addPredicate(e -> {
                    if (!(e instanceof ServerPlayer)) {
                        return false;
                    }
                    ServerPlayer player = (ServerPlayer) e;
                    PlayerAdvancements advancements = player.getAdvancements();
                    ServerAdvancementManager serverAdvancements = player.level().getServer().getAdvancements();
                    for (Map.Entry<Identifier, Predicate<AdvancementProgress>> entry : expected.entrySet()) {
                        AdvancementHolder advancement = serverAdvancements.get(entry.getKey());
                        if (advancement == null || !entry.getValue().test(advancements.getOrStartProgress(advancement))) {
                            return false;
                        }
                        while (i$.hasNext()) {
                        }
                    }
                    return true;
                });
                parser20.setIncludesEntities(false);
            }
            parser20.advancementsOption().markParsed();
        }, s18 -> {
            return s18.advancementsOption().canParse();
        }, Component.translatable("argument.entity.options.advancements.description"));
        register("predicate", parser21 -> {
            boolean inverted = parser21.shouldInvertValue();
            ResourceKey<LootItemCondition> id = ResourceKey.create(Registries.PREDICATE, Identifier.read(parser21.getReader()));
            parser21.addPredicate(entity -> {
                Level patt0$temp = entity.level();
                if (!(patt0$temp instanceof ServerLevel)) {
                    return false;
                }
                ServerLevel level = (ServerLevel) patt0$temp;
                Optional<LootItemCondition> condition = level.getServer().reloadableRegistries().lookup().get(id).map((v0) -> {
                    return v0.value();
                });
                if (condition.isEmpty()) {
                    return false;
                }
                LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ORIGIN, entity.position()).create(LootContextParamSets.SELECTOR);
                LootContext context = new LootContext.Builder(lootParams).create(Optional.empty());
                context.pushVisitedElement(LootContext.createVisitedEntry(condition.get()));
                return inverted ^ condition.get().test(context);
            });
        }, ALWAYS_AVAILABLE, Component.translatable("argument.entity.options.predicate.description"));
    }

    private static CommandSyntaxException rollbackAndThrow(final EntitySelectorParser parser, final int start, final SimpleCommandExceptionType type) {
        parser.getReader().setCursor(start);
        return type.createWithContext(parser.getReader());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static CommandSyntaxException rollbackAndThrow(final EntitySelectorParser parser, final int start, final DynamicCommandExceptionType type, final String argument) {
        parser.getReader().setCursor(start);
        return type.createWithContext(parser.getReader(), argument);
    }

    public static Modifier get(final EntitySelectorParser parser, final String key, final int start) throws CommandSyntaxException {
        Option option = OPTIONS.get(key);
        if (option != null) {
            if (option.canUse.test(parser)) {
                return option.modifier;
            }
            throw rollbackAndThrow(parser, start, ERROR_INAPPLICABLE_OPTION, key);
        }
        throw rollbackAndThrow(parser, start, ERROR_UNKNOWN_OPTION, key);
    }

    public static void suggestNames(final EntitySelectorParser parser, final SuggestionsBuilder builder) {
        String lowerPrefix = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (Map.Entry<String, Option> entry : OPTIONS.entrySet()) {
            if (entry.getValue().canUse.test(parser) && entry.getKey().toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) {
                builder.suggest(entry.getKey() + "=", entry.getValue().description);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/selector/options/EntitySelectorOptions$Option.class */
    public static final class Option extends Record {
        private final Modifier modifier;
        private final Predicate<EntitySelectorParser> canUse;
        private final Component description;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.commands.arguments.selector.options.EntitySelectorOptions.Option.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.arguments.selector.options.EntitySelectorOptions.Option.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.commands.arguments.selector.options.EntitySelectorOptions.Option.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.arguments.selector.options.EntitySelectorOptions.Option.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.commands.arguments.selector.options.EntitySelectorOptions.Option.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.commands.arguments.selector.options.EntitySelectorOptions.Option.equals(java.lang.Object):boolean");
        }

        private Option(Modifier modifier, Predicate<EntitySelectorParser> canUse, Component description) {
            this.modifier = modifier;
            this.canUse = canUse;
            this.description = description;
        }

        public Modifier modifier() {
            return this.modifier;
        }

        public Predicate<EntitySelectorParser> canUse() {
            return this.canUse;
        }

        public Component description() {
            return this.description;
        }
    }
}
