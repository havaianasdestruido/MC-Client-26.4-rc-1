package net.minecraft.server.packs.resources;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Unit;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/packs/resources/ReloadableResourceManager.class */
public class ReloadableResourceManager implements AutoCloseable, ResourceManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private CloseableResourceManager resources;
    private final List<PreparableReloadListener> listeners = new ArrayList();
    private final PackType type;

    public ReloadableResourceManager(final PackType type) {
        this.type = type;
        this.resources = new MultiPackResourceManager(type, List.of());
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.resources.close();
    }

    public void registerReloadListener(final PreparableReloadListener listener) {
        this.listeners.add(listener);
    }

    public ReloadInstance createReload(final Executor backgroundExecutor, final Executor mainThreadExecutor, final CompletableFuture<Unit> initialTask, final List<PackResources> resourcePacks) {
        LOGGER.info("Reloading ResourceManager: {}", LogUtils.defer(() -> {
            return resourcePacks.stream().map((v0) -> {
                return v0.packId();
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
        }));
        this.resources.close();
        this.resources = new MultiPackResourceManager(this.type, resourcePacks);
        return SimpleReloadInstance.create(this.resources, this.listeners, backgroundExecutor, mainThreadExecutor, initialTask, LOGGER.isDebugEnabled());
    }

    @Override // net.minecraft.server.packs.resources.ResourceProvider
    public Optional<Resource> getResource(final Identifier location) {
        return this.resources.getResource(location);
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public Set<String> getNamespaces() {
        return this.resources.getNamespaces();
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public List<Resource> getResourceStack(final Identifier location) {
        return this.resources.getResourceStack(location);
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public Map<Identifier, Resource> listResources(final String directory, final ResourceManager.Selector selector) {
        return this.resources.listResources(directory, selector);
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public Map<Identifier, List<Resource>> listResourceStacks(final String directory, final ResourceManager.Selector selector) {
        return this.resources.listResourceStacks(directory, selector);
    }

    @Override // net.minecraft.server.packs.resources.ResourceManager
    public Stream<PackResources> listPacks() {
        return this.resources.listPacks();
    }
}
