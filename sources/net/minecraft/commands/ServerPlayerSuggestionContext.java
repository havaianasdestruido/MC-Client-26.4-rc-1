package net.minecraft.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/commands/ServerPlayerSuggestionContext.class */
public class ServerPlayerSuggestionContext implements SuggestionContext {
    private final MinecraftServer server;
    private final ServerPlayer serverPlayer;
    private final HolderLookup.Provider filteredProvider;

    public ServerPlayerSuggestionContext(final ServerPlayer serverPlayer) {
        this.serverPlayer = serverPlayer;
        ServerLevel level = serverPlayer.level();
        this.server = level.getServer();
        this.filteredProvider = this.server.reloadableRegistries().lookup().filterFeatures(level.enabledFeatures());
    }

    @Override // net.minecraft.server.permissions.PermissionSetSupplier
    public PermissionSet permissions() {
        return this.serverPlayer.permissions();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Vec3 position() {
        return this.serverPlayer.position();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public ServerLevel level() {
        return this.serverPlayer.level();
    }

    @Override // net.minecraft.commands.ParseContext
    public FeatureFlagSet enabledFeatures() {
        return level().enabledFeatures();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Entity entity() {
        return this.serverPlayer;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public MinecraftServer server() {
        return this.server;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Collection<String> onlinePlayerNames() {
        return List.of((Object[]) this.server.getPlayerNames());
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Collection<String> allTeams() {
        return this.server.getScoreboard().getTeamNames();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Stream<Identifier> availableSounds() {
        return BuiltInRegistries.SOUND_EVENT.stream().map((v0) -> {
            return v0.location();
        });
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Stream<Identifier> availablePostEffects() {
        return Stream.empty();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public CompletableFuture<Suggestions> suggestObjectiveNames(final CommandContext<?> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(this.server.getScoreboard().getObjectiveNames(), builder);
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public CompletableFuture<Suggestions> customSuggestion(final CommandContext<?> context) {
        return Suggestions.empty();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public <E> CompletableFuture<Suggestions> suggestRegistryElements(final CommandContext<?> context, final ResourceKey<? extends Registry<? extends E>> key, final SuggestionContext.ElementSuggestionType elements, final SuggestionsBuilder builder, final Predicate<E> filter) {
        return (CompletableFuture) holderLookups().lookup(key).map(registry -> {
            suggestRegistryElements(registry, elements, builder, filter);
            return builder.buildFuture();
        }).orElseGet(Suggestions::empty);
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Set<ResourceKey<Level>> levels() {
        return this.server.levelKeys();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public HolderLookup.Provider holderLookups() {
        return this.filteredProvider;
    }
}
