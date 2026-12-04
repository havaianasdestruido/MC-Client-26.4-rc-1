package net.minecraft.server.packs;

import java.io.IOException;
import java.io.InputStream;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.ResourceMetadata;

/* loaded from: client (1).jar:net/minecraft/server/packs/AbstractPackMetadataResources.class */
public abstract class AbstractPackMetadataResources implements PackMetadataResources {
    private final PackLocationInfo location;
    private ResourceMetadata metadata;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractPackMetadataResources(final PackLocationInfo location) {
        this.location = location;
    }

    @Override // net.minecraft.server.packs.PackMetadataResources
    public <T> T getMetadataSection(final MetadataSectionType<T> metadataSerializer) throws IOException {
        if (this.metadata == null) {
            this.metadata = loadMetadata(this);
        }
        return this.metadata.getSection(metadataSerializer).orElse(null);
    }

    public static ResourceMetadata loadMetadata(final PackMetadataResources packResources) throws IOException {
        IoSupplier<InputStream> metadata = packResources.getRootResource(PackResources.PACK_META);
        if (metadata == null) {
            return ResourceMetadata.EMPTY;
        }
        InputStream resource = metadata.get();
        try {
            ResourceMetadata fromJsonStream = ResourceMetadata.fromJsonStream(resource);
            if (resource != null) {
                resource.close();
            }
            return fromJsonStream;
        } catch (Throwable th) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // net.minecraft.server.packs.PackMetadataResources
    public PackLocationInfo location() {
        return this.location;
    }
}
