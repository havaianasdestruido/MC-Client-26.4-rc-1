package net.minecraft.client.multiplayer;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.PlaceholderRegistries;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.protocol.game.ClientboundCustomChatCompletionsPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientSuggestionContext.class */
public class ClientSuggestionContext implements SuggestionContext {
    private final ClientPacketListener connection;
    private final Minecraft minecraft;
    private CompletableFuture<Suggestions> pendingSuggestionsFuture;
    private final PermissionSet permissions;
    private final HolderLookup.Provider filteredLookups;
    private final HolderGetter.Provider gettersWithPlaceholders;
    private int pendingSuggestionsId = -1;
    private final Set<String> customCompletionSuggestions = new HashSet();

    public ClientSuggestionContext(final ClientPacketListener connection, final Minecraft minecraft, final PermissionSet permissions) {
        this.connection = connection;
        this.minecraft = minecraft;
        this.permissions = permissions;
        this.filteredLookups = connection.registryAccess().filterFeatures(connection.enabledFeatures());
        this.gettersWithPlaceholders = this.filteredLookups.withFallback(PlaceholderRegistries.create(RegistryDataLoader.allLoadableRegistries(), PlaceholderRegistries.PlaceholderBehavior.ACCEPT_ALL));
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Collection<String> onlinePlayerNames() {
        List<String> result = new ArrayList<>();
        for (PlayerInfo info : this.connection.getOnlinePlayers()) {
            result.add(info.getProfile().name());
        }
        return result;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Collection<String> customTabSuggestions() {
        if (this.customCompletionSuggestions.isEmpty()) {
            return onlinePlayerNames();
        }
        Set<String> result = new HashSet<>(onlinePlayerNames());
        result.addAll(this.customCompletionSuggestions);
        return result;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Collection<String> selectedEntities() {
        if (this.minecraft.hitResult != null && this.minecraft.hitResult.getType() == HitResult.Type.ENTITY) {
            return Collections.singleton(((EntityHitResult) this.minecraft.hitResult).getEntity().getStringUUID());
        }
        return Collections.emptyList();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Collection<String> allTeams() {
        return this.connection.scoreboard().getTeamNames();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Stream<Identifier> availableSounds() {
        return this.minecraft.getSoundManager().getAvailableSounds().stream();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Stream<Identifier> availablePostEffects() {
        return this.minecraft.getShaderManager().getAvailablePostEffects();
    }

    @Override // net.minecraft.server.permissions.PermissionSetSupplier
    public PermissionSet permissions() {
        return this.permissions;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public <E> CompletableFuture<Suggestions> suggestRegistryElements(final CommandContext<?> context, final ResourceKey<? extends Registry<? extends E>> key, final SuggestionContext.ElementSuggestionType elements, final SuggestionsBuilder builder, final Predicate<E> filter) {
        return (CompletableFuture) holderLookups().lookup(key).map(registry -> {
            suggestRegistryElements(registry, elements, builder, filter);
            return builder.buildFuture();
        }).orElseGet(() -> {
            return customSuggestion(context);
        });
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public CompletableFuture<Suggestions> suggestObjectiveNames(final CommandContext<?> context, final SuggestionsBuilder builder) {
        return customSuggestion(context);
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public CompletableFuture<Suggestions> customSuggestion(final CommandContext<?> context) {
        if (this.pendingSuggestionsFuture != null) {
            this.pendingSuggestionsFuture.cancel(false);
        }
        this.pendingSuggestionsFuture = new CompletableFuture<>();
        int id = this.pendingSuggestionsId + 1;
        this.pendingSuggestionsId = id;
        this.connection.send(new ServerboundCommandSuggestionPacket(id, context.getInput()));
        return this.pendingSuggestionsFuture;
    }

    private static String prettyPrint(final double value) {
        return String.format(Locale.ROOT, "%.2f", Double.valueOf(value));
    }

    private static String prettyPrint(final int value) {
        return Integer.toString(value);
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Collection<SuggestionContext.TextCoordinates> relevantCoordinates() {
        HitResult hitResult = this.minecraft.hitResult;
        if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
            return super.relevantCoordinates();
        }
        BlockPos pos = ((BlockHitResult) hitResult).getBlockPos();
        return Collections.singleton(new SuggestionContext.TextCoordinates(prettyPrint(pos.getX()), prettyPrint(pos.getY()), prettyPrint(pos.getZ())));
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Collection<SuggestionContext.TextCoordinates> absoluteCoordinates() {
        HitResult hitResult = this.minecraft.hitResult;
        if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
            return super.absoluteCoordinates();
        }
        Vec3 pos = hitResult.getLocation();
        return Collections.singleton(new SuggestionContext.TextCoordinates(prettyPrint(pos.x), prettyPrint(pos.y), prettyPrint(pos.z)));
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public MinecraftServer server() {
        return null;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Level level() {
        return this.minecraft.level;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Set<ResourceKey<Level>> levels() {
        return this.connection.levels();
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Entity entity() {
        return this.minecraft.player;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public Vec3 position() {
        Entity entity = entity();
        return entity != null ? entity.position() : Vec3.ZERO;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext
    public HolderLookup.Provider holderLookups() {
        return this.filteredLookups;
    }

    @Override // net.minecraft.commands.suggestions.SuggestionContext, net.minecraft.commands.ParseContext
    public HolderGetter.Provider holderGetters() {
        return this.gettersWithPlaceholders;
    }

    @Override // net.minecraft.commands.ParseContext
    public FeatureFlagSet enabledFeatures() {
        return this.connection.enabledFeatures();
    }

    public void completeCustomSuggestions(final int id, final Suggestions result) {
        if (id == this.pendingSuggestionsId) {
            this.pendingSuggestionsFuture.complete(result);
            this.pendingSuggestionsFuture = null;
            this.pendingSuggestionsId = -1;
        }
    }

    public void modifyCustomCompletions(final ClientboundCustomChatCompletionsPacket.Action action, final List<String> entries) {
        switch (action) {
            case ADD:
                this.customCompletionSuggestions.addAll(entries);
                return;
            case REMOVE:
                Set<String> set = this.customCompletionSuggestions;
                Objects.requireNonNull(set);
                entries.forEach((v1) -> {
                    r1.remove(v1);
                });
                return;
            case SET:
                this.customCompletionSuggestions.clear();
                this.customCompletionSuggestions.addAll(entries);
                return;
            default:
                return;
        }
    }
}
