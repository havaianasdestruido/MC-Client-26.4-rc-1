package net.minecraft.server;

import com.google.common.collect.ImmutableMap;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.CommandParser;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.flag.FeatureFlagSet;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/ServerFunctionLibrary.class */
public class ServerFunctionLibrary implements PreparableReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceKey<Registry<CommandFunction<CommandSourceStack>>> TYPE_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("function"));
    private static final FileToIdConverter LISTER = new FileToIdConverter(Registries.elementsDirPath(TYPE_KEY), ".mcfunction");
    private volatile Map<Identifier, CommandFunction<CommandSourceStack>> functions = ImmutableMap.of();
    private final TagLoader<CommandFunction<CommandSourceStack>> tagsLoader = new TagLoader<>(id, z -> {
        return getFunction(id);
    }, Registries.tagsDirPath(TYPE_KEY));
    private volatile Map<Identifier, List<CommandFunction<CommandSourceStack>>> tags = Map.of();
    private final CommandParser.Provider<CommandSourceStack> parserProvider;

    public Optional<CommandFunction<CommandSourceStack>> getFunction(final Identifier id) {
        return Optional.ofNullable(this.functions.get(id));
    }

    public Map<Identifier, CommandFunction<CommandSourceStack>> getFunctions() {
        return this.functions;
    }

    public Optional<List<CommandFunction<CommandSourceStack>>> getTag(final Identifier tag) {
        return Optional.ofNullable(this.tags.get(tag));
    }

    public Iterable<Identifier> getAvailableTags() {
        return this.tags.keySet();
    }

    public ServerFunctionLibrary(final PermissionSet functionCompilationPermissions, final HolderLookup.Provider registries, final FeatureFlagSet enabledFeatures, final ParseBox commandParseBox) {
        HolderLookup.Provider filteredRegistries = registries.filterFeatures(enabledFeatures);
        this.parserProvider = id -> {
            final ValidationWrapper.Provider.Collecting collectingProvider = new ValidationWrapper.Provider.Collecting();
            final ParseContext compilationContext = new ParseContext.Simple(functionCompilationPermissions, filteredRegistries, enabledFeatures, collectingProvider);
            return new CommandParser<CommandSourceStack>(this) { // from class: net.minecraft.server.ServerFunctionLibrary.1
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.commands.functions.CommandParser
                public ContextChain<CommandSourceStack> parse(final StringReader input) throws CommandSyntaxException {
                    return commandParseBox.parse(input, compilationContext).unpack();
                }

                @Override // net.minecraft.commands.functions.CommandParser, java.lang.AutoCloseable
                public void close() {
                    ProblemReporter.Collector problems = new ProblemReporter.Collector();
                    collectingProvider.validateAll(problems);
                    if (problems.hasAnyProblems()) {
                        ServerFunctionLibrary.LOGGER.warn("Found validation issues in '{}': {}", id, problems.getTreeReport());
                        if (problems.hasErrors()) {
                            throw new IllegalStateException("Failed to validate function '" + String.valueOf(id) + "': " + problems.getReport());
                        }
                    }
                }
            };
        };
    }

    @Override // net.minecraft.server.packs.resources.PreparableReloadListener
    public CompletableFuture<Void> reload(final PreparableReloadListener.SharedState currentReload, final Executor taskExecutor, final PreparableReloadListener.PreparationBarrier preparationBarrier, final Executor reloadExecutor) {
        ResourceManager manager = currentReload.resourceManager();
        CompletableFuture<Map<Identifier, List<TagLoader.EntryWithSource>>> tags = CompletableFuture.supplyAsync(() -> {
            return this.tagsLoader.load(manager);
        }, taskExecutor);
        CompletableFuture<Map<Identifier, CompletableFuture<CommandFunction<CommandSourceStack>>>> functions = CompletableFuture.supplyAsync(() -> {
            return LISTER.listMatchingResources(manager);
        }, taskExecutor).thenCompose(functionsToLoad -> {
            Map<Identifier, CompletableFuture<CommandFunction<CommandSourceStack>>> result = new HashMap<>(functionsToLoad.size());
            for (Map.Entry<Identifier, Resource> entry : functionsToLoad.entrySet()) {
                Identifier resourceId = entry.getKey();
                Identifier id = LISTER.fileToId(resourceId);
                result.put(id, CompletableFuture.supplyAsync(() -> {
                    List<String> lines = readLines((Resource) entry.getValue());
                    return CommandFunction.fromLines(id, this.parserProvider, lines);
                }, taskExecutor));
            }
            CompletableFuture<?>[] futuresToCollect = (CompletableFuture[]) result.values().toArray(new CompletableFuture[0]);
            return CompletableFuture.allOf(futuresToCollect).handle(ignore, th -> {
                return result;
            });
        });
        CompletableFuture thenCombine = tags.thenCombine((CompletionStage) functions, (BiFunction<? super Map<Identifier, List<TagLoader.EntryWithSource>>, ? super U, ? extends V>) (v0, v1) -> {
            return Pair.of(v0, v1);
        });
        Objects.requireNonNull(preparationBarrier);
        return thenCombine.thenCompose((v1) -> {
            return r1.wait(v1);
        }).thenAcceptAsync(data -> {
            Map<Identifier, CompletableFuture<CommandFunction<CommandSourceStack>>> functionFutures = (Map) data.getSecond();
            ImmutableMap.Builder<Identifier, CommandFunction<CommandSourceStack>> newFunctions = ImmutableMap.builder();
            functionFutures.forEach(id, functionFuture -> {
                functionFuture.handle(function, throwable -> {
                    if (throwable != null) {
                        LOGGER.error("Failed to load function {}", id, throwable);
                        return null;
                    }
                    newFunctions.put(id, function);
                    return null;
                }).join();
            });
            this.functions = newFunctions.build();
            this.tags = this.tagsLoader.build((Map) data.getFirst());
        }, reloadExecutor);
    }

    private static List<String> readLines(final Resource resource) {
        try {
            BufferedReader reader = resource.openAsReader();
            List<String> list = reader.lines().toList();
            if (reader != null) {
                reader.close();
            }
            return list;
        } catch (IOException ex) {
            throw new CompletionException(ex);
        }
    }
}
