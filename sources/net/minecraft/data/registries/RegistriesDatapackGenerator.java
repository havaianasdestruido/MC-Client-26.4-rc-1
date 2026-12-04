package net.minecraft.data.registries;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/data/registries/RegistriesDatapackGenerator.class */
public class RegistriesDatapackGenerator implements DataProvider {
    private final PackOutput output;
    private final String name;
    private final Collection<RegistryDataLoader.RegistryData<?>> registryData;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public RegistriesDatapackGenerator(final PackOutput output, final String name, final Collection<RegistryDataLoader.RegistryData<?>> registryData, final CompletableFuture<HolderLookup.Provider> registryContents) {
        this.name = name;
        this.registryData = registryData;
        this.registries = registryContents;
        this.output = output;
    }

    public static RegistriesDatapackGenerator forWorldLayer(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registryContents) {
        return new RegistriesDatapackGenerator(output, "world", RegistryDataLoader.WORLD_REGISTRIES, registryContents);
    }

    public static DataProvider forReloadableLayer(final PackOutput output, final CompletableFuture<HolderLookup.Provider> registryContents) {
        return new RegistriesDatapackGenerator(output, "reloadable", RegistryDataLoader.RELOADABLE_REGISTRIES, registryContents);
    }

    @Override // net.minecraft.data.DataProvider
    public CompletableFuture<?> run(final CachedOutput cache) {
        return this.registries.thenCompose(access -> {
            DynamicOps<JsonElement> registryOps = access.createSerializationContext(JsonOps.INSTANCE);
            return CompletableFuture.allOf((CompletableFuture[]) this.registryData.stream().flatMap(v -> {
                return dumpRegistryCap(cache, access, registryOps, v).stream();
            }).toArray(x$0 -> {
                return new CompletableFuture[x$0];
            }));
        });
    }

    private <T> Optional<CompletableFuture<?>> dumpRegistryCap(final CachedOutput cache, final HolderLookup.Provider registries, final DynamicOps<JsonElement> writeOps, final RegistryDataLoader.RegistryData<T> v) {
        ResourceKey<? extends Registry<? extends T>> key = v.key();
        return registries.lookup(key).map(registry -> {
            PackOutput.PathProvider pathProvider = this.output.createRegistryElementsPathProvider(key);
            return CompletableFuture.allOf((CompletableFuture[]) registry.listElements().map(e -> {
                return dumpValue(pathProvider.json(e.key().identifier()), cache, writeOps, v.elementCodec(), e.value());
            }).toArray(x$0 -> {
                return new CompletableFuture[x$0];
            }));
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <E> CompletableFuture<?> dumpValue(final Path path, final CachedOutput cache, final DynamicOps<JsonElement> ops, final Encoder<E> codec, final E value) {
        return (CompletableFuture) codec.encodeStart(ops, value).mapOrElse(result -> {
            return DataProvider.saveStable(cache, result, path);
        }, error -> {
            return CompletableFuture.failedFuture(new IllegalStateException("Couldn't generate file '" + String.valueOf(path) + "': " + error.message()));
        });
    }

    @Override // net.minecraft.data.DataProvider
    public final String getName() {
        return "Registries for " + this.name;
    }
}
