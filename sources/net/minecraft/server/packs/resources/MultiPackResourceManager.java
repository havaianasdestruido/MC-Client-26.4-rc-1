package net.minecraft.server.packs.resources;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/packs/resources/MultiPackResourceManager.class */
public class MultiPackResourceManager implements CloseableResourceManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<String, FallbackResourceManager> namespacedManagers;
    private final List<PackResources> packs;

    public MultiPackResourceManager(final PackType type, final List<PackResources> packs) {
        this.packs = List.copyOf(packs);
        Map<String, FallbackResourceManager> namespacedManagers = new HashMap<>();
        List<String> namespaces = packs.stream().flatMap(p -> {
            return p.getNamespaces(type).stream();
        }).distinct().toList();
        for (PackResources pack : packs) {
            ResourceFilterSection filterSection = getPackFilterSection(pack);
            Set<String> providedNamespaces = pack.getNamespaces(type);
            PackResources.Filter pathFilter = filterSection != null ? location -> {
                return filterSection.isPathFiltered(location.getPath());
            } : null;
            for (String namespace : namespaces) {
                boolean packContainsNamespace = providedNamespaces.contains(namespace);
                boolean filterMatchesNamespace = filterSection != null && filterSection.isNamespaceFiltered(namespace);
                if (packContainsNamespace || filterMatchesNamespace) {
                    FallbackResourceManager fallbackResourceManager = namespacedManagers.get(namespace);
                    if (fallbackResourceManager == null) {
                        fallbackResourceManager = new FallbackResourceManager(type, namespace);
                        namespacedManagers.put(namespace, fallbackResourceManager);
                    }
                    if (packContainsNamespace && filterMatchesNamespace) {
                        fallbackResourceManager.push(pack, pathFilter);
                    } else if (packContainsNamespace) {
                        fallbackResourceManager.push(pack);
                    } else {
                        fallbackResourceManager.pushFilterOnly(pack.packId(), pathFilter);
                    }
                }
            }
        }
        this.namespacedManagers = namespacedManagers;
    }

    private ResourceFilterSection getPackFilterSection(final PackResources pack) {
        try {
            return (ResourceFilterSection) pack.getMetadataSection(ResourceFilterSection.TYPE);
        } catch (Exception e) {
            LOGGER.error("Failed to get filter section from pack {}", pack.packId());
            return null;
        }
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public Set<String> getNamespaces() {
        return this.namespacedManagers.keySet();
    }

    @Override // net.minecraft.server.packs.resources.ResourceProvider
    public Optional<Resource> getResource(final Identifier location) {
        ResourceManager pack = this.namespacedManagers.get(location.getNamespace());
        if (pack != null) {
            return pack.getResource(location);
        }
        return Optional.empty();
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public List<Resource> getResourceStack(final Identifier location) {
        ResourceManager pack = this.namespacedManagers.get(location.getNamespace());
        if (pack != null) {
            return pack.getResourceStack(location);
        }
        return List.of();
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public Map<Identifier, Resource> listResources(final String directory, final ResourceManager.Selector selector) {
        checkTrailingDirectoryPath(directory);
        Map<Identifier, Resource> result = new TreeMap<>();
        for (FallbackResourceManager manager : this.namespacedManagers.values()) {
            result.putAll(manager.listResources(directory, selector));
        }
        return result;
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public Map<Identifier, List<Resource>> listResourceStacks(final String directory, final ResourceManager.Selector selector) {
        checkTrailingDirectoryPath(directory);
        Map<Identifier, List<Resource>> result = new TreeMap<>();
        for (FallbackResourceManager manager : this.namespacedManagers.values()) {
            result.putAll(manager.listResourceStacks(directory, selector));
        }
        return result;
    }

    private static void checkTrailingDirectoryPath(final String directory) {
        if (directory.endsWith("/")) {
            throw new IllegalArgumentException("Trailing slash in path " + directory);
        }
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public Stream<PackResources> listPacks() {
        return this.packs.stream();
    }

    @Override // net.minecraft.server.packs.resources.CloseableResourceManager, java.lang.AutoCloseable
    public void close() {
        this.packs.forEach((v0) -> {
            v0.close();
        });
    }
}
