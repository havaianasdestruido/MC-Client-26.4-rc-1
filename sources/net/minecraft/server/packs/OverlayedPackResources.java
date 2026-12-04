package net.minecraft.server.packs;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;

/* loaded from: client (1).jar:net/minecraft/server/packs/OverlayedPackResources.class */
public class OverlayedPackResources implements PackResources {
    private final PackMetadataResources primaryPackMetadataResources;
    private final List<PackResources> packResourcesStack;

    public OverlayedPackResources(final PackResources primaryPackResources, final List<PackResources> overlayPackResources) {
        this.primaryPackMetadataResources = primaryPackResources;
        List<PackResources> stack = new ArrayList<>(overlayPackResources.size() + 1);
        stack.addAll(Lists.reverse(overlayPackResources));
        stack.add(primaryPackResources);
        this.packResourcesStack = List.copyOf(stack);
    }

    @Override // net.minecraft.server.packs.PackMetadataResources
    public IoSupplier<InputStream> getRootResource(final String... path) {
        return this.primaryPackMetadataResources.getRootResource(path);
    }

    @Override // net.minecraft.server.packs.PackResources
    public IoSupplier<InputStream> getResource(final PackType type, final Identifier location) {
        for (PackResources packResources : this.packResourcesStack) {
            IoSupplier<InputStream> resource = packResources.getResource(type, location);
            if (resource != null) {
                return resource;
            }
        }
        return null;
    }

    @Override // net.minecraft.server.packs.PackResources
    public void listResources(final PackType type, final String namespace, final String directory, final PackResources.ResourceOutput output) {
        Map<Identifier, IoSupplier<InputStream>> result = new HashMap<>();
        for (PackResources packResources : this.packResourcesStack) {
            Objects.requireNonNull(result);
            packResources.listResources(type, namespace, directory, (v1, v2) -> {
                r4.putIfAbsent(v1, v2);
            });
        }
        result.forEach(output);
    }

    @Override // net.minecraft.server.packs.PackResources
    public Set<String> getNamespaces(final PackType type) {
        Set<String> result = new HashSet<>();
        for (PackResources overlayPackResource : this.packResourcesStack) {
            result.addAll(overlayPackResource.getNamespaces(type));
        }
        return result;
    }

    @Override // net.minecraft.server.packs.PackMetadataResources
    public <T> T getMetadataSection(final MetadataSectionType<T> metadataSerializer) throws IOException {
        return (T) this.primaryPackMetadataResources.getMetadataSection(metadataSerializer);
    }

    @Override // net.minecraft.server.packs.PackMetadataResources
    public PackLocationInfo location() {
        return this.primaryPackMetadataResources.location();
    }

    @Override // net.minecraft.server.packs.PackMetadataResources, java.lang.AutoCloseable
    public void close() {
        this.packResourcesStack.forEach((v0) -> {
            v0.close();
        });
    }
}
