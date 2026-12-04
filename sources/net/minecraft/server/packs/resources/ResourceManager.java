package net.minecraft.server.packs.resources;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;

/* loaded from: client (1).jar:net/minecraft/server/packs/resources/ResourceManager.class */
public interface ResourceManager extends ResourceProvider {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/packs/resources/ResourceManager$Selector.class */
    public interface Selector {
        boolean isIncluded(Identifier resourceId);
    }

    Set<String> getNamespaces();

    List<Resource> getResourceStack(Identifier location);

    Map<Identifier, Resource> listResources(String directory, Selector selector);

    Map<Identifier, List<Resource>> listResourceStacks(String directory, Selector selector);

    Stream<PackResources> listPacks();

    /* loaded from: client (1).jar:net/minecraft/server/packs/resources/ResourceManager$Empty.class */
    public enum Empty implements ResourceManager {
        INSTANCE;

        @Override // net.minecraft.server.packs.resources.ResourceManager
        public Set<String> getNamespaces() {
            return Set.of();
        }

        @Override // net.minecraft.server.packs.resources.ResourceProvider
        public Optional<Resource> getResource(final Identifier location) {
            return Optional.empty();
        }

        @Override // net.minecraft.server.packs.resources.ResourceManager
        public List<Resource> getResourceStack(final Identifier location) {
            return List.of();
        }

        @Override // net.minecraft.server.packs.resources.ResourceManager
        public Map<Identifier, Resource> listResources(final String directory, final Selector selector) {
            return Map.of();
        }

        @Override // net.minecraft.server.packs.resources.ResourceManager
        public Map<Identifier, List<Resource>> listResourceStacks(final String directory, final Selector selector) {
            return Map.of();
        }

        @Override // net.minecraft.server.packs.resources.ResourceManager
        public Stream<PackResources> listPacks() {
            return Stream.of((Object[]) new PackResources[0]);
        }
    }
}
