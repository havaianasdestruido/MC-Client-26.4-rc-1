package net.minecraft.data.info;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextKeySet;

/* loaded from: client (1).jar:net/minecraft/data/info/LootContextReport.class */
public class LootContextReport implements DataProvider {
    private static final Comparator<ContextKey<?>> SORT_BY_ID = Comparator.comparing((v0) -> {
        return v0.name();
    });
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public LootContextReport(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registries) {
        this.output = output;
        this.registries = registries;
    }

    @Override // net.minecraft.data.DataProvider
    public CompletableFuture<?> run(final CachedOutput cache) {
        return this.registries.thenCompose(registries -> {
            Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("loot_context_requirements.json");
            return DataProvider.saveStable(cache, dumpLootContexts(registries.lookupOrThrow((ResourceKey) Registries.CONTEXT_KEY_SET)), path);
        });
    }

    private static JsonElement dumpLootContexts(final HolderLookup.RegistryLookup<ContextKeySet> sets) {
        JsonObject result = new JsonObject();
        sets.listElements().forEach(set -> {
            JsonObject setDetails = new JsonObject();
            setDetails.add("allowed", serializeList(((ContextKeySet) set.value()).allowed()));
            setDetails.add("required", serializeList(((ContextKeySet) set.value()).required()));
            result.add(set.key().identifier().toString(), setDetails);
        });
        return result;
    }

    private static JsonElement serializeList(final Set<ContextKey<?>> entries) {
        JsonArray result = new JsonArray();
        Stream<R> map = entries.stream().sorted(SORT_BY_ID).map(id -> {
            return id.name().toString();
        });
        Objects.requireNonNull(result);
        map.forEach(this::add);
        return result;
    }

    @Override // net.minecraft.data.DataProvider
    public String getName() {
        return "Loot Context Requirements";
    }
}
