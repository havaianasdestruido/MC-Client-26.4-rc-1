package net.minecraft.server.packs;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;

/* loaded from: client (1).jar:net/minecraft/server/packs/VanillaPackResources.class */
public class VanillaPackResources {
    private final FixedPathPackResources fullResources;
    private final List<PackResources> resourceLayers;

    public VanillaPackResources(final FixedPathPackResources fullResources, final List<PackResources> resourceLayers) {
        this.fullResources = fullResources;
        this.resourceLayers = resourceLayers;
    }

    public void listRawPaths(final PackType type, final Identifier resource, final Consumer<Path> output) {
        this.fullResources.listRawPaths(type, resource, output);
    }

    public PackResources fullResources() {
        return this.fullResources;
    }

    public Pack.ResourcesSupplier asResourcesSupplier() {
        return new Pack.ResourcesSupplier(this) { // from class: net.minecraft.server.packs.VanillaPackResources.1
            final /* synthetic */ VanillaPackResources this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.server.packs.repository.Pack.ResourcesSupplier
            public PackMetadataResources openMetadata(final PackLocationInfo location) {
                return this.this$0.fullResources;
            }

            @Override // net.minecraft.server.packs.repository.Pack.ResourcesSupplier
            public Stream<PackResources> openResources(final PackLocationInfo location, final Pack.Metadata metadata) {
                return this.this$0.resourceLayers.stream();
            }
        };
    }

    public ResourceManager asResourceManager() {
        FallbackResourceManager vanillaOnlyResourceManager = new FallbackResourceManager(PackType.CLIENT_RESOURCES, "minecraft");
        vanillaOnlyResourceManager.push(this.fullResources);
        return vanillaOnlyResourceManager;
    }
}
