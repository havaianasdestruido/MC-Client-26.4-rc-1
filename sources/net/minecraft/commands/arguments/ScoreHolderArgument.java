package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/ScoreHolderArgument.class */
public class ScoreHolderArgument implements SerializableArgument<Result> {
    public static final WildcardSupplier EMPTY_WILDCARD = minecraftServer -> {
        return List.of();
    };
    public static final WildcardSupplier TRACKED_PLAYERS_WILDCARD = server -> {
        return server.getScoreboard().getTrackedPlayers();
    };
    private static final MapCodec<ScoreHolderArgument> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.BOOL.fieldOf("multiple").forGetter(o -> {
            return Boolean.valueOf(o.multiple);
        })).apply(i, (v1) -> {
            return new ScoreHolderArgument(v1);
        });
    });
    private static final StreamCodec<ByteBuf, ScoreHolderArgument> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, o -> {
        return Boolean.valueOf(o.multiple);
    }, (v1) -> {
        return new ScoreHolderArgument(v1);
    });
    public static final SerializableArgument.Type<ScoreHolderArgument> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_SCORE_HOLDERS = SuggestionProviders.serverOnly(minecraftServer, context, builder -> {
        StringReader reader = new StringReader(builder.getInput());
        reader.setCursor(builder.getStart());
        EntitySelectorParser parser = new EntitySelectorParser(reader, ((SuggestionContext) context.getSource()).permissions().hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS));
        try {
            parser.parse();
        } catch (CommandSyntaxException e) {
        }
        return parser.fillSuggestions(builder, suggestions -> {
            SuggestionContext.suggest(((SuggestionContext) context.getSource()).onlinePlayerNames(), suggestions);
        });
    });
    private static final Collection<String> EXAMPLES = List.of("Player", "0123", ScoreHolder.WILDCARD_NAME, "@e");
    private static final SimpleCommandExceptionType ERROR_NO_RESULTS = new SimpleCommandExceptionType(Component.translatable("argument.scoreHolder.empty"));
    private final boolean multiple;

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/ScoreHolderArgument$Result.class */
    public interface Result {
        Collection<? extends ScoreHolder> getNames(MinecraftServer server, CommandSourceStack sender, WildcardSupplier wildcard) throws CommandSyntaxException;

        Stream<? extends ScoreHolder> getSuggestedNames(MinecraftServer server, SuggestionContext sender, WildcardSupplier wildcard) throws CommandSyntaxException;
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/ScoreHolderArgument$WildcardSupplier.class */
    public interface WildcardSupplier {
        Collection<ScoreHolder> get(MinecraftServer server);
    }

    public ScoreHolderArgument(final boolean multiple) {
        this.multiple = multiple;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<? extends SerializableArgument<Result>> type() {
        return TYPE;
    }

    public static ScoreHolder getName(final CommandContext<CommandSourceStack> context, final String name, final WildcardSupplier wildcard) throws CommandSyntaxException {
        return getName(((CommandSourceStack) context.getSource()).getServer(), context, name, wildcard);
    }

    public static ScoreHolder getName(final MinecraftServer server, final CommandContext<CommandSourceStack> context, final String name, final WildcardSupplier wildcard) throws CommandSyntaxException {
        return getNames(server, context, name, wildcard).iterator().next();
    }

    public static Collection<? extends ScoreHolder> getNames(final CommandContext<CommandSourceStack> context, final String name, final WildcardSupplier wildcard) throws CommandSyntaxException {
        return getNames(((CommandSourceStack) context.getSource()).getServer(), context, name, wildcard);
    }

    public static Collection<? extends ScoreHolder> getNames(final MinecraftServer server, final CommandContext<CommandSourceStack> context, final String name, final WildcardSupplier wildcard) throws CommandSyntaxException {
        Collection<? extends ScoreHolder> result = ((Result) context.getArgument(name, Result.class)).getNames(server, (CommandSourceStack) context.getSource(), wildcard);
        if (result.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
        }
        return result;
    }

    public static Stream<? extends ScoreHolder> getSuggestedNames(final MinecraftServer server, final CommandContext<? extends SuggestionContext> context, final String name, final WildcardSupplier wildcard) throws CommandSyntaxException {
        return ((Result) context.getArgument(name, Result.class)).getSuggestedNames(server, (SuggestionContext) context.getSource(), wildcard);
    }

    public static ArgumentType<Result> scoreHolder() {
        return new ScoreHolderArgument(false).toBrigadier();
    }

    public static ArgumentType<Result> scoreHolders() {
        return new ScoreHolderArgument(true).toBrigadier();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Result parse(final StringReader reader, final ParseContext context) throws CommandSyntaxException {
        return parse(reader, context.allowsSelectors());
    }

    private Result parse(final StringReader reader, final boolean allowSelectors) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '@') {
            EntitySelectorParser parser = new EntitySelectorParser(reader, allowSelectors);
            EntitySelector selector = parser.parse();
            if (!this.multiple && selector.getMaxResults() > 1) {
                throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.createWithContext(reader);
            }
            return new SelectorResult(selector);
        }
        int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }
        String text = reader.getString().substring(start, reader.getCursor());
        if (text.equals(ScoreHolder.WILDCARD_NAME)) {
            return server, wildcard -> {
                Collection<ScoreHolder> results = wildcard.get(server);
                if (results.isEmpty()) {
                    throw ERROR_NO_RESULTS.create();
                }
                return results;
            };
        }
        List<ScoreHolder> nameOnlyHolder = List.of(ScoreHolder.forNameOnly(text));
        if (text.startsWith(Scoreboard.HIDDEN_SCORE_PREFIX)) {
            return minecraftServer, wildcardSupplier -> {
                return nameOnlyHolder;
            };
        }
        try {
            UUID uuid = UUID.fromString(text);
            return server2, wildcardSupplier2 -> {
                ScoreHolder firstResult = null;
                List<ScoreHolder> moreResults = null;
                for (ServerLevel level : server2.getAllLevels()) {
                    ScoreHolder entity = level.getEntity(uuid);
                    if (entity != null) {
                        if (firstResult == null) {
                            firstResult = entity;
                        } else {
                            if (moreResults == null) {
                                moreResults = new ArrayList<>();
                                moreResults.add(firstResult);
                            }
                            moreResults.add(entity);
                        }
                    }
                }
                if (moreResults != null) {
                    return moreResults;
                }
                if (firstResult != null) {
                    return List.of(firstResult);
                }
                return nameOnlyHolder;
            };
        } catch (IllegalArgumentException e) {
            return server3, wildcardSupplier3 -> {
                ServerPlayer player = server3.getPlayerList().getPlayerByName(text);
                if (player != null) {
                    return List.of(player);
                }
                return nameOnlyHolder;
            };
        }
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/ScoreHolderArgument$ContextFreeResult.class */
    public interface ContextFreeResult extends Result {
        Collection<? extends ScoreHolder> getNames(MinecraftServer server, WildcardSupplier wildcard) throws CommandSyntaxException;

        @Override // net.minecraft.commands.arguments.ScoreHolderArgument.Result
        default Collection<? extends ScoreHolder> getNames(final MinecraftServer server, final CommandSourceStack sender, final WildcardSupplier wildcard) throws CommandSyntaxException {
            return getNames(server, wildcard);
        }

        @Override // net.minecraft.commands.arguments.ScoreHolderArgument.Result
        default Stream<? extends ScoreHolder> getSuggestedNames(final MinecraftServer server, final SuggestionContext sender, final WildcardSupplier wildcard) throws CommandSyntaxException {
            return getNames(server, wildcard).stream();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/ScoreHolderArgument$SelectorResult.class */
    public static class SelectorResult implements Result {
        private final EntitySelector selector;

        public SelectorResult(final EntitySelector selector) {
            this.selector = selector;
        }

        @Override // net.minecraft.commands.arguments.ScoreHolderArgument.Result
        public Collection<? extends ScoreHolder> getNames(final MinecraftServer server, final CommandSourceStack sender, final WildcardSupplier wildcard) throws CommandSyntaxException {
            List<? extends Entity> entities = this.selector.findEntities(sender);
            if (entities.isEmpty()) {
                throw EntityArgument.NO_ENTITIES_FOUND.create();
            }
            return entities;
        }

        @Override // net.minecraft.commands.arguments.ScoreHolderArgument.Result
        public Stream<? extends ScoreHolder> getSuggestedNames(final MinecraftServer server, final SuggestionContext sender, final WildcardSupplier wildcard) throws CommandSyntaxException {
            return this.selector.findSuggestions(server, sender);
        }
    }
}
